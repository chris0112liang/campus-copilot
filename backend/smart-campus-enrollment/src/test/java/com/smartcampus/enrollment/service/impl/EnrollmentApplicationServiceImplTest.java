package com.smartcampus.enrollment.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.enrollment.dto.FreshmanSubmitDTO;
import com.smartcampus.enrollment.dto.GreenChannelApplicationDTO;
import com.smartcampus.enrollment.entity.FreshmanInfo;
import com.smartcampus.enrollment.enums.FreshmanStatus;
import com.smartcampus.enrollment.mapper.CheckinProcessMapper;
import com.smartcampus.enrollment.mapper.DormPreallocationMapper;
import com.smartcampus.enrollment.mapper.FreshmanInfoMapper;
import com.smartcampus.enrollment.service.GreenChannelService;
import com.smartcampus.enrollment.vo.CheckinProgressVO;
import com.smartcampus.enrollment.vo.DormOptionVO;
import com.smartcampus.dorm.mapper.DormBuildingMapper;
import com.smartcampus.dorm.mapper.DormRoomMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 迎新申请服务测试类
 * TDD开发：先写测试，后写实现
 *
 * @author BaSui
 * @date 2025-10-18
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("迎新申请服务测试")
@MockitoSettings(strictness = Strictness.LENIENT)
class EnrollmentApplicationServiceImplTest {

    @InjectMocks
    private EnrollmentApplicationServiceImpl enrollmentApplicationService;

    @Mock
    private DormBuildingMapper dormBuildingMapper;

    @Mock
    private DormRoomMapper dormRoomMapper;

    @Mock
    private FreshmanInfoMapper freshmanInfoMapper;

    @Mock
    private DormPreallocationMapper dormPreallocationMapper;

    @Mock
    private CheckinProcessMapper checkinProcessMapper;

    @Mock
    private GreenChannelService greenChannelService;

    // ==================== 1. 提交新生信息 ====================

