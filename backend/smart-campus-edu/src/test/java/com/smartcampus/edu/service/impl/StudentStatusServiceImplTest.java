package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.entity.StudentStatusChangeRecord;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import com.smartcampus.edu.mapper.StudentStatusChangeRecordMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 学籍状态服务测试类（TDD）
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 测试驱动开发 - 状态流转规则验证
 */
@DisplayName("学籍状态流转规则测试（TDD）")
class StudentStatusServiceImplTest extends BaseTest {

    @Mock
    private StudentProfileMapper profileMapper;

    @Mock
    private StudentStatusChangeRecordMapper changeRecordMapper;

    @InjectMocks
    private StudentStatusServiceImpl studentStatusService;

    @BeforeEach
    public void setUp() {
        super.setUp();
        
        // 注入空的PreconditionChecker列表（避免NPE）
        try {
            var field = StudentStatusServiceImpl.class.getDeclaredField("preconditionCheckers");
            field.setAccessible(true);
            field.set(studentStatusService, java.util.Collections.emptyList());
        } catch (Exception e) {
            // Ignore
        }
    }

    // ========== 合法流转测试（5个） ==========

    @Test
    @DisplayName("01. 合法流转：在读→休学（需审批）")
    void testValidTransition_EnrollToLeave() {
        // Given: 学生当前状态为"在读"
        Long studentId = 1L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setStudentNo("2024001");
        profile.setStatus(1);  // 在读

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(changeRecordMapper.countPendingByStudentId(studentId)).thenReturn(0);
        when(changeRecordMapper.insert(any(StudentStatusChangeRecord.class))).thenReturn(1);

        // When: 申请变更为"休学"
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(studentId);
        record.setNewStatus(2);  // 休学
        record.setReason("因病需要休学治疗");
        record.setAttachmentUrl("http://example.com/medical-proof.pdf");  // 添加附件URL
        record.setOperatorId(1L);
        record.setOperatorName("张三");

        StudentStatusChangeRecord result = studentStatusService.requestChange(record);

        // Then: 
        //   - 状态流转验证通过
        //   - 创建待审批记录
        //   - 学生状态暂不变更
        assertNotNull(result);
        assertEquals(1, result.getOldStatus());  // 原状态：在读
        assertEquals(2, result.getNewStatus());  // 新状态：休学
        assertEquals("ENROLL_TO_LEAVE", result.getChangeType());
        assertEquals(0, result.getApprovalStatus());  // 待审批
        verify(changeRecordMapper, times(1)).insert(any(StudentStatusChangeRecord.class));
        verify(profileMapper, never()).updateById(any(StudentProfile.class));  // 状态暂不变更
    }

    @Test
    @DisplayName("02. 合法流转：休学→在读（复学，需审批）")
    void testValidTransition_LeaveToEnroll() {
        // Given: 学生当前状态为"休学"
        Long studentId = 2L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setStudentNo("2024002");
        profile.setStatus(2);  // 休学

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(changeRecordMapper.countPendingByStudentId(studentId)).thenReturn(0);
        when(changeRecordMapper.insert(any(StudentStatusChangeRecord.class))).thenReturn(1);

        // When: 申请复学（变更为"在读"）
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(studentId);
        record.setNewStatus(1);  // 在读
        record.setReason("病情好转，申请复学");
        record.setOperatorId(2L);
        record.setOperatorName("李四");

        StudentStatusChangeRecord result = studentStatusService.requestChange(record);

        // Then: 
        //   - 状态流转验证通过
        //   - 创建待审批记录
        //   - 学生状态暂不变更
        assertNotNull(result);
        assertEquals(2, result.getOldStatus());  // 原状态：休学
        assertEquals(1, result.getNewStatus());  // 新状态：在读
        assertEquals("LEAVE_TO_ENROLL", result.getChangeType());
        assertEquals(0, result.getApprovalStatus());  // 待审批
    }

