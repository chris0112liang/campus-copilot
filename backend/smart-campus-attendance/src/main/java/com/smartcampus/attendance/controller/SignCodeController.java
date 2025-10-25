package com.smartcampus.attendance.controller;

import com.smartcampus.attendance.dto.GenerateSignCodeDTO;

import com.smartcampus.attendance.service.SignCodeService;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 签到码管理接口
 *
 * 艹，这个Controller负责处理教师发起签到、生成签到码等API接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Tag(name = "签到码管理", description = "教师发起签到、生成签到码")
@RestController
@RequestMapping("/api/sign-code")
@RequiredArgsConstructor
public class SignCodeController {

    private final SignCodeService signCodeService;

    /**
     * 教师发起签到（生成签到码）
     *
     * 艹，教师上课时发起签到，系统生成6位随机签到码，有效期5分钟
     *
     * @param dto 签到信息
     * @return 签到码
     */
    @Operation(summary = "教师发起签到", description = "教师上课时发起签到，生成6位签到码")
    @RequirePermission("attendance:code:create")
    @PostMapping("/generate")
    public ApiResult<String> generateSignCode(@Valid @RequestBody GenerateSignCodeDTO dto) {
        String signCode = signCodeService.generateSignCode(dto);
        return ApiResult.success(signCode);
    }

    /**
     * 查询签到码详情
     *
     * 艹，教师查看当前签到码的使用情况（应到人数、已签到人数）
     *
     * @param id 签到码ID
     * @return 签到码详情
     */
    @Operation(summary = "查询签到码详情", description = "教师查看签到码的使用情况")
    @RequirePermission("attendance:code:query")
    @GetMapping("/{id}")
    public ApiResult<Object> getById(@PathVariable Long id) {
        return ApiResult.success(signCodeService.getById(id));
    }
}
