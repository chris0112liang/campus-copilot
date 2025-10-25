package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.entity.StudentStatusChangeRecord;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import com.smartcampus.edu.mapper.StudentStatusChangeRecordMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 审批流程测试类（TDD）
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 测试驱动开发 - 审批流程逻辑
 */
@DisplayName("审批流程测试（TDD）")
class ApprovalProcessTest extends BaseTest {

    @Mock
    private StudentProfileMapper profileMapper;

    @Mock
    private StudentStatusChangeRecordMapper changeRecordMapper;

    @InjectMocks
    private StudentStatusServiceImpl studentStatusService;

    @BeforeEach
    public void setUp() {
        super.setUp();
    }

    // ========== 审批基础功能测试（4个） ==========

    @Test
    @DisplayName("27. 审批通过：状态自动变更")
    void testApprove_StatusChanged() {
        // Given: 学生有一条待审批的"在读→休学"记录
        Long recordId = 1L;
        Long studentId = 27L;
        
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setId(recordId);
        record.setStudentId(studentId);
        record.setOldStatus(1);  // 在读
        record.setNewStatus(2);  // 休学
        record.setApprovalStatus(0);  // 待审批
        
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setStatus(1);  // 在读

        when(changeRecordMapper.selectById(recordId)).thenReturn(record);
        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(changeRecordMapper.updateById(any(StudentStatusChangeRecord.class))).thenReturn(1);
        when(profileMapper.updateById(any(StudentProfile.class))).thenReturn(1);

        // When: 辅导员审批通过
        studentStatusService.approve(recordId, 1, "同意休学申请");

        // Then: 
        //   - 审批状态变为"已通过"
        //   - 学生状态自动变更为"休学"
        //   - 记录生效时间
        verify(changeRecordMapper, times(1)).updateById(any(StudentStatusChangeRecord.class));
        verify(profileMapper, times(1)).updateById(any(StudentProfile.class));
    }

    @Test
    @DisplayName("28. 审批拒绝：状态不变更")
    void testReject_StatusNotChanged() {
        // Given: 学生有一条待审批的"在读→退学"记录
        Long recordId = 2L;
        Long studentId = 28L;
        
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setId(recordId);
        record.setStudentId(studentId);
        record.setOldStatus(1);  // 在读
        record.setNewStatus(3);  // 退学
        record.setApprovalStatus(0);  // 待审批

        when(changeRecordMapper.selectById(recordId)).thenReturn(record);
        when(changeRecordMapper.updateById(any(StudentStatusChangeRecord.class))).thenReturn(1);

        // When: 辅导员审批拒绝
        studentStatusService.approve(recordId, 2, "理由不充分，拒绝退学申请");

        // Then: 
        //   - 审批状态变为"已拒绝"
        //   - 学生状态保持"在读"
        //   - 记录审批意见
        verify(changeRecordMapper, times(1)).updateById(any(StudentStatusChangeRecord.class));
        verify(profileMapper, never()).updateById(any(StudentProfile.class));  // 状态不变更
    }

