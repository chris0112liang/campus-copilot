package com.smartcampus.auth.service;

/**
 * 密码管理服务（统一接口）
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 统一管理所有密码相关操作，包括修改密码、管理员重置、忘记密码重置
 */
public interface PasswordManagementService {

    /**
     * 用户修改密码（需验证原密码）
     *
     * @param userId 用户ID
     * @param oldPassword 原密码（明文）
     * @param newPassword 新密码（明文）
     * @return 修改成功返回 true
     * @throws com.smartcampus.common.core.exception.BusinessException 原密码错误或新密码不符合策略时抛出
     */
    boolean changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 管理员重置用户密码（不需要原密码）
     *
     * @param adminId 管理员ID（用于审计日志）
     * @param targetUserId 目标用户ID
     * @param newPassword 新密码（明文）
     * @return 重置成功返回 true
     * @throws com.smartcampus.common.core.exception.BusinessException 权限不足或密码不符合策略时抛出
     */
    boolean resetPasswordByAdmin(Long adminId, Long targetUserId, String newPassword);

    /**
     * 忘记密码重置（通过验证码）
     * 
     * @param username 用户名
     * @param code 验证码
     * @param newPassword 新密码（明文）
     * @return 重置成功返回 true
     * @throws com.smartcampus.common.core.exception.BusinessException 验证码错误或密码不符合策略时抛出
     */
    boolean resetPasswordByCode(String username, String code, String newPassword);

    /**
     * 生成随机密码（用于管理员重置时生成初始密码）
     *
     * @return 符合密码策略的随机密码
     */
    String generateRandomPassword();

    /**
     * 批量重置密码（管理员批量操作）
     *
     * @param adminId 管理员ID
     * @param userIds 用户ID列表
     * @param newPassword 新密码（如果为null，则生成随机密码）
     * @return 成功重置的用户数量
     */
    int batchResetPassword(Long adminId, java.util.List<Long> userIds, String newPassword);
}
