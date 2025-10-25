package com.smartcampus.finance.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.finance.dto.GenerateBillDTO;
import com.smartcampus.finance.vo.StudentFeeVO;

import java.util.List;
import java.util.Map;

/**
 * 学生缴费账单服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
public interface StudentFeeService {

    /**
     * 批量生成学生缴费账单
     *
     * @param dto 生成账单DTO
     * @return 生成的账单数量
     */
    Integer generateBills(GenerateBillDTO dto);

    /**
     * 根据ID查询学生缴费账单
     *
     * @param id 账单ID
     * @return 账单VO
     */
    StudentFeeVO getById(Long id);

    /**
     * 分页查询学生缴费账单
     *
     * @param current 当前页
     * @param size 每页大小
     * @param studentName 学生姓名（模糊查询）
     * @param studentNo 学号
     * @param grade 年级
     * @param academicYear 学年
     * @param semester 学期
     * @param paymentStatus 缴费状态
     * @return 分页结果
     */
    Page<StudentFeeVO> page(Integer current, Integer size, String studentName, String studentNo, Integer grade, String academicYear, Integer semester, Integer paymentStatus);

    /**
     * 查询学生的缴费账单列表
     *
     * @param studentId 学生ID
     * @return 账单列表
     */
    List<StudentFeeVO> listByStudentId(Long studentId);
    /**
     * 根据条件查询学生缴费账单列表（用于AI工具）
     *
     * @param studentId 学生ID（必填）
     * @param academicYear 学年（可选）
     * @param paymentStatus 缴费状态（可选，0-未缴费 1-部分缴费 2-已缴清）
     * @return 账单列表
     */
    List<StudentFeeVO> listByConditions(Long studentId, String academicYear, Integer paymentStatus);


    /**
     * 查询欠费学生列表
     *
     * @param current 当前页
     * @param size 每页大小
     * @return 分页结果
     */
    Page<StudentFeeVO> pageUnpaid(Integer current, Integer size);

    /**
     * 催缴欠费
     *
     * @param feeId 账单ID
     */
    void remind(Long feeId);

    /**
     * 批量催缴欠费
     *
     * @param feeIds 账单ID列表
     */
    void remindBatch(List<Long> feeIds);

    /**
     * 统计缴费情况
     *
     * @param academicYear 学年
     * @param semester 学期
     * @return 统计结果
     */
    Map<String, Object> statistics(String academicYear, Integer semester);
}
