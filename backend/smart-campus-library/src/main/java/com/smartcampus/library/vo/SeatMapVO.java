package com.smartcampus.library.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 座位图VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@SuppressWarnings("serial")
@Schema(description = "座位图信息")
public class SeatMapVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "阅览室ID")
    private Long roomId;

    @Schema(description = "阅览室名称")
    private String roomName;

    @Schema(description = "楼层")
    private String floor;

    @Schema(description = "总座位数")
    private Integer totalSeats;

    @Schema(description = "可用座位数")
    private Integer availableSeats;

    @Schema(description = "已预约座位数")
    private Integer reservedSeats;

    @Schema(description = "使用中座位数")
    private Integer occupiedSeats;

    @Schema(description = "座位列表")
    private List<SeatInfo> seats;

    @Data
    @Schema(description = "座位信息")
    public static class SeatInfo implements Serializable {
        private static final long serialVersionUID = 1L;
        @Schema(description = "座位ID")
        private Long seatId;

        @Schema(description = "座位号")
        private String seatNumber;

        @Schema(description = "状态（AVAILABLE-可用，RESERVED-已预约，OCCUPIED-使用中，DISABLED-禁用）")
        private String status;

        @Schema(description = "位置X坐标")
        private Integer positionX;

        @Schema(description = "位置Y坐标")
        private Integer positionY;

        @Schema(description = "座位类型")
        private String seatType;

        @Schema(description = "是否靠窗")
        private Boolean isWindow;

        @Schema(description = "是否有电源")
        private Boolean hasPower;

        @Schema(description = "预约信息")
        private Map<String, Serializable> reservationInfo;
    }
}
