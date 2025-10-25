package com.smartcampus.enrollment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import com.smartcampus.enrollment.enums.DegreeType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 毕业证书实体
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 表示毕业证书信息，包括证书编号、电子证书等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("graduation_certificate")
public class GraduationCertificate extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 离校申请ID
     */
    private Long checkoutId;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 姓名
     */
    private String studentName;

    /**
     * 毕业证编号
     */
    private String certificateNo;

    /**
     * 学位类型
     */
    private DegreeType degreeType;

    /**
     * 专业名称
     */
    private String majorName;

    /**
     * 毕业年份
     */
    private Integer graduationYear;

    /**
     * 发放日期
     */
    private LocalDate issueDate;

    /**
     * 发放人ID
     */
    private Long issuerId;

    /**
     * 发放人姓名
     */
    private String issuerName;

    // ============== 电子证书 ==============

    /**
     * 电子证书URL
     */
    private String certificateUrl;

    /**
     * 二维码URL
     */
    private String qrCodeUrl;

    /**
     * 验证码
     */
    private String verificationCode;

    /**
     * 备注
     */
    private String remark;
}
