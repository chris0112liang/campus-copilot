package com.smartcampus.club.service;

import com.smartcampus.club.dto.CertificateDTO;

/**
 * 证书生成服务接口
 *
 * @author BaSui
 * @date 2025-10-20
 * @description 第二课堂证书生成服务
 */
public interface CertificateService {

    /**
     * 生成第二课堂成绩单证书
     *
     * @param studentId 学生ID
     * @param totalCredit 总学分
     * @param requiredCredit 要求学分
     * @return 证书信息（包含证书编号、PDF路径等）
     */
    CertificateDTO generateSecondClassCertificate(Long studentId, Integer totalCredit, Integer requiredCredit);

    /**
     * 获取证书PDF文件路径
     *
     * @param certificateNo 证书编号
     * @return PDF文件路径
     */
    String getCertificatePdfPath(String certificateNo);

    /**
     * 验证证书真伪
     *
     * @param certificateNo 证书编号
     * @return 是否有效
     */
    boolean verifyCertificate(String certificateNo);
}
