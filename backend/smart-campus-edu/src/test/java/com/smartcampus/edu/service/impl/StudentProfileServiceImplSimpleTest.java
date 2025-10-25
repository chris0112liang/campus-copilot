package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.dto.StudentProfileDTO;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import com.smartcampus.edu.vo.StudentProfileVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 学生档案Service简化单元测试
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 简化版测试，避免复杂Mock
 */
@DisplayName("学生档案Service简化单元测试")
class StudentProfileServiceImplSimpleTest extends BaseTest {

    @Mock
    private StudentProfileMapper studentProfileMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private StudentProfileServiceImpl studentProfileService;

    private StudentProfile testProfile;
    private StudentProfileDTO testProfileDTO;
    private User testUser;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 准备测试数据
        testProfile = new StudentProfile();
        testProfile.setId(1L);
        testProfile.setStudentId(1000L);
        testProfile.setStudentNo("2024010101");
        testProfile.setMajorId(1L);
        testProfile.setMajorName("计算机科学与技术");
        testProfile.setGrade(2024);
        testProfile.setClassId(1L);
        testProfile.setClassName("计算机2024级1班");
        testProfile.setStatus(1);

        testProfileDTO = new StudentProfileDTO();
        testProfileDTO.setStudentId(1000L);
        testProfileDTO.setStudentNo("2024010101");
        testProfileDTO.setMajorId(1L);
        testProfileDTO.setGrade(2024);
        testProfileDTO.setClassId(1L);
        testProfileDTO.setEnrollmentYear(2024);

        testUser = new User();
        testUser.setId(1000L);
        testUser.setRealName("张三");
    }

    @Test
    @DisplayName("分页查询学生档案 - 成功")
    void testPageQuery_Success() {
        // Given
        List<StudentProfile> profiles = Arrays.asList(testProfile);
        Page<StudentProfile> profilePage = new Page<>(1, 10);
        profilePage.setRecords(profiles);
        profilePage.setTotal(1);

        when(studentProfileMapper.selectPage(any(), any()))
                .thenReturn(profilePage);
        when(userMapper.selectById(1000L)).thenReturn(testUser);

        // When
        Page<Object> page = new Page<>(1, 10);
        PageResult<StudentProfileVO> result = studentProfileService.pageQuery(page, null, null, null, null);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getTotal()).isEqualTo(1);
    }

    @Test
    @DisplayName("根据学生ID查询档案 - 成功")
    void testGetByStudentId_Success() {
        // Given
        when(studentProfileMapper.selectByStudentId(1000L)).thenReturn(testProfile);
        when(userMapper.selectById(1000L)).thenReturn(testUser);

        // When
        StudentProfileVO result = studentProfileService.getByStudentId(1000L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getStudentId()).isEqualTo(1000L);
        assertThat(result.getStudentName()).isEqualTo("张三");
    }

    @Test
    @DisplayName("根据学生ID查询档案 - 档案不存在")
    void testGetByStudentId_NotFound() {
        // Given
        when(studentProfileMapper.selectByStudentId(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> studentProfileService.getByStudentId(999L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("学生档案不存在");
    }

    @Test
    @DisplayName("根据学号查询档案 - 成功")
    void testGetByStudentNo_Success() {
        // Given
        when(studentProfileMapper.selectOne(any())).thenReturn(testProfile);
        when(userMapper.selectById(1000L)).thenReturn(testUser);

        // When
        StudentProfileVO result = studentProfileService.getByStudentNo("2024010101");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getStudentNo()).isEqualTo("2024010101");
    }

    @Test
    @DisplayName("创建学生档案 - 成功")
    void testCreate_Success() {
        // Given
        when(studentProfileMapper.selectCount(any())).thenReturn(0L);
        when(userMapper.selectById(1000L)).thenReturn(testUser);
        when(studentProfileMapper.insert(any(StudentProfile.class))).thenAnswer(invocation -> {
            StudentProfile profile = invocation.getArgument(0);
            profile.setId(1L);
            return 1;
        });

        // When
        StudentProfileVO result = studentProfileService.create(testProfileDTO);

        // Then
        assertThat(result).isNotNull();
        verify(studentProfileMapper, times(1)).insert(any(StudentProfile.class));
        verify(userMapper, times(2)).selectById(1000L); // 一次检查用户存在，一次convertToVO查询姓名
    }

    @Test
    @DisplayName("创建学生档案 - 学号已存在")
    void testCreate_StudentNoExists() {
        // Given
        when(studentProfileMapper.selectCount(any())).thenReturn(1L);

        // When & Then
        assertThatThrownBy(() -> studentProfileService.create(testProfileDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("学号已存在");

        verify(studentProfileMapper, never()).insert(any(StudentProfile.class));
    }

    @Test
    @DisplayName("更新学生档案 - 成功")
    void testUpdate_Success() {
        // Given
        when(studentProfileMapper.selectByStudentId(1000L)).thenReturn(testProfile);
        when(studentProfileMapper.updateById(any(StudentProfile.class))).thenReturn(1);
        when(userMapper.selectById(1000L)).thenReturn(testUser);

        // When
        StudentProfileVO result = studentProfileService.update(1000L, testProfileDTO);

        // Then
        assertThat(result).isNotNull();
        verify(studentProfileMapper, times(1)).updateById(any(StudentProfile.class));
        verify(userMapper, times(1)).selectById(1000L); // convertToVO查询姓名
    }

    @Test
    @DisplayName("删除学生档案 - 成功")
    void testDelete_Success() {
        // Given
        when(studentProfileMapper.selectByStudentId(1000L)).thenReturn(testProfile);
        when(studentProfileMapper.deleteById(1L)).thenReturn(1);

        // When
        studentProfileService.delete(1000L);

        // Then
        verify(studentProfileMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("批量删除学生档案 - 成功")
    void testBatchDelete_Success() {
        // Given
        List<Long> studentIds = Arrays.asList(1000L, 1001L);

        StudentProfile profile1 = new StudentProfile();
        profile1.setId(1L);
        profile1.setStudentId(1000L);

        StudentProfile profile2 = new StudentProfile();
        profile2.setId(2L);
        profile2.setStudentId(1001L);

        when(studentProfileMapper.selectByStudentId(1000L)).thenReturn(profile1);
        when(studentProfileMapper.selectByStudentId(1001L)).thenReturn(profile2);
        when(studentProfileMapper.deleteById(1L)).thenReturn(1);
        when(studentProfileMapper.deleteById(2L)).thenReturn(1);

        // When
        studentProfileService.batchDelete(studentIds);

        // Then
        verify(studentProfileMapper, times(1)).deleteById(1L);
        verify(studentProfileMapper, times(1)).deleteById(2L);
    }

    @Test
    @DisplayName("更新学籍状态 - 成功")
    void testUpdateStatus_Success() {
        // Given
        when(studentProfileMapper.selectByStudentId(1000L)).thenReturn(testProfile);
        when(studentProfileMapper.updateById(any(StudentProfile.class))).thenReturn(1);

        // When
        studentProfileService.updateStatus(1000L, 2);

        // Then
        verify(studentProfileMapper, times(1)).updateById(any(StudentProfile.class));
    }
}
