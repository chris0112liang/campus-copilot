package com.smartcampus.enrollment.integration;

/**
 * 图书馆系统适配器接口
 * <p>
 * 用于集成图书馆系统，检查学生是否有欠书。
 * 实际使用时可以实现此接口，调用smart-campus-library模块的相关服务。
 * </p>
 *
 * @author BaSui
 * @date 2025-10-20
 * @description TDD开发 - 图书馆系统集成接口（适配器模式）
 */
public interface LibrarySystemAdapter {

    /**
     * 检查学生是否有欠书或超期未还
     * <p>
     * 检查项包括：
     * - 是否有未归还的图书
     * - 是否有超期未还的图书
     * - 是否有罚款未缴纳
     * </p>
     *
     * @param studentId 学生ID
     * @return 欠书检查结果
     */
    BookDebtCheckResult checkBookDebt(Long studentId);

    /**
     * 欠书检查结果
     */
    class BookDebtCheckResult {
        /**
         * 是否有欠书
         */
        private boolean hasBookDebt;

        /**
         * 未归还图书数量
         */
        private Integer unreturnedBooksCount;

        /**
         * 超期图书数量
         */
        private Integer overdueBooksCount;

        /**
         * 罚款金额（单位：元）
         */
        private Double fineAmount;

        /**
         * 欠书明细描述
         */
        private String details;

        public static BookDebtCheckResult noDebt() {
            BookDebtCheckResult result = new BookDebtCheckResult();
            result.hasBookDebt = false;
            result.unreturnedBooksCount = 0;
            result.overdueBooksCount = 0;
            result.fineAmount = 0.0;
            result.details = null;
            return result;
        }

        public static BookDebtCheckResult hasDebt(Integer unreturned, Integer overdue, Double fine, String details) {
            BookDebtCheckResult result = new BookDebtCheckResult();
            result.hasBookDebt = true;
            result.unreturnedBooksCount = unreturned;
            result.overdueBooksCount = overdue;
            result.fineAmount = fine;
            result.details = details;
            return result;
        }

        // Getters and Setters
        public boolean isHasBookDebt() {
            return hasBookDebt;
        }

        public void setHasBookDebt(boolean hasBookDebt) {
            this.hasBookDebt = hasBookDebt;
        }

        public Integer getUnreturnedBooksCount() {
            return unreturnedBooksCount;
        }

        public void setUnreturnedBooksCount(Integer unreturnedBooksCount) {
            this.unreturnedBooksCount = unreturnedBooksCount;
        }

        public Integer getOverdueBooksCount() {
            return overdueBooksCount;
        }

        public void setOverdueBooksCount(Integer overdueBooksCount) {
            this.overdueBooksCount = overdueBooksCount;
        }

        public Double getFineAmount() {
            return fineAmount;
        }

        public void setFineAmount(Double fineAmount) {
            this.fineAmount = fineAmount;
        }

        public String getDetails() {
            return details;
        }

        public void setDetails(String details) {
            this.details = details;
        }
    }
}
