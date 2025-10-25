package com.smartcampus.enrollment.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 毕业证书VO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraduationCertificateVO {

    /**
     * 证书ID
     */
    private Long certificateId;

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
    private String degreeType;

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
     * 发放人姓名
     */
    private String issuerName;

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
