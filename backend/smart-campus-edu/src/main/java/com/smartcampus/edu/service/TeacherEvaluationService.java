package com.smartcampus.edu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.edu.dto.TeacherEvaluationDTO;
import com.smartcampus.edu.vo.TeacherEvaluationVO;

import java.util.Map;

/**
 * 教师评价服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
public interface TeacherEvaluationService {

    /**
     * 学生提交教师评价
     *
     * @param evaluationDTO 评价信息
     * @param studentId     学生ID
     * @return 是否成功
     */
    boolean submitEvaluation(TeacherEvaluationDTO evaluationDTO, Long studentId);

    /**
     * 分页查询教师评价列表
     *
     * @param page      分页参数
     * @param teacherId 教师ID
     * @param courseId  课程ID
     * @param semester  学期
     * @return 评价列表
     */
    Page<TeacherEvaluationVO> getEvaluations(Page<TeacherEvaluationVO> page, Long teacherId, Long courseId, String semester);

    /**
     * 查询教师平均评分
     *
     * @param teacherId 教师ID
     * @param semester  学期
     * @return 平均评分统计
     */
    Map<String, Object> getAverageScore(Long teacherId, String semester);

    /**
     * 查询教师评价汇总
     *
     * @param teacherId 教师ID
     * @return 评价汇总
     */
    Map<String, Object> getEvaluationSummary(Long teacherId);

    /**
     * 删除评价（管理员）
     *
     * @param id 评价ID
     * @return 是否成功
     */
    boolean deleteEvaluation(Long id);

    /**
     * 检查学生是否已评价
     *
     * @param studentId 学生ID
     * @param courseId  课程ID
     * @param semester  学期
     * @return 是否已评价
     */
    boolean hasEvaluated(Long studentId, Long courseId, String semester);
}
