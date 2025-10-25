package com.smartcampus.common.core.aspect;

import com.smartcampus.common.core.annotation.DataScope;
import com.smartcampus.common.core.annotation.DataScope.DataScopeType;
import com.smartcampus.common.core.context.DataScopeContextHolder;
import com.smartcampus.common.model.entity.base.LoginUser;
import com.smartcampus.common.util.security.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 数据权限过滤切面
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 基于@DataScope注解的数据权限过滤切面
 *              这个切面就像个"数据保安"，只让你看该看的数据！🔒
 */
@Aspect
@Component
@Slf4j
public class DataScopeAspect {

    /**
     * 部门查询服务（用于查询子部门）
     * 注意：
     * 1. 使用@Autowired(required = false)避免测试环境注入失败
     * 2. 使用@Qualifier指定Bean名称，避免与@Primary Bean冲突
     */
    @Autowired(required = false)
    @Qualifier("departmentQueryService")
    private Object departmentQueryService;  // 使用Object类型避免编译时依赖

    /**
     * 数据权限过滤前置通知
     *
     * @param joinPoint 连接点
     * @param dataScope 数据权限注解
     */
    @Before("@annotation(dataScope)")
    public void dataScopeFilter(JoinPoint joinPoint, DataScope dataScope) {
        // 1. 获取当前用户信息
        Long currentUserId;
        try {
            currentUserId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            // 用户未登录或获取用户ID失败，跳过数据权限过滤
            log.warn("数据权限过滤失败：无法获取当前用户ID - {}", e.getMessage());
            return;
        }

        if (currentUserId == null) {
            log.warn("数据权限过滤失败：当前用户未登录");
            return;
        }

        // 2. 获取当前用户的角色和数据权限范围
        DataScopeType scopeType = getUserDataScopeType(currentUserId);
        if (scopeType == null) {
            // 如果用户没有数据权限限制（如超级管理员），则不过滤
            return;
        }

        // 3. 根据权限类型构建SQL条件
        String sqlCondition = buildDataScopeCondition(currentUserId, scopeType, dataScope);

        // 4. 将SQL条件设置到ThreadLocal或其他方式传递给MyBatis
        // 这里需要与具体的ORM框架集成，这里仅提供示例
        setDataScopeCondition(sqlCondition);

        log.debug("数据权限过滤: 用户ID={}, 权限类型={}, SQL条件={}",
                currentUserId, scopeType, sqlCondition);
    }

    /**
     * 获取用户的数据权限类型
     *
     * @param userId 用户ID
     * @return 数据权限类型
     */
    private DataScopeType getUserDataScopeType(Long userId) {
        // 这里应该查询用户的角色和数据权限配置
        // 示例：根据用户角色判断数据权限范围
        Collection<String> userRoles = SecurityUtils.getCurrentRoles();

        if (userRoles.contains("ROLE_ADMIN")) {
            // 超级管理员：查看所有数据
            return null;
        } else if (userRoles.contains("ROLE_DEPT_MANAGER")) {
            // 部门管理员：查看本部门及子部门数据
            return DataScopeType.DEPT_AND_CHILD;
        } else if (userRoles.contains("ROLE_TEACHER")) {
            // 教师：查看本人数据
            return DataScopeType.SELF;
        } else {
            // 普通用户：查看本部门数据
            return DataScopeType.DEPT;
        }
    }

    /**
     * 构建数据权限SQL条件
     *
     * @param userId 用户ID
     * @param scopeType 权限类型
     * @param dataScope 注解信息
     * @return SQL条件字符串
     */
    private String buildDataScopeCondition(Long userId, DataScopeType scopeType, DataScope dataScope) {
        String deptAlias = dataScope.deptAlias();
        String userAlias = dataScope.userAlias();
        String deptField = dataScope.deptField();
        String userField = dataScope.userField();

        switch (scopeType) {
            case DEPT:
                // 本部门数据权限
                Long userDeptId = getUserDepartmentId(userId);
                return String.format("%s.%s = %d", deptAlias, deptField, userDeptId);

            case DEPT_AND_CHILD:
                // 本部门及子部门数据权限
                List<Long> deptIds = getDeptAndChildDeptIds(userId);
                String deptIdStr = deptIds.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                return String.format("%s.%s IN (%s)", deptAlias, deptField, deptIdStr);

            case SELF:
                // 仅本人数据权限
                return String.format("%s.%s = %d", userAlias, userField, userId);

            case CUSTOM:
                // 自定义数据权限（根据角色配置的部门范围）
                List<Long> customDeptIds = getCustomDeptIds(userId);
                String customDeptIdStr = customDeptIds.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                return String.format("%s.%s IN (%s)", deptAlias, deptField, customDeptIdStr);

            default:
                return null;
        }
    }

