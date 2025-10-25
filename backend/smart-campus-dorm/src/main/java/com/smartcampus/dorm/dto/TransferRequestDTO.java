package com.smartcampus.dorm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 宿舍调换申请DTO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于宿舍调换申请创建的数据传输对象
 */
@Data
@Schema(description = "宿舍调换申请DTO")
public class TransferRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "申请学生ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    private Long studentId;

    @Schema(description = "申请学生姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    private String studentName;

    @Schema(description = "学号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2024001")
    private String studentNo;

    @Schema(description = "原房间ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "101")
    private Long fromRoomId;

    @Schema(description = "目标房间ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "102")
    private Long toRoomId;

    @Schema(description = "调换原因", requiredMode = Schema.RequiredMode.REQUIRED, example = "宿舍环境不适应")
    private String transferReason;

    @Schema(description = "备注")
    private String remark;
}
