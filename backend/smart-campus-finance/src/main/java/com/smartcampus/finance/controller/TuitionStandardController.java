package com.smartcampus.finance.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.finance.dto.TuitionStandardDTO;
import com.smartcampus.finance.service.TuitionStandardService;
import com.smartcampus.finance.vo.TuitionStandardVO;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 学费标准管理控制器
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Tag(name = "学费标准管理", description = "学费标准管理相关接口")
@RestController
@RequestMapping("/api/finance/tuition-standards")
@RequiredArgsConstructor
public class TuitionStandardController {

    private final TuitionStandardService tuitionStandardService;

    /**
     * 创建学费标准
     *
     * @param dto 学费标准DTO
     * @return 学费标准ID
     */
    @Operation(summary = "创建学费标准", description = "创建新的学费标准")
    @RequirePermission("finance:tuitionStandard:create")
    @PostMapping
    public ApiResult<Long> create(@Valid @RequestBody TuitionStandardDTO dto) {
        Long id = tuitionStandardService.create(dto);
        return ApiResult.success(id);
    }

    /**
     * 更新学费标准
     *
     * @param id 学费标准ID
     * @param dto 学费标准DTO
     * @return 操作结果
     */
    @Operation(summary = "更新学费标准", description = "更新学费标准信息")
    @RequirePermission("finance:tuitionStandard:update")
    @PutMapping("/{id}")
    public ApiResult<Void> update(
            @Parameter(description = "学费标准ID") @PathVariable Long id,
            @Valid @RequestBody TuitionStandardDTO dto) {
        tuitionStandardService.update(id, dto);
        return ApiResult.success();
    }

    /**
     * 删除学费标准
     *
     * @param id 学费标准ID
     * @return 操作结果
     */
    @Operation(summary = "删除学费标准", description = "根据ID删除学费标准")
    @RequirePermission("finance:tuitionStandard:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@Parameter(description = "学费标准ID") @PathVariable Long id) {
        tuitionStandardService.delete(id);
        return ApiResult.success();
    }

    /**
     * 批量删除学费标准
     *
     * @param ids 学费标准ID列表
     * @return 操作结果
     */
    @Operation(summary = "批量删除学费标准", description = "批量删除学费标准")
    @RequirePermission("finance:tuitionStandard:delete")
    @DeleteMapping("/batch")
    public ApiResult<Void> deleteBatch(@RequestBody List<Long> ids) {
        tuitionStandardService.deleteBatch(ids);
        return ApiResult.success();
    }

    /**
     * 查询学费标准详情
     *
     * @param id 学费标准ID
     * @return 学费标准详情
     */
    @Operation(summary = "查询学费标准详情", description = "根据ID查询学费标准详情")
    @RequirePermission("finance:tuitionStandard:query")
    @GetMapping("/{id}")
    public ApiResult<TuitionStandardVO> getById(@Parameter(description = "学费标准ID") @PathVariable Long id) {
        TuitionStandardVO vo = tuitionStandardService.getById(id);
        return ApiResult.success(vo);
    }

    /**
     * 分页查询学费标准
     *
     * @param current 当前页
     * @param size 每页大小
     * @param majorName 专业名称（模糊查询）
     * @param grade 年级
     * @param academicYear 学年
     * @param status 状态
     * @return 分页结果
     */
    @Operation(summary = "分页查询学费标准", description = "分页查询学费标准列表，支持多条件筛选")
    @RequirePermission("finance:tuitionStandard:query")
    @GetMapping("/page")
    public ApiResult<Page<TuitionStandardVO>> page(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "专业名称") @RequestParam(required = false) String majorName,
            @Parameter(description = "年级") @RequestParam(required = false) Integer grade,
            @Parameter(description = "学年") @RequestParam(required = false) String academicYear,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<TuitionStandardVO> pageResult = tuitionStandardService.page(current, size, majorName, grade, academicYear, status);
        return ApiResult.success(pageResult);
    }

    /**
     * 查询所有启用的学费标准
     *
     * @return 学费标准列表
     */
    @Operation(summary = "查询所有启用的学费标准", description = "查询所有状态为启用的学费标准")
    @RequirePermission("finance:tuitionStandard:query")
    @GetMapping("/list")
    public ApiResult<List<TuitionStandardVO>> listEnabled() {
        List<TuitionStandardVO> list = tuitionStandardService.listEnabled();
        return ApiResult.success(list);
    }

    /**
     * 根据条件查询学费标准
     *
     * @param majorId 专业ID
     * @param grade 年级
     * @param academicYear 学年
     * @param semester 学期
     * @return 学费标准详情
     */
    @Operation(summary = "根据条件查询学费标准", description = "根据专业、年级、学年、学期查询学费标准")
    @RequirePermission("finance:tuitionStandard:query")
    @GetMapping("/by-condition")
    public ApiResult<TuitionStandardVO> getByCondition(
            @Parameter(description = "专业ID") @RequestParam Long majorId,
            @Parameter(description = "年级") @RequestParam Integer grade,
            @Parameter(description = "学年") @RequestParam String academicYear,
            @Parameter(description = "学期") @RequestParam Integer semester) {
        TuitionStandardVO vo = tuitionStandardService.getByCondition(majorId, grade, academicYear, semester);
        return ApiResult.success(vo);
    }
}
