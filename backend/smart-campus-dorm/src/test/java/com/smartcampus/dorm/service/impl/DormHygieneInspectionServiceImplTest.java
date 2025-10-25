package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.entity.DormHygieneInspection;
import com.smartcampus.dorm.mapper.DormHygieneInspectionMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

/**
 * 宿舍卫生检查服务测试类
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍卫生检查服务测试")
class DormHygieneInspectionServiceImplTest {

    @Mock
    private DormHygieneInspectionMapper hygieneInspectionMapper;

    @InjectMocks
    private DormHygieneInspectionServiceImpl hygieneInspectionService;

    private DormHygieneInspection inspection;

    @BeforeEach
    public void setUp() {
        inspection = new DormHygieneInspection();
        inspection.setId(1L);
        inspection.setRoomId(101L);
        inspection.setInspectionDate(LocalDate.now());
        inspection.setScore(85);
        inspection.setInspectorId(1L);
        inspection.setInspectorName("张三");
        inspection.setPhotoUrls("http://example.com/photo1.jpg,http://example.com/photo2.jpg");
        inspection.setIssueDescription("地面有垃圾");
        inspection.setRectificationRequired(true);
        inspection.setRectificationDeadline(LocalDate.now().plusDays(3));
        inspection.setRectificationStatus(0);
    }

    @Test
    @DisplayName("创建卫生检查记录 - 成功")
    void createInspection_Success() {
        // Given
        given(hygieneInspectionMapper.insert(any(DormHygieneInspection.class))).willReturn(1);

        // When
        boolean result = hygieneInspectionService.createInspection(inspection);

        // Then
        assertThat(result).isTrue();
        verify(hygieneInspectionMapper).insert(inspection);
    }

    @Test
    @DisplayName("创建卫生检查记录 - 分数无效")
    void createInspection_InvalidScore() {
        // Given
        inspection.setScore(105);

        // When & Then
        assertThatThrownBy(() -> hygieneInspectionService.createInspection(inspection))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("分数必须在0-100之间");
    }

    @Test
    @DisplayName("创建卫生检查记录 - 房间ID为空")
    void createInspection_NullRoomId() {
        // Given
        inspection.setRoomId(null);

        // When & Then
        assertThatThrownBy(() -> hygieneInspectionService.createInspection(inspection))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("房间ID不能为空");
    }

    @Test
    @DisplayName("更新整改状态 - 成功")
    void updateRectificationStatus_Success() {
        // Given
        given(hygieneInspectionMapper.selectById(1L)).willReturn(inspection);
        given(hygieneInspectionMapper.updateById(any(DormHygieneInspection.class))).willReturn(1);

        // When
        boolean result = hygieneInspectionService.updateRectificationStatus(1L, 1, "已整改完成");

        // Then
        assertThat(result).isTrue();
        assertThat(inspection.getRectificationStatus()).isEqualTo(1);
        assertThat(inspection.getRectificationNote()).isEqualTo("已整改完成");
        verify(hygieneInspectionMapper).updateById(inspection);
    }

    @Test
    @DisplayName("更新整改状态 - 记录不存在")
    void updateRectificationStatus_NotFound() {
        // Given
        given(hygieneInspectionMapper.selectById(1L)).willReturn(null);

        // When & Then
        assertThatThrownBy(() -> hygieneInspectionService.updateRectificationStatus(1L, 1, "已整改"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("检查记录不存在");
    }

    @Test
    @DisplayName("查询房间卫生检查记录 - 成功")
    void getRoomInspections_Success() {
        // Given
        DormHygieneInspection inspection2 = new DormHygieneInspection();
        inspection2.setId(2L);
        inspection2.setRoomId(101L);
        inspection2.setScore(90);
        
        given(hygieneInspectionMapper.selectByRoomId(101L)).willReturn(Arrays.asList(inspection, inspection2));

        // When
        List<DormHygieneInspection> result = hygieneInspectionService.getRoomInspections(101L);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getRoomId()).isEqualTo(101L);
        assertThat(result.get(1).getRoomId()).isEqualTo(101L);
    }

    @Test
    @DisplayName("查询待整改记录 - 成功")
    void getPendingRectifications_Success() {
        // Given
        Page<DormHygieneInspection> page = new Page<>(1, 10);
        Page<DormHygieneInspection> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList(inspection));
        resultPage.setTotal(1);
        
        given(hygieneInspectionMapper.selectPendingRectifications(page)).willReturn(resultPage);

        // When
        Page<DormHygieneInspection> result = hygieneInspectionService.getPendingRectifications(page);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getTotal()).isEqualTo(1);
    }

    @Test
    @DisplayName("查询日期范围内的检查记录 - 成功")
    void getInspectionsByDateRange_Success() {
        // Given
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();
        
        given(hygieneInspectionMapper.selectByDateRange(startDate, endDate))
            .willReturn(Arrays.asList(inspection));

        // When
        List<DormHygieneInspection> result = hygieneInspectionService.getInspectionsByDateRange(startDate, endDate);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getInspectionDate()).isAfterOrEqualTo(startDate);
        assertThat(result.get(0).getInspectionDate()).isBeforeOrEqualTo(endDate);
    }

    @Test
    @DisplayName("计算房间平均分数 - 成功")
    void calculateAverageScore_Success() {
        // Given
        given(hygieneInspectionMapper.selectAverageScoreByRoomId(101L, null, null)).willReturn(87.5);

        // When
        double result = hygieneInspectionService.calculateAverageScore(101L, null, null);

        // Then
        assertThat(result).isEqualTo(87.5);
    }

    @Test
    @DisplayName("获取卫生排名 - 成功")
    void getHygieneRanking_Success() {
        // Given
        LocalDate startDate = LocalDate.now().minusMonths(1);
        LocalDate endDate = LocalDate.now();
        
        // Mock排名数据
        List<Object> ranking = Arrays.asList(
            Arrays.asList(101L, "A101", 95.0),
            Arrays.asList(102L, "A102", 90.0)
        );
        
        given(hygieneInspectionMapper.selectHygieneRanking(startDate, endDate, 10)).willReturn(ranking);

        // When
        List<Object> result = hygieneInspectionService.getHygieneRanking(startDate, endDate, 10);

        // Then
        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("删除检查记录 - 成功")
    void deleteInspection_Success() {
        // Given
        given(hygieneInspectionMapper.deleteById(1L)).willReturn(1);

        // When
        boolean result = hygieneInspectionService.deleteInspection(1L);

        // Then
        assertThat(result).isTrue();
        verify(hygieneInspectionMapper).deleteById(1L);
    }
}
