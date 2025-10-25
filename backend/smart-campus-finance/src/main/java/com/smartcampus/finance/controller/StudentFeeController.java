package com.smartcampus.finance.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.DataScope;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.finance.dto.GenerateBillDTO;
import com.smartcampus.finance.service.StudentFeeService;
import com.smartcampus.finance.vo.StudentFeeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * 学生缴费账单管理控制器
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Tag(name = "学生缴费账单管理", description = "学生缴费账单管理相关接口")
@RestController
@RequestMapping("/api/finance/student-fees")
@RequiredArgsConstructor
public class StudentFeeController {

    private final StudentFeeService studentFeeService;

    /**
     * 批量生成学生缴费账单
     *
     * @param dto 生成账单DTO
     * @return 生成的账单数量
     */
    @Operation(summary = "批量生成账单", description = "根据条件批量生成学生缴费账单")
    @RequirePermission("finance:studentFee:create")
    @PostMapping("/generate")
    public ApiResult<Integer> generateBills(@Valid @RequestBody GenerateBillDTO dto) {
        Integer count = studentFeeService.generateBills(dto);
        return ApiResult.success(count);
    }

    /**
     * 查询账单详情
     *
     * @param id 账单ID
     * @return 账单详情
     */
    @Operation(summary = "查询账单详情", description = "根据ID查询学生缴费账单详情")
    @RequirePermission("finance:studentFee:query")
    @GetMapping("/{id}")
    public ApiResult<StudentFeeVO> getById(@Parameter(description = "账单ID") @PathVariable Long id) {
        StudentFeeVO vo = studentFeeService.getById(id);
        return ApiResult.success(vo);
    }

    /**
     * 分页查询账单
     *
     * @param current 当前页
     * @param size 每页大小
     * @param studentName 学生姓名（模糊查询）
     * @param studentNo 学号
     * @param grade 年级
     * @param academicYear 学年
     * @param semester 学期
     * @param paymentStatus 缴费状态
     * @return 分页结果
     */
    @Operation(summary = "分页查询账单", description = "分页查询学生缴费账单列表（仅查看本学院数据）")
    @DataScope(deptField = "college_id", value = DataScope.DataScopeType.DEPT)
    @RequirePermission("finance:studentFee:query")
    @GetMapping("/page")
    public ApiResult<Page<StudentFeeVO>> page(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "学生姓名") @RequestParam(required = false) String studentName,
            @Parameter(description = "学号") @RequestParam(required = false) String studentNo,
            @Parameter(description = "年级") @RequestParam(required = false) Integer grade,
            @Parameter(description = "学年") @RequestParam(required = false) String academicYear,
            @Parameter(description = "学期") @RequestParam(required = false) Integer semester,
            @Parameter(description = "缴费状态") @RequestParam(required = false) Integer paymentStatus) {
        Page<StudentFeeVO> pageResult = studentFeeService.page(current, size, studentName, studentNo, grade, academicYear, semester, paymentStatus);
        return ApiResult.success(pageResult);
    }

    /**
     * 查询我的账单（学生端）
     *
     * @param studentId 学生ID
     * @return 账单列表
     */
    @Operation(summary = "查询我的账单", description = "学生查询自己的缴费账单列表")
    @RequirePermission("finance:studentFee:query")
    @GetMapping("/my-bills")
    public ApiResult<List<StudentFeeVO>> myBills(@Parameter(description = "学生ID") @RequestParam Long studentId) {
        List<StudentFeeVO> list = studentFeeService.listByStudentId(studentId);
        return ApiResult.success(list);
    }

    /**
     * 分页查询欠费账单
     *
     * @param current 当前页
     * @param size 每页大小
     * @return 分页结果
     */
    @Operation(summary = "分页查询欠费账单", description = "分页查询未缴费或部分缴费的账单列表")
    @RequirePermission("finance:studentFee:query")
    @GetMapping("/unpaid/page")
    public ApiResult<Page<StudentFeeVO>> pageUnpaid(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size) {
        Page<StudentFeeVO> pageResult = studentFeeService.pageUnpaid(current, size);
        return ApiResult.success(pageResult);
    }

    /**
     * 催缴单个账单
     *
     * @param id 账单ID
     * @return 操作结果
     */
    @Operation(summary = "催缴单个账单", description = "向学生发送催缴通知")
    @RequirePermission("finance:studentFee:remind")
    @PostMapping("/remind/{id}")
    public ApiResult<Void> remind(@Parameter(description = "账单ID") @PathVariable Long id) {
        studentFeeService.remind(id);
        return ApiResult.success();
    }

    /**
     * 批量催缴账单
     *
     * @param feeIds 账单ID列表
     * @return 操作结果
     */
    @Operation(summary = "批量催缴账单", description = "批量向学生发送催缴通知")
    @RequirePermission("finance:studentFee:remind")
    @PostMapping("/remind/batch")
    public ApiResult<Void> remindBatch(@RequestBody List<Long> feeIds) {
        studentFeeService.remindBatch(feeIds);
        return ApiResult.success();
    }

    /**
     * 统计缴费情况
     *
     * @param academicYear 学年
     * @param semester 学期
     * @return 统计结果
     */
    @Operation(summary = "统计缴费情况", description = "统计指定学年学期的缴费情况")
    @RequirePermission("finance:studentFee:statistics")
    @GetMapping("/statistics")
    public ApiResult<Map<String, Object>> statistics(
            @Parameter(description = "学年") @RequestParam(required = false) String academicYear,
            @Parameter(description = "学期") @RequestParam(required = false) Integer semester) {
        Map<String, Object> result = studentFeeService.statistics(academicYear, semester);
        return ApiResult.success(result);
    }
}
