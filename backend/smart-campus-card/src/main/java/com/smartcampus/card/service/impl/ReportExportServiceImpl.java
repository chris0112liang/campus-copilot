
package com.smartcampus.card.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.smartcampus.card.dto.ExportQueryDTO;
import com.smartcampus.card.entity.Card;
import com.smartcampus.card.entity.CardRecharge;
import com.smartcampus.card.entity.CardTransaction;
import com.smartcampus.card.mapper.CardMapper;
import com.smartcampus.card.mapper.CardRechargeMapper;
import com.smartcampus.card.mapper.CardTransactionMapper;
import com.smartcampus.card.service.ReportExportService;
import com.smartcampus.card.vo.DailyReportVO;
import com.smartcampus.card.vo.MonthlyReportVO;
import com.smartcampus.card.vo.TransactionDetailVO;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.activation.DataSource;
import jakarta.mail.util.ByteArrayDataSource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;

/**
 * 报表导出服务实现
 *
 * <p>Excel 导出使用 Apache POI，PDF 导出使用 iText7。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportExportServiceImpl implements ReportExportService {

    private final CardTransactionMapper transactionMapper;
    private final CardRechargeMapper rechargeMapper;
    private final CardMapper cardMapper;
    private final JavaMailSender mailSender;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String EXCEL_CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private static final String PDF_CONTENT_TYPE = "application/pdf";

    private enum ReportFormat {
        EXCEL, PDF;

        static ReportFormat of(String value) {
            if ("PDF".equalsIgnoreCase(value)) {
                return PDF;
            }
            return EXCEL;
        }
    }
    @Override
    public void exportTransactionDetails(ExportQueryDTO queryDTO, HttpServletResponse response) {
        List<TransactionDetailVO> details = getTransactionDetails(queryDTO);
        if (details.isEmpty()) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "未找到符合条件的交易明细");
        }
        ReportFormat format = ReportFormat.of(queryDTO.getExportFormat());
        String fileName = buildFileName("交易明细报表", LocalDate.now());
        try {
            if (format == ReportFormat.PDF) {
                writeTransactionPdf(details, response, fileName);
            } else {
                try (Workbook workbook = buildTransactionWorkbook(details)) {
                    writeWorkbook(workbook, response, fileName);
                }
            }
        } catch (IOException ex) {
            log.error("交易明细导出失败", ex);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "交易明细导出失败");
        }
    }

    @Override
    public void exportDailyReport(LocalDate date, Long merchantId, HttpServletResponse response) {
        DailyReportVO report = generateDailyReport(date);
        try (Workbook workbook = buildDailyReportWorkbook(report)) {
            writeWorkbook(workbook, response, buildFileName("日报表", date));
        } catch (IOException ex) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "日报表导出失败");
        }
    }

    @Override
    public void exportMonthlyReport(int year, int month, HttpServletResponse response) {
        MonthlyReportVO report = generateMonthlyReport(year, month);
        try (Workbook workbook = buildMonthlyReportWorkbook(report)) {
            writeWorkbook(workbook, response, buildFileName("月度报表", report.getEndDate()));
        } catch (IOException ex) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "月报表导出失败");
        }
    }

    @Override
    public void exportUserConsumptionSummary(Long userId, LocalDate startDate,
                                             LocalDate endDate, HttpServletResponse response) {
        List<TransactionDetailVO> details = extractUserTransactions(userId, startDate, endDate);
        if (details.isEmpty()) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "无消费记录");
        }
        try (Workbook workbook = buildTransactionWorkbook(details)) {
            writeWorkbook(workbook, response, buildFileName("用户消费汇总", endDate));
        } catch (IOException ex) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "用户消费汇总导出失败");
        }
    }

    @Override
    public void exportMerchantSettlement(Long merchantId, LocalDate startDate,
                                         LocalDate endDate, HttpServletResponse response) {
        List<TransactionDetailVO> details = extractMerchantTransactions(merchantId, startDate, endDate);
        try (Workbook workbook = buildTransactionWorkbook(details)) {
            writeWorkbook(workbook, response, buildFileName("商户结算报表", endDate));
        } catch (IOException ex) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "商户结算报表导出失败");
        }
    }
    @Override
    public DailyReportVO generateDailyReport(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);

        List<CardRecharge> recharges = listRechargesBetween(start, end);
        List<CardTransaction> transactions = listTransactionsBetween(start, end);

        DailyReportVO report = new DailyReportVO();
        report.setReportDate(date);
        report.setGenerateTime(LocalDate.now());
        report.setRechargeCount(recharges.size());
        report.setRechargeAmount(sumAmount(recharges, CardRecharge::getAmount));
        report.setConsumeCount(countByType(transactions, "CONSUME"));
        report.setConsumeAmount(sumByType(transactions, "CONSUME"));
        report.setRefundCount(countByType(transactions, "REFUND"));
        report.setRefundAmount(sumByType(transactions, "REFUND"));
        report.setAvgRechargeAmount(average(report.getRechargeAmount(), report.getRechargeCount()));
        report.setAvgConsumeAmount(average(report.getConsumeAmount(), report.getConsumeCount()));
        report.setMaxRechargeAmount(maxAmount(recharges, CardRecharge::getAmount));
        report.setMaxConsumeAmount(maxAmount(transactions.stream()
                .filter(tx -> "CONSUME".equals(tx.getTransactionType()))
                .map(CardTransaction::getAmount)
                .collect(Collectors.toList())));
        report.setOnlineRechargeAmount(sumRechargesByChannel(recharges, "ONLINE"));
        report.setCashRechargeAmount(sumRechargesByChannel(recharges, "COUNTER"));
        report.setCanteenAmount(sumTransactionsByMerchant(transactions, "CANTEEN"));
        report.setStoreAmount(sumTransactionsByMerchant(transactions, "STORE"));
        report.setPrintAmount(sumTransactionsByMerchant(transactions, "PRINT"));
        report.setOtherAmount(report.getConsumeAmount()
                .subtract(report.getCanteenAmount())
                .subtract(report.getStoreAmount())
                .subtract(report.getPrintAmount())
                .max(BigDecimal.ZERO));
        report.setMerchantRanking(buildMerchantRanking(transactions));
        report.setHourlyConsume(buildHourlyConsume(transactions));
        report.setTotalBalance(sumAllCardBalance());
        report.setActiveCards(Math.toIntExact(Optional.ofNullable(
                cardMapper.selectCount(Wrappers.lambdaQuery(Card.class).eq(Card::getStatus, "NORMAL")))
                .orElse(0L)));
        report.setAnomalyCount(0);
        report.setAccessCount(0);
        return report;
    }

    @Override
    public MonthlyReportVO generateMonthlyReport(int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<CardRecharge> recharges = listRechargesBetween(startDate.atStartOfDay(), endDate.atTime(LocalTime.MAX));
        List<CardTransaction> transactions = listTransactionsBetween(startDate.atStartOfDay(), endDate.atTime(LocalTime.MAX));

        MonthlyReportVO report = new MonthlyReportVO();
        report.setReportMonth(yearMonth.toString());
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setGenerateTime(LocalDate.now());
        report.setTotalRechargeCount(recharges.size());
        report.setTotalRechargeAmount(sumAmount(recharges, CardRecharge::getAmount));
        report.setTotalConsumeCount(countByType(transactions, "CONSUME"));
        report.setTotalConsumeAmount(sumByType(transactions, "CONSUME"));
        report.setTotalRefundCount(countByType(transactions, "REFUND"));
        report.setTotalRefundAmount(sumByType(transactions, "REFUND"));
        report.setAvgRechargePerCard(average(report.getTotalRechargeAmount(), report.getTotalRechargeCount()));
        report.setAvgConsumePerCard(average(report.getTotalConsumeAmount(), report.getTotalConsumeCount()));
        report.setMerchantTypeStatistics(transactions.stream()
                .collect(Collectors.groupingBy(tx -> tx.getBusinessType() != null ? tx.getBusinessType() : "UNKNOWN",
                        Collectors.reducing(BigDecimal.ZERO, CardTransaction::getAmount, BigDecimal::add))));
        report.setPaymentMethodStatistics(recharges.stream()
                .collect(Collectors.groupingBy(CardRecharge::getChannel,
                        Collectors.reducing(BigDecimal.ZERO, CardRecharge::getAmount, BigDecimal::add))));
        report.setRechargeTrend(buildTrend(startDate, endDate, recharges));
        report.setConsumeTrend(buildTrend(startDate, endDate, transactions));
        report.setRechargeTop10(buildRanking(transactions, "RECHARGE"));
        report.setConsumeTop10(buildRanking(transactions, "CONSUME"));

        MonthlyReportVO.AnomalyStatistics anomalyStatistics = new MonthlyReportVO.AnomalyStatistics();
        anomalyStatistics.setTotalCount(0);
        anomalyStatistics.setResolvedCount(0);
        anomalyStatistics.setRiskCardCount(0);
        report.setAnomalyStatistics(anomalyStatistics);
        return report;
    }
    @Override
    public List<TransactionDetailVO> getTransactionDetails(ExportQueryDTO queryDTO) {
        LambdaQueryWrapper<CardTransaction> wrapper = Wrappers.lambdaQuery();
        if (queryDTO.getStartDate() != null && queryDTO.getEndDate() != null) {
            wrapper.between(CardTransaction::getTransactionTime,
                    queryDTO.getStartDate().atStartOfDay(),
                    queryDTO.getEndDate().atTime(LocalTime.MAX));
        }
        if (CollectionUtils.isNotEmpty(queryDTO.getCardIds())) {
            wrapper.in(CardTransaction::getCardId, queryDTO.getCardIds());
        }
        if (CollectionUtils.isNotEmpty(queryDTO.getCardNumbers())) {
            wrapper.in(CardTransaction::getCardNumber, queryDTO.getCardNumbers());
        }
        if (CollectionUtils.isNotEmpty(queryDTO.getUserIds())) {
            wrapper.in(CardTransaction::getUserId, queryDTO.getUserIds());
        }
        if (StringUtils.isNotBlank(queryDTO.getTransactionType())) {
            wrapper.eq(CardTransaction::getTransactionType, queryDTO.getTransactionType());
        }
        if (queryDTO.getMerchantId() != null) {
            wrapper.eq(CardTransaction::getMerchantId, queryDTO.getMerchantId());
        }
        wrapper.orderByDesc(CardTransaction::getTransactionTime);

        return transactionMapper.selectList(wrapper).stream()
                .map(this::convertToDetailVO)
                .collect(Collectors.toList());
    }

    @Override
    public void exportRechargeStatistics(LocalDate startDate, LocalDate endDate, HttpServletResponse response) {
        List<CardRecharge> recharges = listRechargesBetween(startDate.atStartOfDay(), endDate.atTime(LocalTime.MAX));
        try (Workbook workbook = buildRechargeWorkbook(recharges)) {
            writeWorkbook(workbook, response, buildFileName("充值统计", endDate));
        } catch (IOException ex) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "充值统计导出失败");
        }
    }

    @Override
    public void exportConsumptionRanking(LocalDate startDate, LocalDate endDate,
                                         int topN, HttpServletResponse response) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);
        List<CardTransaction> transactions = listTransactionsBetween(start, end).stream()
                .filter(tx -> "CONSUME".equals(tx.getTransactionType()))
                .collect(Collectors.toList());

        Map<String, BigDecimal> ranking = transactions.stream()
                .collect(Collectors.groupingBy(CardTransaction::getCardNumber,
                        Collectors.reducing(BigDecimal.ZERO, CardTransaction::getAmount, BigDecimal::add)));

        List<Map.Entry<String, BigDecimal>> top = ranking.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(topN)
                .collect(Collectors.toList());

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("消费排行榜");
            createHeaderRow(sheet, new String[]{"排名", "卡号", "金额"});
            for (int i = 0; i < top.size(); i++) {
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(i + 1);
                row.createCell(1).setCellValue(top.get(i).getKey());
                row.createCell(2).setCellValue(top.get(i).getValue().setScale(2, RoundingMode.HALF_UP).doubleValue());
            }
            autoSize(sheet, 3);
            writeWorkbook(workbook, response, buildFileName("消费排行榜", endDate));
        } catch (IOException ex) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "消费排行榜导出失败");
        }
    }

    @Override
    public void exportAbnormalTransactions(LocalDate startDate, LocalDate endDate, HttpServletResponse response) {
        ExportQueryDTO query = new ExportQueryDTO();
        query.setStartDate(startDate);
        query.setEndDate(endDate);
        query.setTransactionType("REFUND");
        List<TransactionDetailVO> details = getTransactionDetails(query);
        try (Workbook workbook = buildTransactionWorkbook(details)) {
            writeWorkbook(workbook, response, buildFileName("异常交易报表", endDate));
        } catch (IOException ex) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "异常交易报表导出失败");
        }
    }

    @Override
    public boolean sendReportByEmail(String type, String email) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setTo(email);
            helper.setSubject("一卡通" + type + "报表");
            helper.setText("您好，附件为最新的 " + type + " 报表，请及时查收。", false);

            DataSource attachment = buildReportAttachment(type);
            helper.addAttachment(attachment.getName(), attachment);

            mailSender.send(message);
            return true;
        } catch (Exception ex) {
            log.error("发送报表邮件失败 type={} email={}", type, email, ex);
            return false;
        }
    }

    @Override
    public void exportReconciliation(LocalDate startDate, LocalDate endDate, HttpServletResponse response) {
        List<CardTransaction> transactions = listTransactionsBetween(startDate.atStartOfDay(), endDate.atTime(LocalTime.MAX));
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("对账单");
            createHeaderRow(sheet, new String[]{"交易号", "卡号", "类型", "金额", "状态", "交易时间"});
            int rowIndex = 1;
            for (CardTransaction transaction : transactions) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(transaction.getTransactionNo() != null ? transaction.getTransactionNo() : "");
                row.createCell(1).setCellValue(transaction.getCardNumber() != null ? transaction.getCardNumber() : "");
                row.createCell(2).setCellValue(transaction.getTransactionType() != null ? transaction.getTransactionType() : "");
                row.createCell(3).setCellValue(toDouble(transaction.getAmount()));
                row.createCell(4).setCellValue(transaction.getStatus() != null ? transaction.getStatus() : "");
                row.createCell(5).setCellValue(formatDateTime(transaction.getTransactionTime()));
            }
            autoSize(sheet, 6);
            writeWorkbook(workbook, response, buildFileName("对账单", endDate));
        } catch (IOException ex) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "对账单导出失败");
        }
    }
    private Workbook buildTransactionWorkbook(List<TransactionDetailVO> details) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("交易明细");
        String[] headers = {"交易号", "卡号", "类型", "金额", "状态", "交易时间"};
        createHeaderRow(sheet, headers);
        int rowIndex = 1;
        for (TransactionDetailVO detail : details) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(detail.getTransactionNo() != null ? detail.getTransactionNo() : "");
            row.createCell(1).setCellValue(detail.getCardNumber() != null ? detail.getCardNumber() : "");
            row.createCell(2).setCellValue(detail.getTransactionType() != null ? detail.getTransactionType() : "");
            row.createCell(3).setCellValue(toDouble(detail.getAmount()));
            row.createCell(4).setCellValue(detail.getStatus() != null ? detail.getStatus() : "");
            row.createCell(5).setCellValue(formatDateTime(detail.getTransactionTime()));
        }
        autoSize(sheet, headers.length);
        return workbook;
    }

    private Workbook buildDailyReportWorkbook(DailyReportVO report) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("日报表");
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("报表日期", formatDate(report.getReportDate()));
        data.put("活跃卡片数", report.getActiveCards());
        data.put("充值笔数", report.getRechargeCount());
        data.put("充值金额", report.getRechargeAmount());
        data.put("消费笔数", report.getConsumeCount());
        data.put("消费金额", report.getConsumeAmount());
        data.put("退款金额", report.getRefundAmount());
        data.put("平均消费金额", report.getAvgConsumeAmount());
        data.put("最高消费金额", report.getMaxConsumeAmount());

        int rowIndex = 0;
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(entry.getKey());
            row.createCell(1).setCellValue(entry.getValue() == null ? "" : entry.getValue().toString());
        }
        autoSize(sheet, 2);
        return workbook;
    }

    private Workbook buildMonthlyReportWorkbook(MonthlyReportVO report) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("月报表");
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("统计周期", report.getReportMonth());
        data.put("充值金额", report.getTotalRechargeAmount());
        data.put("消费金额", report.getTotalConsumeAmount());
        data.put("退款金额", report.getTotalRefundAmount());
        data.put("平均每卡充值", report.getAvgRechargePerCard());
        data.put("平均每卡消费", report.getAvgConsumePerCard());

        int rowIndex = 0;
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(entry.getKey());
            row.createCell(1).setCellValue(entry.getValue() == null ? "" : entry.getValue().toString());
        }
        autoSize(sheet, 2);
        return workbook;
    }

    private Workbook buildRechargeWorkbook(List<CardRecharge> recharges) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("充值统计");
        String[] headers = {"充值单号", "卡号", "金额", "渠道", "状态", "充值时间"};
        createHeaderRow(sheet, headers);
        int rowIndex = 1;
        for (CardRecharge recharge : recharges) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(recharge.getRechargeNo() != null ? recharge.getRechargeNo() : "");
            row.createCell(1).setCellValue(recharge.getCardNumber() != null ? recharge.getCardNumber() : "");
            row.createCell(2).setCellValue(toDouble(recharge.getAmount()));
            row.createCell(3).setCellValue(recharge.getChannel() != null ? recharge.getChannel() : "");
            row.createCell(4).setCellValue(recharge.getStatus() != null ? recharge.getStatus() : "");
            row.createCell(5).setCellValue(formatDateTime(recharge.getRechargeTime()));
        }
        autoSize(sheet, headers.length);
        return workbook;
    }

    private void createHeaderRow(Sheet sheet, String[] headers) {
        Row header = sheet.createRow(0);
        CellStyle style = sheet.getWorkbook().createCellStyle();
        style.setWrapText(true);
        for (int i = 0; i < headers.length; i++) {
            header.createCell(i).setCellValue(headers[i]);
            header.getCell(i).setCellStyle(style);
        }
    }

    private void autoSize(Sheet sheet, int columnCount) {
        for (int i = 0; i < columnCount; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void writeTransactionPdf(List<TransactionDetailVO> details, HttpServletResponse response, String fileName)
            throws IOException {
        response.setContentType(PDF_CONTENT_TYPE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", buildDisposition(fileName, ".pdf"));

        try (PdfDocument pdf = new PdfDocument(new PdfWriter(response.getOutputStream()));
             Document document = new Document(pdf)) {
            float[] columnWidths = {120F, 120F, 80F, 80F, 100F, 140F};
            Table table = new Table(columnWidths).setTextAlignment(TextAlignment.CENTER);
            String[] headers = {"交易号", "卡号", "类型", "金额", "状态", "交易时间"};
            for (String header : headers) {
                table.addHeaderCell(new Cell().add(new Paragraph(header)));
            }
            for (TransactionDetailVO detail : details) {
                table.addCell(safeString(detail.getTransactionNo()));
                table.addCell(safeString(detail.getCardNumber()));
                table.addCell(safeString(detail.getTransactionType()));
                table.addCell(detail.getAmount() == null
                        ? "-"
                        : detail.getAmount().setScale(2, RoundingMode.HALF_UP).toString());
                table.addCell(safeString(detail.getStatus()));
                table.addCell(formatDateTime(detail.getTransactionTime()));
            }
            document.add(table);
        }
    }

    private void writeWorkbook(Workbook workbook, HttpServletResponse response, String fileName) throws IOException {
        response.setContentType(EXCEL_CONTENT_TYPE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", buildDisposition(fileName, ".xlsx"));
        workbook.write(response.getOutputStream());
    }

    private DataSource buildReportAttachment(String type) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        String prefix;
        switch (StringUtils.upperCase(type)) {
            case "DAILY":
                prefix = "日报表";
                try (Workbook workbook = buildDailyReportWorkbook(generateDailyReport(LocalDate.now()))) {
                    workbook.write(buffer);
                }
                break;
            case "MONTHLY":
                prefix = "月度报表";
                YearMonth current = YearMonth.now();
                try (Workbook workbook = buildMonthlyReportWorkbook(
                        generateMonthlyReport(current.getYear(), current.getMonthValue()))) {
                    workbook.write(buffer);
                }
                break;
            default:
                prefix = "周度交易明细";
                try (Workbook workbook = buildTransactionWorkbook(getTransactionDetails(defaultWeeklyQuery()))) {
                    workbook.write(buffer);
                }
                break;
        }
        String attachmentName = prefix + "_" + LocalDate.now().format(DATE_FORMAT) + ".xlsx";
        return new ByteArrayDataSource(buffer.toByteArray(), EXCEL_CONTENT_TYPE) {
            @Override
            public String getName() {
                return attachmentName;
            }
        };
    }

    private ExportQueryDTO defaultWeeklyQuery() {
        ExportQueryDTO query = new ExportQueryDTO();
        query.setStartDate(LocalDate.now().minusDays(7));
        query.setEndDate(LocalDate.now());
        return query;
    }
    private List<CardTransaction> listTransactionsBetween(LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<CardTransaction> wrapper = Wrappers.lambdaQuery();
        wrapper.between(CardTransaction::getTransactionTime, start, end)
                .eq(CardTransaction::getStatus, "SUCCESS");
        return transactionMapper.selectList(wrapper);
    }

    private List<CardRecharge> listRechargesBetween(LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<CardRecharge> wrapper = Wrappers.lambdaQuery();
        wrapper.between(CardRecharge::getRechargeTime, start, end)
                .eq(CardRecharge::getStatus, "SUCCESS");
        return rechargeMapper.selectList(wrapper);
    }

    private List<TransactionDetailVO> extractUserTransactions(Long userId, LocalDate start, LocalDate end) {
        ExportQueryDTO query = new ExportQueryDTO();
        query.setUserIds(List.of(userId));
        query.setStartDate(start);
        query.setEndDate(end);
        return getTransactionDetails(query);
    }

    private List<TransactionDetailVO> extractMerchantTransactions(Long merchantId, LocalDate start, LocalDate end) {
        ExportQueryDTO query = new ExportQueryDTO();
        query.setMerchantId(merchantId);
        query.setStartDate(start);
        query.setEndDate(end);
        return getTransactionDetails(query);
    }

    private TransactionDetailVO convertToDetailVO(CardTransaction transaction) {
        TransactionDetailVO vo = new TransactionDetailVO();
        BeanUtils.copyProperties(transaction, vo);
        vo.setTransactionTime(transaction.getTransactionTime());
        return vo;
    }

    private BigDecimal sumAmount(List<CardRecharge> data,
                                 java.util.function.Function<CardRecharge, BigDecimal> getter) {
        return data.stream()
                .map(getter)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private int countByType(List<CardTransaction> transactions, String type) {
        return (int) transactions.stream()
                .filter(tx -> type.equals(tx.getTransactionType()))
                .count();
    }

    private BigDecimal sumByType(List<CardTransaction> transactions, String type) {
        return transactions.stream()
                .filter(tx -> type.equals(tx.getTransactionType()))
                .map(CardTransaction::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal maxAmount(List<BigDecimal> amounts) {
        return amounts.stream()
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);
    }

    private BigDecimal maxAmount(List<CardRecharge> data,
                                 java.util.function.Function<CardRecharge, BigDecimal> getter) {
        return data.stream()
                .map(getter)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);
    }

    private BigDecimal average(BigDecimal total, int count) {
        if (total == null || count <= 0) {
            return BigDecimal.ZERO;
        }
        return total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal sumRechargesByChannel(List<CardRecharge> recharges, String channel) {
        return recharges.stream()
                .filter(item -> StringUtils.equalsIgnoreCase(channel, item.getChannel()))
                .map(CardRecharge::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumTransactionsByMerchant(List<CardTransaction> transactions, String merchantType) {
        return transactions.stream()
                .filter(tx -> merchantType.equalsIgnoreCase(tx.getBusinessType() != null ? tx.getBusinessType() : ""))
                .map(CardTransaction::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<String, BigDecimal> buildMerchantRanking(List<CardTransaction> transactions) {
        return transactions.stream()
                .filter(tx -> StringUtils.isNotBlank(tx.getMerchantName()))
                .collect(Collectors.groupingBy(CardTransaction::getMerchantName,
                        Collectors.reducing(BigDecimal.ZERO, CardTransaction::getAmount, BigDecimal::add)));
    }

    private Map<String, BigDecimal> buildHourlyConsume(List<CardTransaction> transactions) {
        return transactions.stream()
                .filter(tx -> tx.getTransactionTime() != null)
                .collect(Collectors.groupingBy(tx -> formatHour(tx.getTransactionTime()),
                        Collectors.reducing(BigDecimal.ZERO, CardTransaction::getAmount, BigDecimal::add)));
    }

    private List<MonthlyReportVO.DailyTrend> buildTrend(LocalDate start, LocalDate end, List<?> data) {
        Map<LocalDate, BigDecimal> aggregated = new LinkedHashMap<>();
        LocalDate cursor = start;
        while (!cursor.isAfter(end)) {
            aggregated.put(cursor, BigDecimal.ZERO);
            cursor = cursor.plusDays(1);
        }

        for (Object item : data) {
            if (item instanceof CardRecharge recharge) {
                LocalDate day = recharge.getRechargeTime() == null
                        ? start
                        : recharge.getRechargeTime().toLocalDate();
                aggregated.computeIfPresent(day, (k, v) -> v.add(Optional.ofNullable(recharge.getAmount()).orElse(BigDecimal.ZERO)));
            } else if (item instanceof CardTransaction transaction) {
                LocalDate day = transaction.getTransactionTime() == null
                        ? start
                        : transaction.getTransactionTime().toLocalDate();
                aggregated.computeIfPresent(day, (k, v) -> v.add(Optional.ofNullable(transaction.getAmount()).orElse(BigDecimal.ZERO)));
            }
        }

        List<MonthlyReportVO.DailyTrend> result = new ArrayList<>();
        for (Map.Entry<LocalDate, BigDecimal> entry : aggregated.entrySet()) {
            MonthlyReportVO.DailyTrend trend = new MonthlyReportVO.DailyTrend();
            trend.setDate(entry.getKey());
            trend.setAmount(entry.getValue());
            trend.setCount(entry.getValue().compareTo(BigDecimal.ZERO) > 0 ? 1 : 0);
            result.add(trend);
        }
        return result;
    }

    private List<MonthlyReportVO.UserRanking> buildRanking(List<CardTransaction> transactions, String type) {
        Map<String, BigDecimal> aggregated = transactions.stream()
                .filter(tx -> type.equalsIgnoreCase(tx.getTransactionType()))
                .collect(Collectors.groupingBy(CardTransaction::getCardNumber,
                        Collectors.reducing(BigDecimal.ZERO, CardTransaction::getAmount, BigDecimal::add)));

        List<Map.Entry<String, BigDecimal>> sorted = aggregated.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toList());

        List<MonthlyReportVO.UserRanking> result = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            MonthlyReportVO.UserRanking ranking = new MonthlyReportVO.UserRanking();
            ranking.setRank(i + 1);
            ranking.setCardNumber(sorted.get(i).getKey());
            ranking.setAmount(sorted.get(i).getValue());
            ranking.setCount(0);
            result.add(ranking);
        }
        return result;
    }

    private BigDecimal sumAllCardBalance() {
        List<Card> cards = cardMapper.selectList(Wrappers.lambdaQuery(Card.class).eq(Card::getStatus, "NORMAL"));
        return cards.stream()
                .map(Card::getBalance)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private double toDouble(BigDecimal amount) {
        return amount == null ? 0D : amount.setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DATE_FORMAT);
    }

    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATETIME_FORMAT);
    }

    private String formatHour(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "未知时段";
        }
        return String.format("%02d:00", dateTime.getHour());
    }

    private String buildFileName(String prefix, LocalDate date) {
        return prefix + "_" + formatDate(date == null ? LocalDate.now() : date);
    }

    private String buildDisposition(String fileName, String suffix) {
        String encoded = URLEncoder.encode(fileName + suffix, StandardCharsets.UTF_8).replace("+", "%20");
        return "attachment;filename*=UTF-8''" + encoded;
    }

    private String safeString(String value) {
        return value == null ? "-" : value;
    }
}
