package com.smartcampus.system.controller;

import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.system.dto.PermissionDelegationDTO;
import com.smartcampus.system.service.PermissionDelegationService;
import com.smartcampus.system.vo.PermissionDelegationVO;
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

import java.util.List;

/**
 * 权限委派管理控制器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 权限继承与委派功能 - REST API接口
 */
@Tag(name = "权限委派管理", description = "权限继承与委派功能 - 请假时权限临时转移")
@RestController
@RequestMapping("/api/permission-delegations")
@RequiredArgsConstructor
public class PermissionDelegationController {

    private final PermissionDelegationService delegationService;

    /**
     * 创建权限委派
     */
    @Operation(summary = "创建权限委派", description = "委派人将自己的权限临时委派给其他用户（如请假、外出时）")
    @PostMapping
    @RequirePermission("system:delegation:create")
    @OperationLog(module = "权限管理", description = "创建权限委派", type = "CREATE")
    public ApiResult<Long> createDelegation(@RequestBody @Valid PermissionDelegationDTO dto) {
        // 从SecurityContext获取当前登录用户ID
        Long delegatorId = SecurityUtils.getCurrentUserId();
        
        Long id = delegationService.createDelegation(delegatorId, dto);
        return ApiResult.success(id);
    }

    /**
     * 撤销权限委派
     */
    @Operation(summary = "撤销权限委派", description = "委派人主动撤销已创建的权限委派")
    @DeleteMapping("/{id}")
    @RequirePermission("system:delegation:revoke")
    @OperationLog(module = "权限管理", description = "撤销权限委派", type = "DELETE")
    public ApiResult<Void> revokeDelegation(
            @Parameter(description = "委派ID") @PathVariable Long id,
            @Parameter(description = "撤销原因") @RequestParam(required = false) String reason) {
        delegationService.revokeDelegation(id, reason);
        return ApiResult.success();
    }

    /**
     * 查询委派详情
     */
    @Operation(summary = "查询委派详情", description = "根据ID查询单个权限委派的详细信息")
    @GetMapping("/{id}")
    @RequirePermission("system:delegation:query")
    public ApiResult<PermissionDelegationVO> getDelegation(
            @Parameter(description = "委派ID") @PathVariable Long id) {
        PermissionDelegationVO vo = delegationService.getDelegation(id);
        if (vo == null) {
            return ApiResult.error("委派记录不存在");
        }
        return ApiResult.success(vo);
    }

    /**
     * 查询我委派出去的权限
     */
    @Operation(summary = "查询我委派出去的权限", description = "查询当前用户作为委派人的所有委派记录")
    @GetMapping("/my-delegations")
    @RequirePermission("system:delegation:query")
    public ApiResult<List<PermissionDelegationVO>> getMyDelegations() {
        // 从SecurityContext获取当前登录用户ID
        Long delegatorId = SecurityUtils.getCurrentUserId();
        
        List<PermissionDelegationVO> list = delegationService.getMyDelegations(delegatorId);
        return ApiResult.success(list);
    }

    /**
     * 查询别人委派给我的权限
     */
    @Operation(summary = "查询别人委派给我的权限", description = "查询当前用户作为受委派人收到的所有权限委派")
    @GetMapping("/received-delegations")
    @RequirePermission("system:delegation:query")
    public ApiResult<List<PermissionDelegationVO>> getReceivedDelegations() {
        // 从SecurityContext获取当前登录用户ID
        Long delegateeId = SecurityUtils.getCurrentUserId();
        
        List<PermissionDelegationVO> list = delegationService.getReceivedDelegations(delegateeId);
        return ApiResult.success(list);
    }

    /**
     * 分页查询委派记录
     */
    @Operation(summary = "分页查询委派记录", description = "支持按委派人、受委派人、状态等条件筛选")
    @GetMapping("/page")
    @RequirePermission("system:delegation:query")
    public ApiResult<PageResult<PermissionDelegationVO>> getDelegationPage(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "委派人ID（可选）") @RequestParam(required = false) Long delegatorId,
            @Parameter(description = "受委派人ID（可选）") @RequestParam(required = false) Long delegateeId,
            @Parameter(description = "状态（可选）：PENDING/ACTIVE/EXPIRED/REVOKED") @RequestParam(required = false) String status) {
        
        PageResult<PermissionDelegationVO> result = 
            delegationService.getDelegationPage(page, size, delegatorId, delegateeId, status);
        return ApiResult.success(result);
    }

    /**
     * 查询当前生效的委派
     */
    @Operation(summary = "查询当前生效的委派", description = "查询当前用户接收到的所有生效中的权限委派")
    @GetMapping("/active-delegations")
    @RequirePermission("system:delegation:query")
    public ApiResult<List<PermissionDelegationVO>> getActiveDelegations() {
        // 从SecurityContext获取当前登录用户ID
        Long delegateeId = SecurityUtils.getCurrentUserId();
        
        List<PermissionDelegationVO> list = delegationService.getActiveDelegations(delegateeId);
        return ApiResult.success(list);
    }
}
