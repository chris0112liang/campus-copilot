package com.smartcampus.edu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.dto.StudentProfileDTO;
import com.smartcampus.edu.vo.StudentProfileVO;

/**
 * 学生档案管理服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供学生档案的CRUD、查询、统计等功能
 */
public interface StudentProfileService {

    /**
     * 分页查询学生档案
     *
     * @param page       分页参数
     * @param majorId    专业ID（可选）
     * @param grade      年级（可选）
     * @param status     学籍状态（可选）
     * @param keyword    搜索关键词（学号/姓名/身份证，可选）
     * @return 学生档案分页列表
     */
    PageResult<StudentProfileVO> pageQuery(Page<Object> page, Long majorId, Integer grade, Integer status, String keyword);

    /**
     * 根据学生ID查询档案详情
     *
     * @param studentId 学生ID
     * @return 学生档案详情
     */
    StudentProfileVO getByStudentId(Long studentId);

    /**
     * 根据学号查询档案
     *
     * @param studentNo 学号
     * @return 学生档案详情
     */
    StudentProfileVO getByStudentNo(String studentNo);

    /**
     * 创建学生档案
     *
     * @param dto 学生档案DTO
     * @return 创建的学生档案
     */
    StudentProfileVO create(StudentProfileDTO dto);

    /**
     * 更新学生档案
     *
     * @param studentId 学生ID
     * @param dto       学生档案DTO
     * @return 更新后的学生档案
     */
    StudentProfileVO update(Long studentId, StudentProfileDTO dto);

    /**
     * 删除学生档案（逻辑删除）
     *
     * @param studentId 学生ID
     */
    void delete(Long studentId);

    /**
     * 批量删除学生档案
     *
     * @param studentIds 学生ID列表
     */
    void batchDelete(java.util.List<Long> studentIds);

    /**
     * 更新学籍状态
     *
     * @param studentId 学生ID
     * @param status    学籍状态（1-在读，2-休学，3-退学，4-毕业）
     */
    void updateStatus(Long studentId, Integer status);

    /**
     * 统计学生档案数量
     *
     * @param majorId 专业ID（可选）
     * @param grade   年级（可选）
     * @param status  学籍状态（可选）
     * @return 数量
     */
    long count(Long majorId, Integer grade, Integer status);

    /**
     * 查询即将毕业的学生（第4年级）
     *
     * @return 学生档案列表
     */
    java.util.List<StudentProfileVO> getGraduatingStudents();

    /**
     * 查询我的档案（当前登录学生）
     *
     * @return 学生档案详情
     */
    StudentProfileVO getMyProfile();

    /**
     * 更新我的档案（当前登录学生）
     *
     * @param dto 学生档案DTO
     * @return 更新后的学生档案
     */
    StudentProfileVO updateMyProfile(StudentProfileDTO dto);
}
