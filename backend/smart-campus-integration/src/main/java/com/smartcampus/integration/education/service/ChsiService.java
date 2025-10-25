package com.smartcampus.integration.education.service;

import com.smartcampus.integration.education.dto.ChsiStudentDTO;

/**
 * 学信网对接服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
public interface ChsiService {
    
    /**
     * 学籍注册
     *
     * @param student 学生信息
     * @return 学信网学籍ID
     */
    String registerStudent(ChsiStudentDTO student);
    
    /**
     * 更新学籍状态
     *
     * @param chsiStudentId 学信网学籍ID
     * @param newStatus     新状态（在读/休学/退学/毕业）
     */
    void updateStudentStatus(String chsiStudentId, String newStatus);
    
    /**
     * 查询学籍信息
     *
     * @param chsiStudentId 学信网学籍ID
     * @return 学生信息
     */
    ChsiStudentDTO queryStudentInfo(String chsiStudentId);
    
    /**
     * 上报毕业证书
     *
     * @param chsiStudentId 学信网学籍ID
     * @param certNo        毕业证书编号
     */
    void reportGraduationCertificate(String chsiStudentId, String certNo);
    
    /**
     * 验证HMAC签名
     *
     * @param requestData 请求数据
     * @param signature   签名
     * @return 是否验证通过
     */
    boolean verifySignature(String requestData, String signature);
}
