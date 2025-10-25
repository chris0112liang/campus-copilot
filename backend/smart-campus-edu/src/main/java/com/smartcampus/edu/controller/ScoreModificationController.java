package com.smartcampus.edu.controller;

import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.edu.dto.ScoreModificationApprovalDTO;
import com.smartcampus.edu.dto.ScoreModificationRequestDTO;
import com.smartcampus.edu.entity.ScoreModificationRequest;
import com.smartcampus.edu.service.ScoreModificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 成绩修改审批Controller
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 成绩修改申请、审批、查询接口
 */
@Slf4j
@RestController
@RequestMapping("/api/score-modification")
@RequiredArgsConstructor
@Tag(name = "成绩修改审批", description = "成绩修改申请、审批、查询接口")
public class ScoreModificationController {

    private final ScoreModificationService scoreModificationService;
    private final com.smartcampus.system.service.UserService userService;

    @PostMapping("/request")
    @RequirePermission("edu:score:modify")
    @OperationLog(module = "成绩管理", type = "INSERT", description = "创建成绩修改申请")
    @Operation(summary = "创建成绩修改申请", description = "教师申请修改成绩")
    public ApiResult<ScoreModificationRequest> createRequest(
            @Valid @RequestBody ScoreModificationRequestDTO dto) {
        log.info("创建成绩修改申请，成绩ID: {}", dto.getScoreId());

        // 获取当前用户（教师）信息
        Long teacherId = SecurityUtils.getCurrentUserId();
        // 查询教师姓名
        String teacherName = "未知教师"; // 默认值
        try {
            com.smartcampus.system.entity.User teacher = userService.getUserById(teacherId);
            if (teacher != null && teacher.getRealName() != null) {
                teacherName = teacher.getRealName();
            }
        } catch (Exception e) {
            log.warn("查询教师姓名失败，教师ID: {}，错误: {}", teacherId, e.getMessage());
        }

        // 转换DTO到Entity
        ScoreModificationRequest request = new ScoreModificationRequest();
        request.setScoreId(dto.getScoreId());
        request.setNewScore(dto.getNewScore());
        request.setReason(dto.getReason());
        request.setAttachmentUrl(dto.getAttachmentUrl());
        request.setApplicantId(teacherId);
        request.setApplicantName(teacherName);

        // 创建申请
        ScoreModificationRequest result = scoreModificationService.createRequest(request);

        return ApiResult.success(result);
    }

    @PostMapping("/approve/{id}")
    @RequirePermission("edu:score:approve")
    @OperationLog(module = "成绩管理", type = "UPDATE", description = "审批成绩修改申请")
    @Operation(summary = "审批成绩修改申请", description = "系主任/教务处审批成绩修改申请")
    public ApiResult<String> approve(
            @Parameter(description = "申请ID", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ScoreModificationApprovalDTO dto) {
        log.info("审批成绩修改申请，申请ID: {}, 审批结果: {}", id, dto.getApproved());

        // 获取当前用户（审批人）信息
        Long approverId = SecurityUtils.getCurrentUserId();

        // 执行审批
        scoreModificationService.approve(id, approverId, dto.getApprovalComment(), 
                dto.getApproved(), dto.getApprovalLevel());

        String message = dto.getApproved() ? "审批通过" : "审批拒绝";
        return ApiResult.success(message);
    }

    @GetMapping("/my")
    @RequirePermission("edu:score:query")
    @Operation(summary = "查询我的申请记录", description = "查询当前教师提交的成绩修改申请")
    public ApiResult<List<ScoreModificationRequest>> queryMyRequests() {
        Long teacherId = SecurityUtils.getCurrentUserId();
        log.info("查询我的申请记录，教师ID: {}", teacherId);

        List<ScoreModificationRequest> myRequests = scoreModificationService.queryMyRequests(teacherId);
        return ApiResult.success(myRequests);
    }

    @GetMapping("/pending")
    @RequirePermission("edu:score:approve")
    @Operation(summary = "查询待我审批的申请", description = "查询待当前审批人审批的申请列表")
    public ApiResult<List<ScoreModificationRequest>> queryPendingApprovals(
            @Parameter(description = "审批级别（1-系主任/2-教务处）", required = true, example = "1")
            @RequestParam Integer approvalLevel) {
        Long approverId = SecurityUtils.getCurrentUserId();
        log.info("查询待审批列表，审批人ID: {}, 审批级别: {}", approverId, approvalLevel);

        List<ScoreModificationRequest> pendingList = scoreModificationService.queryPendingApprovals(approverId, approvalLevel);
        return ApiResult.success(pendingList);
    }

    @GetMapping("/{id}")
    @RequirePermission("edu:score:query")
    @Operation(summary = "查询申请详情", description = "查询成绩修改申请的详细信息")
    public ApiResult<ScoreModificationRequest> queryRequestDetail(
            @Parameter(description = "申请ID", required = true, example = "1")
            @PathVariable Long id) {
        log.info("查询申请详情，申请ID: {}", id);

        ScoreModificationRequest detail = scoreModificationService.queryRequestDetail(id);
        if (detail == null) {
            return ApiResult.error("申请记录不存在");
        }

        return ApiResult.success(detail);
    }
}
