package com.smartcampus.feedback.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 纪检举报VO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
public class SupervisionReportVO {

    /** 主键ID */
    private Long id;

    /** 查询码 */
    private String queryCode;

    /** 举报内容（已解密） */
    private String content;

    /** 加密内容（不返回） */
    private String contentEncrypted;

    /** 类别 */
    private String category;

    /** 证据文件URL */
    private String evidenceUrls;

    /** 是否匿名 */
    private Boolean isAnonymous;

    /** 状态 */
    private String status;

    /** 分配监察人员ID */
    private Long assignedSupervisorId;

    /** 加密IP地址（不返回） */
    private String ipAddressEncrypted;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
