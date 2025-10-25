package com.smartcampus.logistics.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.logistics.dto.ClinicVisitDTO;
import com.smartcampus.logistics.dto.MedicineDTO;
import com.smartcampus.logistics.entity.ClinicMedicine;
import com.smartcampus.logistics.entity.ClinicVisit;
import com.smartcampus.logistics.service.ClinicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 医务室管理控制器
 *
 * @author BaSui
 * @date 2025-10-19
 */
@RestController
@RequestMapping("/api/logistics/clinic")
@RequiredArgsConstructor
@Tag(name = "医务室管理", description = "就诊记录与药品管理")
public class ClinicController {
    
    private final ClinicService clinicService;
    
    @PostMapping("/visit")
    @Operation(summary = "登记就诊")
    public ApiResult<ClinicVisit> registerVisit(@Valid @RequestBody ClinicVisitDTO visitDTO) {
        ClinicVisit visit = clinicService.registerVisit(visitDTO);
        return ApiResult.success(visit);
    }
    
    @GetMapping("/visit/{id}")
    @Operation(summary = "查询就诊记录")
    public ApiResult<ClinicVisit> getVisitById(@PathVariable Long id) {
        ClinicVisit visit = clinicService.getVisitById(id);
        return ApiResult.success(visit);
    }
    
    @GetMapping("/visit")
    @Operation(summary = "分页查询就诊记录")
    public ApiResult<IPage<ClinicVisit>> listVisits(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            ClinicVisitDTO queryDTO) {
        Page<ClinicVisit> page = new Page<>(current, size);
        IPage<ClinicVisit> result = clinicService.listVisits(page, queryDTO);
        return ApiResult.success(result);
    }
    
    @PostMapping("/medicine")
    @Operation(summary = "新增药品")
    public ApiResult<ClinicMedicine> createMedicine(@Valid @RequestBody MedicineDTO medicineDTO) {
        ClinicMedicine medicine = clinicService.createMedicine(medicineDTO);
        return ApiResult.success(medicine);
    }
    
    @PutMapping("/medicine/{id}")
    @Operation(summary = "更新药品信息")
    public ApiResult<ClinicMedicine> updateMedicine(@PathVariable Long id, 
                                                     @Valid @RequestBody MedicineDTO medicineDTO) {
        ClinicMedicine medicine = clinicService.updateMedicine(id, medicineDTO);
        return ApiResult.success(medicine);
    }
    
    @GetMapping("/medicine")
    @Operation(summary = "查询药品列表")
    public ApiResult<List<ClinicMedicine>> listMedicines(@RequestParam(required = false) String keyword) {
        List<ClinicMedicine> medicines = clinicService.listMedicines(keyword);
        return ApiResult.success(medicines);
    }
    
    @GetMapping("/medicine/low-stock")
    @Operation(summary = "查询低库存药品")
    public ApiResult<List<ClinicMedicine>> listLowStockMedicines(
            @RequestParam(required = false) Integer threshold) {
        List<ClinicMedicine> medicines = clinicService.listLowStockMedicines(threshold);
        return ApiResult.success(medicines);
    }
    
    @GetMapping("/medicine/expiring")
    @Operation(summary = "查询即将过期药品")
    public ApiResult<List<ClinicMedicine>> listExpiringMedicines(
            @RequestParam(defaultValue = "30") Integer days) {
        List<ClinicMedicine> medicines = clinicService.listExpiringMedicines(days);
        return ApiResult.success(medicines);
    }
}
