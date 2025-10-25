package com.smartcampus.edu.service;

import com.smartcampus.edu.dto.ExamSchedulingRequestDTO;
import com.smartcampus.edu.dto.ExamSchedulingResultDTO;
import com.smartcampus.edu.entity.ExamSchedule;

import java.util.List;

/**
 * 智能排考服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 基于遗传算法的智能排考服务
 */
public interface ExamSchedulingService {

    /**
     * 一键智能排考
     *
     * @param request 排考请求参数
     * @return 排考结果
     * @author BaSui
     * @date 2025-10-18
     */
    ExamSchedulingResultDTO autoSchedule(ExamSchedulingRequestDTO request);

    /**
     * 验证排考方案
     *
     * @param schedules 排考方案列表
     * @return 冲突列表
     * @author BaSui
     * @date 2025-10-18
     */
    List<String> validateSchedule(List<ExamSchedule> schedules);

    /**
     * 优化现有排考方案
     *
     * @param existingSchedules 现有排考方案
     * @param request           优化请求参数
     * @return 优化后的结果
     * @author BaSui
     * @date 2025-10-18
     */
    ExamSchedulingResultDTO optimizeSchedule(List<ExamSchedule> existingSchedules, 
                                            ExamSchedulingRequestDTO request);

    /**
     * 检测指定学期的排考冲突
     *
     * @param semester 学期
     * @return 冲突列表
     * @author BaSui
     * @date 2025-10-18
     */
    List<String> detectConflicts(String semester);

    /**
     * 预览指定学期的排考情况
     *
     * @param semester 学期
     * @return 排考结果（仅查询，不修改）
     * @author BaSui
     * @date 2025-10-18
     */
    ExamSchedulingResultDTO previewSchedule(String semester);

    /**
     * 计算排考方案的适应度
     *
     * @param schedules 排考方案
     * @return 适应度分数
     * @author BaSui
     * @date 2025-10-18
     */
    double calculateFitness(List<ExamSchedule> schedules);
}
