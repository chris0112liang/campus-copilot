package com.smartcampus.integration.education.service;

import com.smartcampus.integration.BaseTest;
import com.smartcampus.integration.education.dto.VocationalCertDTO;
import com.smartcampus.integration.education.service.impl.VocationalCertServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

/**
 * 1+X证书平台对接服务测试
 *
 * @author BaSui
 * @date 2025-10-18
 */
@DisplayName("1+X证书平台对接服务测试")
class VocationalCertServiceTest extends BaseTest {
    
    private VocationalCertServiceImpl vocationalCertService;
    
    private VocationalCertDTO testCert;
    
    @BeforeEach
    public void setUp() {
        super.setUp();
        vocationalCertService = new VocationalCertServiceImpl();
        // 初始化测试数据
        testCert = VocationalCertDTO.builder()
                .studentId(1001L)
                .studentName("王五")
                .studentNo("2025002")
                .idCard("110101200101012345")
                .certificateName("Web前端开发职业技能等级证书")
                .certificateCode("WEB_FRONTEND_001")
                .certificateLevel("中级")
                .skillField("Web前端开发")
                .examDate(LocalDate.of(2025, 1, 15))
                .score(85.0)
                .passed(true)
                .examOrganization("工业和信息化部教育与考试中心")
                .trainingOrganization("某某培训机构")
                .trainingHours(120)
                .phone("13900139000")
                .remark("表现优秀")
                .build();
    }
    
    @Test
    @DisplayName("证书申请成功")
    void testApplyCertificate_Success() {
        // Given: 准备证书申请数据
        
        // When: 申请证书
        String certNo = vocationalCertService.applyCertificate(testCert);

        // Then: 验证申请成功（Mock模式返回MOCK_开头）
        assertThat(certNo).isNotNull();
        assertThat(certNo).startsWith("MOCK_");
    }
    
    @Test
    @DisplayName("证书查询成功")
    void testQueryCertificate_Success() {
        // Given: 先申请证书获取编号
        String certNo = vocationalCertService.applyCertificate(testCert);
        
        // When: 查询证书
        VocationalCertDTO cert = vocationalCertService.queryCertificate(certNo);
        
        // Then: 验证查询成功
        assertThat(cert).isNotNull();
        assertThat(cert.getCertificateName()).contains("Web前端开发");
    }
    
    @Test
    @DisplayName("证书验证通过")
    void testVerifyCertificate_Valid() {
        // Given: 先申请证书获取编号
        String certNo = vocationalCertService.applyCertificate(testCert);
        String idCard = "110101200101012345";
        
        // When: 验证证书
        boolean isValid = vocationalCertService.verifyCertificate(certNo, idCard);
        
        // Then: 验证通过
        assertThat(isValid).isTrue();
    }
    
    @Test
    @DisplayName("证书撤销成功")
    void testRevokeCertificate_Success() {
        // Given: 先申请证书获取编号
        String certNo = vocationalCertService.applyCertificate(testCert);
        String reason = "学生作弊";
        
        // When: 撤销证书
        vocationalCertService.revokeCertificate(certNo, reason);
        
        // Then: 验证撤销成功（无异常）
        assertThat(certNo).isNotNull();
    }
    
    @Test
    @DisplayName("批量申请证书")
    void testBatchApply_Success() {
        // Given: 准备批量证书数据
        // List<VocationalCertDTO> certList = Arrays.asList(testCert);
        
        // When: 批量申请证书
        var certList = java.util.Arrays.asList(testCert);
        var certNos = vocationalCertService.batchApply(certList);
        
        // Then: 验证批量申请成功
        assertThat(certNos).hasSize(1);
    }
    
    @Test
    @DisplayName("Mock模式返回")
    void testMockMode_Success() {
        // Given: 启用Mock模式
        
        // When: 申请证书
        String certNo = vocationalCertService.applyCertificate(testCert);
        
        // Then: 返回Mock数据
        assertThat(certNo).startsWith("MOCK_");
    }
}
