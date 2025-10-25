package com.smartcampus.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.system.dto.PositionDTO;
import com.smartcampus.system.entity.Department;
import com.smartcampus.system.entity.Position;
import com.smartcampus.system.entity.PositionRole;
import com.smartcampus.system.entity.PositionUser;
import com.smartcampus.system.mapper.DepartmentMapper;
import com.smartcampus.system.mapper.PositionMapper;
import com.smartcampus.system.mapper.PositionRoleMapper;
import com.smartcampus.system.mapper.PositionUserMapper;
import com.smartcampus.system.service.PositionService;
import com.smartcampus.system.vo.PositionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 岗位服务实现类
 *
 * @author BaSui
 * @date 2025-10-16
 * @description P1-2岗位管理功能实现 - TDD开发
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PositionServiceImpl implements PositionService {

    private final PositionMapper positionMapper;
    private final PositionRoleMapper positionRoleMapper;
    private final PositionUserMapper positionUserMapper;
    private final DepartmentMapper departmentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPosition(PositionDTO dto) {
        log.info("创建岗位: {}", dto);

        // 1. 验证编码唯一性
        LambdaQueryWrapper<Position> codeWrapper = new LambdaQueryWrapper<>();
        codeWrapper.eq(Position::getCode, dto.getCode())
                   .eq(Position::getDeleted, 0);
        Long count = positionMapper.selectCount(codeWrapper);
        if (count > 0) {
            throw new BusinessException("岗位编码已存在");
        }

        // 2. 验证部门存在
        Department department = departmentMapper.selectById(dto.getDepartmentId());
        if (department == null || department.getDeleted() == 1) {
            throw new BusinessException("部门不存在");
        }

        // 3. 创建岗位
        Position position = new Position();
        BeanUtils.copyProperties(dto, position);
        position.setCreateTime(LocalDateTime.now());
        position.setUpdateTime(LocalDateTime.now());
        positionMapper.insert(position);

        log.info("岗位创建成功: ID={}", position.getId());
        return position.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePosition(PositionDTO dto) {
        log.info("更新岗位: {}", dto);

        // 1. 验证岗位存在
        Position position = positionMapper.selectById(dto.getId());
        if (position == null || position.getDeleted() == 1) {
            throw new BusinessException("岗位不存在");
        }

        // 2. 如果更新了编码，验证编码唯一性
        if (StringUtils.hasText(dto.getCode()) && !dto.getCode().equals(position.getCode())) {
            LambdaQueryWrapper<Position> codeWrapper = new LambdaQueryWrapper<>();
            codeWrapper.eq(Position::getCode, dto.getCode())
                       .ne(Position::getId, dto.getId())
                       .eq(Position::getDeleted, 0);
            Long count = positionMapper.selectCount(codeWrapper);
            if (count > 0) {
                throw new BusinessException("岗位编码已存在");
            }
        }

        // 3. 更新岗位
        BeanUtils.copyProperties(dto, position);
        position.setUpdateTime(LocalDateTime.now());
        positionMapper.updateById(position);

        log.info("岗位更新成功: ID={}", position.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePosition(Long id) {
        log.info("删除岗位: ID={}", id);

        // 1. 验证岗位存在
        Position position = positionMapper.selectById(id);
        if (position == null || position.getDeleted() == 1) {
            throw new BusinessException("岗位不存在");
        }

        // 2. 检查是否有关联用户
        LambdaQueryWrapper<PositionUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(PositionUser::getPositionId, id);
        Long userCount = positionUserMapper.selectCount(userWrapper);
        if (userCount > 0) {
            throw new BusinessException("岗位下存在关联用户，无法删除");
        }

        // 3. 逻辑删除岗位
        LambdaUpdateWrapper<Position> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Position::getId, id)
                     .set(Position::getDeleted, 1)
                     .set(Position::getUpdateTime, LocalDateTime.now());
        positionMapper.update(null, updateWrapper);

        log.info("岗位删除成功: ID={}", id);
    }

    @Override
    public PositionVO getPosition(Long id) {
        log.debug("查询岗位: ID={}", id);

        // 使用Wrapper查询，自动过滤deleted=1
        LambdaQueryWrapper<Position> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Position::getId, id)
               .eq(Position::getDeleted, 0);
        Position position = positionMapper.selectOne(wrapper);

        if (position == null) {
            throw new BusinessException("岗位不存在");
        }

        PositionVO vo = new PositionVO();
        BeanUtils.copyProperties(position, vo);

        // 获取部门名称
        if (position.getDepartmentId() != null) {
            Department department = departmentMapper.selectById(position.getDepartmentId());
            if (department != null && department.getDeleted() == 0) {
                vo.setDepartmentName(department.getName());
            }
        }

        return vo;
    }

    @Override
    public PageResult<PositionVO> getPositionPage(Integer page, Integer size,
                                                   String name, Long departmentId, Integer status) {
        log.debug("分页查询岗位: page={}, size={}, name={}, departmentId={}, status={}",
                page, size, name, departmentId, status);

        Page<Position> queryPage = new Page<>(page, size);
        LambdaQueryWrapper<Position> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Position::getDeleted, 0);

        if (StringUtils.hasText(name)) {
            wrapper.like(Position::getName, name);
        }
        if (departmentId != null) {
            wrapper.eq(Position::getDepartmentId, departmentId);
        }
        if (status != null) {
            wrapper.eq(Position::getStatus, status);
        }

        wrapper.orderByAsc(Position::getSortOrder);

        IPage<Position> resultPage = positionMapper.selectPage(queryPage, wrapper);

        List<PositionVO> voList = resultPage.getRecords().stream().map(position -> {
            PositionVO vo = new PositionVO();
            BeanUtils.copyProperties(position, vo);

            // 获取部门名称
            if (position.getDepartmentId() != null) {
                Department department = departmentMapper.selectById(position.getDepartmentId());
                if (department != null && department.getDeleted() == 0) {
                    vo.setDepartmentName(department.getName());
                }
            }

            return vo;
        }).collect(Collectors.toList());

        return PageResult.<PositionVO>builder()
                .total(resultPage.getTotal())
                .records(voList)
                .build();
    }

    // ========== 岗位-角色关联管理 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRolesToPosition(Long positionId, List<Long> roleIds) {
        log.info("分配角色到岗位: positionId={}, roleIds={}", positionId, roleIds);

        // 先清空现有关联
        LambdaQueryWrapper<PositionRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PositionRole::getPositionId, positionId);
        positionRoleMapper.delete(wrapper);

        // 批量插入新关联
        for (Long roleId : roleIds) {
            PositionRole pr = new PositionRole();
            pr.setPositionId(positionId);
            pr.setRoleId(roleId);
            pr.setCreateTime(LocalDateTime.now());
            positionRoleMapper.insert(pr);
        }

        log.info("角色分配成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeRoleFromPosition(Long positionId, Long roleId) {
        log.info("移除岗位的角色: positionId={}, roleId={}", positionId, roleId);

        LambdaQueryWrapper<PositionRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PositionRole::getPositionId, positionId)
               .eq(PositionRole::getRoleId, roleId);
        positionRoleMapper.delete(wrapper);

        log.info("角色移除成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearPositionRoles(Long positionId) {
        log.info("清空岗位的所有角色: positionId={}", positionId);

        LambdaQueryWrapper<PositionRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PositionRole::getPositionId, positionId);
        positionRoleMapper.delete(wrapper);

        log.info("角色清空成功");
    }

    @Override
    public List<Long> getPositionRoleIds(Long positionId) {
        log.debug("查询岗位的角色ID列表: positionId={}", positionId);

        LambdaQueryWrapper<PositionRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PositionRole::getPositionId, positionId);
        List<PositionRole> list = positionRoleMapper.selectList(wrapper);

        return list.stream()
                   .map(PositionRole::getRoleId)
                   .collect(Collectors.toList());
    }

    // ========== 岗位-用户关联管理 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignUserToPosition(Long positionId, Long userId) {
        log.info("分配用户到岗位: positionId={}, userId={}", positionId, userId);

        // 检查是否已存在关联
        LambdaQueryWrapper<PositionUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PositionUser::getPositionId, positionId)
               .eq(PositionUser::getUserId, userId);
        PositionUser existingPositionUser = positionUserMapper.selectOne(wrapper);

        if (existingPositionUser == null) {
            PositionUser pu = new PositionUser();
            pu.setPositionId(positionId);
            pu.setUserId(userId);
            pu.setCreateTime(LocalDateTime.now());
            positionUserMapper.insert(pu);
            log.info("用户分配成功");
        } else {
            log.info("用户关联已存在，跳过");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAssignUsersToPosition(Long positionId, List<Long> userIds) {
        log.info("批量分配用户到岗位: positionId={}, userIds={}", positionId, userIds);

        for (Long userId : userIds) {
            assignUserToPosition(positionId, userId);
        }

        log.info("批量用户分配成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeUserFromPosition(Long positionId, Long userId) {
        log.info("移除岗位的用户: positionId={}, userId={}", positionId, userId);

        LambdaQueryWrapper<PositionUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PositionUser::getPositionId, positionId)
               .eq(PositionUser::getUserId, userId);
        positionUserMapper.delete(wrapper);

        log.info("用户移除成功");
    }

    @Override
    public List<Long> getPositionUserIds(Long positionId) {
        log.debug("查询岗位的用户ID列表: positionId={}", positionId);

        LambdaQueryWrapper<PositionUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PositionUser::getPositionId, positionId);
        List<PositionUser> list = positionUserMapper.selectList(wrapper);

        return list.stream()
                   .map(PositionUser::getUserId)
                   .collect(Collectors.toList());
    }

    @Override
    public List<PositionVO> getUserPositions(Long userId) {
        log.debug("查询用户的岗位列表: userId={}", userId);

        // 查询用户的岗位ID列表
        LambdaQueryWrapper<PositionUser> puWrapper = new LambdaQueryWrapper<>();
        puWrapper.eq(PositionUser::getUserId, userId);
        List<PositionUser> puList = positionUserMapper.selectList(puWrapper);

        if (puList.isEmpty()) {
            return List.of();
        }

        List<Long> positionIds = puList.stream()
                                       .map(PositionUser::getPositionId)
                                       .collect(Collectors.toList());

        // 查询岗位列表
        LambdaQueryWrapper<Position> posWrapper = new LambdaQueryWrapper<>();
        posWrapper.in(Position::getId, positionIds)
                  .eq(Position::getDeleted, 0);
        List<Position> positions = positionMapper.selectList(posWrapper);

        return positions.stream().map(position -> {
            PositionVO vo = new PositionVO();
            BeanUtils.copyProperties(position, vo);

            // 获取部门名称
            if (position.getDepartmentId() != null) {
                Department department = departmentMapper.selectById(position.getDepartmentId());
                if (department != null && department.getDeleted() == 0) {
                    vo.setDepartmentName(department.getName());
                }
            }

            return vo;
        }).collect(Collectors.toList());
    }

    // ========== 启用/禁用操作 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enablePosition(Long id) {
        log.info("启用岗位: ID={}", id);

        PositionDTO dto = new PositionDTO();
        dto.setId(id);
        dto.setStatus(1);
        updatePosition(dto);

        log.info("岗位启用成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disablePosition(Long id) {
        log.info("禁用岗位: ID={}", id);

        PositionDTO dto = new PositionDTO();
        dto.setId(id);
        dto.setStatus(0);
        updatePosition(dto);

        log.info("岗位禁用成功");
    }

    // ========== 综合查询 ==========

    @Override
    public List<PositionVO> getDepartmentPositions(Long departmentId) {
        log.debug("查询部门的所有岗位: departmentId={}", departmentId);

        LambdaQueryWrapper<Position> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Position::getDepartmentId, departmentId)
               .eq(Position::getDeleted, 0)
               .orderByAsc(Position::getSortOrder);
        List<Position> positions = positionMapper.selectList(wrapper);

        return positions.stream().map(position -> {
            PositionVO vo = new PositionVO();
            BeanUtils.copyProperties(position, vo);

            Department department = departmentMapper.selectById(position.getDepartmentId());
            if (department != null && department.getDeleted() == 0) {
                vo.setDepartmentName(department.getName());
            }

            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public Long getPositionUserCount(Long positionId) {
        log.debug("查询岗位的用户数量: positionId={}", positionId);

        LambdaQueryWrapper<PositionUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PositionUser::getPositionId, positionId);
        return positionUserMapper.selectCount(wrapper);
    }
}
