package com.smartcampus.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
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

/**
 * 用户管理控制器
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供用户管理相关接口，包括用户的增删改查、密码修改等功能
 */
@Tag(name = "用户管理", description = "用户的增删改查、密码修改等接口")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 分页查询用户列表
     *
     * @param current 当前页码
     * @param size 每页条数
     * @param username 用户名（模糊查询）
     * @param realName 真实姓名（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    @Operation(summary = "分页查询用户列表", description = "支持用户名、真实姓名、状态的条件查询")
    @RequirePermission("system:user:query")
    @GetMapping
    public ApiResult<Page<User>> listUsers(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "用户名") @RequestParam(required = false) String username,
            @Parameter(description = "真实姓名") @RequestParam(required = false) String realName,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status
    ) {
        Page<User> page = userService.listUsers(current, size, username, realName, status);
        return ApiResult.success(page);
    }



    /**
     * 搜索学生（考勤手动点名专用）
     * 艹，支持学号/姓名模糊搜索 + 学生角色筛选
     *
     * @param current 当前页码
     * @param size 每页条数
     * @param keyword 关键词（学号或姓名模糊查询，可为空）
     * @param roleKey 角色标识（如 "ROLE_STUDENT"，可为空表示所有角色）
     * @return 分页结果
     * @author BaSui
     * @date 2025-10-11
     */
    @Operation(summary = "搜索学生列表", description = "支持学号/姓名模糊查询和角色筛选，考勤手动点名专用")
    @RequirePermission("system:user:query")
    @GetMapping("/search/students")
    public ApiResult<Page<User>> searchStudents(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "关键词（学号或姓名）") @RequestParam(required = false) String keyword,
            @Parameter(description = "角色标识（如ROLE_STUDENT）") @RequestParam(required = false) String roleKey
    ) {
        Page<User> page = userService.searchStudents(current, size, keyword, roleKey);
        return ApiResult.success(page);
    }
    /**
     * 根据ID查询用户详情
     *
     * @param id 用户ID
     * @return 用户信息
     */
    @Operation(summary = "查询用户详情", description = "根据用户ID查询用户详细信息")
    @RequirePermission("system:user:query")
    @GetMapping("/{id}")
    public ApiResult<User> getUserById(@Parameter(description = "用户ID") @PathVariable Long id) {
        User user = userService.getUserById(id);
        return ApiResult.success(user);
    }

    /**
     * 创建用户
     *
     * @param user 用户信息
     * @return 操作结果
     */
    @OperationLog(module = "用户管理", type = "INSERT", description = "创建用户")
    @Operation(summary = "创建用户", description = "新增用户，密码将自动加密")
    @RequirePermission("system:user:create")
    @PostMapping
    public ApiResult<Boolean> createUser(@Valid @RequestBody User user) {
        Boolean result = userService.createUser(user);
        return ApiResult.success(result);
    }

    /**
     * 更新用户
     *
     * @param id 用户ID
     * @param user 用户信息
     * @return 操作结果
     */
    @OperationLog(module = "用户管理", type = "UPDATE", description = "更新用户信息")
    @Operation(summary = "更新用户", description = "修改用户信息（不包括密码）")
    @RequirePermission("system:user:update")
    @PutMapping("/{id}")
    public ApiResult<Boolean> updateUser(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Valid @RequestBody User user
    ) {
        user.setId(id);
        Boolean result = userService.updateUser(user);
        return ApiResult.success(result);
    }

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @return 操作结果
     */
    @OperationLog(module = "用户管理", type = "DELETE", description = "删除用户")
    @Operation(summary = "删除用户", description = "逻辑删除用户")
    @RequirePermission("system:user:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Boolean> deleteUser(@Parameter(description = "用户ID") @PathVariable Long id) {
        Boolean result = userService.deleteUser(id);
        return ApiResult.success(result);
    }
}