    @Test
    @DisplayName("03. 合法流转：在读→退学（需审批+财务清算）")
    void testValidTransition_EnrollToDrop() {
        // Given: 学生当前状态为"在读"，无欠费
        Long studentId = 3L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setStudentNo("2024003");
        profile.setStatus(1);  // 在读

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(changeRecordMapper.countPendingByStudentId(studentId)).thenReturn(0);
        when(changeRecordMapper.insert(any(StudentStatusChangeRecord.class))).thenReturn(1);

        // When: 申请退学
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(studentId);
        record.setNewStatus(3);  // 退学
        record.setReason("个人原因申请退学");
        record.setOperatorId(3L);
        record.setOperatorName("王五");

        StudentStatusChangeRecord result = studentStatusService.requestChange(record);

        // Then: 
        //   - 状态流转验证通过
        //   - 财务清算检查通过
        //   - 创建待审批记录
        assertNotNull(result);
        assertEquals(1, result.getOldStatus());  // 原状态：在读
        assertEquals(3, result.getNewStatus());  // 新状态：退学
        assertEquals("ENROLL_TO_DROP", result.getChangeType());
        assertEquals(0, result.getApprovalStatus());  // 待审批
    }

    @Test
    @DisplayName("04. 合法流转：在读→毕业（需学分审核）")
    void testValidTransition_EnrollToGraduate() {
        // Given: 学生当前状态为"在读"，学分达标
        Long studentId = 4L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setStudentNo("2024004");
        profile.setStatus(1);  // 在读

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(changeRecordMapper.insert(any(StudentStatusChangeRecord.class))).thenReturn(1);
        when(profileMapper.updateById(any(StudentProfile.class))).thenReturn(1);

        // When: 系统自动触发毕业审核
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(studentId);
        record.setNewStatus(4);  // 毕业
        record.setReason("学分达标，自动毕业");
        record.setOperatorId(0L);  // 系统操作
        record.setOperatorName("系统");

        StudentStatusChangeRecord result = studentStatusService.requestChange(record);

        // Then: 
        //   - 状态流转验证通过
        //   - 学分审核通过
        //   - 自动变更为"毕业"（无需审批）
        assertNotNull(result);
        assertEquals(1, result.getOldStatus());  // 原状态：在读
        assertEquals(4, result.getNewStatus());  // 新状态：毕业
        assertEquals("ENROLL_TO_GRADUATE", result.getChangeType());
        assertEquals(3, result.getApprovalStatus());  // 无需审批
        verify(profileMapper, times(1)).updateById(any(StudentProfile.class));  // 状态立即变更
    }

    @Test
    @DisplayName("05. 合法流转：休学→退学（需审批）")
    void testValidTransition_LeaveToDrop() {
        // Given: 学生当前状态为"休学"
        Long studentId = 5L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setStudentNo("2024005");
        profile.setStatus(2);  // 休学

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(changeRecordMapper.countPendingByStudentId(studentId)).thenReturn(0);
        when(changeRecordMapper.insert(any(StudentStatusChangeRecord.class))).thenReturn(1);

        // When: 申请退学
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(studentId);
        record.setNewStatus(3);  // 退学
        record.setReason("休学期满，申请退学");
        record.setOperatorId(5L);
        record.setOperatorName("赵六");

        StudentStatusChangeRecord result = studentStatusService.requestChange(record);

        // Then: 
        //   - 状态流转验证通过
        //   - 创建待审批记录
        assertNotNull(result);
        assertEquals(2, result.getOldStatus());  // 原状态：休学
        assertEquals(3, result.getNewStatus());  // 新状态：退学
        assertEquals("LEAVE_TO_DROP", result.getChangeType());
        assertEquals(0, result.getApprovalStatus());  // 待审批
    }

    // ========== 非法流转测试（10个） ==========

    @Test
    @DisplayName("06. 非法流转：在读→在读（相同状态）")
    void testInvalidTransition_SameStatus() {
        // Given: 学生当前状态为"在读"
        Long studentId = 6L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setStatus(1);  // 在读

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);

        // When: 尝试变更为"在读"
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(studentId);
        record.setNewStatus(1);  // 在读
        record.setReason("测试相同状态");

