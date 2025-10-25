package com.smartcampus.integration.education.service;

import com.smartcampus.integration.education.dto.VocationalCertDTO;

import java.util.List;

/**
 * 1+X证书平台对接服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
public interface VocationalCertService {
    
    /**
     * 申请证书
     *
     * @param certDTO 证书申请信息
     * @return 证书编号
     */
    String applyCertificate(VocationalCertDTO certDTO);
    
    /**
     * 查询证书
     *
     * @param certNo 证书编号
     * @return 证书信息
     */
    VocationalCertDTO queryCertificate(String certNo);
    
    /**
     * 验证证书
     *
     * @param certNo        证书编号
     * @param studentIdCard 学生身份证号
     * @return 是否验证通过
     */
    boolean verifyCertificate(String certNo, String studentIdCard);
    
    /**
     * 撤销证书
     *
     * @param certNo 证书编号
     * @param reason 撤销原因
     */
    void revokeCertificate(String certNo, String reason);
    
    /**
     * 批量申请证书
     *
     * @param certList 证书申请列表
     * @return 证书编号列表
     */
    List<String> batchApply(List<VocationalCertDTO> certList);
}
