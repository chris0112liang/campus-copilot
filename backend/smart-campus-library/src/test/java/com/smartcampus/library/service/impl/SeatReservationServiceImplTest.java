package com.smartcampus.library.service.impl;
import com.smartcampus.library.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.library.dto.SeatReserveDTO;
import com.smartcampus.library.entity.ReadingRoom;
import com.smartcampus.library.entity.Seat;
import com.smartcampus.library.entity.SeatReservation;
import com.smartcampus.library.mapper.ReadingRoomMapper;
import com.smartcampus.library.mapper.SeatMapper;
import com.smartcampus.library.mapper.SeatReservationMapper;
import com.smartcampus.library.vo.SeatMapVO;
import com.smartcampus.library.vo.SeatReservationVO;
import com.smartcampus.library.vo.SeatStatisticsVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

/**
 * SeatReservationServiceImpl 单元测试
 */
class SeatReservationServiceImplTest extends BaseTest {

    @Mock
    private SeatReservationMapper reservationMapper;

    @Mock
    private SeatMapper seatMapper;

    @Mock
    private ReadingRoomMapper readingRoomMapper;

    @InjectMocks
    private SeatReservationServiceImpl seatService;

    private Seat availableSeat;
    private SeatReservation reservation;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        availableSeat = new Seat();
        availableSeat.setId(10L);
        availableSeat.setSeatNo("A-01");
        availableSeat.setRoomId(3L);
        availableSeat.setRoomName("一楼自习室");
        availableSeat.setStatus("AVAILABLE");
        availableSeat.setFloor("1F");

