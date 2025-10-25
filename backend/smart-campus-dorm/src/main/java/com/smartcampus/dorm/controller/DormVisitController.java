package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.dorm.dto.ApproveVisitDTO;
import com.smartcampus.dorm.dto.VisitDTO;
import com.smartcampus.dorm.service.DormVisitService;
import com.smartcampus.dorm.vo.DormVisitVO;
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
 * 宿舍来访登记API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍来访登记管理的REST API接口,包括来访申请、审批管理、进出管理等
 */
@Tag(name = "宿舍来访管理", description = "宿舍来访登记的申请、审批和进出管理功能")
@RestController
@RequestMapping("/api/dorm/visits")
@RequiredArgsConstructor
public class DormVisitController {

    private final DormVisitService visitService;

    @Operation(summary = "新增来访登记", description = "创建新的来访登记记录")
    @RequirePermission("dorm:visit:create")
    @PostMapping
    public ApiResult<Long> add(@RequestBody VisitDTO dto) {
        Long id = visitService.add(dto);
        return ApiResult.success(id);
    }

    @Operation(summary = "审批来访申请", description = "审批来访申请（批准/拒绝）或结束访问")
    @RequirePermission("dorm:visit:update")
    @PostMapping("/approve")
    public ApiResult<Void> approve(@RequestBody ApproveVisitDTO dto) {
        visitService.approve(dto);
        return ApiResult.success();
    }

    @Operation(summary = "删除来访记录", description = "逻辑删除来访登记记录")
    @RequirePermission("dorm:visit:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(
        @Parameter(description = "来访记录ID", required = true) @PathVariable Long id
    ) {
        visitService.delete(id);
        return ApiResult.success();
    }

    @Operation(summary = "查询来访记录详情", description = "根据ID查询来访登记详细信息")
    @RequirePermission("dorm:visit:query")
    @GetMapping("/{id}")
    public ApiResult<DormVisitVO> getDetail(
        @Parameter(description = "来访记录ID", required = true) @PathVariable Long id
    ) {
        DormVisitVO vo = visitService.getDetail(id);
        return ApiResult.success(vo);
    }

    @Operation(summary = "分页查询来访记录", description = "分页查询来访记录，支持按被访学生、楼栋、来访状态筛选")
    @RequirePermission("dorm:visit:query")
    @GetMapping("/page")
    public ApiResult<Page<DormVisitVO>> page(
        @Parameter(description = "当前页码", required = true) @RequestParam(defaultValue = "1") Long current,
        @Parameter(description = "每页大小", required = true) @RequestParam(defaultValue = "10") Long size,
        @Parameter(description = "被访学生ID（可选）") @RequestParam(required = false) Long targetStudentId,
        @Parameter(description = "楼栋ID（可选）") @RequestParam(required = false) Long buildingId,
        @Parameter(description = "来访状态（可选，1-进行中，2-已结束，3-已取消）") @RequestParam(required = false) Integer visitStatus
    ) {
        Page<DormVisitVO> page = visitService.page(current, size, targetStudentId, buildingId, visitStatus);
        return ApiResult.success(page);
    }
}
