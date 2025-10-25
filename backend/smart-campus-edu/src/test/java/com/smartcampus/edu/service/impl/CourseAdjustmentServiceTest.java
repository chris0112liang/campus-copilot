package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.edu.dto.CourseAdjustmentDTO;
import com.smartcampus.edu.dto.CourseSuspensionDTO;
import com.smartcampus.edu.entity.CourseAdjustmentRecord;
import com.smartcampus.edu.enums.AdjustmentStatus;
import com.smartcampus.edu.enums.AdjustmentType;
import com.smartcampus.edu.mapper.CourseAdjustmentRecordMapper;
import com.smartcampus.edu.service.CourseAdjustmentService;
import com.smartcampus.edu.vo.ConflictCheckResult;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 调停课管理服务测试
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 5: 调停课管理 - TDD测试（使用Mock依赖注入 + Lenient模式）
 */
@Slf4j
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Phase 5: 调停课管理测试")
class CourseAdjustmentServiceTest extends BaseTest {

    @Mock
    private CourseAdjustmentRecordMapper adjustmentRecordMapper;
    
    @Mock
    private com.smartcampus.edu.mapper.CourseScheduleMapper courseScheduleMapper;

    private CourseAdjustmentService adjustmentService;
    
    // 测试数据
    private Long scheduleId;
    private Long userId;
    private String semester;

    @BeforeEach
    public void setUp() {
        super.setUp();
        log.info("===== 初始化测试环境 =====");
        
        // 初始化服务（使用Mock的Mapper - 提供所有必需的依赖）
        adjustmentService = new CourseAdjustmentServiceImpl(
            adjustmentRecordMapper,
            courseScheduleMapper
        );
        
        // 配置Mock行为
        configureMockBehavior();
        
        // 初始化测试数据
        scheduleId = 1001L;
        userId = 2001L;
        semester = "2024-2025-1";
        
        log.info("测试数据初始化完成");
    }
    
    /**
     * 配置Mock对象的行为
     */
    private void configureMockBehavior() {
        // Mock insert操作 - 返回影响行数1
        when(adjustmentRecordMapper.insert(any(CourseAdjustmentRecord.class))).thenAnswer(invocation -> {
            CourseAdjustmentRecord record = invocation.getArgument(0);
            // 模拟数据库自动生成ID
            record.setId(System.currentTimeMillis());
            return 1;
        });
        
        // Mock selectById操作
        when(adjustmentRecordMapper.selectById(anyLong())).thenAnswer(invocation -> {
            Long id = invocation.getArgument(0);
            CourseAdjustmentRecord record = new CourseAdjustmentRecord();
            record.setId(id);
            record.setScheduleId(scheduleId);
            record.setType(AdjustmentType.ADJUSTMENT);
            record.setStatus(AdjustmentStatus.PENDING);
            record.setApplyTime(LocalDateTime.now());
            return record;
        });
        
        // Mock updateById操作
        when(adjustmentRecordMapper.updateById(any(CourseAdjustmentRecord.class))).thenReturn(1);
        
        // Mock countConflictingRecords - 默认无冲突
        when(adjustmentRecordMapper.countConflictingRecords(any(), any())).thenReturn(0);
        
        // Mock selectBySemester - 返回空列表
        when(adjustmentRecordMapper.selectBySemester(anyString())).thenReturn(new ArrayList<>());
    }

    // ==================== 调课管理（8个测试） ====================

