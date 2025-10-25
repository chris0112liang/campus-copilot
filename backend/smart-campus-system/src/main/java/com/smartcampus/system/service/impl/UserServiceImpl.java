package com.smartcampus.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.hash.BloomFilter;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.util.security.PasswordUtil;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import com.smartcampus.system.service.UserService;
import com.smartcampus.system.service.MenuService;
import com.smartcampus.system.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 实现用户管理的业务逻辑，包括用户的增删改查、密码加密、参数校验等功能
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final MenuService menuService;
    private final RoleService roleService;

    /**
     * 用户ID布隆过滤器（防止缓存穿透）
     * 使用@Autowired(required = false)避免启动失败
     */
    @Autowired(required = false)
    private BloomFilter<Long> userIdBloomFilter;

    /**
     * 多级缓存管理器
     */
    @Autowired(required = false)
    private com.smartcampus.common.cache.MultiLevelCacheManager multiLevelCacheManager;

    /**
     * 根据用户ID查询用户信息
     *
     * <p>查询策略（三层防护）：
     * <ol>
     *   <li>布隆过滤器快速判断（防止缓存穿透）</li>
     *   <li>多级缓存查询（Caffeine L1 + Redis L2，1小时过期）</li>
     *   <li>数据库查询（降级方案）</li>
     * </ol>
     *
     * @param id 用户ID，不能为null或小于等于0
     * @return 用户信息，如果不存在返回null
     * @throws IllegalArgumentException 如果用户ID为null或小于等于0
     * @author BaSui
     * @date 2025-10-23
     */
    @Override
    public User getUserById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }

        // 布隆过滤器快速判断（防止缓存穿透）
        if (userIdBloomFilter != null && !userIdBloomFilter.mightContain(id)) {
            log.warn("用户ID {} 不存在（布隆过滤器），直接返回null", id);
            return null;
        }

        // 使用多级缓存
        if (multiLevelCacheManager != null) {
            return multiLevelCacheManager.get(
                "user:" + id,
                User.class,
                key -> userMapper.selectById(id),
                1, java.util.concurrent.TimeUnit.HOURS
            );
        }

        // 降级到数据库查询
        return userMapper.selectById(id);
    }

    /**
     * 根据用户名查询用户信息
     *
     * <p>用于登录验证、用户名唯一性检查等场景
     *
     * @param username 用户名，不能为空
     * @return 用户信息，如果不存在返回null
     * @throws IllegalArgumentException 如果用户名为空
     * @author BaSui
     * @date 2025-10-23
     */
    @Override
    public User getUserByUsername(String username) {
        if (!StringUtils.hasText(username)) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return userMapper.selectOne(wrapper);
    }

    /**
     * 分页查询用户列表（支持多条件筛选）
     *
     * <p>查询条件：
     * <ul>
     *   <li>用户名：模糊查询</li>
     *   <li>真实姓名：模糊查询</li>
     *   <li>状态：精确查询（0-禁用，1-启用）</li>
     * </ul>
     *
     * <p>排序规则：按创建时间倒序
     *
     * @param current 当前页码，从1开始
     * @param size 每页条数
     * @param username 用户名（可选，支持模糊查询）
     * @param realName 真实姓名（可选，支持模糊查询）
     * @param status 状态（可选，0-禁用，1-启用）
     * @return 分页结果，包含用户列表和分页信息
     * @author BaSui
     * @date 2025-10-23
     */
    @Override
    public Page<User> listUsers(Long current, Long size, String username, String realName, Integer status) {
        Page<User> page = new Page<>(current, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        // 条件查询
        if (StringUtils.hasText(username)) {
            wrapper.like(User::getUsername, username);
        }
        if (StringUtils.hasText(realName)) {
            wrapper.like(User::getRealName, realName);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }

        // 按创建时间倒序
        wrapper.orderByDesc(User::getCreateTime);

        return userMapper.selectPage(page, wrapper);
    }



    @Override
    public Page<User> searchStudents(Long current, Long size, String keyword, String roleKey) {
        // 艹，考勤手动点名专用：支持学号/姓名模糊搜索 + 学生角色筛选
        log.debug("搜索学生 - keyword: {}, roleKey: {}", keyword, roleKey);
        
        Page<User> page = new Page<>(current, size);
        return userMapper.searchStudents(page, keyword, roleKey);
    }
    @Override
    public Boolean createUser(User user) {
        // 1. 校验用户名是否已存在
        User existUser = getUserByUsername(user.getUsername());
        if (existUser != null) {
            throw new BusinessException(ErrorCode.USERNAME_ALREADY_EXISTS);
        }

        // 2. 校验邮箱是否已存在
        if (StringUtils.hasText(user.getEmail())) {
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getEmail, user.getEmail());
            if (userMapper.selectCount(wrapper) > 0) {
                throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
            }
        }

        // 3. 校验手机号是否已存在
        if (StringUtils.hasText(user.getPhone())) {
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getPhone, user.getPhone());
            if (userMapper.selectCount(wrapper) > 0) {
                throw new BusinessException(ErrorCode.PHONE_ALREADY_EXISTS);
            }
        }

        // 4. 加密密码
        user.setPassword(PasswordUtil.encode(user.getPassword()));

        // 5. 设置默认状态为启用
        if (user.getStatus() == null) {
            user.setStatus(1);
        }

        // 6. 插入数据库
        int rows = userMapper.insert(user);
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateUser(User user) {
        // 1. 校验用户是否存在
        User existUser = getUserById(user.getId());
        if (existUser == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 2. 如果修改了用户名，校验新用户名是否已被占用
        if (!existUser.getUsername().equals(user.getUsername())) {
            User sameUsernameUser = getUserByUsername(user.getUsername());
            if (sameUsernameUser != null && !sameUsernameUser.getId().equals(user.getId())) {
                throw new BusinessException(ErrorCode.USERNAME_ALREADY_EXISTS);
            }
        }

        // 3. 不允许通过 updateUser 修改密码（应使用 changePassword）
        user.setPassword(null);

        // 4. 更新数据库
        int rows = userMapper.updateById(user);
        return rows > 0;
    }

    @Override
    public Boolean deleteUser(Long id) {
        // 1. 校验用户是否存在
        User user = getUserById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 2. 逻辑删除（MyBatis-Plus 自动处理）
        int rows = userMapper.deleteById(id);
        return rows > 0;
    }

    /**
     * @deprecated 已迁移到 auth 模块的 PasswordManagementService
     * 此方法仅保留用于兼容性，建议使用 auth 模块的统一密码管理接口
     */
    @Override
    @Deprecated
    public Boolean changePassword(Long userId, String oldPassword, String newPassword) {
        throw new BusinessException(ErrorCode.BUSINESS_ERROR, 
            "密码管理功能已迁移到 auth 模块，请使用 /api/auth/password/change 接口");
    }

    @Override
    public List<String> getUserPermissions(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }

        // 通过MenuService获取用户权限
        List<String> permissions = menuService.getPermissionsByUserId(userId);

        // 去重并过滤空值
        return permissions.stream()
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public List<User> getUsersByMajorAndGrade(Long majorId, Integer grade) {
        return userMapper.selectByMajorAndGrade(majorId, grade);
    }

    @Override
    public List<String> getUserRoles(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }

        // 通过RoleService获取用户角色
        List<String> roleKeys = roleService.getRoleKeysByUserId(userId);

        // 去重并过滤空值
        return roleKeys.stream()
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public Boolean updateAvatar(Long userId, String avatarUrl) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }

        // 1. 查询用户是否存在
        User user = getUserById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 2. 更新头像URL
        user.setAvatar(avatarUrl);

        // 3. 更新数据库
        int rows = userMapper.updateById(user);
        log.info("更新用户头像: userId={}, avatarUrl={}, result={}", userId, avatarUrl, rows > 0);

        return rows > 0;
    }
}