    @Test
    @DisplayName("29. 重复审批：幂等性保证")
    void testDuplicateApproval_Idempotent() {
        // Given: 已审批通过的记录
        Long recordId = 3L;
        
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setId(recordId);
        record.setApprovalStatus(1);  // 已通过
        record.setApprovalTime(LocalDateTime.now().minusDays(1));

        when(changeRecordMapper.selectById(recordId)).thenReturn(record);

        // When: 再次尝试审批
        // Then: 抛出BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentStatusService.approve(recordId, 1, "重复审批");
        });
        assertTrue(exception.getMessage().contains("已审批") 
                || exception.getMessage().contains("不能重复审批"));
        
        // 验证不会更新数据库
        verify(changeRecordMapper, never()).updateById(any(StudentStatusChangeRecord.class));
        verify(profileMapper, never()).updateById(any(StudentProfile.class));
    }

    @Test
    @DisplayName("30. 记录不存在")
    void testApproval_RecordNotFound() {
        // Given: 记录ID不存在
        Long recordId = 999L;
        when(changeRecordMapper.selectById(recordId)).thenReturn(null);

        // When & Then: 抛出BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentStatusService.approve(recordId, 1, "审批意见");
        });
        assertTrue(exception.getMessage().contains("记录不存在") 
                || exception.getMessage().contains("找不到"));
    }

    // ========== 权限验证测试（2个） ==========

    @Test
    @DisplayName("31. 权限验证：非审批人审批")
    void testApproval_PermissionDenied() {
        // Given: 登录用户不是审批人
        Long recordId = 4L;
        Long currentUserId = 100L;  // 当前登录用户
        Long approverId = 200L;     // 指定的审批人
        
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setId(recordId);
        record.setApprovalStatus(0);  // 待审批
        record.setApproverId(approverId);  // 指定审批人

        when(changeRecordMapper.selectById(recordId)).thenReturn(record);

        // Mock SecurityUtils获取当前用户ID
        try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
            mockedSecurityUtils.when(SecurityUtils::getCurrentUserId).thenReturn(currentUserId);

            // When: 尝试审批
            // Then: 抛出BusinessException
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                studentStatusService.approve(recordId, 1, "审批意见");
            });
            assertTrue(exception.getMessage().contains("无权审批") 
                    || exception.getMessage().contains("权限"));
        }
    }

    @Test
    @DisplayName("32. 权限验证：审批人审批成功")
    void testApproval_ApproverSuccess() {
        // Given: 登录用户是审批人
        Long recordId = 5L;
        Long studentId = 32L;
        Long currentUserId = 200L;  // 当前登录用户
        
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setId(recordId);
        record.setStudentId(studentId);
        record.setOldStatus(2);  // 休学
        record.setNewStatus(1);  // 在读
        record.setApprovalStatus(0);  // 待审批
        record.setApproverId(currentUserId);  // 审批人是当前用户
        
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setStatus(2);  // 休学

        when(changeRecordMapper.selectById(recordId)).thenReturn(record);
        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(changeRecordMapper.updateById(any(StudentStatusChangeRecord.class))).thenReturn(1);
        when(profileMapper.updateById(any(StudentProfile.class))).thenReturn(1);

        // Mock SecurityUtils获取当前用户ID
        try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
            mockedSecurityUtils.when(SecurityUtils::getCurrentUserId).thenReturn(currentUserId);

            // When: 审批
            // Then: 审批成功
            assertDoesNotThrow(() -> {
                studentStatusService.approve(recordId, 1, "同意复学");
            });
            
            verify(changeRecordMapper, times(1)).updateById(any(StudentStatusChangeRecord.class));
            verify(profileMapper, times(1)).updateById(any(StudentProfile.class));
        }
    }

    // ========== 参数验证测试（2个） ==========

    @Test
    @DisplayName("33. 审批意见必填：拒绝时必须填写意见")
    void testReject_CommentRequired() {
        // When: 提交审批（审批意见为空，参数校验在查询数据库前执行）
        // Then: 抛出IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> {
            studentStatusService.approve(6L, 2, "");  // 拒绝但意见为空
        });

        assertThrows(IllegalArgumentException.class, () -> {
            studentStatusService.approve(6L, 2, null);  // 拒绝但意见为null
        });
    }

    @Test
    @DisplayName("34. 审批状态值非法")
    void testApproval_InvalidStatus() {
        // When & Then: 抛出IllegalArgumentException（参数校验在查询数据库前执行）
        assertThrows(IllegalArgumentException.class, () -> {
            studentStatusService.approve(7L, 999, "非法状态值");
        });

        assertThrows(IllegalArgumentException.class, () -> {
            studentStatusService.approve(7L, 0, "非法状态值");
        });
    }
}
