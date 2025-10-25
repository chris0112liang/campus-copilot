package com.smartcampus.edu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.edu.dto.ClassDTO;
import com.smartcampus.edu.entity.Class;
import com.smartcampus.edu.vo.ClassVO;

import java.util.List;

/**
 * 班级服务接口
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 班级管理业务逻辑接口,定义9个核心业务方法
 */
public interface ClassService {

    /**
     * 分页查询班级列表
     *
     * @param page 当前页码
     * @param size 每页记录数
     * @param className 班级名称（模糊查询,可选）
     * @param majorId 专业ID（可选）
     * @param grade 年级（可选）
     * @param status 状态（可选）
     * @return 班级分页数据
     */
    Page<ClassVO> getClassPage(Integer page, Integer size, String className, Long majorId, Integer grade, Integer status);

    /**
     * 查询所有班级（不分页）
     *
     * @param status 状态筛选（可选,null表示查询所有）
     * @return 班级列表
     */
    List<ClassVO> getAllClasses(Integer status);

    /**
     * 根据ID查询班级详情
     *
     * @param id 班级ID
     * @return 班级详情
     */
    ClassVO getClassById(Long id);

    /**
     * 根据班级编码查询班级
     *
     * @param classCode 班级编码
     * @return 班级实体
     */
    Class getClassByCode(String classCode);

    /**
     * 创建班级
     *
     * @param classDTO 班级信息DTO
     * @return 创建成功返回true
     */
    boolean createClass(ClassDTO classDTO);

    /**
     * 更新班级信息
     *
     * @param id 班级ID
     * @param classDTO 班级信息DTO
     * @return 更新成功返回true
     */
    boolean updateClass(Long id, ClassDTO classDTO);

    /**
     * 删除班级
     *
     * @param id 班级ID
     * @return 删除成功返回true
     */
    boolean deleteClass(Long id);

    /**
     * 批量删除班级
     *
     * @param ids 班级ID列表
     * @return 删除成功返回true
     */
    boolean batchDeleteClasses(List<Long> ids);

    /**
     * 查询指定专业下的所有班级
     *
     * @param majorId 专业ID
     * @return 班级列表
     */
    List<ClassVO> getClassesByMajorId(Long majorId);
}
