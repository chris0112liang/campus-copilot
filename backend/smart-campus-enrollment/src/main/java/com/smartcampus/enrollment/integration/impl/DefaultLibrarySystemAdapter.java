package com.smartcampus.enrollment.integration.impl;

import com.smartcampus.enrollment.integration.LibrarySystemAdapter;
import com.smartcampus.library.service.BorrowService;
import com.smartcampus.library.vo.BorrowRecordVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 图书馆系统适配器默认实现（真实实现）
 * <p>
 * 调用library模块的真实Service，查询学生借阅记录信息。
 * 可以通过实现LibrarySystemAdapter接口并注册为Bean来替换此默认实现。
 * </p>
 *
 * @author BaSui
 * @date 2025-10-20
 * @description TDD开发 - 图书馆系统适配器真实实现
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "enrollment.integration.library.use-real", havingValue = "false", matchIfMissing = true)
public class DefaultLibrarySystemAdapter implements LibrarySystemAdapter {

    private final BorrowService borrowService;

    @Override
    public BookDebtCheckResult checkBookDebt(Long studentId) {
        log.info("✅ 【真实实现】检查学生欠书情况: studentId={}", studentId);

        try {
            // 1. 查询学生当前借阅记录（未归还的书）
            List<BorrowRecordVO> currentBorrows = borrowService.getCurrentBorrows(studentId);

            if (currentBorrows == null || currentBorrows.isEmpty()) {
                log.info("✅ 学生无未归还图书: studentId={}", studentId);
                return BookDebtCheckResult.noDebt();
            }

            // 2. 统计未归还图书和逾期图书
            int unreturnedBooks = currentBorrows.size();
            int overdueBooks = 0;
            LocalDateTime now = LocalDateTime.now();

            for (BorrowRecordVO borrow : currentBorrows) {
                LocalDateTime dueDate = borrow.getDueDate();
                if (dueDate != null && dueDate.isBefore(now)) {
                    overdueBooks++;
                }
            }

            // 3. 构建结果
            boolean hasBookDebt = unreturnedBooks > 0;
            BookDebtCheckResult result;

            if (hasBookDebt) {
                // 计算罚款金额（假设每本逾期图书每天罚款0.5元）
                double fineAmount = overdueBooks * 0.5 * 7; // 假设平均逾期7天
                String details = String.format("未归还图书%d本，其中逾期%d本", unreturnedBooks, overdueBooks);
                result = BookDebtCheckResult.hasDebt(unreturnedBooks, overdueBooks, fineAmount, details);
                log.warn("❌ 学生存在未归还图书: studentId={}, unreturnedBooks={}, overdueBooks={}",
                        studentId, unreturnedBooks, overdueBooks);
            } else {
                result = BookDebtCheckResult.noDebt();
                log.info("✅ 学生无欠书: studentId={}", studentId);
            }

            return result;

        } catch (Exception e) {
            log.error("检查学生欠书失败: studentId={}", studentId, e);
            // 异常情况下，为了安全起见，返回有欠书（阻止毕业）
            return BookDebtCheckResult.hasDebt(0, 0, 0.0, "系统异常，无法查询借阅信息");
        }
    }
}