    /**
     * 获取用户所属部门ID
     * ✅ 从SecurityUtils.getCurrentUser().getDeptId()获取
     *
     * @param userId 用户ID
     * @return 部门ID
     */
    private Long getUserDepartmentId(Long userId) {
        try {
            // ✅ 从SecurityUtils获取当前登录用户的部门ID
            LoginUser currentUser = SecurityUtils.getCurrentUser();
            if (currentUser != null && currentUser.getDeptId() != null) {
                log.debug("✅ 获取用户部门ID成功: userId={}, deptId={}", userId, currentUser.getDeptId());
                return currentUser.getDeptId();
            }

            // 如果无法获取部门ID，记录警告并返回null
            log.warn("⚠️ 无法获取用户部门ID: userId={}, currentUser={}", userId, currentUser);
            return null;

        } catch (Exception e) {
            log.error("❌ 获取用户部门ID失败: userId={}", userId, e);
            return null;
        }
    }

    /**
     * 获取部门及其子部门ID列表
     *
     * @param userId 用户ID
     * @return 部门ID列表
     */
    private List<Long> getDeptAndChildDeptIds(Long userId) {
        Long userDeptId = getUserDepartmentId(userId);
        if (userDeptId == null) {
            return new ArrayList<>();
        }

        // 递归查询部门及其子部门
        List<Long> deptIds = new ArrayList<>();
        deptIds.add(userDeptId);

        // 查询子部门
        List<Long> childDeptIds = getChildDeptIds(userDeptId);
        deptIds.addAll(childDeptIds);

        // 递归查询子部门的子部门
        for (Long childDeptId : childDeptIds) {
            deptIds.addAll(getChildDeptIds(childDeptId));
        }

        return deptIds.stream().distinct().collect(Collectors.toList());
    }

    /**
     * 获取子部门ID列表
     * ✅ 使用真实部门服务（如果可用）
     *
     * @param parentId 父部门ID
     * @return 子部门ID列表
     */
    private List<Long> getChildDeptIds(Long parentId) {
        if (parentId == null || parentId <= 0) {
            log.warn("⚠️ 父部门ID无效: {}", parentId);
            return new ArrayList<>();
        }

        // ✅ 使用反射调用DepartmentQueryService.getChildDeptIds()
        if (departmentQueryService != null) {
            try {
                // 反射调用：departmentQueryService.getChildDeptIds(parentId)
                java.lang.reflect.Method method = departmentQueryService.getClass()
                        .getMethod("getChildDeptIds", Long.class);
                @SuppressWarnings("unchecked")
                List<Long> childIds = (List<Long>) method.invoke(departmentQueryService, parentId);

                log.debug("✅ 成功查询子部门，parentId={}, 子部门数量={}", parentId, childIds.size());
                return childIds;

            } catch (Exception e) {
                log.error("❌ 调用DepartmentQueryService失败: parentId={}", parentId, e);
                return new ArrayList<>();
            }
        }

        // 如果服务不可用（如测试环境），返回空列表
        log.debug("⚠️ DepartmentQueryService不可用，返回空列表，parentId={}", parentId);
        return new ArrayList<>();
    }

    /**
     * 获取用户自定义数据权限部门ID列表
     * ✅ 从当前登录用户获取部门权限
     *
     * @param userId 用户ID
     * @return 部门ID列表
     */
    private List<Long> getCustomDeptIds(Long userId) {
        try {
            // ✅ 从SecurityUtils获取当前登录用户的部门ID
            // 注意：当前系统设计中，用户只有一个所属部门（LoginUser.deptId）
            // 如果未来需要支持用户关联多个部门，需要扩展LoginUser或从数据库查询
            LoginUser currentUser = SecurityUtils.getCurrentUser();
            if (currentUser != null && currentUser.getDeptId() != null) {
                log.debug("✅ 获取用户自定义部门权限成功: userId={}, deptId={}", userId, currentUser.getDeptId());
                return List.of(currentUser.getDeptId());
            }

            // 如果无法获取部门ID，返回空列表
            log.warn("⚠️ 无法获取用户自定义部门权限: userId={}", userId);
            return new ArrayList<>();

        } catch (Exception e) {
            log.error("❌ 获取自定义部门权限失败: userId={}", userId, e);
            return new ArrayList<>();
        }
    }

    /**
     * 设置数据权限条件到当前线程
     *
     * @param sqlCondition SQL条件
     */
    private void setDataScopeCondition(String sqlCondition) {
        // P0增强：使用ThreadLocal将SQL条件传递给MyBatis拦截器
        DataScopeContextHolder.setCondition(sqlCondition);
        log.debug("设置数据权限条件: {}", sqlCondition);
    }

    /**
     * 清除数据权限条件（方法执行后）
     *
     * @param joinPoint 连接点
     * @param dataScope 数据权限注解
     */
    @After("@annotation(dataScope)")
    public void clearDataScopeCondition(JoinPoint joinPoint, DataScope dataScope) {
        // P0增强：清除ThreadLocal，避免内存泄漏
        DataScopeContextHolder.clear();
        log.debug("清除数据权限条件");
    }
}