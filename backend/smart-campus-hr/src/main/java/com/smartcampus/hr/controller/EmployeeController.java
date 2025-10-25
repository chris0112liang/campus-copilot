package com.smartcampus.hr.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.hr.dto.EmployeeDTO;
import com.smartcampus.hr.dto.ResignationDTO;
import com.smartcampus.hr.entity.Employee;
import com.smartcampus.hr.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 员工档案控制器
 *
 * @author BaSui
 * @date 2025-10-17
 */
@RestController
@RequestMapping("/api/hr/employees")
@RequiredArgsConstructor
@Tag(name = "员工档案管理", description = "员工档案、入职、转正、离职")
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    @Operation(summary = "新增员工")
    public ApiResult<Long> add(@Valid @RequestBody EmployeeDTO dto) {
        return ApiResult.success(employeeService.add(dto));
    }

    @PutMapping
    @Operation(summary = "修改员工")
    public ApiResult<Void> update(@Valid @RequestBody EmployeeDTO dto) {
        employeeService.update(dto);
        return ApiResult.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除员工")
    public ApiResult<Void> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ApiResult.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询员工详情")
    public ApiResult<Employee> getById(@PathVariable Long id) {
        return ApiResult.success(employeeService.getById(id));
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询员工")
    public ApiResult<Page<Employee>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return ApiResult.success(employeeService.page(pageNum, pageSize, keyword));
    }

    @PostMapping("/{id}/onboard")
    @Operation(summary = "员工入职")
    public ApiResult<Void> onboard(
            @PathVariable Long id,
            @RequestParam Integer probationMonths) {
        employeeService.onboard(id, probationMonths);
        return ApiResult.success();
    }

    @PostMapping("/{id}/convert")
    @Operation(summary = "员工转正")
    public ApiResult<Void> convertToRegular(@PathVariable Long id) {
        employeeService.convertToRegular(id);
        return ApiResult.success();
    }

    @PostMapping("/{id}/resign")
    @Operation(summary = "离职申请")
    public ApiResult<Long> applyResignation(@Valid @RequestBody ResignationDTO dto) {
        return ApiResult.success(employeeService.applyResignation(dto));
    }
}
