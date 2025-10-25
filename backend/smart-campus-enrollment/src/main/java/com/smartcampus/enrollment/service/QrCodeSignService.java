package com.smartcampus.enrollment.service;

/**
 * 二维码签到服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
public interface QrCodeSignService {

    /**
     * 生成签到二维码
     *
     * @param deptCode 部门代码
     * @param operatorId 操作员ID
     * @param validMinutes 有效期（分钟）
     * @return 二维码内容（加密字符串）
     */
    String generateSignQrCode(String deptCode, Long operatorId, Integer validMinutes);

    /**
     * 扫码签到
     *
     * @param qrCode 二维码内容
     * @param studentId 学生ID
     */
    void signByQrCode(String qrCode, Long studentId);

    /**
     * 验证二维码
     *
     * @param qrCode 二维码内容
     * @return 是否有效
     */
    boolean validateQrCode(String qrCode);

    /**
     * 解析二维码
     *
     * @param qrCode 二维码内容
     * @return 部门代码
     */
    String parseDeptCode(String qrCode);
}
