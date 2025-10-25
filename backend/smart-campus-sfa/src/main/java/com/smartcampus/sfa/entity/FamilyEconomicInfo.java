package com.smartcampus.sfa.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.sfa.enums.DifficultyLevel;
import com.smartcampus.sfa.enums.HousingStatus;
import com.smartcampus.sfa.enums.PovertyLevel;
import com.smartcampus.sfa.enums.VerifyStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 家庭经济情况信息实体类
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@TableName("sfa_family_economic_info")
public class FamilyEconomicInfo {
    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 学年
     */
    private String academicYear;

    // ==================== 家庭基本信息 ====================

    /**
     * 家庭人口数
     */
    private Integer familyMembers;

    /**
     * 家庭年收入（元）
     */
    private BigDecimal annualIncome;

    /**
     * 主要收入来源
     */
    private String incomeSource;

    /**
     * 人均年收入（元，自动计算）
     */
    private BigDecimal perCapitaIncome;

    // ==================== 家庭负担情况 ====================

    /**
     * 家中是否有重病患者
     */
    private Boolean hasSeriousIllness;

    /**
     * 家中是否有残疾人
     */
    private Boolean hasDisability;

    /**
     * 家中同时就读学生人数
     */
    private Integer studentsCount;

    /**
     * 需要抚养/赡养的人数
     */
    private Integer dependentsCount;

    // ==================== 学生本人情况 ====================

    /**
     * 是否孤儿
     */
    private Boolean isOrphan;

    /**
     * 是否烈士子女
     */
    private Boolean isMartyrChild;

    /**
     * 是否单亲家庭
     */
    private Boolean isSingleParent;

    /**
     * 本人是否残疾
     */
    private Boolean hasSelfDisability;

    // ==================== 地区与住房 ====================

    /**
     * 省份代码
     */
    private String provinceCode;

    /**
     * 城市代码
     */
    private String cityCode;

    /**
     * 县区代码
     */
    private String countyCode;

    /**
     * 是否贫困县
     */
    private Boolean isPovertyCounty;

    /**
     * 贫困等级（NATIONAL/PROVINCIAL/REMOTE/NONE）
     */
    private PovertyLevel povertyLevel;

    /**
     * 住房状况（NO_HOUSE/DILAPIDATED/RENTED/OWNED）
     */
    private HousingStatus housingStatus;

    // ==================== 特殊情况 ====================

    /**
     * 是否有突发变故
     */
    private Boolean hasEmergency;

    /**
     * 突发变故说明
     */
    private String emergencyDescription;

    /**
     * 其他困难说明
     */
    private String otherDifficulties;

    /**
     * 证明材料（文件路径，逗号分隔）
     */
    private String attachments;

    // ==================== 困难评定（自动计算） ====================

    /**
     * 困难评分（0-100，分数越低越困难）
     */
    private Integer difficultyScore;

    /**
     * 困难等级（SPECIAL/DIFFICULT/GENERAL/NONE）
     */
    private DifficultyLevel difficultyLevel;

    /**
     * 评分详情（JSON格式，记录各维度得分）
     */
    private String scoreDetails;

    // ==================== 审核信息 ====================

    /**
     * 审核状态（PENDING/APPROVED/REJECTED）
     */
    private VerifyStatus verifyStatus;

    /**
     * 审核人ID
     */
    private Long verifierId;

    /**
     * 审核人姓名
     */
    private String verifierName;

    /**
     * 审核意见
     */
    private String verifyComment;

    /**
     * 审核时间
     */
    private LocalDateTime verifyTime;

    /**
     * 备注
     */
    private String remark;

    // ==================== 审计字段 ====================

    /**
     * 创建人ID
     */
    @TableField(fill = FieldFill.INSERT)
    private Long createBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新人ID
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updateBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 删除标志（0-未删除 1-已删除）
     */
    @TableLogic
    private Integer deleted;
}
