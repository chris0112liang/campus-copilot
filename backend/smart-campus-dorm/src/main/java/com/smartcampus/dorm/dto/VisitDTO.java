package com.smartcampus.dorm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 来访登记DTO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于来访登记创建和更新的数据传输对象
 */
@Data
@Schema(description = "来访登记DTO")
public class VisitDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "访客姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    private String visitorName;

    @Schema(description = "访客电话", requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138000")
    private String visitorPhone;

    @Schema(description = "访客身份证号", requiredMode = Schema.RequiredMode.REQUIRED, example = "110101199001011234")
    private String visitorIdCard;

    @Schema(description = "访客性别（1-男，2-女）", example = "1")
    private Integer visitorGender;

    @Schema(description = "来访事由", requiredMode = Schema.RequiredMode.REQUIRED, example = "探望学生")
    private String visitReason;

    @Schema(description = "被访学生ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    private Long targetStudentId;

    @Schema(description = "被访学生姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    private String targetStudentName;

    @Schema(description = "被访学生学号", example = "2024001")
    private String targetStudentNo;

    @Schema(description = "楼栋ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long buildingId;

    @Schema(description = "楼栋名称", example = "学生公寓1号楼")
    private String buildingName;

    @Schema(description = "房间ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "101")
    private Long roomId;

    @Schema(description = "房间号", requiredMode = Schema.RequiredMode.REQUIRED, example = "101")
    private String roomNumber;

    @Schema(description = "来访日期", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate visitDate;

    @Schema(description = "进入时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime startTime;

    @Schema(description = "离开时间")
    private LocalDateTime endTime;

    @Schema(description = "陪同人数", example = "0")
    private Integer companionCount;

    @Schema(description = "备注")
    private String remark;
}
