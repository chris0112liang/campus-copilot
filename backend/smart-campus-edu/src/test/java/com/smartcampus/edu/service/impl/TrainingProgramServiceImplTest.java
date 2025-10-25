package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.common.model.entity.base.LoginUser;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.TrainingProgram;
import com.smartcampus.edu.entity.TrainingProgramCourse;
import com.smartcampus.edu.mapper.TrainingProgramCourseMapper;
import com.smartcampus.edu.mapper.TrainingProgramMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 培养方案服务测试类
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 测试驱动开发 - 培养方案用户上下文测试
 */
@DisplayName("培养方案服务测试")
class TrainingProgramServiceImplTest extends BaseTest {

    @Mock
    private TrainingProgramMapper trainingProgramMapper;
    
    @Mock
    private TrainingProgramCourseMapper trainingProgramCourseMapper;
    
    @Mock
    private SecurityContext securityContext;
    
    @Mock
    private Authentication authentication;
    
    @InjectMocks
    private TrainingProgramServiceImpl trainingProgramService;
    
    private TrainingProgram testProgram;
    private LoginUser currentUser;
    
    @BeforeEach
    public void setUp() {
        super.setUp();
        // 初始化测试数据
        testProgram = new TrainingProgram();
        testProgram.setId(1L);
        testProgram.setName("计算机科学与技术培养方案");
        testProgram.setMajorId(1L);
        testProgram.setEffectiveYear("2025");
        testProgram.setStatus(0); // 草稿状态
        testProgram.setCreatorId(100L);
        
        currentUser = new LoginUser();
        currentUser.setUserId(200L);
        currentUser.setUsername("teacher001");
        currentUser.setRealName("张老师");
        currentUser.setUserType("TEACHER");
    }
    
    @Test
    @DisplayName("审核培养方案 - 使用当前用户上下文")
    void testReviewTrainingProgram_WithUserContext() {
        // Given
        testProgram.setStatus(1); // 审核中状态
        when(trainingProgramMapper.selectById(1L)).thenReturn(testProgram);
        when(trainingProgramMapper.updateById(any(TrainingProgram.class))).thenReturn(1);
        
        // 模拟Security上下文
        when(authentication.getPrincipal()).thenReturn(currentUser);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        
        // When
        trainingProgramService.reviewTrainingProgram(1L, true, "审核通过");
        
        // Then
        ArgumentCaptor<TrainingProgram> captor = ArgumentCaptor.forClass(TrainingProgram.class);
        verify(trainingProgramMapper).updateById(captor.capture());
        
        TrainingProgram updated = captor.getValue();
        assertThat(updated.getStatus()).isEqualTo(2); // 已审核状态
        assertThat(updated.getReviewerId()).isEqualTo(200L); // 当前用户ID
        assertThat(updated.getReviewComment()).isEqualTo("审核通过");
        assertThat(updated.getReviewTime()).isNotNull();
    }
    
    @Test
    @DisplayName("审核培养方案 - 没有用户上下文时使用默认值")
    void testReviewTrainingProgram_WithoutUserContext() {
        // Given
        testProgram.setStatus(1); // 审核中状态
        when(trainingProgramMapper.selectById(1L)).thenReturn(testProgram);
        when(trainingProgramMapper.updateById(any(TrainingProgram.class))).thenReturn(1);
        
        // 清空Security上下文
        SecurityContextHolder.clearContext();
        
        // When
        trainingProgramService.reviewTrainingProgram(1L, false, "审核不通过");
        
        // Then
        ArgumentCaptor<TrainingProgram> captor = ArgumentCaptor.forClass(TrainingProgram.class);
        verify(trainingProgramMapper).updateById(captor.capture());
        
        TrainingProgram updated = captor.getValue();
        assertThat(updated.getStatus()).isEqualTo(0); // 草稿状态
        assertThat(updated.getReviewerId()).isEqualTo(1L); // 默认值
        assertThat(updated.getReviewComment()).isEqualTo("审核不通过");
    }
    
