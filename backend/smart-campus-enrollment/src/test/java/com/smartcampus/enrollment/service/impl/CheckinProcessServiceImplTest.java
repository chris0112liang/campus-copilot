package com.smartcampus.enrollment.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.enrollment.entity.CheckinProcess;
import com.smartcampus.enrollment.enums.CheckinDeptCode;
import com.smartcampus.enrollment.enums.CheckinStepStatus;
import com.smartcampus.enrollment.mapper.CheckinProcessMapper;
import com.smartcampus.enrollment.mapper.DeptSignRecordMapper;
import com.smartcampus.enrollment.vo.CheckinProcessVO;
import com.smartcampus.enrollment.vo.CheckinStatisticsVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 报到流程服务单元测试
 * 
 * 改为纯单元测试，不依赖Spring Boot上下文
 * TDD开发：先写测试，后写实现
 *
 * @author BaSui
 * @date 2025-10-18
 * @updated 2025-10-20
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("报到流程服务测试")
@MockitoSettings(strictness = Strictness.LENIENT)
class CheckinProcessServiceImplTest {

    @InjectMocks
    private CheckinProcessServiceImpl checkinProcessService;

    @Mock
    private CheckinProcessMapper checkinProcessMapper;

    @Mock
    private DeptSignRecordMapper deptSignRecordMapper;

    // ==================== 1. 查询报到流程 ====================

    @Test
    @DisplayName("查询报到流程-成功")
    void testGetCheckinProcess_Success() {
        // Given
        Long studentId = 1L;
        
        CheckinProcess process = createMockCheckinProcess(studentId);
        when(checkinProcessMapper.selectByStudentIdAndYear(eq(studentId), any())).thenReturn(process);

        // When
        CheckinProcessVO vo = checkinProcessService.getCheckinProcess(studentId);

        // Then
        assertThat(vo).isNotNull();
        assertThat(vo.getStudentId()).isEqualTo(studentId);
        assertThat(vo.getTotalSteps()).isEqualTo(7);
        assertThat(vo.getSteps()).hasSize(7);
    }

    @Test
    @DisplayName("查询报到流程-进行中")
    void testGetCheckinProcess_InProgress() {
        // Given
        Long studentId = 1L;
        
        CheckinProcess process = createMockCheckinProcess(studentId);
        process.setFinanceStatus(CheckinStepStatus.COMPLETED);
        process.setDormStatus(CheckinStepStatus.COMPLETED);
        process.setCompletedSteps(2);
        when(checkinProcessMapper.selectByStudentIdAndYear(eq(studentId), any())).thenReturn(process);

        // When
        CheckinProcessVO vo = checkinProcessService.getCheckinProcess(studentId);

        // Then
        assertThat(vo).isNotNull();
        assertThat(vo.getCompletedSteps()).isEqualTo(2);
        assertThat(vo.getNextStep()).isEqualTo("教务报到");
    }

    @Test
    @DisplayName("查询报到流程-已完成")
    void testGetCheckinProcess_Completed() {
        // Given
        Long studentId = 1L;
        
        CheckinProcess process = createMockCheckinProcess(studentId);
        process.setFinanceStatus(CheckinStepStatus.COMPLETED);
        process.setDormStatus(CheckinStepStatus.COMPLETED);
        process.setEducationStatus(CheckinStepStatus.COMPLETED);
        process.setLibraryStatus(CheckinStepStatus.COMPLETED);
        process.setCardStatus(CheckinStepStatus.COMPLETED);
        process.setPhotoStatus(CheckinStepStatus.COMPLETED);
        process.setCompletionStatus(CheckinStepStatus.COMPLETED);
        process.setCompletedSteps(7);
        process.setStatus("COMPLETED");
        when(checkinProcessMapper.selectByStudentIdAndYear(eq(studentId), any())).thenReturn(process);

        // When
        CheckinProcessVO vo = checkinProcessService.getCheckinProcess(studentId);

        // Then
        assertThat(vo).isNotNull();
        assertThat(vo.getCompletedSteps()).isEqualTo(7);
        assertThat(vo.getStatus()).isEqualTo("COMPLETED");
        assertThat(vo.getNextStep()).isNull();
    }

