package com.smartcampus.system.service;

import java.util.List;

/**
 * 部门查询服务接口
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 专门用于数据权限过滤的部门查询服务，避免循环依赖
 *              这个接口就像个"部门侦探"，专门负责查找子部门！🕵️
 */
public interface DepartmentQueryService {

    /**
     * 获取指定部门的所有子部门ID（递归查询）
     *
     * @param parentId 父部门ID
     * @return 子部门ID列表（包含所有层级的子部门）
     * @description 递归查询所有子部门，就像挖地三尺找宝藏！💎
     */
    List<Long> getChildDeptIds(Long parentId);

    /**
     * 获取指定部门的直接子部门ID（仅一级）
     *
     * @param parentId 父部门ID
     * @return 直接子部门ID列表（仅包含一级子部门）
     * @description 只查直接子部门，不递归，就像只看儿子不看孙子！👨‍👦
     */
    List<Long> getDirectChildDeptIds(Long parentId);

    /**
     * 批量获取多个部门的所有子部门ID（递归查询）
     *
     * @param parentIds 父部门ID列表
     * @return 子部门ID列表（去重后）
     * @description 批量查询，效率更高，就像批发比零售划算！📦
     */
    List<Long> getChildDeptIdsBatch(List<Long> parentIds);
}
