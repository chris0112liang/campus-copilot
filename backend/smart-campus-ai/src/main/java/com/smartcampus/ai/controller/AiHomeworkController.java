package com.smartcampus.ai.controller;

import com.smartcampus.ai.dto.HomeworkRequest;

import com.smartcampus.ai.entity.AiHomeworkTask;
import com.smartcampus.ai.mapper.AiHomeworkTaskMapper;
import com.smartcampus.ai.service.AiHomeworkService;
import com.smartcampus.ai.service.HomeworkGradingProducer;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.util.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * AI作业批改Controller
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供作业批改相关的API接口
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/homework")
@Tag(name = "AI作业批改", description = "AI作业批改相关接口")
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
public class AiHomeworkController {

    private final AiHomeworkService homeworkService;
    private final HomeworkGradingProducer homeworkProducer;
    private final AiHomeworkTaskMapper taskMapper;

    /**
     * 提交作业批改任务
     *
     * @param request 作业批改请求
     * @return 任务ID
     */
    @Operation(summary = "提交作业批改任务", description = "提交作业进行AI批改")
    @RequirePermission("ai:homework:create")
    @PostMapping("/submit")
    public ApiResult<Long> submitHomework(@Valid @RequestBody HomeworkRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();

        Long taskId = homeworkProducer.submitHomework(
            userId,
            request.getHomeworkContent(),
            request.getModel()
        );

        log.info("用户提交作业批改: userId={}, taskId={}", userId, taskId);
        return ApiResult.success(taskId);
    }

    /**
     * 查询批改任务详情
     *
     * @param taskId 任务ID
     * @return 任务详情
     */
    @Operation(summary = "查询批改任务详情", description = "根据任务ID查询批改任务详情")
    @RequirePermission("ai:homework:query")
    @GetMapping("/task/{taskId}")
    public ApiResult<AiHomeworkTask> getHomeworkTask(
            @Parameter(description = "任务ID") @PathVariable Long taskId) {
        AiHomeworkTask task = taskMapper.selectById(taskId);
        if (task == null) {
            return ApiResult.error("任务不存在");
        }

        // 权限校验：仅允许查询自己的任务
        Long userId = SecurityUtils.getCurrentUserId();
        if (!task.getUserId().equals(userId) && !SecurityUtils.hasRole("ADMIN")) {
            return ApiResult.error("无权限查询该任务");
        }

        return ApiResult.success(task);
    }

    /**
     * 查询用户的作业批改任务列表
     *
     * @param status 任务状态（可选）
     * @return 任务列表
     */
    @Operation(summary = "查询用户任务列表", description = "查询当前用户的作业批改任务列表")
    @RequirePermission("ai:homework:query")
    @GetMapping("/tasks")
    public ApiResult<List<AiHomeworkTask>> getUserHomeworkTasks(
            @Parameter(description = "任务状态：0-待处理，1-批改中，2-已完成，3-失败")
            @RequestParam(required = false) Integer status) {
        Long userId = SecurityUtils.getCurrentUserId();
        List<AiHomeworkTask> tasks = homeworkService.getUserHomeworkTasks(userId, status);
        return ApiResult.success(tasks);
    }

    /**
     * 重新提交失败的任务
     *
     * @param taskId 任务ID
     * @return 操作结果
     */
    @Operation(summary = "重新提交失败的任务", description = "重新提交批改失败的任务")
    @RequirePermission("ai:homework:create")
    @PostMapping("/task/{taskId}/retry")
    public ApiResult<String> retryFailedTask(
            @Parameter(description = "任务ID") @PathVariable Long taskId) {
        AiHomeworkTask task = taskMapper.selectById(taskId);
        if (task == null) {
            return ApiResult.error("任务不存在");
        }

        // 权限校验
        Long userId = SecurityUtils.getCurrentUserId();
        if (!task.getUserId().equals(userId) && !SecurityUtils.hasRole("ADMIN")) {
            return ApiResult.error("无权限操作该任务");
        }

        try {
            homeworkProducer.retryTask(taskId);
            return ApiResult.success("任务已重新提交");
        } catch (Exception e) {
            log.error("重新提交任务失败: taskId={}", taskId, e);
            return ApiResult.error("重新提交任务失败: " + e.getMessage());
        }
    }
}