package com.smartcampus.enrollment.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.enrollment.service.QrCodeSignService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 二维码签到Controller
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Tag(name = "二维码签到", description = "生成签到二维码、扫码签到")
@RestController
@RequestMapping("/api/enrollment/qrcode")
@RequiredArgsConstructor
public class QrCodeSignController {

    private final QrCodeSignService qrCodeSignService;

    @Operation(summary = "生成签到二维码", description = "部门工作人员生成签到二维码（有效期5分钟）")
    @PostMapping("/generate")
    @PreAuthorize("hasAuthority('enrollment:qrcode:generate')")
    public ApiResult<String> generateSignQrCode(
            @Parameter(description = "部门代码") @RequestParam String deptCode,
            @Parameter(description = "操作员ID") @RequestParam Long operatorId,
            @Parameter(description = "有效期（分钟），默认5分钟") @RequestParam(defaultValue = "5") Integer validMinutes) {
        String qrCode = qrCodeSignService.generateSignQrCode(deptCode, operatorId, validMinutes);
        return ApiResult.success(qrCode);
    }

    @Operation(summary = "扫码签到", description = "学生扫描二维码进行签到")
    @PostMapping("/sign")
    @PreAuthorize("hasAuthority('enrollment:qrcode:sign')")
    public ApiResult<Void> signByQrCode(
            @Parameter(description = "二维码内容") @RequestParam String qrCode,
            @Parameter(description = "学生ID") @RequestParam Long studentId) {
        qrCodeSignService.signByQrCode(qrCode, studentId);
        return ApiResult.success();
    }

    @Operation(summary = "验证二维码", description = "验证二维码是否有效")
    @GetMapping("/validate")
    @PreAuthorize("hasAuthority('enrollment:qrcode:validate')")
    public ApiResult<Boolean> validateQrCode(
            @Parameter(description = "二维码内容") @RequestParam String qrCode) {
        boolean valid = qrCodeSignService.validateQrCode(qrCode);
        return ApiResult.success(valid);
    }
}
