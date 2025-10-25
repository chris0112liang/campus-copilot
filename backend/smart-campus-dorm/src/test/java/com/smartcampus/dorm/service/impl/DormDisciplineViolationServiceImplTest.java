package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.entity.DormDisciplineViolation;
import com.smartcampus.dorm.mapper.DormDisciplineViolationMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

/**
 * 宿舍违纪记录服务测试类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍违纪记录服务测试")
class DormDisciplineViolationServiceImplTest {

    @Mock
    private DormDisciplineViolationMapper violationMapper;

    @InjectMocks
    private DormDisciplineViolationServiceImpl violationService;

    private DormDisciplineViolation violation;

    @BeforeEach
    public void setUp() {
        violation = new DormDisciplineViolation();
        violation.setId(1L);
        violation.setStudentId(1001L);
        violation.setStudentName("张三");
        violation.setRoomId(101L);
        violation.setViolationType(1);
        violation.setViolationTime(LocalDateTime.now());
        violation.setDescription("晚归30分钟");
        violation.setSeverityLevel(1);
        violation.setPenalty("警告");
        violation.setReporterId(1L);
        violation.setReporterName("李四");
        violation.setStatus(0);
    }

    @Test
    @DisplayName("创建违纪记录 - 成功")
    void createViolation_Success() {
        // Given
        given(violationMapper.insert(any(DormDisciplineViolation.class))).willReturn(1);

        // When
        boolean result = violationService.createViolation(violation);

        // Then
        assertThat(result).isTrue();
        verify(violationMapper).insert(violation);
    }

    @Test
    @DisplayName("创建违纪记录 - 学生ID为空")
    void createViolation_NullStudentId() {
        // Given
        violation.setStudentId(null);

        // When & Then
        assertThatThrownBy(() -> violationService.createViolation(violation))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("学生ID不能为空");
    }

    @Test
    @DisplayName("创建违纪记录 - 违纪类型无效")
    void createViolation_InvalidType() {
        // Given
        violation.setViolationType(99);

        // When & Then
        assertThatThrownBy(() -> violationService.createViolation(violation))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("违纪类型无效");
    }

    @Test
    @DisplayName("更新处理状态 - 成功")
    void updateHandleStatus_Success() {
        // Given
        given(violationMapper.selectById(1L)).willReturn(violation);
        given(violationMapper.updateById(any(DormDisciplineViolation.class))).willReturn(1);

        // When
        boolean result = violationService.updateHandleStatus(1L, 1, "已处理完毕", 1L, "王五");

        // Then
        assertThat(result).isTrue();
        assertThat(violation.getStatus()).isEqualTo(1);
        assertThat(violation.getHandleNote()).isEqualTo("已处理完毕");
        assertThat(violation.getHandlerId()).isEqualTo(1L);
        assertThat(violation.getHandlerName()).isEqualTo("王五");
        verify(violationMapper).updateById(violation);
    }

    @Test
    @DisplayName("更新处理状态 - 记录不存在")
    void updateHandleStatus_NotFound() {
        // Given
        given(violationMapper.selectById(1L)).willReturn(null);

        // When & Then
        assertThatThrownBy(() -> violationService.updateHandleStatus(1L, 1, "已处理", 1L, "王五"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("违纪记录不存在");
    }

    @Test
    @DisplayName("查询学生违纪记录 - 成功")
    void getStudentViolations_Success() {
        // Given
        DormDisciplineViolation violation2 = new DormDisciplineViolation();
        violation2.setId(2L);
        violation2.setStudentId(1001L);
        
        given(violationMapper.selectByStudentId(1001L)).willReturn(Arrays.asList(violation, violation2));

        // When
        List<DormDisciplineViolation> result = violationService.getStudentViolations(1001L);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getStudentId()).isEqualTo(1001L);
        assertThat(result.get(1).getStudentId()).isEqualTo(1001L);
    }

    @Test
    @DisplayName("查询房间违纪记录 - 成功")
    void getRoomViolations_Success() {
        // Given
        given(violationMapper.selectByRoomId(101L)).willReturn(Arrays.asList(violation));

        // When
        List<DormDisciplineViolation> result = violationService.getRoomViolations(101L);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRoomId()).isEqualTo(101L);
    }

    @Test
    @DisplayName("按类型查询违纪记录 - 成功")
    void getViolationsByType_Success() {
        // Given
        Page<DormDisciplineViolation> page = new Page<>(1, 10);
        Page<DormDisciplineViolation> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList(violation));
        resultPage.setTotal(1);
        
        given(violationMapper.selectByType(page, 1)).willReturn(resultPage);

        // When
        Page<DormDisciplineViolation> result = violationService.getViolationsByType(page, 1);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getRecords().get(0).getViolationType()).isEqualTo(1);
    }

    @Test
    @DisplayName("查询待处理违纪记录 - 成功")
    void getPendingViolations_Success() {
        // Given
        Page<DormDisciplineViolation> page = new Page<>(1, 10);
        Page<DormDisciplineViolation> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList(violation));
        resultPage.setTotal(1);
        
        given(violationMapper.selectPending(page)).willReturn(resultPage);

        // When
        Page<DormDisciplineViolation> result = violationService.getPendingViolations(page);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getTotal()).isEqualTo(1);
    }

    @Test
    @DisplayName("统计学生违纪次数 - 成功")
    void countStudentViolations_Success() {
        // Given
        given(violationMapper.countByStudentId(1001L, null, null)).willReturn(5);

        // When
        int result = violationService.countStudentViolations(1001L, null, null);

        // Then
        assertThat(result).isEqualTo(5);
    }

    @Test
    @DisplayName("查询高频违纪学生 - 成功")
    void getFrequentViolators_Success() {
        // Given
        List<Object> violators = Arrays.asList(
            Arrays.asList(1001L, "张三", 5),
            Arrays.asList(1002L, "李四", 3)
        );
        
        given(violationMapper.selectFrequentViolators(null, null, 10)).willReturn(violators);

        // When
        List<Object> result = violationService.getFrequentViolators(null, null, 10);

        // Then
        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("删除违纪记录 - 成功")
    void deleteViolation_Success() {
        // Given
        given(violationMapper.deleteById(1L)).willReturn(1);

        // When
        boolean result = violationService.deleteViolation(1L);

        // Then
        assertThat(result).isTrue();
        verify(violationMapper).deleteById(1L);
    }
}
