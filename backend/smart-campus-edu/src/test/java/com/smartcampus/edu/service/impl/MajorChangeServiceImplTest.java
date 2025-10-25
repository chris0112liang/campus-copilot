package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.MajorChangeRecord;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.mapper.MajorChangeRecordMapper;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 转专业服务测试类（TDD）
 *
 * @author BaSui
 * @date 2025-10-17
 * @description TDD - 转专业功能测试
 */
@DisplayName("转专业服务测试（TDD）")
class MajorChangeServiceImplTest extends BaseTest {

    @Mock
    private MajorChangeRecordMapper changeRecordMapper;

    @Mock
    private StudentProfileMapper profileMapper;

    @InjectMocks
    private MajorChangeServiceImpl majorChangeService;

    @BeforeEach
    public void setUp() {
        super.setUp();
    }

    // ========== TDD测试用例：转专业申请 ==========

    @Test
    @DisplayName("TDD-01: 申请转专业成功")
    void testRequestMajorChange_Success() {
        // Given: 学生当前专业为计算机科学与技术，申请转到软件工程
        Long studentId = 1L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setStudentNo("2024001");
        profile.setMajorId(1L);
        profile.setMajorName("计算机科学与技术");
        profile.setStatus(1);  // 在读状态

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(changeRecordMapper.countPendingByStudentId(studentId)).thenReturn(0);
        when(changeRecordMapper.insert(any(MajorChangeRecord.class))).thenAnswer(invocation -> {
            MajorChangeRecord rec = invocation.getArgument(0);
            rec.setId(1L);  // 模拟数据库自增ID
            return 1;
        });

        // When: 申请转专业
        MajorChangeRecord record = new MajorChangeRecord();
        record.setStudentId(studentId);
        record.setNewMajorId(2L);
        record.setNewMajorName("软件工程");
        record.setReason("对软件工程更感兴趣，希望转专业学习");
        record.setOperatorId(1L);
        record.setOperatorName("张三");

        MajorChangeRecord result = majorChangeService.requestMajorChange(record);

        // Then: 
        //   - 创建待审批记录
        //   - 自动填充原专业信息
        //   - 学生专业暂不变更
        assertNotNull(result, "申请记录不应为null");
        assertNotNull(result.getId(), "记录ID应自动生成");
        assertEquals(1L, result.getOldMajorId(), "原专业ID应为1");
        assertEquals("计算机科学与技术", result.getOldMajorName(), "原专业名称应自动填充");
        assertEquals(2L, result.getNewMajorId(), "新专业ID应为2");
        assertEquals("软件工程", result.getNewMajorName(), "新专业名称应为软件工程");
        assertEquals(0, result.getApprovalStatus(), "应为待审批状态");
        
        verify(changeRecordMapper, times(1)).insert(any(MajorChangeRecord.class));
        verify(profileMapper, never()).updateById(any(StudentProfile.class));  // 专业暂不变更
    }