    @Test
    @DisplayName("审核培养方案 - 方案不存在")
    void testReviewTrainingProgram_NotFound() {
        // Given
        when(trainingProgramMapper.selectById(999L)).thenReturn(null);
        
        // When/Then
        assertThatThrownBy(() -> trainingProgramService.reviewTrainingProgram(999L, true, "审核通过"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("培养方案不存在");
    }
    
    @Test
    @DisplayName("审核培养方案 - 状态不正确")
    void testReviewTrainingProgram_InvalidStatus() {
        // Given
        TrainingProgram draftProgram = new TrainingProgram();
        draftProgram.setId(1L);
        draftProgram.setStatus(0); // 草稿状态，不能审核
        when(trainingProgramMapper.selectById(1L)).thenReturn(draftProgram);
        
        // When/Then
        assertThatThrownBy(() -> trainingProgramService.reviewTrainingProgram(1L, true, "审核通过"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("只有审核中的培养方案可以审核");
    }
    
    @Test
    @DisplayName("复制培养方案 - 使用当前用户上下文")
    void testCopyTrainingProgram_WithUserContext() {
        // Given
        when(trainingProgramMapper.selectById(1L)).thenReturn(testProgram);
        when(trainingProgramMapper.insert(any(TrainingProgram.class))).thenReturn(1);
        when(trainingProgramCourseMapper.selectByProgramId(1L)).thenReturn(new ArrayList<>());
        
        // 模拟Security上下文
        when(authentication.getPrincipal()).thenReturn(currentUser);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        
        // When - 执行复制操作
        trainingProgramService.copyTrainingProgram(1L, "新培养方案", "2026");
        
        // Then
        ArgumentCaptor<TrainingProgram> captor = ArgumentCaptor.forClass(TrainingProgram.class);
        verify(trainingProgramMapper).insert(captor.capture());
        
        TrainingProgram copied = captor.getValue();
        assertThat(copied.getName()).isEqualTo("新培养方案");
        assertThat(copied.getEffectiveYear()).isEqualTo("2026");
        assertThat(copied.getStatus()).isEqualTo(0); // 草稿状态
        assertThat(copied.getCreatorId()).isEqualTo(200L); // 当前用户ID
        assertThat(copied.getReviewerId()).isNull();
        assertThat(copied.getReviewTime()).isNull();
        assertThat(copied.getReviewComment()).isNull();
    }
    
    @Test
    @DisplayName("复制培养方案 - 包含课程关联")
    void testCopyTrainingProgram_WithCourses() {
        // Given
        when(trainingProgramMapper.selectById(1L)).thenReturn(testProgram);
        when(trainingProgramMapper.insert(any(TrainingProgram.class))).thenAnswer(invocation -> {
            TrainingProgram program = invocation.getArgument(0);
            program.setId(2L);
            return 1;
        });
        
        // 创建原始课程关联
        List<TrainingProgramCourse> originalCourses = new ArrayList<>();
        TrainingProgramCourse course1 = new TrainingProgramCourse();
        course1.setId(1L);
        course1.setProgramId(1L);
        course1.setCourseId(100L);
        course1.setSemester(1);
        originalCourses.add(course1);
        
        when(trainingProgramCourseMapper.selectByProgramId(1L)).thenReturn(originalCourses);
        when(trainingProgramCourseMapper.insert(any(TrainingProgramCourse.class))).thenReturn(1);
        
        // 模拟Security上下文
        when(authentication.getPrincipal()).thenReturn(currentUser);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        
        // When - 执行复制操作
        trainingProgramService.copyTrainingProgram(1L, "复制方案", "2026");
        
        // Then
        verify(trainingProgramCourseMapper).insert(argThat((TrainingProgramCourse course) -> 
            course.getProgramId().equals(2L) && 
            course.getCourseId().equals(100L)
        ));
    }
    
    @Test
    @DisplayName("复制培养方案 - 方案不存在")
    void testCopyTrainingProgram_NotFound() {
        // Given
        when(trainingProgramMapper.selectById(999L)).thenReturn(null);
        
        // When/Then
        assertThatThrownBy(() -> trainingProgramService.copyTrainingProgram(999L, "新方案", "2026"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("培养方案不存在");
    }
    
    @Test
    @DisplayName("使用MockedStatic测试SecurityUtils")
    void testSecurityUtils_StaticMock() {
        // 使用MockedStatic来模拟静态方法
        try (MockedStatic<SecurityContextHolder> mockedStatic = mockStatic(SecurityContextHolder.class)) {
            // Given
            testProgram.setStatus(1);
            when(trainingProgramMapper.selectById(1L)).thenReturn(testProgram);
            when(trainingProgramMapper.updateById(any(TrainingProgram.class))).thenReturn(1);
            
            mockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getPrincipal()).thenReturn(currentUser);
            
            // When
            trainingProgramService.reviewTrainingProgram(1L, true, "审核通过");
            
            // Then
            ArgumentCaptor<TrainingProgram> captor = ArgumentCaptor.forClass(TrainingProgram.class);
            verify(trainingProgramMapper).updateById(captor.capture());
            
            TrainingProgram updated = captor.getValue();
            assertThat(updated.getReviewerId()).isEqualTo(200L); // 当前用户ID
        }
    }
    
    @Test
    @DisplayName("获取当前用户ID - 用户已登录")
    void testGetCurrentUserId_Authenticated() {
        try (MockedStatic<SecurityContextHolder> mockedStatic = mockStatic(SecurityContextHolder.class)) {
            // Given
            mockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getPrincipal()).thenReturn(currentUser);
            
            // When
            Long userId = trainingProgramService.getCurrentUserId();
            
            // Then
            assertThat(userId).isEqualTo(200L);
        }
    }
    
    @Test
    @DisplayName("获取当前用户ID - 用户未登录")
    void testGetCurrentUserId_NotAuthenticated() {
        try (MockedStatic<SecurityContextHolder> mockedStatic = mockStatic(SecurityContextHolder.class)) {
            // Given
            mockedStatic.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(null);
            
            // When
            Long userId = trainingProgramService.getCurrentUserId();
            
            // Then
            assertThat(userId).isEqualTo(1L); // 默认值
        }
    }
}
