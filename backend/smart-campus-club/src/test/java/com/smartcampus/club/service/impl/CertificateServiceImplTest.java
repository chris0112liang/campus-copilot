package com.smartcampus.club.service.impl;

import com.smartcampus.club.dto.CertificateDTO;
import com.smartcampus.club.entity.Certificate;
import com.smartcampus.club.mapper.CertificateMapper;
import com.smartcampus.club.service.PdfCertificateGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;

/**
 * 证书生成服务测试类 - TDD测试驱动开发
 *
 * @author BaSui
 * @date 2025-10-20
 * @description 证书生成服务测试用例（先写测试，再写实现）
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("证书生成服务测试 - TDD")
class CertificateServiceImplTest  {

    @Mock
    private CertificateMapper certificateMapper;
    
    @Mock
    private PdfCertificateGenerator pdfGenerator;

    @InjectMocks
    private CertificateServiceImpl certificateService;

    private Certificate certificate;

    @BeforeEach
    public void setUp() {
        // Mock PDF生成服务（使用lenient避免UnnecessaryStubbingException）
        lenient().when(pdfGenerator.generatePdf(any(Certificate.class)))
                .thenReturn("/certificates/202510/CERT-20251023-12345678.pdf");
        
        certificate = new Certificate();
        certificate.setId(1L);
        certificate.setCertificateNo("CERT-20250120-ABC12345");
        certificate.setCertificateType(1);
        certificate.setStudentId(1001L);
        certificate.setStudentName("张三");
        certificate.setStudentNo("2021001");
        certificate.setTotalCredit(12);
        certificate.setRequiredCredit(10);
        certificate.setPdfFilePath("/certificates/202501/CERT-20250120-ABC12345.pdf");
        certificate.setStatus(1);
    }

    @Test
    @DisplayName("生成第二课堂证书 - 成功")
    void generateSecondClassCertificate_Success() {
        // Given
        given(certificateMapper.selectByStudentIdAndType(1001L, 1)).willReturn(null);
        given(certificateMapper.insert(any(Certificate.class))).willReturn(1);

        // When
        CertificateDTO result = certificateService.generateSecondClassCertificate(1001L, 12, 10);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCertificateNo()).isNotNull();
        assertThat(result.getCertificateNo()).startsWith("CERT-");
        assertThat(result.getStudentId()).isEqualTo(1001L);
        assertThat(result.getTotalCredit()).isEqualTo(12);
        assertThat(result.getRequiredCredit()).isEqualTo(10);
        assertThat(result.getStatus()).isEqualTo(1);
        assertThat(result.getPdfFilePath()).isNotNull();
        assertThat(result.getPdfFilePath()).contains("/certificates/");

        verify(certificateMapper).insert(any(Certificate.class));
    }

    @Test
    @DisplayName("生成第二课堂证书 - 学分不足")
    void generateSecondClassCertificate_InsufficientCredit() {
        // Given & When & Then
        assertThatThrownBy(() -> certificateService.generateSecondClassCertificate(1001L, 5, 10))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("学分不足，无法生成证书");
    }

    @Test
    @DisplayName("生成第二课堂证书 - 学生ID为空")
    void generateSecondClassCertificate_NullStudentId() {
        // Given & When & Then
        assertThatThrownBy(() -> certificateService.generateSecondClassCertificate(null, 12, 10))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("学生ID不能为空");
    }

    @Test
    @DisplayName("生成第二课堂证书 - 学生ID为负数")
    void generateSecondClassCertificate_NegativeStudentId() {
        // Given & When & Then
        assertThatThrownBy(() -> certificateService.generateSecondClassCertificate(-1L, 12, 10))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("学生ID不能为空");
    }

    @Test
    @DisplayName("生成第二课堂证书 - 总学分为空")
    void generateSecondClassCertificate_NullTotalCredit() {
        // Given & When & Then
        assertThatThrownBy(() -> certificateService.generateSecondClassCertificate(1001L, null, 10))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("总学分不能为空或负数");
    }

    @Test
    @DisplayName("生成第二课堂证书 - 总学分为负数")
    void generateSecondClassCertificate_NegativeTotalCredit() {
        // Given & When & Then
        assertThatThrownBy(() -> certificateService.generateSecondClassCertificate(1001L, -5, 10))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("总学分不能为空或负数");
    }

    @Test
    @DisplayName("生成第二课堂证书 - 要求学分为空")
    void generateSecondClassCertificate_NullRequiredCredit() {
        // Given & When & Then
        assertThatThrownBy(() -> certificateService.generateSecondClassCertificate(1001L, 12, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("要求学分不能为空或非正数");
    }

    @Test
    @DisplayName("生成第二课堂证书 - 要求学分为零")
    void generateSecondClassCertificate_ZeroRequiredCredit() {
        // Given & When & Then
        assertThatThrownBy(() -> certificateService.generateSecondClassCertificate(1001L, 12, 0))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("要求学分不能为空或非正数");
    }

    @Test
    @DisplayName("生成第二课堂证书 - 已经生成过证书")
    void generateSecondClassCertificate_AlreadyGenerated() {
        // Given
        given(certificateMapper.selectByStudentIdAndType(1001L, 1)).willReturn(certificate);

        // When & Then
        assertThatThrownBy(() -> certificateService.generateSecondClassCertificate(1001L, 12, 10))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("该学生已经生成过证书");
    }

    @Test
    @DisplayName("生成第二课堂证书 - 恰好达标（边界条件）")
    void generateSecondClassCertificate_ExactlyQualified() {
        // Given
        given(certificateMapper.selectByStudentIdAndType(1001L, 1)).willReturn(null);
        given(certificateMapper.insert(any(Certificate.class))).willReturn(1);

        // When
        CertificateDTO result = certificateService.generateSecondClassCertificate(1001L, 10, 10);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalCredit()).isEqualTo(10);
        assertThat(result.getRequiredCredit()).isEqualTo(10);
        verify(certificateMapper).insert(any(Certificate.class));
    }

    @Test
    @DisplayName("获取证书PDF路径 - 成功")
    void getCertificatePdfPath_Success() {
        // Given
        given(certificateMapper.selectByCertificateNo("CERT-20250120-ABC12345")).willReturn(certificate);

        // When
        String pdfPath = certificateService.getCertificatePdfPath("CERT-20250120-ABC12345");

        // Then
        assertThat(pdfPath).isNotNull();
        assertThat(pdfPath).isEqualTo("/certificates/202501/CERT-20250120-ABC12345.pdf");
    }

    @Test
    @DisplayName("获取证书PDF路径 - 证书不存在")
    void getCertificatePdfPath_NotFound() {
        // Given
        given(certificateMapper.selectByCertificateNo("CERT-20250120-NOTFOUND")).willReturn(null);

        // When & Then
        assertThatThrownBy(() -> certificateService.getCertificatePdfPath("CERT-20250120-NOTFOUND"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("证书不存在");
    }

    @Test
    @DisplayName("获取证书PDF路径 - 证书编号为空")
    void getCertificatePdfPath_EmptyCertificateNo() {
        // Given & When & Then
        assertThatThrownBy(() -> certificateService.getCertificatePdfPath(""))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("证书编号不能为空");
    }

    @Test
    @DisplayName("获取证书PDF路径 - 证书编号为null")
    void getCertificatePdfPath_NullCertificateNo() {
        // Given & When & Then
        assertThatThrownBy(() -> certificateService.getCertificatePdfPath(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("证书编号不能为空");
    }

    @Test
    @DisplayName("验证证书真伪 - 有效证书")
    void verifyCertificate_Valid() {
        // Given
        given(certificateMapper.selectByCertificateNo("CERT-20250120-ABC12345")).willReturn(certificate);

        // When
        boolean isValid = certificateService.verifyCertificate("CERT-20250120-ABC12345");

        // Then
        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("验证证书真伪 - 证书不存在")
    void verifyCertificate_NotFound() {
        // Given
        given(certificateMapper.selectByCertificateNo("CERT-20250120-NOTFOUND")).willReturn(null);

        // When
        boolean isValid = certificateService.verifyCertificate("CERT-20250120-NOTFOUND");

        // Then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("验证证书真伪 - 证书已作废")
    void verifyCertificate_Revoked() {
        // Given
        certificate.setStatus(2); // 2-已作废
        given(certificateMapper.selectByCertificateNo("CERT-20250120-ABC12345")).willReturn(certificate);

        // When
        boolean isValid = certificateService.verifyCertificate("CERT-20250120-ABC12345");

        // Then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("验证证书真伪 - 证书编号为空")
    void verifyCertificate_EmptyCertificateNo() {
        // When
        boolean isValid = certificateService.verifyCertificate("");

        // Then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("验证证书真伪 - 证书编号为null")
    void verifyCertificate_NullCertificateNo() {
        // When
        boolean isValid = certificateService.verifyCertificate(null);

        // Then
        assertThat(isValid).isFalse();
    }
}
