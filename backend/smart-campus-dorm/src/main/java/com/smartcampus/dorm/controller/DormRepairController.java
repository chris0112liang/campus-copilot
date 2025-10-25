package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.dorm.dto.HandleRepairDTO;
import com.smartcampus.dorm.dto.RepairDTO;
import com.smartcampus.dorm.entity.DormRepair;
import com.smartcampus.dorm.service.DormRepairService;
import com.smartcampus.dorm.vo.DormRepairVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
 * 宿舍报修管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍报修提交、处理、查询等接口
 */
@Tag(name = "宿舍报修管理")
@RestController
@RequestMapping("/api/dorm/repairs")
@RequiredArgsConstructor
public class DormRepairController {

    private final DormRepairService dormRepairService;

    @Operation(summary = "提交报修申请")
    @RequirePermission("dorm:repair:create")
    @PostMapping("/submit")
    public ApiResult<Long> submit(@Valid @RequestBody RepairDTO dto) {
        Long id = dormRepairService.submit(dto);
        return ApiResult.success(id);
    }

    @Operation(summary = "处理报修（接单/完成）")
    @RequirePermission("dorm:repair:handle")
    @PostMapping("/handle")
    public ApiResult<Void> handle(@Valid @RequestBody HandleRepairDTO dto) {
        dormRepairService.handle(dto);
        return ApiResult.success();
    }

    @Operation(summary = "删除报修记录")
    @RequirePermission("dorm:repair:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        dormRepairService.removeById(id);
        return ApiResult.success();
    }

    @Operation(summary = "查询报修详情")
    @RequirePermission("dorm:repair:query")
    @GetMapping("/{id}")
    public ApiResult<DormRepairVO> get(@PathVariable Long id) {
        DormRepairVO vo = dormRepairService.getVoById(id);
        return ApiResult.success(vo);
    }

    @Operation(summary = "分页查询报修记录")
    @RequirePermission("dorm:repair:query")
    @GetMapping("/page")
    public ApiResult<PageResult<DormRepairVO>> page(
        Page<DormRepair> page,
        @Parameter(description = "状态（0-待处理，1-处理中，2-已完成，3-已关闭）") @RequestParam(required = false) Integer status,
        @Parameter(description = "学生ID") @RequestParam(required = false) Long studentId
    ) {
        PageResult<DormRepairVO> pageResult = dormRepairService.pageQuery(page, status, studentId);
        return ApiResult.success(pageResult);
    }
}