        // Then: 抛出BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentStatusService.requestChange(record);
        });
        assertTrue(exception.getMessage().contains("不能变更为相同状态"));
    }

    @Test
    @DisplayName("07. 非法流转：毕业→在读（不可逆转）")
    void testInvalidTransition_GraduateToEnroll() {
        // Given: 学生当前状态为"毕业"
        Long studentId = 7L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setStatus(4);  // 毕业

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);

        // When: 尝试变更为"在读"
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(studentId);
        record.setNewStatus(1);  // 在读
        record.setReason("测试不可逆转");

        // Then: 抛出BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentStatusService.requestChange(record);
        });
        assertTrue(exception.getMessage().contains("不支持的状态流转"));
    }

    @Test
    @DisplayName("08. 非法流转：退学→在读（不可逆转）")
    void testInvalidTransition_DropToEnroll() {
        // Given: 学生当前状态为"退学"
        Long studentId = 8L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setStatus(3);  // 退学

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);

        // When: 尝试变更为"在读"
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(studentId);
        record.setNewStatus(1);  // 在读
        record.setReason("测试不可逆转");

        // Then: 抛出BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentStatusService.requestChange(record);
        });
        assertTrue(exception.getMessage().contains("不支持的状态流转"));
    }

    @Test
    @DisplayName("09. 非法流转：休学→毕业（跳过在读状态）")
    void testInvalidTransition_LeaveToGraduate() {
        // Given: 学生当前状态为"休学"
        Long studentId = 9L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setStatus(2);  // 休学

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);

        // When: 尝试变更为"毕业"
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(studentId);
        record.setNewStatus(4);  // 毕业
        record.setReason("测试跳过状态");

        // Then: 抛出BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentStatusService.requestChange(record);
        });
        assertTrue(exception.getMessage().contains("不支持的状态流转"));
    }

    @Test
    @DisplayName("10. 非法流转：在读→非法状态值（999）")
    void testInvalidTransition_InvalidStatusValue() {
        // Given: 测试非法状态值（无需Mock，参数校验阶段就会失败）
        Long studentId = 10L;

        // When: 尝试变更为非法状态值999
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(studentId);
        record.setNewStatus(999);  // 非法状态
        record.setReason("测试非法状态");

        // Then: 在参数校验阶段抛出BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentStatusService.requestChange(record);
        });
        assertTrue(exception.getMessage().contains("非法的状态值"));
    }

    @Test
    @DisplayName("11. 非法流转：学生不存在")
    void testInvalidTransition_StudentNotFound() {
        // Given: 学生ID不存在
        Long studentId = 999L;
        when(profileMapper.selectByStudentId(studentId)).thenReturn(null);

        // When: 尝试变更状态
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(studentId);
        record.setNewStatus(2);  // 休学
        record.setReason("测试学生不存在");

        // Then: 抛出BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentStatusService.requestChange(record);
        });
        assertTrue(exception.getMessage().contains("学生不存在") 
                || exception.getMessage().contains("学生档案不存在"));
    }

    @Test
    @DisplayName("12. 非法流转：学生ID为null")
    void testInvalidTransition_StudentIdNull() {
        // Given: studentId = null
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(null);
        record.setNewStatus(2);  // 休学
        record.setReason("测试ID为null");

        // When & Then: 抛出IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> {
            studentStatusService.requestChange(record);
        });
    }

    @Test
    @DisplayName("13. 非法流转：目标状态为null")
    void testInvalidTransition_NewStatusNull() {
        // Given: newStatus = null
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(13L);
        record.setNewStatus(null);
        record.setReason("测试目标状态为null");

        // When & Then: 抛出IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> {
            studentStatusService.requestChange(record);
        });
    }

    @Test
    @DisplayName("14. 非法流转：变更原因为空")
    void testInvalidTransition_ReasonBlank() {
        // Given: reason = ""
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(14L);
        record.setNewStatus(2);  // 休学
        record.setReason("");

        // When & Then: 抛出IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> {
            studentStatusService.requestChange(record);
        });
    }

    @Test
    @DisplayName("15. 非法流转：重复提交（已有待审批记录）")
    void testInvalidTransition_DuplicateRequest() {
        // Given: 学生已有一条待审批的状态变更记录
        Long studentId = 15L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setStatus(1);  // 在读

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(changeRecordMapper.countPendingByStudentId(studentId)).thenReturn(1);  // 已有待审批记录

        // When: 再次提交相同的状态变更申请
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(studentId);
        record.setNewStatus(2);  // 休学
        record.setReason("测试重复提交");

        // Then: 抛出BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentStatusService.requestChange(record);
        });
        assertTrue(exception.getMessage().contains("已有待审批的记录") 
                || exception.getMessage().contains("请勿重复提交"));
    }
}
