package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.dorm.dto.AssignmentDTO;
import com.smartcampus.dorm.dto.CheckOutDTO;
import com.smartcampus.dorm.entity.DormAssignment;
import com.smartcampus.dorm.service.DormAssignmentService;
import com.smartcampus.dorm.vo.DormAssignmentVO;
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
 * 宿舍分配管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍分配、退宿、查询等接口
 */
@Tag(name = "宿舍分配管理")
@RestController
@RequestMapping("/api/dorm/assignments")
@RequiredArgsConstructor
public class DormAssignmentController {

    private final DormAssignmentService dormAssignmentService;

    @Operation(summary = "分配宿舍")
    @RequirePermission("dorm:assignment:create")
    @PostMapping("/assign")
    public ApiResult<Long> assign(@Valid @RequestBody AssignmentDTO dto) {
        Long id = dormAssignmentService.assign(dto);
        return ApiResult.success(id);
    }

    @Operation(summary = "学生退宿")
    @RequirePermission("dorm:assignment:update")
    @PostMapping("/checkout")
    public ApiResult<Void> checkOut(@Valid @RequestBody CheckOutDTO dto) {
        dormAssignmentService.checkOut(dto);
        return ApiResult.success();
    }

    @Operation(summary = "删除分配记录")
    @RequirePermission("dorm:assignment:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        dormAssignmentService.removeById(id);
        return ApiResult.success();
    }

    @Operation(summary = "分页查询分配记录")
    @RequirePermission("dorm:assignment:query")
    @GetMapping("/page")
    public ApiResult<PageResult<DormAssignmentVO>> page(
        Page<DormAssignment> page,
        @Parameter(description = "房间ID") @RequestParam(required = false) Long roomId,
        @Parameter(description = "学生ID") @RequestParam(required = false) Long studentId
    ) {
        PageResult<DormAssignmentVO> pageResult = dormAssignmentService.pageQuery(page, roomId, studentId);
        return ApiResult.success(pageResult);
    }

    @Operation(summary = "查询学生当前宿舍")
    @RequirePermission("dorm:assignment:query")
    @GetMapping("/student/{studentId}")
    public ApiResult<DormAssignmentVO> getStudentCurrentDorm(@PathVariable Long studentId) {
        DormAssignmentVO vo = dormAssignmentService.getStudentCurrentDorm(studentId);
        return ApiResult.success(vo);
    }
}
