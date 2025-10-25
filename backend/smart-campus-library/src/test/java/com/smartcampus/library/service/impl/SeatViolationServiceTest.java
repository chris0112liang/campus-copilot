package com.smartcampus.library.service.impl;

import com.smartcampus.library.entity.SeatReservation;
import com.smartcampus.library.mapper.SeatReservationMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * 座位违约记录服务测试
 *
 * @author BaSui
 * @date 2025-10-23
 * @description TDD开发 - 测试优先编写
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("座位违约记录服务测试")
class SeatViolationServiceTest {

    @Mock
    private SeatReservationMapper reservationMapper;

    @InjectMocks
    private SeatReservationServiceImpl seatReservationService;

    @Test
    @DisplayName("测试1：获取用户违约记录 - 有违约记录")
    void testGetViolations_WithViolations() {
        // Given: 准备测试数据
        Long userId = 1L;
        List<SeatReservation> violations = new ArrayList<>();

        // 违约1：爽约（预约后未签到）
        SeatReservation violation1 = new SeatReservation();
        violation1.setId(1L);
        violation1.setUserId(userId);
        violation1.setReserveDate(LocalDate.now().minusDays(1));
        violation1.setStartTime(LocalTime.of(9, 0));
        violation1.setStatus("VIOLATED");
        violation1.setViolationType("NO_SHOW");
        violation1.setCreditDeducted(5);
        violations.add(violation1);

        // 违约2：迟到签到
        SeatReservation violation2 = new SeatReservation();
        violation2.setId(2L);
        violation2.setUserId(userId);
        violation2.setReserveDate(LocalDate.now().minusDays(2));
        violation2.setStartTime(LocalTime.of(14, 0));
        violation2.setCheckinTime(LocalDateTime.now().minusDays(2).withHour(14).withMinute(35)); // 迟到35分钟
        violation2.setStatus("VIOLATED");
        violation2.setViolationType("LATE_CHECKIN");
        violation2.setCreditDeducted(3);
        violations.add(violation2);

        // When: 执行测试
        when(reservationMapper.selectViolationRecords(userId)).thenReturn(violations);
        List<Map<String, Object>> result = seatReservationService.getViolations(userId);

        // Then: 验证结果
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);

        // 验证违约1
        Map<String, Object> v1 = result.get(0);
        assertThat(v1.get("id")).isEqualTo(1L);
        assertThat(v1.get("violationType")).isEqualTo("NO_SHOW");
        assertThat(v1.get("violationName")).isEqualTo("爽约");
        assertThat(v1.get("creditDeducted")).isEqualTo(5);

