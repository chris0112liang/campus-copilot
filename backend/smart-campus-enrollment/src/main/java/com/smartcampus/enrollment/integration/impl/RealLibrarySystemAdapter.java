package com.smartcampus.enrollment.integration.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.enrollment.integration.LibrarySystemAdapter;
import com.smartcampus.library.entity.BorrowRecord;
import com.smartcampus.library.mapper.BorrowRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 图书馆系统适配器真实实现
 * <p>
 * 集成smart-campus-library模块，检查学生真实借阅情况。
 * 通过配置 enrollment.integration.library.use-real=true 启用。
 * </p>
 *
 * @author BaSui
 * @date 2025-10-23
 * @description TDD开发 - 图书馆系统适配器真实实现
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "enrollment.integration.library.use-real", havingValue = "true")
public class RealLibrarySystemAdapter implements LibrarySystemAdapter {

    private final BorrowRecordMapper borrowRecordMapper;

    @Override
    public BookDebtCheckResult checkBookDebt(Long studentId) {
        log.info("【真实实现】检查学生欠书情况: studentId={}", studentId);

        try {
            // 1. 查询未归还的借阅记录
            List<BorrowRecord> unreturnedRecords = borrowRecordMapper.selectList(
                    new LambdaQueryWrapper<BorrowRecord>()
                            .eq(BorrowRecord::getUserId, studentId)
                            .in(BorrowRecord::getStatus, "BORROWED", "OVERDUE") // 在借或逾期
                            .eq(BorrowRecord::getDeleted, 0)
            );

            if (unreturnedRecords == null || unreturnedRecords.isEmpty()) {
                log.info("未查到未归还图书: studentId={}", studentId);
                return BookDebtCheckResult.noDebt();
            }

            // 2. 统计未归还图书数量和逾期数量
            int unreturnedBooksCount = unreturnedRecords.size();
            int overdueCount = (int) unreturnedRecords.stream()
                    .filter(record -> "OVERDUE".equals(record.getStatus()))
                    .count();

            // 3. 计算罚款总额
            double totalFine = unreturnedRecords.stream()
                    .filter(record -> record.getFineAmount() != null)
                    .mapToDouble(record -> record.getFineAmount().doubleValue())
                    .sum();

            // 4. 构建欠书详情
            String details = unreturnedRecords.stream()
                    .map(record -> String.format("《%s》（借阅日期：%s，应还日期：%s，状态：%s）",
                            record.getBookTitle(),
                            record.getBorrowDate(),
                            record.getDueDate(),
                            getStatusText(record.getStatus())))
                    .collect(Collectors.joining("；"));

            log.info("存在未归还图书: studentId={}, unreturned={}, overdue={}, fine={}, details={}", 
                    studentId, unreturnedBooksCount, overdueCount, totalFine, details);

            BookDebtCheckResult result = BookDebtCheckResult.hasDebt(
                    unreturnedBooksCount, overdueCount, totalFine, details);
            return result;

        } catch (Exception e) {
            log.error("检查欠书异常: studentId={}", studentId, e);
            // 发生异常时，为安全起见，返回无欠书（避免阻塞学生流程）
            return BookDebtCheckResult.noDebt();
        }
    }

    /**
     * 获取借阅状态文本
     */
    private String getStatusText(String status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case "BORROWED":
                return "在借";
            case "RETURNED":
                return "已还";
            case "OVERDUE":
                return "逾期";
            case "LOST":
                return "丢失";
            case "DAMAGED":
                return "损坏";
            default:
                return status;
        }
    }
}
