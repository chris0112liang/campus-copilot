package com.smartcampus.edu.controller;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.edu.dto.ApprovalRequest;
import com.smartcampus.edu.dto.StudentStatusChangeRequest;
import com.smartcampus.edu.entity.StudentStatusChangeRecord;
import com.smartcampus.edu.enums.StatusTransitionRule;
import com.smartcampus.edu.service.StudentStatusService;
import com.smartcampus.edu.vo.StatusTransitionRuleVO;
import com.smartcampus.edu.vo.StudentStatusChangeRecordVO;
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
import java.util.stream.Collectors;

/**
 * 学籍状态变更管理Controller
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 学籍状态变更、查询、审批接口
 */
@Slf4j
@RestController
@RequestMapping("/api/student-status")
@RequiredArgsConstructor
@Tag(name = "学籍状态管理", description = "学籍状态变更、查询、审批接口")
public class StudentStatusChangeController {

    private final StudentStatusService studentStatusService;
    private final com.smartcampus.system.service.UserService userService;

    @PostMapping("/change")
    @RequirePermission("edu:studentStatus:change")
    @Operation(summary = "申请状态变更", description = "学生/辅导员申请状态变更")
    public ApiResult<StudentStatusChangeRecordVO> requestChange(
            @Valid @RequestBody StudentStatusChangeRequest request) {
        log.info("申请状态变更，学生ID: {}, 目标状态: {}", request.getStudentId(), request.getNewStatus());

        // 转换DTO到Entity
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(request.getStudentId());
        record.setNewStatus(request.getNewStatus());
        record.setReason(request.getReason());
        record.setAttachmentUrl(request.getAttachmentUrl());

        // 设置操作人信息
        Long currentUserId = SecurityUtils.getCurrentUserId();
        // 查询当前用户姓名
        String currentUserName = "系统操作"; // 默认值
        try {
            com.smartcampus.system.entity.User user = userService.getUserById(currentUserId);
            if (user != null && user.getRealName() != null) {
                currentUserName = user.getRealName();
            }
        } catch (Exception e) {
            log.warn("查询用户姓名失败，用户ID: {}，错误: {}", currentUserId, e.getMessage());
        }
        record.setOperatorId(currentUserId);
        record.setOperatorName(currentUserName);

        // 执行申请
        StudentStatusChangeRecord result = studentStatusService.requestChange(record);

        // 转换为VO
        StudentStatusChangeRecordVO vo = convertToVO(result);

        return ApiResult.success(vo);
    }

    @PostMapping("/approve/{id}")
    @RequirePermission("edu:studentStatus:approve")
    @Operation(summary = "审批状态变更", description = "辅导员/管理员审批状态变更")
    public ApiResult<String> approve(
            @Parameter(description = "记录ID", required = true)
            @PathVariable Long id,
            @Valid @RequestBody ApprovalRequest request) {
        log.info("审批状态变更，记录ID: {}, 审批状态: {}", id, request.getApprovalStatus());

        studentStatusService.approve(id, request.getApprovalStatus(), request.getApprovalComment());

    return ApiResult.success("审批成功", null);
    }