        // 验证违约2
        Map<String, Object> v2 = result.get(1);
        assertThat(v2.get("violationType")).isEqualTo("LATE_CHECKIN");
        assertThat(v2.get("violationName")).isEqualTo("迟到签到");
    }

    @Test
    @DisplayName("测试2：获取用户违约记录 - 无违约记录")
    void testGetViolations_NoViolations() {
        // Given: 用户无违约记录
        Long userId = 1L;
        when(reservationMapper.selectViolationRecords(userId)).thenReturn(new ArrayList<>());

        // When: 执行测试
        List<Map<String, Object>> result = seatReservationService.getViolations(userId);

        // Then: 验证结果
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("测试3：违约类型名称映射 - 爽约")
    void testViolationTypeName_NoShow() {
        // Given: 爽约违约记录
        Long userId = 1L;
        SeatReservation violation = new SeatReservation();
        violation.setUserId(userId);
        violation.setViolationType("NO_SHOW");
        violation.setStatus("VIOLATED");

        // When: 执行测试
        when(reservationMapper.selectViolationRecords(userId)).thenReturn(List.of(violation));
        List<Map<String, Object>> result = seatReservationService.getViolations(userId);

        // Then: 验证违约类型名称
        assertThat(result.get(0).get("violationName")).isEqualTo("爽约");
    }

    @Test
    @DisplayName("测试4：违约类型名称映射 - 迟到签到")
    void testViolationTypeName_LateCheckin() {
        // Given: 迟到签到违约记录
        Long userId = 1L;
        SeatReservation violation = new SeatReservation();
        violation.setUserId(userId);
        violation.setViolationType("LATE_CHECKIN");
        violation.setStatus("VIOLATED");

        // When: 执行测试
        when(reservationMapper.selectViolationRecords(userId)).thenReturn(List.of(violation));
        List<Map<String, Object>> result = seatReservationService.getViolations(userId);

        // Then: 验证违约类型名称
        assertThat(result.get(0).get("violationName")).isEqualTo("迟到签到");
    }

    @Test
    @DisplayName("测试5：违约类型名称映射 - 早退")
    void testViolationTypeName_EarlyLeave() {
        // Given: 早退违约记录
        Long userId = 1L;
        SeatReservation violation = new SeatReservation();
        violation.setUserId(userId);
        violation.setViolationType("EARLY_LEAVE");
        violation.setStatus("VIOLATED");

        // When: 执行测试
        when(reservationMapper.selectViolationRecords(userId)).thenReturn(List.of(violation));
        List<Map<String, Object>> result = seatReservationService.getViolations(userId);

        // Then: 验证违约类型名称
        assertThat(result.get(0).get("violationName")).isEqualTo("早退");
    }

    @Test
    @DisplayName("测试6：违约类型名称映射 - 长时间离开")
    void testViolationTypeName_LongLeave() {
        // Given: 长时间离开违约记录
        Long userId = 1L;
        SeatReservation violation = new SeatReservation();
        violation.setUserId(userId);
        violation.setViolationType("LONG_LEAVE");
        violation.setStatus("VIOLATED");

        // When: 执行测试
        when(reservationMapper.selectViolationRecords(userId)).thenReturn(List.of(violation));
        List<Map<String, Object>> result = seatReservationService.getViolations(userId);

        // Then: 验证违约类型名称
        assertThat(result.get(0).get("violationName")).isEqualTo("长时间离开");
    }

    @Test
    @DisplayName("测试7：违约类型名称映射 - 未签退")
    void testViolationTypeName_NoCheckout() {
        // Given: 未签退违约记录
        Long userId = 1L;
        SeatReservation violation = new SeatReservation();
        violation.setUserId(userId);
        violation.setViolationType("NO_CHECKOUT");
        violation.setStatus("VIOLATED");

        // When: 执行测试
        when(reservationMapper.selectViolationRecords(userId)).thenReturn(List.of(violation));
        List<Map<String, Object>> result = seatReservationService.getViolations(userId);

        // Then: 验证违约类型名称
        assertThat(result.get(0).get("violationName")).isEqualTo("未签退");
    }

    @Test
    @DisplayName("测试8：违约记录包含完整信息")
    void testViolations_CompleteInfo() {
        // Given: 完整的违约记录
        Long userId = 1L;
        SeatReservation violation = new SeatReservation();
        violation.setId(1L);
        violation.setUserId(userId);
        violation.setUserName("张三");
        violation.setRoomId(101L);
        violation.setRoomName("自习室A");
        violation.setSeatNo("A-001");
        violation.setReserveDate(LocalDate.now().minusDays(1));
        violation.setStartTime(LocalTime.of(9, 0));
        violation.setEndTime(LocalTime.of(12, 0));
        violation.setStatus("VIOLATED");
        violation.setViolationType("NO_SHOW");
        violation.setCreditDeducted(5);
        violation.setRemark("预约后未按时签到");

        // When: 执行测试
        when(reservationMapper.selectViolationRecords(userId)).thenReturn(List.of(violation));
        List<Map<String, Object>> result = seatReservationService.getViolations(userId);

        // Then: 验证结果包含完整信息
        assertThat(result).hasSize(1);
        Map<String, Object> v = result.get(0);
        assertThat(v.get("id")).isEqualTo(1L);
        assertThat(v.get("userName")).isEqualTo("张三");
        assertThat(v.get("roomName")).isEqualTo("自习室A");
        assertThat(v.get("seatNumber")).isEqualTo("A-001");
        assertThat(v.get("reserveDate")).isEqualTo(LocalDate.now().minusDays(1).toString());
        assertThat(v.get("startTime")).isEqualTo("09:00");
        assertThat(v.get("endTime")).isEqualTo("12:00");
        assertThat(v.get("violationType")).isEqualTo("NO_SHOW");
        assertThat(v.get("violationName")).isEqualTo("爽约");
        assertThat(v.get("creditDeducted")).isEqualTo(5);
        assertThat(v.get("remark")).isEqualTo("预约后未按时签到");
    }
}
