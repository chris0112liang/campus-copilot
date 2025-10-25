package com.smartcampus.card.service.impl;

import com.smartcampus.card.dto.ExportQueryDTO;
import com.smartcampus.card.entity.CardRecharge;
import com.smartcampus.card.entity.CardTransaction;
import com.smartcampus.card.mapper.CardMapper;
import com.smartcampus.card.mapper.CardRechargeMapper;
import com.smartcampus.card.mapper.CardTransactionMapper;
import com.smartcampus.card.vo.DailyReportVO;
import jakarta.mail.internet.MimeMessage;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mock.web.MockHttpServletResponse;

import jakarta.activation.DataHandler;
import jakarta.mail.Multipart;
import jakarta.mail.internet.MimeMultipart;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 报表导出服务测试类
 *
 * <p>测试目标：
 * <ul>
 *     <li>验证 Excel 与 PDF 导出内容正确生成</li>
 *     <li>验证日报表统计聚合逻辑的准确性</li>
 *     <li>验证邮件发送时自动生成并附加报表文件</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ReportExportServiceImpl 单元测试")
class ReportExportServiceImplTest {

    @Mock
    private CardTransactionMapper transactionMapper;

    @Mock
    private CardRechargeMapper rechargeMapper;

    @Mock
    private CardMapper cardMapper;

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private ReportExportServiceImpl reportExportService;

    private ExportQueryDTO queryDTO;
    private List<CardTransaction> transactions;
    private List<CardRecharge> recharges;

    @BeforeEach
    public void setUp() {
        queryDTO = new ExportQueryDTO();
        queryDTO.setStartDate(LocalDate.now().minusDays(1));
        queryDTO.setEndDate(LocalDate.now());
        queryDTO.setExportFormat("EXCEL");

        transactions = List.of(
                buildTransaction(1L, "CONSUME", new BigDecimal("32.50"), LocalDateTime.now().minusHours(2)),
                buildTransaction(2L, "CONSUME", new BigDecimal("18.20"), LocalDateTime.now().minusHours(1)),
                buildTransaction(3L, "REFUND", new BigDecimal("5.00"), LocalDateTime.now().minusMinutes(30))
        );

        recharges = List.of(
                buildRecharge(1L, new BigDecimal("100.00"), "ONLINE"),
                buildRecharge(2L, new BigDecimal("80.00"), "COUNTER")
        );
    }

    @Test
    @DisplayName("交易明细导出为 Excel 时应生成包含数据行的工作簿")
    void shouldExportTransactionDetailsAsExcel() throws Exception {
        // Given
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(transactionMapper.selectList(any())).thenReturn(transactions);

        // When
        reportExportService.exportTransactionDetails(queryDTO, response);

        // Then
        byte[] bytes = response.getContentAsByteArray();
        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet sheet = workbook.getSheetAt(0);
            Row header = sheet.getRow(0);
            Row firstDataRow = sheet.getRow(1);

            assertThat(header).isNotNull();
            assertThat(firstDataRow).isNotNull();
            assertThat(firstDataRow.getCell(1).getStringCellValue()).isEqualTo("CARD-00001");
        }
        assertThat(response.getHeader("Content-Type")).contains("spreadsheetml");
        verify(transactionMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("交易明细导出为 PDF 时应生成合法 PDF 文件")
    void shouldExportTransactionDetailsAsPdf() throws Exception {
        // Given
        MockHttpServletResponse response = new MockHttpServletResponse();
        queryDTO.setExportFormat("PDF");
        when(transactionMapper.selectList(any())).thenReturn(transactions);

        // When
        reportExportService.exportTransactionDetails(queryDTO, response);

        // Then
        byte[] bytes = response.getContentAsByteArray();
        String head = new String(bytes, 0, 4, StandardCharsets.US_ASCII);
        assertThat(head).isEqualTo("%PDF");
        assertThat(bytes.length).isGreaterThan(100);
    }

    @Test
    @DisplayName("生成日报表时应正确统计充值与消费金额")
    void shouldGenerateDailyReportWithAggregatedAmounts() {
        // Given
        LocalDate date = LocalDate.now();
        when(cardMapper.selectCount(any())).thenReturn(10L);
        when(rechargeMapper.selectList(any())).thenReturn(recharges);
        when(transactionMapper.selectList(any())).thenReturn(transactions);

        // When
        DailyReportVO report = reportExportService.generateDailyReport(date);

        // Then
        assertThat(report.getReportDate()).isEqualTo(date);
        assertThat(report.getRechargeAmount()).isEqualByComparingTo("180.00");
        assertThat(report.getConsumeAmount()).isEqualByComparingTo("50.70");
        assertThat(report.getRefundAmount()).isEqualByComparingTo("5.00");
        assertThat(report.getAvgConsumeAmount()).isEqualByComparingTo("25.35");
    }

    @Test
    @DisplayName("发送邮件报表时应自动生成日报表附件")
    void shouldSendEmailReportWithAttachment() throws Exception {
        // Given
        JavaMailSenderImpl helperSender = new JavaMailSenderImpl();
        MimeMessage mimeMessage = helperSender.createMimeMessage();

        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(cardMapper.selectCount(any())).thenReturn(5L);
        when(rechargeMapper.selectList(any())).thenReturn(recharges);
        when(transactionMapper.selectList(any())).thenReturn(transactions);

        ArgumentCaptor<MimeMessage> messageCaptor = ArgumentCaptor.forClass(MimeMessage.class);
        doNothing().when(mailSender).send(messageCaptor.capture());

        // When
        boolean result = reportExportService.sendReportByEmail("DAILY", "ops@example.com");

        // Then
        assertTrue(result);
        MimeMessage sendOut = messageCaptor.getValue();
        assertThat(sendOut.getContent()).isInstanceOf(Multipart.class);
        MimeMultipart multipart = (MimeMultipart) sendOut.getContent();
        assertThat(multipart.getCount()).isGreaterThanOrEqualTo(2);

        DataHandler attachmentHandler = multipart.getBodyPart(1).getDataHandler();
        assertThat(attachmentHandler.getName()).contains("日报表");
    }

    private CardTransaction buildTransaction(Long id, String type, BigDecimal amount, LocalDateTime time) {
        CardTransaction transaction = new CardTransaction();
        transaction.setId(id);
        transaction.setTransactionNo("TXN-" + id);
        transaction.setCardId(id);
        transaction.setCardNumber(String.format("CARD-%05d", id));
        transaction.setUserId(id);
        transaction.setTransactionType(type);
        transaction.setAmount(amount);
        transaction.setBalanceBefore(new BigDecimal("100.00"));
        transaction.setBalanceAfter(new BigDecimal("80.00"));
        transaction.setStatus("SUCCESS");
        transaction.setTransactionTime(time);
        transaction.setMerchantName("食堂一部");
        transaction.setBusinessType("CANTEEN");
        transaction.setPaymentMethod("CARD");
        return transaction;
    }

    private CardRecharge buildRecharge(Long id, BigDecimal amount, String channel) {
        CardRecharge recharge = new CardRecharge();
        recharge.setId(id);
        recharge.setCardId(id);
        recharge.setCardNumber(String.format("CARD-%05d", id));
        recharge.setAmount(amount);
        recharge.setStatus("SUCCESS");
        recharge.setChannel(channel);
        recharge.setActualAmount(amount);
        recharge.setRechargeTime(LocalDateTime.now().minusHours(id.intValue()));
        return recharge;
    }
}

