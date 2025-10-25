package com.smartcampus.notice.controller;

import com.smartcampus.common.core.annotation.OperationLog;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.notice.dto.NoticeCreateDTO;
import com.smartcampus.notice.dto.NoticePublishDTO;
import com.smartcampus.notice.dto.NoticeQueryDTO;
import com.smartcampus.notice.dto.NoticeUpdateDTO;
import com.smartcampus.notice.service.NoticeService;
import com.smartcampus.notice.vo.NoticeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 通知公告管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供通知公告的创建、发布、查询、更新、删除等功能
 */
@Tag(name = "通知公告管理")
@RestController
@RequestMapping("/api/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @OperationLog(module = "通知公告", type = "INSERT", description = "创建通知")
    @Operation(summary = "创建通知", description = "创建一条新的通知公告（草稿状态）")
    @RequirePermission("notice:notice:create")
    @PostMapping
    public ApiResult<Long> create(@Valid @RequestBody NoticeCreateDTO dto) {
        Long noticeId = noticeService.create(dto);
        return ApiResult.success(noticeId);
    }

    @OperationLog(module = "通知公告", type = "UPDATE", description = "更新通知")
    @Operation(summary = "更新通知", description = "更新通知内容（仅草稿状态可更新）")
    @RequirePermission("notice:notice:update")
    @PutMapping
    public ApiResult<Void> update(@Valid @RequestBody NoticeUpdateDTO dto) {
        noticeService.update(dto);
        return ApiResult.success();
    }

    @OperationLog(module = "通知公告", type = "UPDATE", description = "发布通知")
    @Operation(summary = "发布通知", description = "发布通知（立即发布或定时发布）")
    @RequirePermission("notice:notice:publish")
    @PostMapping("/publish")
    public ApiResult<Void> publish(@Valid @RequestBody NoticePublishDTO dto) {
        noticeService.publish(dto);
        return ApiResult.success();
    }

    @OperationLog(module = "通知公告", type = "UPDATE", description = "撤回通知")
    @Operation(summary = "撤回通知", description = "撤回已发布的通知")
    @RequirePermission("notice:notice:update")
    @PostMapping("/{id}/revoke")
    public ApiResult<Void> revoke(
            @Parameter(description = "通知ID", required = true)
            @PathVariable Long id) {
        noticeService.revoke(id);
        return ApiResult.success();
    }

    @OperationLog(module = "通知公告", type = "DELETE", description = "删除通知")
    @Operation(summary = "删除通知", description = "删除通知（软删除）")
    @RequirePermission("notice:notice:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(
            @Parameter(description = "通知ID", required = true)
            @PathVariable Long id) {
        noticeService.deleteById(id);
        return ApiResult.success();
    }

    @Operation(summary = "分页查询通知", description = "分页查询通知列表（管理端）")
    @RequirePermission("notice:notice:query")
    @GetMapping("/page")
    public ApiResult<PageResult<NoticeVO>> page(NoticeQueryDTO queryDTO) {
        PageResult<NoticeVO> pageResult = noticeService.pageQuery(queryDTO);
        return ApiResult.success(pageResult);
    }

    @Operation(summary = "查询通知详情", description = "根据ID查询通知详情")
    @RequirePermission("notice:notice:query")
    @GetMapping("/{id}")
    public ApiResult<NoticeVO> getById(
            @Parameter(description = "通知ID", required = true)
            @PathVariable Long id) {
        NoticeVO noticeVO = noticeService.getNoticeVoById(id);
        return ApiResult.success(noticeVO);
    }

    @Operation(summary = "查询我的通知", description = "查询当前用户可见的通知列表（用户端）")
    @RequirePermission("notice:notice:query")
    @GetMapping("/my")
    public ApiResult<PageResult<NoticeVO>> myNotices(NoticeQueryDTO queryDTO) {
        PageResult<NoticeVO> pageResult = noticeService.myNotices(queryDTO);
        return ApiResult.success(pageResult);
    }
}
