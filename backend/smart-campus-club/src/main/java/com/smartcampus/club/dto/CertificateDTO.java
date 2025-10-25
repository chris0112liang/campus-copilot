package com.smartcampus.club.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 证书信息DTO
 *
 * @author BaSui
 * @date 2025-10-20
 * @description 第二课堂证书信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertificateDTO {

    /**
     * 证书编号（唯一标识）
     */
    private String certificateNo;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 学生学号
     */
    private String studentNo;

    /**
     * 总学分
     */
    private Integer totalCredit;

    /**
     * 要求学分
     */
    private Integer requiredCredit;

    /**
     * 生成时间
     */
    private LocalDateTime generateTime;

    /**
     * PDF文件路径
     */
    private String pdfFilePath;

    /**
     * 证书状态（0-待生成 1-已生成 2-已作废）
     */
    private Integer status;
}
