package com.smartcampus.edu.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 学分进度视图对象
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于展示学分完成进度，包含各类学分的完成情况
 */
@Data
public class CreditProgressVO {

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 当前学期
     */
    private String currentSemester;

    /**
     * 总学分进度
     */
    private CreditItem totalCredits;

    /**
     * 必修学分进度
     */
    private CreditItem requiredCredits;

    /**
     * 选修学分进度
     */
    private CreditItem electiveCredits;

    /**
     * 公共课学分进度
     */
    private CreditItem publicCredits;

    /**
     * 专业课学分进度
     */
    private CreditItem majorCredits;

    /**
     * 实践学分进度
     */
    private CreditItem practiceCredits;

    /**
     * GPA信息
     */
    private GpaInfo gpaInfo;

    /**
     * 挂科信息
     */
    private FailInfo failInfo;

    /**
     * 排名信息
     */
    private RankInfo rankInfo;

    /**
     * 预警信息
     */
    private String warningMessage;

    /**
     * 学分项
     */
    @Data
    public static class CreditItem {
        /**
         * 已获学分
         */
        private BigDecimal earned;

        /**
         * 要求学分
         */
        private BigDecimal required;

        /**
         * 完成率（百分比）
         */
        private BigDecimal completionRate;

        /**
         * 是否达标
         */
        private Boolean isMet;

        /**
         * 缺口（负数表示超额完成）
         */
        private BigDecimal gap;
    }

    /**
     * GPA信息
     */
    @Data
    public static class GpaInfo {
        /**
         * 平均GPA
         */
        private BigDecimal avgGpa;

        /**
         * 加权GPA
         */
        private BigDecimal weightedGpa;

        /**
         * 最低GPA要求
         */
        private BigDecimal minGpaRequired;

        /**
         * 是否达标
         */
        private Boolean isMet;
    }

    /**
     * 挂科信息
     */
    @Data
    public static class FailInfo {
        /**
         * 挂科门数
         */
        private Integer failedCourses;

        /**
         * 挂科学分
         */
        private BigDecimal failedCredits;

        /**
         * 重修通过学分
         */
        private BigDecimal retakePassedCredits;

        /**
         * 未重修学分
         */
        private BigDecimal unretakeCredits;
    }

    /**
     * 排名信息
     */
    @Data
    public static class RankInfo {
        /**
         * 专业排名
         */
        private Integer majorRank;

        /**
         * 专业总人数
         */
        private Integer majorTotal;

        /**
         * 班级排名
         */
        private Integer classRank;

        /**
         * 班级总人数
         */
        private Integer classTotal;
    }
}