    @Test
    @DisplayName("TDD-02: 学生档案不存在 - 申请失败")
    void testRequestMajorChange_StudentNotFound() {
        // Given: 学生ID不存在
        Long studentId = 999L;
        when(profileMapper.selectByStudentId(studentId)).thenReturn(null);

        // When: 尝试申请转专业
        MajorChangeRecord record = new MajorChangeRecord();
        record.setStudentId(studentId);
        record.setNewMajorId(2L);
        record.setNewMajorName("软件工程");
        record.setReason("测试");

        // Then: 应抛出BusinessException  
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            majorChangeService.requestMajorChange(record);
        });
        assertEquals("学生档案不存在", exception.getMessage());
    }

    @Test
    @DisplayName("TDD-03: 非在读状态 - 申请失败")
    void testRequestMajorChange_NotEnrolled() {
        // Given: 学生处于休学状态
        Long studentId = 2L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setMajorId(1L);
        profile.setStatus(2);  // 休学状态

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);

        // When: 尝试申请转专业
        MajorChangeRecord record = new MajorChangeRecord();
        record.setStudentId(studentId);
        record.setNewMajorId(2L);
        record.setNewMajorName("软件工程");
        record.setReason("测试");

        // Then: 应抛出BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            majorChangeService.requestMajorChange(record);
        });
        assertTrue(exception.getMessage().contains("只有在读状态") 
                || exception.getMessage().contains("不能申请转专业"));
    }

    @Test
    @DisplayName("TDD-04: 转到相同专业 - 申请失败")
    void testRequestMajorChange_SameMajor() {
        // Given: 学生当前专业为计算机科学与技术
        Long studentId = 3L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setMajorId(1L);
        profile.setMajorName("计算机科学与技术");
        profile.setStatus(1);  // 在读状态

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);

        // When: 尝试转到相同专业
        MajorChangeRecord record = new MajorChangeRecord();
        record.setStudentId(studentId);
        record.setNewMajorId(1L);  // 与当前专业相同
        record.setNewMajorName("计算机科学与技术");
        record.setReason("测试");

        // Then: 应抛出BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            majorChangeService.requestMajorChange(record);
        });
        assertTrue(exception.getMessage().contains("不能转到相同专业") 
                || exception.getMessage().contains("已是当前专业"));
    }

    @Test
    @DisplayName("TDD-05: 重复提交 - 申请失败")
    void testRequestMajorChange_DuplicateRequest() {
        // Given: 学生已有一条待审批的转专业记录
        Long studentId = 4L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setMajorId(1L);
        profile.setMajorName("计算机科学与技术");
        profile.setStatus(1);  // 在读状态

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(changeRecordMapper.countPendingByStudentId(studentId)).thenReturn(1);  // 已有待审批记录

        // When: 再次提交转专业申请
        MajorChangeRecord record = new MajorChangeRecord();
        record.setStudentId(studentId);
        record.setNewMajorId(2L);
        record.setNewMajorName("软件工程");
        record.setReason("测试");

        // Then: 应抛出BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            majorChangeService.requestMajorChange(record);
        });
        assertTrue(exception.getMessage().contains("已有待审批的记录") 
                || exception.getMessage().contains("请勿重复提交"));
    }

    @Test
    @DisplayName("TDD-06: 必填参数校验")
    void testRequestMajorChange_ValidationFails() {
        // When & Then: 学生ID为null
        MajorChangeRecord record1 = new MajorChangeRecord();
        record1.setStudentId(null);
        record1.setNewMajorId(2L);
        record1.setReason("测试");
        assertThrows(IllegalArgumentException.class, () -> {
            majorChangeService.requestMajorChange(record1);
        });

        // When & Then: 新专业ID为null
        MajorChangeRecord record2 = new MajorChangeRecord();
        record2.setStudentId(5L);
        record2.setNewMajorId(null);
        record2.setReason("测试");
        assertThrows(IllegalArgumentException.class, () -> {
            majorChangeService.requestMajorChange(record2);
        });

        // When & Then: 原因为空
        MajorChangeRecord record3 = new MajorChangeRecord();
        record3.setStudentId(5L);
        record3.setNewMajorId(2L);
        record3.setReason("");
        assertThrows(IllegalArgumentException.class, () -> {
            majorChangeService.requestMajorChange(record3);
        });
    }

    // ========== TDD测试用例：转专业审批 ==========

    @Test
    @DisplayName("TDD-07: 审批通过 - 自动变更专业")
    void testApproveMajorChange_Approve() {
        // Given: 学生有一条待审批的转专业记录
        Long recordId = 1L;
        Long studentId = 1L;
        
        MajorChangeRecord record = new MajorChangeRecord();
        record.setId(recordId);
        record.setStudentId(studentId);
        record.setOldMajorId(1L);
        record.setOldMajorName("计算机科学与技术");
        record.setNewMajorId(2L);
        record.setNewMajorName("软件工程");
        record.setApprovalStatus(0);  // 待审批

        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setMajorId(1L);
        profile.setMajorName("计算机科学与技术");

        // Mock: 确保每次调用都返回记录
        when(changeRecordMapper.selectById(recordId)).thenReturn(record);
        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(changeRecordMapper.updateById(any(MajorChangeRecord.class))).thenReturn(1);
        when(profileMapper.updateById(any(StudentProfile.class))).thenReturn(1);

        // When: 审批通过
        majorChangeService.approveMajorChange(recordId, 1, "同意转专业");

        // Then: 
        //   - 审批状态变为"已通过"
        //   - 学生专业自动变更
        //   - 记录生效时间
        verify(changeRecordMapper, times(1)).updateById(any(MajorChangeRecord.class));
        verify(profileMapper, times(1)).updateById(any(StudentProfile.class));
    }

    @Test
    @DisplayName("TDD-08: 审批拒绝 - 专业不变更")
    void testApproveMajorChange_Reject() {
        // Given: 学生有一条待审批的转专业记录
        Long recordId = 2L;
        
        MajorChangeRecord record = new MajorChangeRecord();
        record.setId(recordId);
        record.setStudentId(2L);
        record.setApprovalStatus(0);  // 待审批

        // Mock: 确保查询返回记录
        when(changeRecordMapper.selectById(recordId)).thenReturn(record);
        when(changeRecordMapper.updateById(any(MajorChangeRecord.class))).thenReturn(1);

        // When: 审批拒绝
        majorChangeService.approveMajorChange(recordId, 2, "不符合转专业条件");

        // Then: 
        //   - 审批状态变为"已拒绝"
        //   - 学生专业保持不变
        verify(changeRecordMapper, times(1)).updateById(any(MajorChangeRecord.class));
        verify(profileMapper, never()).updateById(any(StudentProfile.class));
    }

    @Test
    @DisplayName("TDD-09: 记录不存在 - 审批失败")
    void testApproveMajorChange_RecordNotFound() {
        // Given: 记录ID不存在
        Long recordId = 999L;
        when(changeRecordMapper.selectById(recordId)).thenReturn(null);

        // When & Then: 应抛出BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            majorChangeService.approveMajorChange(recordId, 1, "测试");
        });
        assertEquals("转专业记录不存在", exception.getMessage());
    }

    @Test
    @DisplayName("TDD-10: 重复审批 - 审批失败")
    void testApproveMajorChange_AlreadyApproved() {
        // Given: 记录已审批
        Long recordId = 3L;
        MajorChangeRecord record = new MajorChangeRecord();
        record.setId(recordId);
        record.setApprovalStatus(1);  // 已通过

        when(changeRecordMapper.selectById(recordId)).thenReturn(record);

        // When & Then: 应抛出BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            majorChangeService.approveMajorChange(recordId, 1, "测试");
        });
        assertEquals("该记录已审批，不能重复审批", exception.getMessage());
    }

    // ========== TDD测试用例：查询功能 ==========

    @Test
    @DisplayName("TDD-11: 查询学生转专业记录")
    void testGetRecordsByStudentId() {
        // Given: 学生有两条转专业记录
        Long studentId = 1L;
        MajorChangeRecord record1 = new MajorChangeRecord();
        record1.setId(1L);
        record1.setStudentId(studentId);
        
        MajorChangeRecord record2 = new MajorChangeRecord();
        record2.setId(2L);
        record2.setStudentId(studentId);

        // Mock: 确保查询返回2条记录
        List<MajorChangeRecord> mockRecords = Arrays.asList(record1, record2);
        when(changeRecordMapper.findByStudentId(studentId)).thenReturn(mockRecords);

        // When: 查询转专业记录
        List<MajorChangeRecord> records = majorChangeService.getRecordsByStudentId(studentId);

        // Then: 应返回两条记录
        assertNotNull(records);
        assertEquals(2, records.size());
        verify(changeRecordMapper, times(1)).findByStudentId(studentId);
    }

    @Test
    @DisplayName("TDD-12: 查询待审批记录")
    void testGetPendingApprovals() {
        // Given: 有三条待审批记录
        MajorChangeRecord record1 = new MajorChangeRecord();
        record1.setId(1L);
        record1.setApprovalStatus(0);
        
        MajorChangeRecord record2 = new MajorChangeRecord();
        record2.setId(2L);
        record2.setApprovalStatus(0);
        
        MajorChangeRecord record3 = new MajorChangeRecord();
        record3.setId(3L);
        record3.setApprovalStatus(0);

        // Mock: 确保查询返回3条记录
        List<MajorChangeRecord> mockRecords = Arrays.asList(record1, record2, record3);
        when(changeRecordMapper.findPendingApprovals()).thenReturn(mockRecords);

        // When: 查询待审批记录
        List<MajorChangeRecord> records = majorChangeService.getPendingApprovals();

        // Then: 应返回三条记录
        assertNotNull(records);
        assertEquals(3, records.size());
        verify(changeRecordMapper, times(1)).findPendingApprovals();
    }
}
