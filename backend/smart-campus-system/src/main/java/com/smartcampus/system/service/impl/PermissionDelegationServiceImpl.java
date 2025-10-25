package com.smartcampus.system.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.system.dto.PermissionDelegationDTO;
import com.smartcampus.system.entity.PermissionDelegation;
import com.smartcampus.system.entity.Role;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.enums.DelegationStatus;
import com.smartcampus.system.enums.DelegationType;
import com.smartcampus.system.mapper.PermissionDelegationMapper;
import com.smartcampus.system.mapper.RoleMapper;
import com.smartcampus.system.mapper.UserMapper;
import com.smartcampus.system.mapper.UserRoleMapper;
import com.smartcampus.system.service.PermissionCacheService;
import com.smartcampus.system.service.PermissionDelegationService;
import com.smartcampus.system.vo.PermissionDelegationVO;
import com.smartcampus.system.vo.RoleVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 权限委派服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 权限继承与委派功能实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionDelegationServiceImpl implements PermissionDelegationService {

    private final PermissionDelegationMapper delegationMapper;
    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final PermissionCacheService permissionCacheService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDelegation(Long delegatorId, PermissionDelegationDTO dto) {
        log.info("创建权限委派: delegatorId={}, delegateeId={}, type={}",
                delegatorId, dto.getDelegateeId(), dto.getDelegationType());

        // 1. 参数校验
        validateDelegation(delegatorId, dto);

        // 2. 创建委派记录
        PermissionDelegation delegation = new PermissionDelegation();
        delegation.setDelegatorId(delegatorId);
        delegation.setDelegateeId(dto.getDelegateeId());
        delegation.setDelegationType(dto.getDelegationType());
        delegation.setStartTime(dto.getStartTime());
        delegation.setEndTime(dto.getEndTime());
        delegation.setReason(dto.getReason());

        // 3. 处理角色ID列表
        if (DelegationType.PARTIAL.getCode().equals(dto.getDelegationType())) {
            if (dto.getRoleIds() == null || dto.getRoleIds().isEmpty()) {
                throw new BusinessException("部分权限委派必须指定角色");
            }
            delegation.setRoleIds(JSON.toJSONString(dto.getRoleIds()));
        }

        // 4. 设置初始状态
        delegation.setStatus(determineInitialStatus(dto.getStartTime()));

        // 5. 设置时间戳
        LocalDateTime now = LocalDateTime.now();
        delegation.setCreateTime(now);
        delegation.setUpdateTime(now);
        delegation.setDeleted(0);

        // 6. 保存
        delegationMapper.insert(delegation);

        // 7. 如果立即生效，刷新受委派人的权限缓存
        if (DelegationStatus.ACTIVE.getCode().equals(delegation.getStatus())) {
            permissionCacheService.refreshUserPermissions(dto.getDelegateeId());
        }

        log.info("权限委派创建成功: id={}, status={}", delegation.getId(), delegation.getStatus());
        return delegation.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revokeDelegation(Long id, String reason) {
        log.info("撤销权限委派: id={}, reason={}", id, reason);

        // 1. 查询委派记录
        PermissionDelegation delegation = delegationMapper.selectById(id);
        if (delegation == null) {
            throw new BusinessException("委派记录不存在");
        }

        // 2. 检查状态
        if (DelegationStatus.REVOKED.getCode().equals(delegation.getStatus())) {
            throw new BusinessException("委派已被撤销");
        }
        if (DelegationStatus.EXPIRED.getCode().equals(delegation.getStatus())) {
            throw new BusinessException("委派已过期，无需撤销");
        }

        // 3. 更新状态
        delegation.setStatus(DelegationStatus.REVOKED.getCode());
        delegation.setRevokeTime(LocalDateTime.now());
        delegation.setRevokeReason(reason);
        delegation.setUpdateTime(LocalDateTime.now());
        delegationMapper.updateById(delegation);

        // 4. 刷新受委派人的权限缓存
        permissionCacheService.refreshUserPermissions(delegation.getDelegateeId());

        log.info("权限委派撤销成功: id={}", id);
    }

    @Override
    public PermissionDelegationVO getDelegation(Long id) {
        PermissionDelegation delegation = delegationMapper.selectById(id);
        if (delegation == null) {
            return null;
        }
        return convertToVO(delegation);
    }

    @Override
    public List<PermissionDelegationVO> getMyDelegations(Long delegatorId) {
        List<PermissionDelegation> list = delegationMapper.selectByDelegatorId(delegatorId);
        return list.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PermissionDelegationVO> getReceivedDelegations(Long delegateeId) {
        List<PermissionDelegation> list = delegationMapper.selectByDelegateeId(delegateeId);
        return list.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public PageResult<PermissionDelegationVO> getDelegationPage(Integer page, Integer size,
                                                                 Long delegatorId, Long delegateeId, String status) {
        // 构建查询条件
        LambdaQueryWrapper<PermissionDelegation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(delegatorId != null, PermissionDelegation::getDelegatorId, delegatorId);
        wrapper.eq(delegateeId != null, PermissionDelegation::getDelegateeId, delegateeId);
        wrapper.eq(StringUtils.hasText(status), PermissionDelegation::getStatus, status);
        wrapper.eq(PermissionDelegation::getDeleted, 0);
        wrapper.orderByDesc(PermissionDelegation::getCreateTime);

        // 分页查询
        Page<PermissionDelegation> pageQuery = new Page<>(page, size);
        IPage<PermissionDelegation> pageResult = delegationMapper.selectPage(pageQuery, wrapper);

        // 转换为VO
        List<PermissionDelegationVO> voList = pageResult.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, pageResult.getTotal());
    }

    @Override
    public List<Long> getDelegatedRoleIds(Long userId) {
        // 查询当前生效的委派
        List<PermissionDelegation> activeDelegations = delegationMapper.selectActiveDelegations(userId);

        Set<Long> roleIds = new HashSet<>();
        LocalDateTime now = LocalDateTime.now();

        for (PermissionDelegation delegation : activeDelegations) {
            // 双重检查：状态和时间范围
            if (DelegationStatus.ACTIVE.getCode().equals(delegation.getStatus())
                    && !now.isBefore(delegation.getStartTime())
                    && !now.isAfter(delegation.getEndTime())) {

                if (DelegationType.ALL.getCode().equals(delegation.getDelegationType())) {
                    // 全权委派：获取委派人的所有角色
                    LambdaQueryWrapper<com.smartcampus.system.entity.UserRole> urWrapper = new LambdaQueryWrapper<>();
                    urWrapper.eq(com.smartcampus.system.entity.UserRole::getUserId, delegation.getDelegatorId());
                    urWrapper.select(com.smartcampus.system.entity.UserRole::getRoleId);
                    List<com.smartcampus.system.entity.UserRole> userRoles = userRoleMapper.selectList(urWrapper);
                    List<Long> delegatorRoleIds = userRoles.stream()
                            .map(com.smartcampus.system.entity.UserRole::getRoleId)
                            .collect(Collectors.toList());
                    roleIds.addAll(delegatorRoleIds);
                } else if (DelegationType.PARTIAL.getCode().equals(delegation.getDelegationType())) {
                    // 部分委派：解析JSON
                    if (StringUtils.hasText(delegation.getRoleIds())) {
                        List<Long> partialRoleIds = JSON.parseArray(delegation.getRoleIds(), Long.class);
                        roleIds.addAll(partialRoleIds);
                    }
                }
            }
        }

        return new ArrayList<>(roleIds);
    }

    @Override
    public List<PermissionDelegationVO> getActiveDelegations(Long delegateeId) {
        List<PermissionDelegation> list = delegationMapper.selectActiveDelegations(delegateeId);

        // 再次过滤，确保时间范围正确
        LocalDateTime now = LocalDateTime.now();
        return list.stream()
                .filter(d -> DelegationStatus.ACTIVE.getCode().equals(d.getStatus()))
                .filter(d -> !now.isBefore(d.getStartTime()) && !now.isAfter(d.getEndTime()))
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 参数校验
     */
    private void validateDelegation(Long delegatorId, PermissionDelegationDTO dto) {
        // 1. 不能委派给自己
        if (delegatorId.equals(dto.getDelegateeId())) {
            throw new BusinessException("不能将权限委派给自己");
        }

        // 2. 受委派人必须存在
        User delegatee = userMapper.selectById(dto.getDelegateeId());
        if (delegatee == null) {
            throw new BusinessException("受委派人不存在");
        }

        // 3. 结束时间必须晚于开始时间
        if (!dto.getEndTime().isAfter(dto.getStartTime())) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }

        // 4. 验证委派类型
        try {
            DelegationType.fromCode(dto.getDelegationType());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("无效的委派类型");
        }

        // 5. 部分委派必须指定角色
        if (DelegationType.PARTIAL.getCode().equals(dto.getDelegationType())) {
            if (dto.getRoleIds() == null || dto.getRoleIds().isEmpty()) {
                throw new BusinessException("部分权限委派必须指定角色");
            }

            // 验证角色是否存在
            for (Long roleId : dto.getRoleIds()) {
                Role role = roleMapper.selectById(roleId);
                if (role == null) {
                    throw new BusinessException("角色不存在: " + roleId);
                }
            }
        }
    }

    /**
     * 确定初始状态
     */
    private String determineInitialStatus(LocalDateTime startTime) {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(startTime)) {
            return DelegationStatus.PENDING.getCode();
        } else {
            return DelegationStatus.ACTIVE.getCode();
        }
    }

    /**
     * 转换为VO
     */
    private PermissionDelegationVO convertToVO(PermissionDelegation delegation) {
        PermissionDelegationVO vo = new PermissionDelegationVO();
        BeanUtils.copyProperties(delegation, vo);

        // 查询委派人信息
        User delegator = userMapper.selectById(delegation.getDelegatorId());
        if (delegator != null) {
            vo.setDelegatorName(delegator.getRealName());
        }

        // 查询受委派人信息
        User delegatee = userMapper.selectById(delegation.getDelegateeId());
        if (delegatee != null) {
            vo.setDelegateeName(delegatee.getRealName());
        }

        // 设置类型描述
        try {
            DelegationType type = DelegationType.fromCode(delegation.getDelegationType());
            vo.setDelegationTypeDesc(type.getDescription());
        } catch (Exception e) {
            vo.setDelegationTypeDesc(delegation.getDelegationType());
        }

        // 设置状态描述
        try {
            DelegationStatus status = DelegationStatus.fromCode(delegation.getStatus());
            vo.setStatusDesc(status.getDescription());
        } catch (Exception e) {
            vo.setStatusDesc(delegation.getStatus());
        }

        // 如果是部分委派，查询角色信息
        if (DelegationType.PARTIAL.getCode().equals(delegation.getDelegationType())
                && StringUtils.hasText(delegation.getRoleIds())) {
            try {
                List<Long> roleIds = JSON.parseArray(delegation.getRoleIds(), Long.class);
                List<RoleVO> roles = new ArrayList<>();

                for (Long roleId : roleIds) {
                    Role role = roleMapper.selectById(roleId);
                    if (role != null) {
                        RoleVO roleVO = new RoleVO();
                        BeanUtils.copyProperties(role, roleVO);
                        roles.add(roleVO);
                    }
                }

                vo.setRoles(roles);
            } catch (Exception e) {
                log.warn("解析委派角色失败: {}", e.getMessage());
            }
        }

        return vo;
    }
}