        reservation = new SeatReservation();
        reservation.setId(100L);
        reservation.setSeatId(availableSeat.getId());
        reservation.setSeatNo(availableSeat.getSeatNo());
        reservation.setRoomId(availableSeat.getRoomId());
        reservation.setStatus("RESERVED");
        reservation.setReserveDate(LocalDate.now());
        reservation.setStartTime(LocalTime.of(8, 0));
        reservation.setEndTime(LocalTime.of(10, 0));
    }

    @Test
    @DisplayName("可用座位应能预约并锁定座位")
    void reserve_shouldLockSeat() {
        SeatReserveDTO dto = new SeatReserveDTO();
        dto.setUserId(1L);
        dto.setSeatId(availableSeat.getId());
        dto.setReserveDate(LocalDate.now().toString());
        dto.setStartTime("08:00");
        dto.setEndTime("10:00");

        doReturn(availableSeat).when(seatMapper).selectById(availableSeat.getId());
        doReturn(1).when(reservationMapper).insert(any(SeatReservation.class));

        seatService.reserve(dto);

        ArgumentCaptor<SeatReservation> reservationCaptor = ArgumentCaptor.forClass(SeatReservation.class);
        verify(reservationMapper).insert(reservationCaptor.capture());
        SeatReservation newReservation = reservationCaptor.getValue();
        assertThat(newReservation.getStatus()).isEqualTo("RESERVED");
        assertThat(newReservation.getSeatId()).isEqualTo(availableSeat.getId());

        ArgumentCaptor<Seat> seatCaptor = ArgumentCaptor.forClass(Seat.class);
        verify(seatMapper).updateById(seatCaptor.capture());
        Seat updatedSeat = seatCaptor.getValue();
        assertThat(updatedSeat.getStatus()).isEqualTo("RESERVED");
    }

    @Test
    @DisplayName("座位不可预约时应抛出异常")
    void reserve_shouldRejectUnavailableSeat() {
        availableSeat.setStatus("OCCUPIED");
        doReturn(availableSeat).when(seatMapper).selectById(availableSeat.getId());

        SeatReserveDTO dto = new SeatReserveDTO();
        dto.setUserId(1L);
        dto.setSeatId(availableSeat.getId());
        dto.setReserveDate(LocalDate.now().toString());
        dto.setStartTime("08:00");
        dto.setEndTime("09:00");

        assertThatThrownBy(() -> seatService.reserve(dto))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("座位当前不可预约");
    }

    @Test
    @DisplayName("签到后座位状态应转为 OCCUPIED")
    void checkIn_shouldOccupySeat() {
        reservation.setStatus("RESERVED");
        doReturn(reservation).when(reservationMapper).selectById(reservation.getId());
        doReturn(availableSeat).when(seatMapper).selectById(reservation.getSeatId());

        seatService.checkIn(reservation.getId(), "dummy");

        ArgumentCaptor<SeatReservation> reservationCaptor = ArgumentCaptor.forClass(SeatReservation.class);
        verify(reservationMapper).updateById(reservationCaptor.capture());
        assertThat(reservationCaptor.getValue().getStatus()).isEqualTo("CHECKED_IN");

        ArgumentCaptor<Seat> seatCaptor = ArgumentCaptor.forClass(Seat.class);
        verify(seatMapper).updateById(seatCaptor.capture());
        assertThat(seatCaptor.getValue().getStatus()).isEqualTo("OCCUPIED");
    }

    @Test
    @DisplayName("签退后座位应恢复可预约状态")
    void checkOut_shouldReleaseSeat() {
        reservation.setStatus("CHECKED_IN");
        doReturn(reservation).when(reservationMapper).selectById(reservation.getId());

        Seat occupiedSeat = new Seat();
        occupiedSeat.setId(availableSeat.getId());
        occupiedSeat.setStatus("OCCUPIED");
        doReturn(occupiedSeat).when(seatMapper).selectById(reservation.getSeatId());

        seatService.checkOut(reservation.getId());

        ArgumentCaptor<SeatReservation> reservationCaptor = ArgumentCaptor.forClass(SeatReservation.class);
        verify(reservationMapper).updateById(reservationCaptor.capture());
        assertThat(reservationCaptor.getValue().getStatus()).isEqualTo("CHECKED_OUT");

        ArgumentCaptor<Seat> seatCaptor = ArgumentCaptor.forClass(Seat.class);
        verify(seatMapper).updateById(seatCaptor.capture());
        assertThat(seatCaptor.getValue().getStatus()).isEqualTo("AVAILABLE");
    }

    @Test
    @DisplayName("无座位时实时座位图应返回空统计")
    void getSeatMap_shouldHandleEmptySeats() {
        doReturn(List.of()).when(seatMapper).selectList(any());

        SeatMapVO map = seatService.getSeatMap(null, "2F");

        assertThat(map).isNotNull();
        assertThat(map.getTotalSeats()).isZero();
        assertThat(map.getSeats()).isEmpty();
    }

    @Test
    @DisplayName("使用统计应计算签到率及热门座位")
    void getStatistics_shouldSummarizeReservations() {
        SeatReservation reserved = new SeatReservation();
        reserved.setSeatId(1L);
        reserved.setStatus("RESERVED");
        reserved.setReserveDate(LocalDate.now());

        SeatReservation checkedIn = new SeatReservation();
        checkedIn.setSeatId(1L);
        checkedIn.setStatus("CHECKED_IN");
        checkedIn.setCheckinTime(LocalDate.now().atTime(8, 0));
        checkedIn.setCheckoutTime(LocalDate.now().atTime(10, 0));

        SeatReservation violated = new SeatReservation();
        violated.setSeatId(2L);
        violated.setStatus("VIOLATED");

        SeatReservation extra = new SeatReservation();
        extra.setSeatId(1L);
        extra.setStatus("CANCELLED");

        doReturn(List.of(reserved, checkedIn, violated, extra)).when(reservationMapper).selectList(any());

        SeatStatisticsVO stats = seatService.getStatistics(null, null);

        assertThat(stats.getTotalReservations()).isEqualTo(4);
        assertThat(stats.getCheckInCount()).isEqualTo(1);
        assertThat(stats.getViolationCount()).isEqualTo(1);
        assertThat(stats.getHotSeatCount()).isEqualTo(1);
        assertThat(stats.getCheckInRate()).isEqualTo(1D / 4D);
        assertThat(stats.getViolationRate()).isEqualTo(1D / 4D);
    }

    @Test
    @DisplayName("快速预约应选取首个可用座位")
    void quickReserve_shouldPickFirstAvailableSeat() {
        Seat seatA = new Seat();
        seatA.setId(1L);
        seatA.setStatus("AVAILABLE");
        seatA.setRoomId(5L);
        seatA.setRoomName("研讨室A");
        seatA.setSeatNo("A-01");

        doReturn(List.of(seatA)).when(seatMapper).selectList(any());
        doReturn(seatA).when(seatMapper).selectById(1L);
        doReturn(1).when(reservationMapper).insert(any(SeatReservation.class));

        seatService.quickReserve(100L, null, null, null, null);

        ArgumentCaptor<SeatReservation> reservationCaptor = ArgumentCaptor.forClass(SeatReservation.class);
        verify(reservationMapper).insert(reservationCaptor.capture());
        assertThat(reservationCaptor.getValue().getSeatId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("阅览室列表应转换字段")
    void getRooms_shouldConvertEntities() {
        ReadingRoom room = new ReadingRoom();
        room.setId(1L);
        room.setRoomName("一号阅览室");
        room.setFloor("2F");
        room.setStatus("OPEN");
        room.setTotalSeats(100);
        room.setAvailableSeats(60);

        doReturn(List.of(room)).when(readingRoomMapper).selectList(any());

        List<Map<String, Object>> rooms = seatService.getRooms(null);

        assertThat(rooms).hasSize(1);
        assertThat(rooms.get(0).get("name")).isEqualTo("一号阅览室");
        assertThat(rooms.get(0).get("availableSeats")).isEqualTo(60);
    }

    @Test
    @DisplayName("我的预约应转换为 VO")
    void getMyReservations_shouldTransform() {
        SeatReservation owned = new SeatReservation();
        owned.setId(11L);
        owned.setUserId(200L);
        owned.setSeatId(availableSeat.getId());
        owned.setSeatNo(availableSeat.getSeatNo());
        owned.setRoomId(availableSeat.getRoomId());
        owned.setReserveDate(LocalDate.now());
        owned.setStartTime(LocalTime.of(9, 0));
        owned.setEndTime(LocalTime.of(11, 0));
        owned.setStatus("RESERVED");

        doReturn(List.of(owned)).when(reservationMapper).selectList(any());

        List<SeatReservationVO> list = seatService.getMyReservations(200L, null);

        assertThat(list).hasSize(1);
        assertThat(list.get(0).getSeatNumber()).isEqualTo("A-01");
        assertThat(list.get(0).getStatus()).isEqualTo("RESERVED");
    }
}
