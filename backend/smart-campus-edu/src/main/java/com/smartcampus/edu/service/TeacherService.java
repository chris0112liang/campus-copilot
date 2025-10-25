package com.smartcampus.edu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.edu.dto.TeacherDTO;
import com.smartcampus.edu.dto.TeacherQueryDTO;
import com.smartcampus.edu.vo.TeacherVO;

import java.util.List;

/**
 * 教师信息服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
public interface TeacherService {

    /**
     * 分页查询教师列表
     *
     * @param page     分页参数
     * @param queryDTO 查询条件
     * @return 教师列表
     */
    Page<TeacherVO> getTeachers(Page<TeacherVO> page, TeacherQueryDTO queryDTO);

    /**
     * 根据ID查询教师详情
     *
     * @param id 教师ID
     * @return 教师详情
     */
    TeacherVO getTeacherById(Long id);

    /**
     * 根据工号查询教师
     *
     * @param teacherNo 教师工号
     * @return 教师详情
     */
    TeacherVO getTeacherByNo(String teacherNo);

    /**
     * 根据用户ID查询教师信息
     *
     * @param userId 用户ID
     * @return 教师详情
     */
    TeacherVO getTeacherByUserId(Long userId);

    /**
     * 创建教师信息
     *
     * @param teacherDTO 教师信息
     * @return 是否成功
     */
    boolean createTeacher(TeacherDTO teacherDTO);

    /**
     * 更新教师信息
     *
     * @param id         教师ID
     * @param teacherDTO 教师信息
     * @return 是否成功
     */
    boolean updateTeacher(Long id, TeacherDTO teacherDTO);

    /**
     * 删除教师信息
     *
     * @param id 教师ID
     * @return 是否成功
     */
    boolean deleteTeacher(Long id);

    /**
     * 批量删除教师信息
     *
     * @param ids 教师ID列表
     * @return 是否成功
     */
    boolean deleteTeachers(List<Long> ids);

    /**
     * 生成教师工号
     *
     * @param department 所属院系
     * @return 教师工号
     */
    String generateTeacherNo(String department);

    /**
     * 查询所有教师（简要信息）
     *
     * @return 教师列表
     */
    List<TeacherVO> getAllTeachers();

    /**
     * 按院系统计教师数量
     *
     * @return 统计结果
     */
    List<Object> countTeachersByDepartment();
}
