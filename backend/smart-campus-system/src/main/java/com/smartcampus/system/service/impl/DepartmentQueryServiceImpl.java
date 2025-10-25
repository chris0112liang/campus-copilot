package com.smartcampus.system.service.impl;

import com.smartcampus.system.entity.Department;
import com.smartcampus.system.mapper.DepartmentMapper;
import com.smartcampus.system.service.DepartmentQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 部门查询服务实现类
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 专门用于数据权限过滤的部门查询服务实现
 *              这个服务就像个"部门家谱专家"，能找到所有子孙后代！👨‍👩‍👧‍👦
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentQueryServiceImpl implements DepartmentQueryService {

    private final DepartmentMapper departmentMapper;

    @Override
    public List<Long> getChildDeptIds(Long parentId) {
        if (parentId == null || parentId <= 0) {
            log.warn("⚠️ 父部门ID无效: {}", parentId);
            return new ArrayList<>();
        }

        log.debug("🔍 开始递归查询子部门，父部门ID: {}", parentId);

        // 使用Set去重，避免重复查询
        Set<Long> allChildIds = new HashSet<>();

        // 递归查询所有子部门
        recursiveQueryChildDepts(parentId, allChildIds);

        List<Long> result = new ArrayList<>(allChildIds);
        log.debug("✅ 查询完成，父部门ID: {}, 找到{}个子部门", parentId, result.size());

        return result;
    }

    @Override
    public List<Long> getDirectChildDeptIds(Long parentId) {
        if (parentId == null || parentId <= 0) {
            log.warn("⚠️ 父部门ID无效: {}", parentId);
            return new ArrayList<>();
        }

        log.debug("🔍 查询直接子部门，父部门ID: {}", parentId);

        // 查询直接子部门（仅一级）- 使用QueryWrapper避免Lambda表达式问题
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Department> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        wrapper.eq("parent_id", parentId)
               .eq("status", 1)  // 仅查询启用的部门
               .select("id");

        List<Department> children = departmentMapper.selectList(wrapper);
        List<Long> childIds = children.stream()
                .map(Department::getId)
                .collect(Collectors.toList());

        log.debug("✅ 查询完成，父部门ID: {}, 找到{}个直接子部门", parentId, childIds.size());

        return childIds;
    }

    @Override
    public List<Long> getChildDeptIdsBatch(List<Long> parentIds) {
        if (parentIds == null || parentIds.isEmpty()) {
            log.warn("⚠️ 父部门ID列表为空");
            return new ArrayList<>();
        }

        log.debug("🔍 批量查询子部门，父部门数量: {}", parentIds.size());

        // 使用Set去重
        Set<Long> allChildIds = new HashSet<>();

        // 批量递归查询
        for (Long parentId : parentIds) {
            if (parentId != null && parentId > 0) {
                recursiveQueryChildDepts(parentId, allChildIds);
            }
        }

        List<Long> result = new ArrayList<>(allChildIds);
        log.debug("✅ 批量查询完成，父部门数量: {}, 找到{}个子部门", parentIds.size(), result.size());

        return result;
    }

    /**
     * 递归查询所有子部门（私有方法）
     *
     * @param parentId 父部门ID
     * @param resultSet 结果集（用于去重和累积）
     * @description 递归查询，就像挖族谱一样，一代一代往下找！📜
     */
    private void recursiveQueryChildDepts(Long parentId, Set<Long> resultSet) {
        // 查询直接子部门（使用QueryWrapper避免Lambda表达式问题）
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Department> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        wrapper.eq("parent_id", parentId)
               .eq("status", 1)  // 仅查询启用的部门
               .select("id");

        List<Department> children = departmentMapper.selectList(wrapper);

        // 如果没有子部门，递归结束
        if (children.isEmpty()) {
            return;
        }

        // 将子部门ID加入结果集
        for (Department child : children) {
            Long childId = child.getId();

            // 如果已经查询过，跳过（避免循环引用）
            if (resultSet.contains(childId)) {
                log.warn("⚠️ 检测到循环引用，部门ID: {}, 父部门ID: {}", childId, parentId);
                continue;
            }

            resultSet.add(childId);

            // 递归查询子部门的子部门
            recursiveQueryChildDepts(childId, resultSet);
        }
    }
}
