package com.smartcampus.ai.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.smartcampus.ai.agent.AiTool;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.MenuService;
import com.smartcampus.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * AI工具权限校验器
 *
 * 检查用户是否有权限调用指定的AI工具
 * BaSui强调：权限这事儿马虎不得，学生绝不能查别人的成绩！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AiToolPermissionChecker {

    private final UserService userService;
    private final DataScopeChecker dataScopeChecker;
    private final MenuService menuService;

    /**
     * 检查用户是否有权限调用该工具
     *
     * BaSui说：这是第一道防线，工具调用前必须过这一关！
     *
     * @param userId 用户ID
     * @param tool AI工具
     * @param params 工具参数
     * @return true-有权限，false-无权限
     */
    public boolean checkPermission(Long userId, AiTool tool, JsonNode params) {
        if (userId == null) {
            log.warn("⚠️ 用户ID为空，拒绝访问");
            return false;
        }

        if (tool == null) {
            log.warn("⚠️ 工具为空，拒绝访问");
            return false;
        }

        try {
            // 1. 获取用户信息
            User user = userService.getUserById(userId);
            if (user == null) {
                log.warn("⚠️ 用户 [{}] 不存在，拒绝访问", userId);
                return false;
            }

            // 2. 检查用户状态
            if (user.getStatus() == null || user.getStatus() != 1) {
                log.warn("⚠️ 用户 [{}] 已禁用，拒绝访问", userId);
                return false;
            }

            // 3. 检查工具是否启用
            if (!tool.isEnabled()) {
                log.warn("⚠️ 工具 [{}] 已禁用，拒绝访问", tool.getName());
                return false;
            }

            // 4. 检查工具所需权限
            String[] requiredPermissions = tool.getRequiredPermissions();
            if (requiredPermissions != null && requiredPermissions.length > 0) {
                // 获取用户权限
                Set<String> userPermissions = getUserPermissions(userId);

                // 检查是否拥有所有必需权限
                for (String required : requiredPermissions) {
                    if (!userPermissions.contains(required)) {
                        log.warn("⚠️ 用户 [{}] 缺少权限 [{}]，拒绝调用工具 [{}]",
                                userId, required, tool.getName());
                        return false;
                    }
                }
            }

            // 5. 检查数据范围权限
            if (!dataScopeChecker.checkDataScope(userId, tool.getCategory(), params)) {
                log.warn("⚠️ 用户 [{}] 数据范围权限不足，拒绝调用工具 [{}]",
                        userId, tool.getName());
                return false;
            }

            log.debug("✅ 用户 [{}] 有权限调用工具 [{}]", userId, tool.getName());
            return true;

        } catch (Exception e) {
            log.error("❌ 权限检查失败，用户: {}, 工具: {}, 错误: {}",
                    userId, tool.getName(), e.getMessage(), e);
            return false;
        }
    }

    /**
     * 获取用户权限集合
     *
     * BaSui提醒：权限从角色-菜单体系中获取！
     *
     * @param userId 用户ID
     * @return 权限集合
     */
    private Set<String> getUserPermissions(Long userId) {
        try {
            // 从MenuService获取用户的所有权限标识
            List<String> permissionList = menuService.getPermissionsByUserId(userId);
            if (permissionList == null || permissionList.isEmpty()) {
                log.debug("ud83dudc40 用户 [{}] 暂无权限", userId);
                return new HashSet<>();
            }

            Set<String> permissions = new HashSet<>(permissionList);

            // 基础查询权限（所有登录用户都有）
            permissions.add("ai:tool:query");

            log.debug("u2705 用户 [{}] 权限列表: {}", userId, permissions);
            return permissions;

        } catch (Exception e) {
            log.error("u274c 获取用户权限失败，userId: {}, error: {}", userId, e.getMessage());
            return new HashSet<>();
        }
    }

    /**
     * 检查用户是否有指定权限
     *
     * @param userId 用户ID
     * @param permission 权限标识
     * @return true-有权限，false-无权限
     */
    public boolean hasPermission(Long userId, String permission) {
        if (userId == null || permission == null || permission.trim().isEmpty()) {
            return false;
        }

        Set<String> userPermissions = getUserPermissions(userId);
        return userPermissions.contains(permission);
    }

    /**
     * 检查用户是否有任一权限
     *
     * @param userId 用户ID
     * @param permissions 权限数组
     * @return true-有任一权限，false-无权限
     */
    public boolean hasAnyPermission(Long userId, String... permissions) {
        if (userId == null || permissions == null || permissions.length == 0) {
            return false;
        }

        Set<String> userPermissions = getUserPermissions(userId);

        for (String permission : permissions) {
            if (userPermissions.contains(permission)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 检查用户是否拥有所有权限
     *
     * @param userId 用户ID
     * @param permissions 权限数组
     * @return true-拥有所有权限，false-缺少权限
     */
    public boolean hasAllPermissions(Long userId, String... permissions) {
        if (userId == null || permissions == null || permissions.length == 0) {
            return false;
        }

        Set<String> userPermissions = getUserPermissions(userId);

        for (String permission : permissions) {
            if (!userPermissions.contains(permission)) {
                return false;
            }
        }

        return true;
    }

    /**
     * 验证敏感操作权限
     *
     * BaSui警告：敏感操作权限检查更严格！
     *
     * @param userId 用户ID
     * @param tool 工具
     * @param params 参数
     * @return true-有权限，false-无权限
     */
      /**
   * 验证敏感操作权限
   * BaSui实现：敏感操作增加额外检查规则
   */
  public boolean checkSensitiveOperation(Long userId, AiTool tool, JsonNode params) {
    if (!tool.isSensitive()) {
        return true; // 非敏感操作直接通过
    }

    log.info("🔒 检测到敏感操作，工具: {}, 用户: {}", tool.getName(), userId);

    // 1. 基础权限检查
    if (!checkPermission(userId, tool, params)) {
        log.warn("⚠️ 敏感操作基础权限检查失败");
        return false;
    }

    // 2. 敏感操作特殊检查
    try {
        String toolCategory = tool.getCategory();

        // 缴费操作需要额外验证
        if ("finance".equals(toolCategory) && params.has("payment_amount")) {
            // 验证缴费金额合理性
            double amount = params.get("payment_amount").asDouble();
            if (amount <= 0 || amount > 100000) {
                log.warn("⚠️ 缴费金额异常: {}", amount);
                return false;
            }
        }

        // 成绩修改操作需要教师权限
        if ("edu".equals(toolCategory) && params.has("score")) {
            User user = userService.getUserById(userId);
            if (!dataScopeChecker.isTeacher(user)) {
                log.warn("⚠️ 非教师用户尝试修改成绩");
                return false;
            }
        }

        log.info("✅ 敏感操作权限检查通过");
        return true;

    } catch (Exception e) {
        log.error("❌ 敏感操作检查异常: {}", e.getMessage(), e);
        return false;
    }
}
}