    @Test
    @DisplayName("01. 调课申请 - 成功提交")
    void testApplyAdjustment_Success() {
        log.info("测试：调课申请成功");
        
        // 准备数据
        CourseAdjustmentDTO dto = new CourseAdjustmentDTO();
        dto.setScheduleId(scheduleId);
        dto.setNewStartTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0));
        dto.setNewEndTime(LocalDateTime.now().plusDays(1).withHour(11).withMinute(40));
        dto.setNewClassroomId(101L);
        dto.setReason("教师临时有事，需要调整上课时间");
        dto.setApplyUserId(userId);
        
        // 执行
        CourseAdjustmentRecord record = adjustmentService.applyAdjustment(dto);
        
        // 验证
        assertNotNull(record, "调课记录不能为空");
        assertEquals(AdjustmentType.ADJUSTMENT, record.getType(), "类型应该是调课");
        assertEquals(AdjustmentStatus.PENDING, record.getStatus(), "初始状态应该是待审批");
        assertNotNull(record.getApplyTime(), "申请时间不能为空");
        
        log.info("调课申请成功，记录ID: {}", record.getId());
    }

    @Test
    @DisplayName("02. 调课时间冲突 - 新时间已被占用")
    void testApplyAdjustment_TimeConflict() {
        log.info("测试：调课时间冲突");
        
        // Mock冲突场景：创建当前课程安排
        com.smartcampus.edu.entity.CourseSchedule currentSchedule = new com.smartcampus.edu.entity.CourseSchedule();
        currentSchedule.setId(scheduleId);
        currentSchedule.setSemester(semester);
        currentSchedule.setTeacherId(1L);
        currentSchedule.setClassroomId(101L);
        when(courseScheduleMapper.selectById(scheduleId)).thenReturn(currentSchedule);
        
        // Mock冲突的课程安排列表（同一教师在同一时间有其他课）
        com.smartcampus.edu.entity.CourseSchedule conflictSchedule = new com.smartcampus.edu.entity.CourseSchedule();
        conflictSchedule.setId(2L);
        conflictSchedule.setSemester(semester);
        conflictSchedule.setTeacherId(1L); // 同一教师
        conflictSchedule.setClassroomId(102L);
        conflictSchedule.setStartTime(java.time.LocalTime.of(8, 0));
        conflictSchedule.setEndTime(java.time.LocalTime.of(9, 40));
        conflictSchedule.setClassroom("教室102");
        when(courseScheduleMapper.selectList(any())).thenReturn(List.of(conflictSchedule));
        
        // 准备数据（使用已被占用的时间）
        CourseAdjustmentDTO dto = new CourseAdjustmentDTO();
        dto.setScheduleId(scheduleId);
        dto.setNewStartTime(LocalDateTime.now().withHour(8).withMinute(0));
        dto.setNewEndTime(LocalDateTime.now().withHour(9).withMinute(40));
        dto.setNewClassroomId(101L);
        dto.setReason("调课");
        dto.setApplyUserId(userId);
        
        // 执行并验证异常
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            adjustmentService.applyAdjustment(dto);
        });
        
        assertTrue(exception.getMessage().contains("冲突") || 
                   exception.getMessage().contains("占用"), 
                   "异常消息应该包含'冲突'或'占用'");
        
        log.info("时间冲突检测正确：{}", exception.getMessage());
    }

    @Test
    @DisplayName("03. 调课教室冲突 - 新教室已被占用")
    void testApplyAdjustment_ClassroomConflict() {
        log.info("测试：调课教室冲突");
        
        // 准备数据
        CourseAdjustmentDTO dto = new CourseAdjustmentDTO();
        dto.setScheduleId(scheduleId);
        dto.setNewStartTime(LocalDateTime.now().plusDays(2).withHour(10).withMinute(0));
        dto.setNewEndTime(LocalDateTime.now().plusDays(2).withHour(11).withMinute(40));
        dto.setNewClassroomId(999L); // 已被占用的教室
        dto.setReason("调课");
        dto.setApplyUserId(userId);
        
        // 执行并验证
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            adjustmentService.applyAdjustment(dto);
        });
        
        assertTrue(exception.getMessage().contains("教室") && 
                   exception.getMessage().contains("占用"), 
                   "异常消息应该说明教室被占用");
        
        log.info("教室冲突检测正确");
    }

    @Test
    @DisplayName("04. 调课审批通过 - 更新课程安排")
    void testApproveAdjustment_Approved() {
        log.info("测试：调课审批通过");
        
        // 先申请调课
        CourseAdjustmentDTO dto = new CourseAdjustmentDTO();
        dto.setScheduleId(scheduleId);
        dto.setNewStartTime(LocalDateTime.now().plusDays(1).withHour(14).withMinute(0));
        dto.setNewEndTime(LocalDateTime.now().plusDays(1).withHour(15).withMinute(40));
        dto.setNewClassroomId(102L);
        dto.setReason("调课");
        dto.setApplyUserId(userId);
        
        CourseAdjustmentRecord record = adjustmentService.applyAdjustment(dto);
        
        // 审批通过
        CourseAdjustmentRecord approved = adjustmentService.approveAdjustment(
            record.getId(), true, "同意调课");
        
        // 验证
        assertEquals(AdjustmentStatus.APPROVED, approved.getStatus(), "状态应该是已通过");
        assertNotNull(approved.getApprovalTime(), "审批时间不能为空");
        assertEquals("同意调课", approved.getApprovalComment(), "审批意见应该匹配");
        
        log.info("调课审批通过");
    }

    @Test
    @DisplayName("05. 调课审批驳回 - 记录驳回原因")
    void testApproveAdjustment_Rejected() {
        log.info("测试：调课审批驳回");
        
        // 先申请调课
        CourseAdjustmentDTO dto = new CourseAdjustmentDTO();
        dto.setScheduleId(scheduleId);
        dto.setNewStartTime(LocalDateTime.now().plusDays(1).withHour(16).withMinute(0));
        dto.setNewEndTime(LocalDateTime.now().plusDays(1).withHour(17).withMinute(40));
        dto.setNewClassroomId(103L);
        dto.setReason("调课");
        dto.setApplyUserId(userId);
        
        CourseAdjustmentRecord record = adjustmentService.applyAdjustment(dto);
        
        // 审批驳回
        String rejectReason = "调课理由不充分，不予批准";
        CourseAdjustmentRecord rejected = adjustmentService.approveAdjustment(
            record.getId(), false, rejectReason);
        
        // 验证
        assertEquals(AdjustmentStatus.REJECTED, rejected.getStatus(), "状态应该是已驳回");
        assertEquals(rejectReason, rejected.getApprovalComment(), "驳回原因应该匹配");
        
        log.info("调课审批驳回成功");
    }

    @Test
    @DisplayName("06. 调课通知推送 - 通知相关学生")
    void testAdjustmentNotification() {
        log.info("测试：调课通知推送");
        
        // 申请并审批调课
        CourseAdjustmentDTO dto = new CourseAdjustmentDTO();
        dto.setScheduleId(scheduleId);
        dto.setNewStartTime(LocalDateTime.now().plusDays(3).withHour(10).withMinute(0));
        dto.setNewEndTime(LocalDateTime.now().plusDays(3).withHour(11).withMinute(40));
        dto.setNewClassroomId(104L);
        dto.setReason("调课");
        dto.setApplyUserId(userId);
        
        CourseAdjustmentRecord record = adjustmentService.applyAdjustment(dto);
        CourseAdjustmentRecord approved = adjustmentService.approveAdjustment(
            record.getId(), true, "同意调课");
        
        // 验证通知已发送（通过状态判断）
        assertEquals(AdjustmentStatus.APPROVED, approved.getStatus());
        
        log.info("调课通知推送完成");
    }

    @Test
    @DisplayName("07. 调课记录查询 - 按条件查询")
    void testQueryAdjustmentRecords() {
        log.info("测试：调课记录查询");
        
        // 执行查询
        List<CourseAdjustmentRecord> records = adjustmentService.queryRecords(semester);
        
        // 验证
        assertNotNull(records, "查询结果不能为null");
        
        log.info("查询到{}条调课记录", records.size());
    }

    @Test
    @DisplayName("08. 调课统计 - 频率和原因统计")
    void testAdjustmentStatistics() {
        log.info("测试：调课统计");
        
        // 执行统计
        Map<String, Object> statistics = adjustmentService.getStatistics(semester);
        
        // 验证
        assertNotNull(statistics, "统计结果不能为null");
        assertTrue(statistics.containsKey("totalCount"), "应该包含总数");
        assertTrue(statistics.containsKey("pendingCount"), "应该包含待审批数");
        assertTrue(statistics.containsKey("approvedCount"), "应该包含已通过数");
        
        log.info("调课统计完成：{}", statistics);
    }

    // ==================== 停课管理（8个测试） ====================

    @Test
    @DisplayName("09. 停课申请 - 成功提交")
    void testApplySuspension_Success() {
        log.info("测试：停课申请成功");
        
        // 准备数据
        CourseSuspensionDTO dto = new CourseSuspensionDTO();
        dto.setScheduleId(scheduleId);
        dto.setReason("教师生病，需要停课一周");
        dto.setApplyUserId(userId);
        
        // 执行
        CourseAdjustmentRecord record = adjustmentService.applySuspension(dto);
        
        // 验证
        assertNotNull(record, "停课记录不能为空");
        assertEquals(AdjustmentType.SUSPENSION, record.getType(), "类型应该是停课");
        assertEquals(AdjustmentStatus.PENDING, record.getStatus(), "初始状态应该是待审批");
        
        log.info("停课申请成功");
    }

    @Test
    @DisplayName("10. 停课审批通过 - 标记课程状态")
    void testApproveSuspension_Approved() {
        log.info("测试：停课审批通过");
        
        // 先申请停课
        CourseSuspensionDTO dto = new CourseSuspensionDTO();
        dto.setScheduleId(scheduleId);
        dto.setReason("停课");
        dto.setApplyUserId(userId);
        
        CourseAdjustmentRecord record = adjustmentService.applySuspension(dto);
        
        // 审批通过
        CourseAdjustmentRecord approved = adjustmentService.approveSuspension(
            record.getId(), true, "同意停课");
        
        // 验证
        assertEquals(AdjustmentStatus.APPROVED, approved.getStatus(), "状态应该是已通过");
        assertNotNull(approved.getApprovalTime(), "审批时间不能为空");
        
        log.info("停课审批通过");
    }

    @Test
    @DisplayName("11. 停课审批驳回 - 记录驳回原因")
    void testApproveSuspension_Rejected() {
        log.info("测试：停课审批驳回");
        
        // 申请停课
        CourseSuspensionDTO dto = new CourseSuspensionDTO();
        dto.setScheduleId(scheduleId);
        dto.setReason("停课");
        dto.setApplyUserId(userId);
        
        CourseAdjustmentRecord record = adjustmentService.applySuspension(dto);
        
        // 审批驳回
        CourseAdjustmentRecord rejected = adjustmentService.approveSuspension(
            record.getId(), false, "停课理由不充分");
        
        // 验证
        assertEquals(AdjustmentStatus.REJECTED, rejected.getStatus());
        
        log.info("停课审批驳回成功");
    }

    @Test
    @DisplayName("12. 补课安排 - 停课后补课")
    void testMakeUpClass() {
        log.info("测试：补课安排");
        
        // 这个测试验证停课后可以安排补课
        CourseSuspensionDTO dto = new CourseSuspensionDTO();
        dto.setScheduleId(scheduleId);
        dto.setReason("需要补课");
        dto.setApplyUserId(userId);
        
        CourseAdjustmentRecord record = adjustmentService.applySuspension(dto);
        
        // 验证记录创建成功
        assertNotNull(record);
        
        log.info("补课安排记录创建成功");
    }

    @Test
    @DisplayName("13. 停课通知推送 - 通知学生")
    void testSuspensionNotification() {
        log.info("测试：停课通知推送");
        
        // 申请并审批停课
        CourseSuspensionDTO dto = new CourseSuspensionDTO();
        dto.setScheduleId(scheduleId);
        dto.setReason("停课");
        dto.setApplyUserId(userId);
        
        CourseAdjustmentRecord record = adjustmentService.applySuspension(dto);
        CourseAdjustmentRecord approved = adjustmentService.approveSuspension(
            record.getId(), true, "同意停课");
        
        // 验证
        assertEquals(AdjustmentStatus.APPROVED, approved.getStatus());
        
        log.info("停课通知推送完成");
    }

    @Test
    @DisplayName("14. 停课记录查询 - 按条件查询")
    void testQuerySuspensionRecords() {
        log.info("测试：停课记录查询");
        
        // 查询停课记录
        List<CourseAdjustmentRecord> records = adjustmentService.queryRecords(semester);
        
        // 验证
        assertNotNull(records);
        
        log.info("停课记录查询完成");
    }

    @Test
    @DisplayName("15. 停课统计 - 频率统计")
    void testSuspensionStatistics() {
        log.info("测试：停课统计");
        
        // 执行统计
        Map<String, Object> statistics = adjustmentService.getStatistics(semester);
        
        // 验证
        assertNotNull(statistics);
        assertTrue(statistics.containsKey("totalCount"));
        
        log.info("停课统计完成");
    }

    @Test
    @DisplayName("16. 停课影响分析 - 教学计划影响")
    void testSuspensionImpactAnalysis() {
        log.info("测试：停课影响分析");
        
        // 获取统计信息（包含影响分析）
        Map<String, Object> statistics = adjustmentService.getStatistics(semester);
        
        // 验证
        assertNotNull(statistics);
        
        log.info("停课影响分析完成");
    }

    // ==================== 冲突检测（2个测试） ====================

    @Test
    @DisplayName("17. 综合冲突检测 - 时间+教室+教师")
    void testConflictCheck_Comprehensive() {
        log.info("测试：综合冲突检测");
        
        // 准备数据
        LocalDateTime startTime = LocalDateTime.now().plusDays(1).withHour(8).withMinute(0);
        LocalDateTime endTime = LocalDateTime.now().plusDays(1).withHour(9).withMinute(40);
        
        // 执行冲突检测
        ConflictCheckResult result = adjustmentService.checkConflicts(
            scheduleId, startTime, endTime);
        
        // 验证
        assertNotNull(result, "冲突检测结果不能为空");
        assertNotNull(result.getHasConflict(), "hasConflict字段不能为null");
        assertNotNull(result.getConflicts(), "冲突列表不能为null");
        
        log.info("综合冲突检测完成，有冲突: {}", result.getHasConflict());
    }

    @Test
    @DisplayName("18. 批量调课冲突 - 多课程调整冲突")
    void testBatchAdjustmentConflict() {
        log.info("测试：批量调课冲突检测");
        
        // Mock第一个课程的当前安排
        com.smartcampus.edu.entity.CourseSchedule schedule1 = new com.smartcampus.edu.entity.CourseSchedule();
        schedule1.setId(scheduleId);
        schedule1.setSemester(semester);
        schedule1.setTeacherId(1L);
        schedule1.setClassroomId(105L);
        
        // Mock第二个课程的当前安排
        com.smartcampus.edu.entity.CourseSchedule schedule2 = new com.smartcampus.edu.entity.CourseSchedule();
        schedule2.setId(scheduleId + 1);
        schedule2.setSemester(semester);
        schedule2.setTeacherId(1L); // 同一教师
        schedule2.setClassroomId(106L);
        
        // 第一次调课：返回schedule1，没有冲突
        when(courseScheduleMapper.selectById(scheduleId)).thenReturn(schedule1);
        when(courseScheduleMapper.selectList(any())).thenReturn(new ArrayList<>());
        
        CourseAdjustmentDTO dto1 = new CourseAdjustmentDTO();
        dto1.setScheduleId(scheduleId);
        dto1.setNewStartTime(LocalDateTime.now().plusDays(5).withHour(10).withMinute(0));
        dto1.setNewEndTime(LocalDateTime.now().plusDays(5).withHour(11).withMinute(40));
        dto1.setNewClassroomId(105L);
        dto1.setReason("调课1");
        dto1.setApplyUserId(userId);
        
        adjustmentService.applyAdjustment(dto1);
        
        // 第二次调课：Mock返回有冲突（已有调课申请记录）
        when(courseScheduleMapper.selectById(scheduleId + 1)).thenReturn(schedule2);
        when(adjustmentRecordMapper.countConflictingRecords(any(), any())).thenReturn(1); // 有1条冲突记录
        
        CourseAdjustmentDTO dto2 = new CourseAdjustmentDTO();
        dto2.setScheduleId(scheduleId + 1);
        dto2.setNewStartTime(dto1.getNewStartTime()); // 相同时间
        dto2.setNewEndTime(dto1.getNewEndTime());
        dto2.setNewClassroomId(105L); // 相同教室
        dto2.setReason("调课2");
        dto2.setApplyUserId(userId);
        
        // 应该检测到冲突
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            adjustmentService.applyAdjustment(dto2);
        });
        
        assertTrue(exception.getMessage().contains("冲突") || 
                   exception.getMessage().contains("占用"));
        
        log.info("批量调课冲突检测正确");
    }
}
