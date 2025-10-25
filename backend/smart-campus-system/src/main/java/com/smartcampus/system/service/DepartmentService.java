package com.smartcampus.system.service;

import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.system.dto.DepartmentDTO;
import com.smartcampus.system.vo.DepartmentTreeNodeVO;
import com.smartcampus.system.vo.DepartmentVO;

import java.util.List;

/**
 * 部门服务接口
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 部门业务逻辑接口
 */
public interface DepartmentService {

    /**
     * 创建部门
     *
     * @param dto 部门数据
     * @return 部门ID
     */
    Long createDepartment(DepartmentDTO dto);

    /**
     * 更新部门
     *
     * @param id  部门ID
     * @param dto 部门数据
     */
    void updateDepartment(Long id, DepartmentDTO dto);

    /**
     * 删除部门
     *
     * @param id 部门ID
     */
    void deleteDepartment(Long id);

    /**
     * 获取部门详情
     *
     * @param id 部门ID
     * @return 部门详情
     */
    DepartmentVO getDepartment(Long id);

    /**
     * 分页查询部门
     *
     * @param current 当前页
     * @param size    每页大小
     * @param name    部门名称
     * @param code    部门编码
     * @param status  状态
     * @return 分页结果
     */
    PageResult<DepartmentVO> getDepartmentPage(Integer current, Integer size,
                                              String name, String code, Integer status);

    /**
     * 获取部门树形结构
     *
     * @return 部门树
     */
    List<DepartmentTreeNodeVO> getDepartmentTree();

    /**
     * 获取子部门
     *
     * @param parentId 父部门ID
     * @return 子部门列表
     */
    List<DepartmentVO> getChildren(Long parentId);

    /**
     * 移动部门节点
     *
     * @param id          部门ID
     * @param newParentId 新父部门ID
     */
    void moveDepartment(Long id, Long newParentId);

    /**
     * 启用部门
     *
     * @param id 部门ID
     */
    void enableDepartment(Long id);

    /**
     * 禁用部门
     *
     * @param id 部门ID
     */
    void disableDepartment(Long id);

    /**
     * 获取部门用户统计
     *
     * @return 统计信息
     */
    Object getDepartmentUserCount();

    /**
     * 搜索部门
     *
     * @param keyword 关键词
     * @return 搜索结果
     */
    List<DepartmentVO> searchDepartments(String keyword);

    /**
     * 获取所有启用的部门
     *
     * @return 部门列表
     */
    List<DepartmentVO> getAllEnabledDepartments();
}