    @Test
    @DisplayName("提交新生信息-成功")
    void testSubmitFreshmanInfo_Success() {
        // Given
        FreshmanSubmitDTO dto = createValidSubmitDTO();
        
        // Mock: 身份证号不存在（可以创建）
        when(freshmanInfoMapper.selectByIdCard(dto.getIdCard())).thenReturn(null);
        when(freshmanInfoMapper.insert(any(FreshmanInfo.class))).thenAnswer(invocation -> {
            FreshmanInfo freshman = invocation.getArgument(0);
            ReflectionTestUtils.setField(freshman, "id", 1L); // 模拟数据库自动生成ID
            return 1;
        });

        // When
        Long freshmanId = enrollmentApplicationService.submitFreshmanInfo(dto);

        // Then
        assertThat(freshmanId).isNotNull();
        assertThat(freshmanId).isEqualTo(1L);
    }

@DisplayName("提交新生信息-身份证号重复")
    void testSubmitFreshmanInfo_DuplicateIdCard() {
        // Given
        FreshmanSubmitDTO dto = createValidSubmitDTO();
        
        FreshmanInfo existingFreshman = new FreshmanInfo();
        ReflectionTestUtils.setField(existingFreshman, "id", 1L);
        existingFreshman.setIdCard(dto.getIdCard());
        when(freshmanInfoMapper.selectByIdCard(dto.getIdCard())).thenReturn(existingFreshman);

        // When & Then
        assertThatThrownBy(() -> enrollmentApplicationService.submitFreshmanInfo(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("身份证号已存在");
    }

@DisplayName("提交新生信息-无效数据")
    void testSubmitFreshmanInfo_InvalidData() {
        // Given
        FreshmanSubmitDTO dto = new FreshmanSubmitDTO();
        dto.setIdCard("123"); // 无效的身份证号

        // When & Then
        assertThatThrownBy(() -> enrollmentApplicationService.submitFreshmanInfo(dto))
                .isInstanceOf(BusinessException.class);
    }

    // ==================== 2. 上传照片 ====================

@DisplayName("上传照片-成功")
    void testUploadPhoto_Success() {
        // Given
        Long freshmanId = 1L;
        MockMultipartFile photo = new MockMultipartFile(
                "photo",
                "test.jpg",
                "image/jpeg",
                "test image content".getBytes()
        );

        FreshmanInfo freshman = new FreshmanInfo();
        ReflectionTestUtils.setField(freshman, "id", freshmanId);
        freshman.setStatus(FreshmanStatus.PENDING);
        when(freshmanInfoMapper.selectById(freshmanId)).thenReturn(freshman);

        // When
        String photoUrl = enrollmentApplicationService.uploadPhoto(freshmanId, photo);

        // Then
        assertThat(photoUrl).isNotNull();
        assertThat(photoUrl).contains(".jpg");
    }

@DisplayName("上传照片-无效格式")
    void testUploadPhoto_InvalidFormat() {
        // Given
        Long freshmanId = 1L;
        MockMultipartFile photo = new MockMultipartFile(
                "photo",
                "test.txt",
                "text/plain",
                "test text content".getBytes()
        );

        // Mock: 新生存在
        FreshmanInfo freshman = new FreshmanInfo();
        ReflectionTestUtils.setField(freshman, "id", freshmanId);
        when(freshmanInfoMapper.selectById(freshmanId)).thenReturn(freshman);

        // When & Then
        assertThatThrownBy(() -> enrollmentApplicationService.uploadPhoto(freshmanId, photo))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("仅支持图片格式");
    }

@DisplayName("上传照片-文件过大")
    void testUploadPhoto_FileTooLarge() {
        // Given
        Long freshmanId = 1L;
        byte[] largeContent = new byte[6 * 1024 * 1024]; // 6MB
        MockMultipartFile photo = new MockMultipartFile(
                "photo",
                "test.jpg",
                "image/jpeg",
                largeContent
        );

        // Mock: 新生存在
        FreshmanInfo freshman = new FreshmanInfo();
        ReflectionTestUtils.setField(freshman, "id", freshmanId);
        when(freshmanInfoMapper.selectById(freshmanId)).thenReturn(freshman);

        // When & Then
        assertThatThrownBy(() -> enrollmentApplicationService.uploadPhoto(freshmanId, photo))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("文件大小不能超过");
    }

    // ==================== 3. 获取可选宿舍列表 ====================

@DisplayName("获取可选宿舍列表-成功")
    void testGetDormOptions_Success() {
        // Given
        Long freshmanId = 1L;
        
        FreshmanInfo freshman = new FreshmanInfo();
        ReflectionTestUtils.setField(freshman, "id", freshmanId);
        freshman.setGender(1); // 男生
        when(freshmanInfoMapper.selectById(freshmanId)).thenReturn(freshman);

        // Mock: 有可用的男生宿舍楼
        com.smartcampus.dorm.entity.DormBuilding building1 = new com.smartcampus.dorm.entity.DormBuilding();
        building1.setId(1L);
        building1.setBuildingName("1号楼");
        building1.setGender(1);
        
        com.smartcampus.dorm.entity.DormRoom room1 = new com.smartcampus.dorm.entity.DormRoom();
        room1.setId(1L);
        room1.setBuildingId(1L);
        room1.setRoomNumber("101");
        room1.setCapacity(4);
        room1.setOccupied(2);
        room1.setFloor(1);
        room1.setStatus(1);
        room1.setRoomType("1");
        
        when(dormBuildingMapper.selectList(any())).thenReturn(List.of(building1));
        when(dormRoomMapper.selectList(any())).thenReturn(List.of(room1));

        // When
        List<DormOptionVO> options = enrollmentApplicationService.getDormOptions(freshmanId);

        // Then
        assertThat(options).isNotNull();
        assertThat(options).isNotEmpty();
    }

@DisplayName("获取可选宿舍列表-无可用宿舍")
    void testGetDormOptions_NoAvailableDorms() {
        // Given
        Long freshmanId = 1L;
        
        FreshmanInfo freshman = new FreshmanInfo();
        ReflectionTestUtils.setField(freshman, "id", freshmanId);
        freshman.setGender(1);
        when(freshmanInfoMapper.selectById(freshmanId)).thenReturn(freshman);
        // Mock: 所有宿舍已满

        // When
        List<DormOptionVO> options = enrollmentApplicationService.getDormOptions(freshmanId);

        // Then
        assertThat(options).isEmpty();
    }

@DisplayName("获取可选宿舍列表-按性别过滤")
    void testGetDormOptions_FilterByGender() {
        // Given
        Long freshmanId = 1L;
        
        FreshmanInfo freshman = new FreshmanInfo();
        ReflectionTestUtils.setField(freshman, "id", freshmanId);
        freshman.setGender(0); // 女生
        when(freshmanInfoMapper.selectById(freshmanId)).thenReturn(freshman);

        // When
        List<DormOptionVO> options = enrollmentApplicationService.getDormOptions(freshmanId);

        // Then
        assertThat(options).isNotNull();
        assertThat(options).allMatch(opt -> opt.getGenderReq() == 0); // 所有宿舍都是女生宿舍
    }

    // ==================== 4. 预选宿舍 ====================

@DisplayName("预选宿舍-成功")
    void testSelectDorm_Success() {
        // Given
        Long freshmanId = 1L;
        Long dormId = 100L;
        
        FreshmanInfo freshman = new FreshmanInfo();
        ReflectionTestUtils.setField(freshman, "id", freshmanId);
        freshman.setGender(1);
        when(freshmanInfoMapper.selectById(freshmanId)).thenReturn(freshman);
        
        when(dormPreallocationMapper.selectByFreshmanId(freshmanId)).thenReturn(null);

        // When & Then - 不应抛出异常
        enrollmentApplicationService.selectDorm(freshmanId, dormId);
    }

@DisplayName("预选宿舍-宿舍不可用")
    void testSelectDorm_DormNotAvailable() {
        // Given
        Long freshmanId = 1L;
        Long dormId = 999L; // 不存在的宿舍

        // When & Then
        assertThatThrownBy(() -> enrollmentApplicationService.selectDorm(freshmanId, dormId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("宿舍不存在或不可用");
    }

@DisplayName("预选宿舍-已选择过宿舍")
    void testSelectDorm_AlreadySelected() {
        // Given
        Long freshmanId = 1L;
        Long dormId = 100L;
        
        // Mock: 已经选择过宿舍
        when(dormPreallocationMapper.selectByFreshmanId(freshmanId)).thenReturn(new com.smartcampus.enrollment.entity.DormPreallocation());

        // When & Then
        assertThatThrownBy(() -> enrollmentApplicationService.selectDorm(freshmanId, dormId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已经选择过宿舍");
    }

@DisplayName("预选宿舍-性别不匹配")
    void testSelectDorm_GenderMismatch() {
        // Given
        Long freshmanId = 1L;
        Long dormId = 100L;
        
        FreshmanInfo freshman = new FreshmanInfo();
        ReflectionTestUtils.setField(freshman, "id", freshmanId);
        freshman.setGender(1); // 男生
        when(freshmanInfoMapper.selectById(freshmanId)).thenReturn(freshman);
        
        // Mock: 宿舍是女生宿舍

        // When & Then
        assertThatThrownBy(() -> enrollmentApplicationService.selectDorm(freshmanId, dormId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("性别不匹配");
    }

    // ==================== 5. 申请绿色通道 ====================

@DisplayName("申请绿色通道-成功")
    void testApplyGreenChannel_Success() {
        // Given
        GreenChannelApplicationDTO dto = new GreenChannelApplicationDTO();
        dto.setFreshmanId(1L);
        dto.setStudentId(1L);
        dto.setAcademicYear("2024-2025");
        dto.setSemester(1);
        dto.setApplicationReason("家庭困难");
        dto.setDeferAmount(java.math.BigDecimal.valueOf(5000));

        // When
        Long applicationId = enrollmentApplicationService.applyGreenChannel(dto);

        // Then
        assertThat(applicationId).isNotNull();
        assertThat(applicationId).isGreaterThan(0L);
    }

@DisplayName("申请绿色通道-已申请过")
    void testApplyGreenChannel_AlreadyApplied() {
        // Given
        GreenChannelApplicationDTO dto = new GreenChannelApplicationDTO();
        dto.setFreshmanId(1L);

        // Mock: 已经申请过绿色通道

        // When & Then
        assertThatThrownBy(() -> enrollmentApplicationService.applyGreenChannel(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已经申请过绿色通道");
    }

@DisplayName("申请绿色通道-无效原因")
    void testApplyGreenChannel_InvalidReason() {
        // Given
        GreenChannelApplicationDTO dto = new GreenChannelApplicationDTO();
        dto.setFreshmanId(1L);
        dto.setStudentId(1L);
        dto.setAcademicYear("2024-2025");
        dto.setSemester(1);
        dto.setApplicationReason(""); // 空原因
        dto.setDeferAmount(java.math.BigDecimal.valueOf(5000));

        // When & Then
        assertThatThrownBy(() -> enrollmentApplicationService.applyGreenChannel(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("申请原因不能为空");
    }

    // ==================== 6. 获取报到进度 ====================

@DisplayName("获取报到进度-成功")
    void testGetCheckinProgress_Success() {
        // Given
        Long freshmanId = 1L;
        
        FreshmanInfo freshman = new FreshmanInfo();
        ReflectionTestUtils.setField(freshman, "id", freshmanId);
        freshman.setStatus(FreshmanStatus.REGISTERED);
        when(freshmanInfoMapper.selectById(freshmanId)).thenReturn(freshman);

        // When
        CheckinProgressVO progress = enrollmentApplicationService.getCheckinProgress(freshmanId);

        // Then
        assertThat(progress).isNotNull();
        assertThat(progress.getTotalSteps()).isEqualTo(7);
        assertThat(progress.getSteps()).hasSize(7);
    }

@DisplayName("获取报到进度-未开始")
    void testGetCheckinProgress_NotStarted() {
        // Given
        Long freshmanId = 1L;
        
        FreshmanInfo freshman = new FreshmanInfo();
        ReflectionTestUtils.setField(freshman, "id", freshmanId);
        freshman.setStatus(FreshmanStatus.PENDING);
        when(freshmanInfoMapper.selectById(freshmanId)).thenReturn(freshman);

        // When
        CheckinProgressVO progress = enrollmentApplicationService.getCheckinProgress(freshmanId);

        // Then
        assertThat(progress).isNotNull();
        assertThat(progress.getCompletedSteps()).isEqualTo(0);
        assertThat(progress.getProgress()).isEqualByComparingTo(java.math.BigDecimal.ZERO);
    }

@DisplayName("获取报到进度-已完成")
    void testGetCheckinProgress_Completed() {
        // Given
        Long freshmanId = 1L;
        
        FreshmanInfo freshman = new FreshmanInfo();
        ReflectionTestUtils.setField(freshman, "id", freshmanId);
        freshman.setStatus(FreshmanStatus.REGISTERED);
        when(freshmanInfoMapper.selectById(freshmanId)).thenReturn(freshman);

        // When
        CheckinProgressVO progress = enrollmentApplicationService.getCheckinProgress(freshmanId);

        // Then
        assertThat(progress).isNotNull();
        assertThat(progress.getCompletedSteps()).isEqualTo(7);
        assertThat(progress.getProgress()).isEqualByComparingTo(new java.math.BigDecimal("100.00"));
        assertThat(progress.getStatus()).isEqualTo("已完成");
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建有效的新生提交DTO
     */
    private FreshmanSubmitDTO createValidSubmitDTO() {
        FreshmanSubmitDTO dto = new FreshmanSubmitDTO();
        dto.setName("张三");
        dto.setIdCard("110101200001011234");
        dto.setGender(1);
        dto.setBirthDate(LocalDate.of(2000, 1, 1));
        dto.setAdmissionTicketNo("2024010112345678");
        dto.setAdmissionYear(2024);
        dto.setMajorId(1L);
        dto.setPhone("13800138000");
        dto.setEmail("zhangsan@example.com");
        dto.setHomeAddress("北京市朝阳区");
        dto.setParentName("张父");
        dto.setParentPhone("13900139000");
        dto.setParentRelation("父亲");
        dto.setNeedPickup(true);
        dto.setArrivalStation("北京站");
        dto.setArrivalDate(LocalDate.of(2024, 9, 1));
        dto.setArrivalTime(LocalTime.of(10, 0));
        return dto;
    }
}
