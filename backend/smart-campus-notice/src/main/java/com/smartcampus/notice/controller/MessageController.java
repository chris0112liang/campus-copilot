package com.smartcampus.notice.controller;

import com.smartcampus.common.core.annotation.OperationLog;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.notice.dto.MessageQueryDTO;
import com.smartcampus.notice.service.MessageService;
import com.smartcampus.notice.vo.MessageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 消息中心管理API
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 提供用户消息查询、已读标记、删除等功能（用户端接口）
 */
@Tag(name = "消息中心管理")
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @Operation(summary = "分页查询我的消息", description = "查询当前用户的消息列表（支持按类型、状态筛选）")
    @RequirePermission("notice:message:query")
    @GetMapping("/my/page")
    public ApiResult<PageResult<MessageVO>> myMessages(MessageQueryDTO queryDTO) {
        PageResult<MessageVO> pageResult = messageService.pageQuery(queryDTO);
        return ApiResult.success(pageResult);
    }

    @Operation(summary = "获取消息详情", description = "根据消息ID查询消息详情")
    @RequirePermission("notice:message:query")
    @GetMapping("/{id}")
    public ApiResult<MessageVO> getById(
            @Parameter(description = "消息ID", required = true)
            @PathVariable Long id) {
        MessageVO messageVO = messageService.getMessageVoById(id);
        return ApiResult.success(messageVO);
    }

    @OperationLog(module = "消息中心", type = "UPDATE", description = "标记消息为已读")
    @Operation(summary = "标记消息为已读", description = "将指定消息标记为已读")
    @RequirePermission("notice:message:read")
    @PostMapping("/{id}/read")
    public ApiResult<Void> markAsRead(
            @Parameter(description = "消息ID", required = true)
            @PathVariable Long id) {
        messageService.markAsRead(id);
        return ApiResult.success();
    }

    @OperationLog(module = "消息中心", type = "UPDATE", description = "批量标记消息为已读")
    @Operation(summary = "批量标记消息为已读", description = "将多条消息批量标记为已读")
    @RequirePermission("notice:message:read")
    @PostMapping("/batch/read")
    public ApiResult<Void> batchMarkAsRead(
            @Parameter(description = "消息ID列表", required = true)
            @RequestBody Long[] messageIds) {
        messageService.batchMarkAsRead(messageIds);
        return ApiResult.success();
    }

    @OperationLog(module = "消息中心", type = "UPDATE", description = "全部标记为已读")
    @Operation(summary = "全部标记为已读", description = "将当前用户的所有未读消息标记为已读")
    @RequirePermission("notice:message:read")
    @PostMapping("/read/all")
    public ApiResult<Void> markAllAsRead() {
        messageService.markAllAsRead();
        return ApiResult.success();
    }

    @Operation(summary = "未读消息数量", description = "查询当前用户的未读消息数量")
    @RequirePermission("notice:message:query")
    @GetMapping("/unread/count")
    public ApiResult<Integer> unreadCount() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        int count = messageService.countUnread(currentUserId);
        return ApiResult.success(count);
    }

    @OperationLog(module = "消息中心", type = "DELETE", description = "删除消息")
    @Operation(summary = "删除消息", description = "删除指定消息（软删除）")
    @RequirePermission("notice:message:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(
            @Parameter(description = "消息ID", required = true)
            @PathVariable Long id) {
        messageService.deleteById(id);
        return ApiResult.success();
    }

    @OperationLog(module = "消息中心", type = "DELETE", description = "批量删除消息")
    @Operation(summary = "批量删除消息", description = "批量删除多条消息（软删除）")
    @RequirePermission("notice:message:delete")
    @DeleteMapping("/batch/delete")
    public ApiResult<Void> batchDelete(
            @Parameter(description = "消息ID列表", required = true)
            @RequestBody Long[] messageIds) {
        messageService.batchDelete(messageIds);
        return ApiResult.success();
    }
    
    @OperationLog(module = "消息中心", type = "UPDATE", description = "撤回消息")
    @Operation(summary = "撤回消息", description = "撤回已发送的消息（仅限发送者，5分钟内）")
    @RequirePermission("notice:message:recall")
    @PostMapping("/{id}/recall")
    public ApiResult<Void> recallMessage(
            @Parameter(description = "消息ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "撤回原因")
            @RequestParam(required = false) String reason) {
        messageService.recallMessage(id, reason != null ? reason : "发送者撤回了消息");
        return ApiResult.success();
    }
    
    @Operation(summary = "检查是否可以撤回", description = "检查指定消息是否可以撤回")
    @RequirePermission("notice:message:query")
    @GetMapping("/{id}/can-recall")
    public ApiResult<Boolean> canRecall(
            @Parameter(description = "消息ID", required = true)
            @PathVariable Long id) {
        boolean canRecall = messageService.canRecall(id);
        return ApiResult.success(canRecall);
    }
}