    @GetMapping("/records")
    @RequirePermission("edu:studentStatus:query")
    @Operation(summary = "查询记录（分页）", description = "查询状态变更记录列表")
    public ApiResult<PageResult<StudentStatusChangeRecordVO>> queryRecords(
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "学生ID（可选）")
            @RequestParam(required = false) Long studentId,
            @Parameter(description = "审批状态（可选）")
            @RequestParam(required = false) Integer approvalStatus) {
        log.info("查询状态变更记录，页码: {}, 大小: {}, 学生ID: {}, 审批状态: {}", 
                current, size, studentId, approvalStatus);

        // 调用Service层分页查询方法
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<StudentStatusChangeRecord> page = 
                studentStatusService.pageRecords(current, size, studentId, approvalStatus);

        // 转换为VO列表
        List<StudentStatusChangeRecordVO> voList = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return ApiResult.success(PageResult.of(voList, page.getTotal()));
    }

    @GetMapping("/pending")
    @RequirePermission("edu:studentStatus:approve")
    @Operation(summary = "查询待审批列表", description = "查询所有待审批的状态变更记录")
    public ApiResult<List<StudentStatusChangeRecordVO>> getPendingApprovals() {
        log.info("查询待审批列表");

        List<StudentStatusChangeRecord> pendingList = studentStatusService.getPendingApprovals();
        List<StudentStatusChangeRecordVO> voList = pendingList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return ApiResult.success(voList);
    }

    @GetMapping("/my")
    @RequirePermission("edu:studentStatus:query")
    @Operation(summary = "查询我的记录", description = "查询当前登录学生的状态变更记录")
    public ApiResult<List<StudentStatusChangeRecordVO>> getMyRecords() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("查询我的状态变更记录，用户ID: {}", currentUserId);

        // 注意：这里假设userId就是studentId，实际可能需要查询student_profile表
        List<StudentStatusChangeRecord> myRecords = studentStatusService.getRecordsByStudentId(currentUserId);
        List<StudentStatusChangeRecordVO> voList = myRecords.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return ApiResult.success(voList);
    }

    @GetMapping("/rules")
    @Operation(summary = "查询状态流转规则", description = "查询所有合法的状态流转规则")
    public ApiResult<List<StatusTransitionRuleVO>> getRules() {
        log.info("查询状态流转规则");

        List<StatusTransitionRuleVO> rules = List.of(
                new StatusTransitionRuleVO(
                        "ENROLL_TO_LEAVE",
                        1, "在读",
                        2, "休学",
                        "在读→休学",
                        true, true, false
                ),
                new StatusTransitionRuleVO(
                        "LEAVE_TO_ENROLL",
                        2, "休学",
                        1, "在读",
                        "休学→在读（复学）",
                        true, true, false
                ),
                new StatusTransitionRuleVO(
                        "ENROLL_TO_DROP",
                        1, "在读",
                        3, "退学",
                        "在读→退学",
                        true, true, true
                ),
                new StatusTransitionRuleVO(
                        "ENROLL_TO_GRADUATE",
                        1, "在读",
                        4, "毕业",
                        "在读→毕业",
                        true, false, false
                ),
                new StatusTransitionRuleVO(
                        "LEAVE_TO_DROP",
                        2, "休学",
                        3, "退学",
                        "休学→退学",
                        true, true, false
                )
        );

        return ApiResult.success(rules);
    }

    /**
     * 转换Entity到VO
     */
    private StudentStatusChangeRecordVO convertToVO(StudentStatusChangeRecord record) {
        StudentStatusChangeRecordVO vo = new StudentStatusChangeRecordVO();
        vo.setId(record.getId());
        vo.setStudentId(record.getStudentId());
        vo.setStudentNo(record.getStudentNo());
        vo.setChangeType(record.getChangeType());
        vo.setOldStatus(record.getOldStatus());
        vo.setOldStatusName(getStatusName(record.getOldStatus()));
        vo.setNewStatus(record.getNewStatus());
        vo.setNewStatusName(getStatusName(record.getNewStatus()));
        vo.setReason(record.getReason());
        vo.setAttachmentUrl(record.getAttachmentUrl());
        vo.setApprovalStatus(record.getApprovalStatus());
        vo.setApprovalStatusName(getApprovalStatusName(record.getApprovalStatus()));
        vo.setApproverId(record.getApproverId());
        vo.setApprovalComment(record.getApprovalComment());
        vo.setApprovalTime(record.getApprovalTime());
        vo.setOperatorId(record.getOperatorId());
        vo.setOperatorName(record.getOperatorName());
        vo.setChangeTime(record.getChangeTime());
        vo.setEffectiveTime(record.getEffectiveTime());
        vo.setCreateTime(record.getCreateTime());

        // 设置变更类型描述
        if (record.getChangeType() != null) {
            StatusTransitionRule rule = StatusTransitionRule.valueOf(record.getChangeType());
            vo.setChangeTypeDesc(rule.getDescription());
        }

        // 查询学生姓名
        if (record.getStudentId() != null) {
            try {
                com.smartcampus.system.entity.User student = userService.getUserById(record.getStudentId());
                if (student != null && student.getRealName() != null) {
                    vo.setStudentName(student.getRealName());
                }
            } catch (Exception e) {
                log.warn("查询学生姓名失败，学生ID: {}，错误: {}", record.getStudentId(), e.getMessage());
            }
        }

        // 查询审批人姓名
        if (record.getApproverId() != null) {
            try {
                com.smartcampus.system.entity.User approver = userService.getUserById(record.getApproverId());
                if (approver != null && approver.getRealName() != null) {
                    vo.setApproverName(approver.getRealName());
                }
            } catch (Exception e) {
                log.warn("查询审批人姓名失败，审批人ID: {}，错误: {}", record.getApproverId(), e.getMessage());
            }
        }

        return vo;
    }

    /**
     * 获取状态名称
     */
    private String getStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case 1 -> "在读";
            case 2 -> "休学";
            case 3 -> "退学";
            case 4 -> "毕业";
            default -> "未知";
        };
    }

    /**
     * 获取审批状态名称
     */
    private String getApprovalStatusName(Integer approvalStatus) {
        if (approvalStatus == null) {
            return null;
        }
        return switch (approvalStatus) {
            case 0 -> "待审批";
            case 1 -> "已通过";
            case 2 -> "已拒绝";
            case 3 -> "无需审批";
            default -> "未知";
        };
    }
}
