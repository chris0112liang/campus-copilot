package com.smartcampus.feedback.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.feedback.config.FeedbackTestConfig;
import com.smartcampus.feedback.dto.SupervisionReportSubmitDTO;
import com.smartcampus.feedback.entity.SupervisionReport;
import com.smartcampus.feedback.mapper.SupervisionReportMapper;
import com.smartcampus.feedback.vo.SupervisionReportVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.*;

/**
 * 纪检举报Service测试类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@SpringBootTest
@Import(FeedbackTestConfig.class)
@ActiveProfiles("test")
@Sql(scripts = "classpath:sql/schema-h2.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@DisplayName("纪检举报Service测试")
class SupervisionReportServiceTest {

    @Autowired
    private SupervisionReportService supervisionReportService;

    @Autowired
    private SupervisionReportMapper supervisionReportMapper;

    @Autowired
    private EncryptionService encryptionService;

    @Test
    @DisplayName("提交纪检举报 - 成功（内容加密）")
    void testSubmit_Success() {
        // Given
        SupervisionReportSubmitDTO dto = new SupervisionReportSubmitDTO();
        dto.setContent("这是敏感举报内容，需要加密存储");
        dto.setCategory("违纪");
        dto.setEvidenceUrls("http://example.com/evidence1.pdf,http://example.com/evidence2.pdf");
        dto.setIsAnonymous(true);

        // When
        String queryCode = supervisionReportService.submit(dto, "127.0.0.1");

        // Then
        assertThat(queryCode)
                .isNotNull()
                .startsWith("SR")
                .hasSize(16);

        // 使用queryCode精确查询
        SupervisionReport saved = supervisionReportMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SupervisionReport>()
                        .eq(SupervisionReport::getQueryCode, queryCode)
        );
        assertThat(saved).isNotNull();
        assertThat(saved.getContentEncrypted()).isNotNull();
        assertThat(saved.getContentEncrypted()).isNotEqualTo("这是敏感举报内容，需要加密存储");
        assertThat(saved.getIsAnonymous()).isTrue();
        
        // 验证可以解密
        String decrypted = encryptionService.decrypt(saved.getContentEncrypted());
        assertThat(decrypted).isEqualTo("这是敏感举报内容，需要加密存储");
    }

    @Test
    @DisplayName("根据查询码查询 - 成功（内容解密）")
    void testQueryByCode_Success() {
        // Given
        SupervisionReportSubmitDTO dto = new SupervisionReportSubmitDTO();
        dto.setContent("测试举报内容");
        dto.setCategory("违法");
        dto.setIsAnonymous(true);
        String queryCode = supervisionReportService.submit(dto, "127.0.0.1");

        // When
        SupervisionReportVO vo = supervisionReportService.queryByCode(queryCode);

        // Then
        assertThat(vo).isNotNull();
        assertThat(vo.getContent()).isEqualTo("测试举报内容");
        assertThat(vo.getCategory()).isEqualTo("违法");
        assertThat(vo.getStatus()).isEqualTo("待处理");
    }

    @Test
    @DisplayName("根据查询码查询 - 查询码不存在")
    void testQueryByCode_NotFound() {
        // When & Then
        assertThatThrownBy(() -> supervisionReportService.queryByCode("SR_INVALID_CODE"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("查询码不存在");
    }

    @Test
    @DisplayName("分页查询 - 按类别过滤")
    void testPage_FilterByCategory() {
        // Given
        SupervisionReportSubmitDTO dto1 = new SupervisionReportSubmitDTO();
        dto1.setContent("违纪内容");
        dto1.setCategory("违纪");
        dto1.setIsAnonymous(true);
        supervisionReportService.submit(dto1, "127.0.0.1");

        SupervisionReportSubmitDTO dto2 = new SupervisionReportSubmitDTO();
        dto2.setContent("违法内容");
        dto2.setCategory("违法");
        dto2.setIsAnonymous(true);
        supervisionReportService.submit(dto2, "127.0.0.1");

        // When
        Page<SupervisionReport> page = new Page<>(1, 10);
        Page<SupervisionReportVO> result = supervisionReportService.page(page, null, "违纪");

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getRecords().get(0).getCategory()).isEqualTo("违纪");
    }

    @Test
    @DisplayName("分配监察人员 - 成功")
    void testAssign_Success() {
        // Given
        SupervisionReportSubmitDTO dto = new SupervisionReportSubmitDTO();
        dto.setContent("测试内容");
        dto.setCategory("违纪");
        dto.setIsAnonymous(true);
        supervisionReportService.submit(dto, "127.0.0.1");
        
        SupervisionReport report = supervisionReportMapper.selectList(null).get(0);

        // When
        supervisionReportService.assign(report.getId(), 200L);

        // Then
        SupervisionReport updated = supervisionReportMapper.selectById(report.getId());
        assertThat(updated.getAssignedSupervisorId()).isEqualTo(200L);
        assertThat(updated.getStatus()).isEqualTo("调查中");
    }

    @Test
    @DisplayName("关闭举报 - 成功")
    void testClose_Success() {
        // Given
        SupervisionReportSubmitDTO dto = new SupervisionReportSubmitDTO();
        dto.setContent("测试内容");
        dto.setCategory("违纪");
        dto.setIsAnonymous(true);
        supervisionReportService.submit(dto, "127.0.0.1");
        
        SupervisionReport report = supervisionReportMapper.selectList(null).get(0);

        // When
        supervisionReportService.close(report.getId(), 100L);

        // Then
        SupervisionReport updated = supervisionReportMapper.selectById(report.getId());
        assertThat(updated.getStatus()).isEqualTo("已关闭");
    }
}
