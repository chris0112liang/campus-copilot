package com.smartcampus.ai.service.impl;

import com.smartcampus.ai.dto.HomeworkGradingDTO;
import com.smartcampus.ai.entity.AiHomeworkTask;
import com.smartcampus.ai.mapper.AiHomeworkTaskMapper;
import com.smartcampus.ai.service.AiHomeworkService;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * AI作业批改服务实现类
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 实现AI作业批改的业务逻辑，包括任务管理、批改结果处理等功能
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AiHomeworkServiceImpl implements AiHomeworkService {

    private final AiHomeworkTaskMapper taskMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitHomework(Long userId, String homeworkContent, String answerKey, String model) {
        // 1. 创建批改任务
        AiHomeworkTask task = new AiHomeworkTask();
        task.setUserId(userId);
        task.setHomeworkContent(homeworkContent);
        task.setModel(model);
        task.setStatus("pending"); // pending-待处理

        // 2. 保存任务
        int rows = taskMapper.insert(task);
        if (rows <= 0) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }

        // 3. 返回任务ID（MyBatis-Plus会自动设置ID到对象中）
        Long taskId = task.getId();
        log.info("提交作业批改任务成功: taskId={}, userId={}", taskId, userId);
        return taskId;
    }

    @Override
    public AiHomeworkTask getHomeworkTask(Long taskId) {
        if (taskId == null || taskId <= 0) {
            throw new IllegalArgumentException("任务ID不能为空或小于等于0");
        }
        return taskMapper.selectById(taskId);
    }

    @Override
    public List<AiHomeworkTask> getUserHomeworkTasks(Long userId, Integer status) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }

        // 转换status为字符串
        String statusStr = null;
        if (status != null) {
            statusStr = switch (status) {
                case 0 -> "pending";
                case 1 -> "processing";
                case 2 -> "completed";
                case 3 -> "failed";
                default -> null;
            };
        }

        return taskMapper.selectByUserIdAndStatus(userId, statusStr);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateTaskToProcessing(Long taskId) {
        AiHomeworkTask task = getHomeworkTask(taskId);
        if (task == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }

        task.setStatus("processing"); // processing-批改中
        int rows = taskMapper.updateById(task);
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean completeHomeworkGrading(Long taskId, HomeworkGradingDTO gradingDTO) {
        AiHomeworkTask task = getHomeworkTask(taskId);
        if (task == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }

        // 更新批改结果
        task.setStatus("completed"); // completed-已完成
        task.setResult(gradingDTO.getGradingResult());

        int rows = taskMapper.updateById(task);
        log.info("完成作业批改: taskId={}, score={}", taskId, gradingDTO.getScore());
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean failHomeworkGrading(Long taskId, String errorMessage) {
        AiHomeworkTask task = getHomeworkTask(taskId);
        if (task == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }

        task.setStatus("failed"); // failed-失败
        task.setErrorMessage(errorMessage);

        int rows = taskMapper.updateById(task);
        log.warn("作业批改失败: taskId={}, error={}", taskId, errorMessage);
        return rows > 0;
    }
}