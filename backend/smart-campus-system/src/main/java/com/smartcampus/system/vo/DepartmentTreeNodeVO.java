package com.smartcampus.system.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 部门树节点视图对象
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 部门树形结构节点
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DepartmentTreeNodeVO extends DepartmentVO {

    /**
     * 子部门列表
     */
    private List<DepartmentTreeNodeVO> children;

    /**
     * 是否展开（前端用）
     */
    private Boolean expanded = false;

    /**
     * 是否选中（前端用）
     */
    private Boolean selected = false;
}