    @Test
    @DisplayName("查询报到流程-学生不存在")
    void testGetCheckinProcess_StudentNotFound() {
        // Given
        Long studentId = 999L;
        
        when(checkinProcessMapper.selectByStudentIdAndYear(eq(studentId), any())).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> checkinProcessService.getCheckinProcess(studentId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("报到流程不存在");
    }

    // ==================== 2. 部门签到 ====================

    @Test
    @DisplayName("部门签到-成功")
    void testSignByDepartment_Success() {
        // Given
        Long studentId = 1L;
        String deptCode = CheckinDeptCode.FINANCE.getCode();
        Long operatorId = 100L;
        String operatorName = "张老师";
        
        CheckinProcess process = createMockCheckinProcess(studentId);
        when(checkinProcessMapper.selectByStudentIdAndYear(eq(studentId), any())).thenReturn(process);
        when(checkinProcessMapper.updateById(any(CheckinProcess.class))).thenReturn(1);
        when(deptSignRecordMapper.insert(any(com.smartcampus.enrollment.entity.DeptSignRecord.class))).thenReturn(1);

        // When
        checkinProcessService.signByDepartment(studentId, deptCode, operatorId, operatorName);

        // Then
        verify(checkinProcessMapper).updateById(any(CheckinProcess.class));
        verify(deptSignRecordMapper).insert(any(com.smartcampus.enrollment.entity.DeptSignRecord.class));
    }

    @Test
    @DisplayName("部门签到-已签到过")
    void testSignByDepartment_AlreadySigned() {
        // Given
        Long studentId = 1L;
        String deptCode = CheckinDeptCode.FINANCE.getCode();
        
        CheckinProcess process = createMockCheckinProcess(studentId);
        process.setFinanceStatus(CheckinStepStatus.COMPLETED);
        process.setFinanceTime(LocalDateTime.now());
        when(checkinProcessMapper.selectByStudentIdAndYear(eq(studentId), any())).thenReturn(process);

        // When & Then
        assertThatThrownBy(() -> checkinProcessService.signByDepartment(studentId, deptCode, 100L, "张老师"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已经签到过");
    }

    @Test
    @DisplayName("部门签到-无效部门代码")
    void testSignByDepartment_InvalidDeptCode() {
        // Given
        Long studentId = 1L;
        String invalidDeptCode = "INVALID";

        // When & Then
        assertThatThrownBy(() -> checkinProcessService.signByDepartment(studentId, invalidDeptCode, 100L, "张老师"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid dept code");
    }

    @Test
    @DisplayName("部门签到-前置步骤未完成")
    void testSignByDepartment_PreviousStepNotCompleted() {
        // Given
        Long studentId = 1L;
        String deptCode = CheckinDeptCode.DORM.getCode(); // 第2步
        
        CheckinProcess process = createMockCheckinProcess(studentId);
        // 第1步（财务）未完成
        when(checkinProcessMapper.selectByStudentIdAndYear(eq(studentId), any())).thenReturn(process);

        // When & Then
        assertThatThrownBy(() -> checkinProcessService.signByDepartment(studentId, deptCode, 100L, "张老师"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("请先完成前置步骤");
    }

    @Test
    @DisplayName("部门签到-所有步骤完成自动触发报到完成")
    void testSignByDepartment_AutoCompleteWhenAllSigned() {
        // Given
        Long studentId = 1L;
        String deptCode = CheckinDeptCode.COMPLETION.getCode(); // 最后一步
        
        CheckinProcess process = createMockCheckinProcess(studentId);
        // 前6步都已完成
        process.setFinanceStatus(CheckinStepStatus.COMPLETED);
        process.setDormStatus(CheckinStepStatus.COMPLETED);
        process.setEducationStatus(CheckinStepStatus.COMPLETED);
        process.setLibraryStatus(CheckinStepStatus.COMPLETED);
        process.setCardStatus(CheckinStepStatus.COMPLETED);
        process.setPhotoStatus(CheckinStepStatus.COMPLETED);
        process.setCompletedSteps(6);
        when(checkinProcessMapper.selectByStudentIdAndYear(eq(studentId), any())).thenReturn(process);
        when(checkinProcessMapper.updateById(any(CheckinProcess.class))).thenReturn(1);
        when(deptSignRecordMapper.insert(any(com.smartcampus.enrollment.entity.DeptSignRecord.class))).thenReturn(1);

        // When
        checkinProcessService.signByDepartment(studentId, deptCode, 100L, "张老师");

        // Then
        verify(checkinProcessMapper).updateById((CheckinProcess) argThat(p -> 
            "COMPLETED".equals(((CheckinProcess) p).getStatus()) && ((CheckinProcess) p).getCompletedSteps() == 7
        ));
    }

    // ==================== 3. 获取报到统计 ====================

    @Test
    @DisplayName("获取报到统计-成功")
    void testGetStatistics_Success() {
        // Given
        Integer year = 2024;

        // When
        CheckinStatisticsVO statistics = checkinProcessService.getStatistics(year);

        // Then
        assertThat(statistics).isNotNull();
        assertThat(statistics.getYear()).isEqualTo(year);
        assertThat(statistics.getTotalStudents()).isGreaterThanOrEqualTo(0);
        assertThat(statistics.getCheckedInStudents()).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("获取报到统计-按年份")
    void testGetStatistics_ByYear() {
        // Given
        Integer year = 2024;

        // When
        CheckinStatisticsVO statistics = checkinProcessService.getStatistics(year);

        // Then
        assertThat(statistics).isNotNull();
        assertThat(statistics.getYear()).isEqualTo(year);
    }

    @Test
    @DisplayName("获取报到统计-按部门")
    void testGetStatistics_ByDept() {
        // Given
        Integer year = 2024;

        // When
        CheckinStatisticsVO statistics = checkinProcessService.getStatistics(year);

        // Then
        assertThat(statistics).isNotNull();
        assertThat(statistics.getDeptStatistics()).isNotNull();
        assertThat(statistics.getDeptStatistics()).hasSize(7); // 7个部门
    }

    // ==================== 4. 初始化报到流程 ====================

    @Test
    @DisplayName("初始化报到流程-成功")
    void testInitCheckinProcess_Success() {
        // Given
        Long studentId = 1L;
        Integer year = 2024;
        
        when(checkinProcessMapper.selectByStudentIdAndYear(studentId, year)).thenReturn(null);
        when(checkinProcessMapper.insert(any(CheckinProcess.class))).thenAnswer(invocation -> {
            CheckinProcess process = invocation.getArgument(0);
            ReflectionTestUtils.setField(process, "id", 1L); // 模拟数据库自动生成ID
            return 1;
        });

        // When
        Long processId = checkinProcessService.initCheckinProcess(studentId, year);

        // Then
        assertThat(processId).isNotNull();
        verify(checkinProcessMapper).insert(any(CheckinProcess.class));
    }

    @Test
    @DisplayName("初始化报到流程-已存在")
    void testInitCheckinProcess_AlreadyExists() {
        // Given
        Long studentId = 1L;
        Integer year = 2024;
        
        CheckinProcess existingProcess = createMockCheckinProcess(studentId);
        when(checkinProcessMapper.selectByStudentIdAndYear(studentId, year)).thenReturn(existingProcess);

        // When & Then
        assertThatThrownBy(() -> checkinProcessService.initCheckinProcess(studentId, year))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("报到流程已存在");
    }

    // ==================== 5. 跳过步骤 ====================

    @Test
    @DisplayName("跳过步骤-成功")
    void testSkipStep_Success() {
        // Given
        Long studentId = 1L;
        String deptCode = CheckinDeptCode.LIBRARY.getCode();
        String reason = "特殊原因";
        
        CheckinProcess process = createMockCheckinProcess(studentId);
        when(checkinProcessMapper.selectByStudentIdAndYear(eq(studentId), any())).thenReturn(process);
        when(checkinProcessMapper.updateById(any(CheckinProcess.class))).thenReturn(1);

        // When
        checkinProcessService.skipStep(studentId, deptCode, reason);

        // Then
        verify(checkinProcessMapper).updateById((CheckinProcess) argThat(p -> 
            CheckinStepStatus.SKIPPED.equals(((CheckinProcess) p).getLibraryStatus())
        ));
    }

    @Test
    @DisplayName("跳过步骤-已完成不能跳过")
    void testSkipStep_CannotSkipCompletedStep() {
        // Given
        Long studentId = 1L;
        String deptCode = CheckinDeptCode.FINANCE.getCode();
        
        CheckinProcess process = createMockCheckinProcess(studentId);
        process.setFinanceStatus(CheckinStepStatus.COMPLETED);
        when(checkinProcessMapper.selectByStudentIdAndYear(eq(studentId), any())).thenReturn(process);

        // When & Then
        assertThatThrownBy(() -> checkinProcessService.skipStep(studentId, deptCode, "原因"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已完成的步骤不能跳过");
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建模拟报到流程
     */
    private CheckinProcess createMockCheckinProcess(Long studentId) {
        CheckinProcess process = new CheckinProcess();
        ReflectionTestUtils.setField(process, "id", 1L);
        process.setStudentId(studentId);
        process.setCheckinYear(2024);
        process.setStatus("IN_PROGRESS");
        process.setTotalSteps(7);
        process.setCompletedSteps(0);
        
        // 所有步骤初始状态为PENDING
        process.setFinanceStatus(CheckinStepStatus.PENDING);
        process.setDormStatus(CheckinStepStatus.PENDING);
        process.setEducationStatus(CheckinStepStatus.PENDING);
        process.setLibraryStatus(CheckinStepStatus.PENDING);
        process.setCardStatus(CheckinStepStatus.PENDING);
        process.setPhotoStatus(CheckinStepStatus.PENDING);
        process.setCompletionStatus(CheckinStepStatus.PENDING);
        
        return process;
    }
}
