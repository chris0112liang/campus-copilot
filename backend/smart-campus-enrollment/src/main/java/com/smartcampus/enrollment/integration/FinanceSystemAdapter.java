package com.smartcampus.enrollment.integration;

/**
 * 财务系统适配器接口
 * <p>
 * 用于集成财务系统，检查学生是否有欠费。
 * 实际使用时可以实现此接口，调用smart-campus-finance模块的相关服务。
 * </p>
 *
 * @author BaSui
 * @date 2025-10-20
 * @description TDD开发 - 财务系统集成接口（适配器模式）
 */
public interface FinanceSystemAdapter {

    /**
     * 检查学生是否有欠费
     * <p>
     * 检查项包括：
     * - 学费是否缴清
     * - 住宿费是否缴清
     * - 其他费用（如实验费、教材费）是否缴清
     * </p>
     *
     * @param studentId 学生ID
     * @return 欠费检查结果
     */
    DebtCheckResult checkDebt(Long studentId);

    /**
     * 欠费检查结果
     */
    class DebtCheckResult {
        /**
         * 是否有欠费
         */
        private boolean hasDebt;

        /**
         * 欠费总额（单位：元）
         */
        private Double totalDebt;

        /**
         * 欠费明细描述
         */
        private String debtDetails;

        public static DebtCheckResult noDebt() {
            DebtCheckResult result = new DebtCheckResult();
            result.hasDebt = false;
            result.totalDebt = 0.0;
            result.debtDetails = null;
            return result;
        }

        public static DebtCheckResult hasDebt(Double totalDebt, String details) {
            DebtCheckResult result = new DebtCheckResult();
            result.hasDebt = true;
            result.totalDebt = totalDebt;
            result.debtDetails = details;
            return result;
        }

        // Getters and Setters
        public boolean isHasDebt() {
            return hasDebt;
        }

        public void setHasDebt(boolean hasDebt) {
            this.hasDebt = hasDebt;
        }

        public Double getTotalDebt() {
            return totalDebt;
        }

        public void setTotalDebt(Double totalDebt) {
            this.totalDebt = totalDebt;
        }

        public String getDebtDetails() {
            return debtDetails;
        }

        public void setDebtDetails(String debtDetails) {
            this.debtDetails = debtDetails;
        }
    }
}
