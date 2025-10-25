package com.smartcampus.ai.service;

import com.smartcampus.ai.dto.HomeworkGradingDTO;
import com.smartcampus.ai.entity.AiHomeworkTask;

import java.util.List;

/**
 * AI作业批改服务接口
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供AI作业批改相关的业务逻辑，包括任务提交、批改、结果查询等功能
 */
public interface AiHomeworkService {

    /**
     * 提交作业批改任务
     *
     * @param userId 用户ID
     * @param homeworkContent 作业内容
     * @param answerKey 答案要点
     * @param model AI模型类型
     * @return 任务ID
     */
    Long submitHomework(Long userId, String homeworkContent, String answerKey, String model);

    /**
     * 查询批改任务详情
     *
     * @param taskId 任务ID
     * @return 任务详情
     */
    AiHomeworkTask getHomeworkTask(Long taskId);

    /**
     * 查询用户的作业批改任务列表
     *
     * @param userId 用户ID
     * @param status 任务状态（可为空）
     * @return 任务列表
     */
    List<AiHomeworkTask> getUserHomeworkTasks(Long userId, Integer status);

    /**
     * 更新任务状态为批改中
     *
     * @param taskId 任务ID
     * @return 更新成功返回true
     */
    Boolean updateTaskToProcessing(Long taskId);

    /**
     * 完成作业批改
     *
     * @param taskId 任务ID
     * @param gradingDTO 批改结果
     * @return 更新成功返回true
     */
    Boolean completeHomeworkGrading(Long taskId, HomeworkGradingDTO gradingDTO);

    /**
     * 批改失败处理
     *
     * @param taskId 任务ID
     * @param errorMessage 错误信息
     * @return 更新成功返回true
     */
    Boolean failHomeworkGrading(Long taskId, String errorMessage);
}