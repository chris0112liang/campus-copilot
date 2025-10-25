package com.smartcampus.auth.controller;

import com.smartcampus.auth.dto.DeviceInfo;
import com.smartcampus.auth.service.DeviceFingerprintService;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.util.security.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 设备管理控制器
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 管理用户的信任设备
 */
@Tag(name = "设备管理", description = "管理用户的信任设备，查看登录设备记录")
@RestController
@RequestMapping("/api/auth/devices")
@RequiredArgsConstructor
public class DeviceManagementController {

    private final DeviceFingerprintService deviceFingerprintService;

    @Operation(summary = "获取当前用户的所有设备", description = "查看已登录过的设备列表")
    @GetMapping
    public ApiResult<List<DeviceInfo>> getMyDevices(HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        List<DeviceInfo> devices = deviceFingerprintService.getKnownDevices(userId);
        return ApiResult.success(devices);
    }

    @Operation(summary = "移除设备信任", description = "从信任设备列表中移除指定设备")
    @DeleteMapping("/{fingerprint}")
    public ApiResult<Boolean> removeDevice(
            @Parameter(description = "设备指纹") @PathVariable String fingerprint,
            HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        deviceFingerprintService.removeDeviceTrust(userId, fingerprint);
        return ApiResult.success(true);
    }

    /**
     * 从请求中获取用户ID
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return JwtUtil.getUserId(token);
        }
        throw new RuntimeException("未找到有效的Token");
    }
}
