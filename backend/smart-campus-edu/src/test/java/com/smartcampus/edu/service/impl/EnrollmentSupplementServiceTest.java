package com.smartcampus.edu.service.impl;

import com.smartcampus.edu.TestApplication;
import com.smartcampus.edu.dto.EnrollmentSupplementRequestDTO;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.Enrollment;
import com.smartcampus.edu.entity.EnrollmentSupplementRecord;
import com.smartcampus.edu.entity.SupplementWindowConfig;
import com.smartcampus.edu.enums.SupplementStatus;
import com.smartcampus.edu.enums.SupplementType;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.EnrollmentMapper;
import com.smartcampus.edu.mapper.EnrollmentSupplementRecordMapper;
import com.smartcampus.edu.service.EnrollmentSupplementService;
import com.smartcampus.edu.service.SupplementWindowConfigService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 补退选管理服务测试
 *
 * @author BaSui
 * @date 2025-10-18
 * @description TDD测试驱动开发 - Phase 3: 补退选管理
 */
@SpringBootTest(classes = {TestApplication.class, com.smartcampus.edu.config.TestConfig.class})
@Transactional
@TestPropertySource(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=none"
})
@DisplayName("补退选管理服务测试")
class EnrollmentSupplementServiceTest {

    @Autowired
    private EnrollmentSupplementService supplementService;

    @MockBean
    private EnrollmentMapper enrollmentMapper;

    @MockBean
    private EnrollmentSupplementRecordMapper recordMapper;

    @MockBean
    private CourseMapper courseMapper;

    @MockBean
    private SupplementWindowConfigService configService;

    private Long studentId;
    private Long courseId;
    private String semester;

    private SupplementWindowConfig defaultConfig;
    private Course defaultCourse;

    @BeforeEach
    void setUp() {
        Mockito.reset(enrollmentMapper, recordMapper, courseMapper, configService);

        studentId = 10001L;
        courseId = 2001L;
        semester = "2025-1";

        defaultConfig = buildWindowConfig(
                LocalDateTime.now().minusDays(3),
                LocalDateTime.now().plusDays(3),
                LocalDateTime.now().minusDays(5),
                LocalDateTime.now().plusDays(5));
        when(configService.getConfigBySemester(anyString())).thenAnswer(invocation -> defaultConfig);

        defaultCourse = new Course();
        defaultCourse.setId(courseId);
        defaultCourse.setCourseName("数据结构");
        defaultCourse.setCapacity(30);
        when(courseMapper.selectById(courseId)).thenReturn(defaultCourse);

        when(enrollmentMapper.countByCourseId(courseId)).thenReturn(20);

        when(recordMapper.insert(any(EnrollmentSupplementRecord.class))).thenAnswer(invocation -> {
            EnrollmentSupplementRecord record = invocation.getArgument(0);
            record.setId(record.getId() == null ? 1L : record.getId());
            return 1;
        });

        when(recordMapper.updateById(any(EnrollmentSupplementRecord.class))).thenReturn(1);
        when(enrollmentMapper.insert(any(Enrollment.class))).thenReturn(1);
        when(enrollmentMapper.deleteByStudentAndCourse(anyLong(), anyLong(), anyString())).thenReturn(1);
    }

    private SupplementWindowConfig buildWindowConfig(LocalDateTime supplementStart,
                                                     LocalDateTime supplementEnd,
                                                     LocalDateTime withdrawalStart,
                                                     LocalDateTime withdrawalEnd) {
        SupplementWindowConfig config = new SupplementWindowConfig();
        config.setSemester(semester);
        config.setSupplementStartTime(supplementStart);
        config.setSupplementEndTime(supplementEnd);
        config.setWithdrawalStartTime(withdrawalStart);
        config.setWithdrawalEndTime(withdrawalEnd);
        config.setAutoApproveSupplement(0);
        config.setAutoApproveWithdrawal(0);
        return config;
    }

    // ==================== 补选管理测试（6个） ====================

    @Test
    @DisplayName("01. 补选申请 - 成功提交")
    void testApplySupplement_Success() {
        // 准备数据
        EnrollmentSupplementRequestDTO request = new EnrollmentSupplementRequestDTO();
        request.setStudentId(studentId);
        request.setCourseId(courseId);
        request.setSemester(semester);
        request.setType(SupplementType.SUPPLEMENT);
        request.setReason("错过了正选时间，希望补选该课程");

        // 执行补选申请
        EnrollmentSupplementRecord record = supplementService.applySupplement(request);

        assertNotNull(record, "补选记录不能为空");
        assertEquals(studentId, record.getStudentId(), "学生ID应该匹配");
        assertEquals(courseId, record.getCourseId(), "课程ID应该匹配");
        assertEquals(SupplementType.SUPPLEMENT, record.getType(), "类型应该是补选");
        assertEquals(SupplementStatus.PENDING, record.getStatus(), "初始状态应该是待审批");
        assertNotNull(record.getApplyTime(), "申请时间不能为空");
        verify(recordMapper, atLeastOnce()).insert(any(EnrollmentSupplementRecord.class));
    }

    @Test
    @DisplayName("02. 补选申请 - 时间窗口未开启")
    void testApplySupplement_WindowNotOpen() {
        // 准备数据（补选时间窗口未开启）
        EnrollmentSupplementRequestDTO request = new EnrollmentSupplementRequestDTO();
        request.setStudentId(studentId);
        request.setCourseId(courseId);
        request.setSemester(semester);
        request.setType(SupplementType.SUPPLEMENT);
        request.setReason("错过了正选时间");

        LocalDateTime futureStart = LocalDateTime.now().plusDays(7);
        LocalDateTime futureEnd = LocalDateTime.now().plusDays(14);
        defaultConfig = buildWindowConfig(
                futureStart,
                futureEnd,
                LocalDateTime.now().minusDays(5),
                LocalDateTime.now().plusDays(5));

        // 执行并验证异常
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            supplementService.applySupplement(request);
        });

        assertTrue(exception.getMessage().contains("补选时间窗口未开启"),
                "应该提示补选时间窗口未开启");
    }

    @Test
    @DisplayName("03. 补选申请 - 课程容量已满")
    void testApplySupplement_CapacityFull() {
        // 准备数据（课程容量已满）
        EnrollmentSupplementRequestDTO request = new EnrollmentSupplementRequestDTO();
        request.setStudentId(studentId);
        request.setCourseId(courseId);
        request.setSemester(semester);
        request.setType(SupplementType.SUPPLEMENT);
        request.setReason("希望补选");

        defaultCourse.setCapacity(20);
        when(enrollmentMapper.countByCourseId(courseId)).thenReturn(20);

        // 执行并验证异常
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            supplementService.applySupplement(request);
        });

        assertTrue(exception.getMessage().contains("课程容量已满"),
                "应该提示课程容量已满");
    }

    @Test
    @DisplayName("04. 补选审批 - 审批通过")
    void testApproveSupplement_Approved() {
        // 准备数据（已有待审批的补选记录）
        Long recordId = 1001L;
        String approvalComment = "同意补选，理由充分";

        EnrollmentSupplementRecord pending = new EnrollmentSupplementRecord();
        pending.setId(recordId);
        pending.setStudentId(studentId);
        pending.setCourseId(courseId);
        pending.setSemester(semester);
        pending.setType(SupplementType.SUPPLEMENT);
        pending.setStatus(SupplementStatus.PENDING);
        when(recordMapper.selectById(recordId)).thenReturn(pending);

        // 执行审批
        EnrollmentSupplementRecord record = supplementService.approveSupplement(
                recordId, true, approvalComment);

        // 验证
        assertNotNull(record, "审批记录不能为空");
        assertEquals(SupplementStatus.APPROVED, record.getStatus(), "状态应该是已通过");
        assertEquals(approvalComment, record.getApprovalComment(), "审批意见应该匹配");
        assertNotNull(record.getApprovalTime(), "审批时间不能为空");

        ArgumentCaptor<Enrollment> enrollmentCaptor = ArgumentCaptor.forClass(Enrollment.class);
        verify(enrollmentMapper).insert(enrollmentCaptor.capture());
        Enrollment enrollment = enrollmentCaptor.getValue();
        assertEquals(studentId, enrollment.getStudentId());
        assertEquals(courseId, enrollment.getCourseId());
        assertEquals(semester, enrollment.getSemester());
    }

    @Test
    @DisplayName("05. 补选审批 - 审批拒绝")
    void testApproveSupplement_Rejected() {
        // 准备数据
        Long recordId = 1002L;
        String approvalComment = "课程容量已满，无法补选";

        EnrollmentSupplementRecord pending = new EnrollmentSupplementRecord();
        pending.setId(recordId);
        pending.setStudentId(studentId);
        pending.setCourseId(courseId);
        pending.setSemester(semester);
        pending.setType(SupplementType.SUPPLEMENT);
        pending.setStatus(SupplementStatus.PENDING);
        when(recordMapper.selectById(recordId)).thenReturn(pending);

        // 执行审批（拒绝）
        EnrollmentSupplementRecord record = supplementService.approveSupplement(
                recordId, false, approvalComment);

        // 验证
        assertNotNull(record, "审批记录不能为空");
        assertEquals(SupplementStatus.REJECTED, record.getStatus(), "状态应该是已拒绝");
        assertEquals(approvalComment, record.getApprovalComment(), "审批意见应该匹配");

        verify(enrollmentMapper, never()).insert(any(Enrollment.class));
    }

    @Test
    @DisplayName("06. 补选统计 - 按学期统计")
    void testSupplementStatistics_BySemester() {
        when(recordMapper.countByStatus(SupplementStatus.PENDING, semester)).thenReturn(2);
        when(recordMapper.countByStatus(SupplementStatus.APPROVED, semester)).thenReturn(3);
        when(recordMapper.countByStatus(SupplementStatus.REJECTED, semester)).thenReturn(1);

        Map<String, Object> statistics = supplementService.getSupplementStatistics(semester);

        // 验证
        assertNotNull(statistics, "统计结果不能为空");
        assertTrue(statistics.containsKey("totalApply"), "应该包含总申请数");
        assertTrue(statistics.containsKey("approved"), "应该包含通过数");
        assertTrue(statistics.containsKey("rejected"), "应该包含拒绝数");
        assertTrue(statistics.containsKey("pending"), "应该包含待审批数");

        // 验证数量合理性
        int total = (int) statistics.get("totalApply");
        int approved = (int) statistics.get("approved");
        int rejected = (int) statistics.get("rejected");
        int pending = (int) statistics.get("pending");

        assertEquals(total, approved + rejected + pending, "总数应该等于各状态之和");
    }

    // ==================== 退选管理测试（6个） ====================

    @Test
    @DisplayName("07. 退选申请 - 成功提交")
    void testApplyWithdrawal_Success() {
        // 准备数据（学生已选该课程）
        EnrollmentSupplementRequestDTO request = new EnrollmentSupplementRequestDTO();
        request.setStudentId(studentId);
        request.setCourseId(courseId);
        request.setSemester(semester);
        request.setType(SupplementType.WITHDRAWAL);
        request.setReason("课程难度太大，希望退选");

        // Mock学生已选该课程
        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(studentId);
        enrollment.setCourseId(courseId);
        enrollment.setSemester(semester);
        when(enrollmentMapper.selectByStudentAndCourse(studentId, courseId, semester)).thenReturn(enrollment);

        // 执行退选申请
        EnrollmentSupplementRecord record = supplementService.applyWithdrawal(request);

        assertNotNull(record, "退选记录不能为空");
        assertEquals(studentId, record.getStudentId(), "学生ID应该匹配");
        assertEquals(courseId, record.getCourseId(), "课程ID应该匹配");
        assertEquals(SupplementType.WITHDRAWAL, record.getType(), "类型应该是退选");
        assertEquals(SupplementStatus.PENDING, record.getStatus(), "初始状态应该是待审批");
        verify(recordMapper).insert(any(EnrollmentSupplementRecord.class));
    }

    @Test
    @DisplayName("08. 退选申请 - 时间窗口未开启")
    void testApplyWithdrawal_WindowNotOpen() {
        // 准备数据（退选时间窗口未开启）
        EnrollmentSupplementRequestDTO request = new EnrollmentSupplementRequestDTO();
        request.setStudentId(studentId);
        request.setCourseId(courseId);
        request.setSemester(semester);
        request.setType(SupplementType.WITHDRAWAL);
        request.setReason("希望退选");

        defaultConfig = buildWindowConfig(
                LocalDateTime.now().minusDays(10),
                LocalDateTime.now().minusDays(5),
                LocalDateTime.now().plusDays(3),
                LocalDateTime.now().plusDays(10));

        // 执行并验证异常
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            supplementService.applyWithdrawal(request);
        });

        assertTrue(exception.getMessage().contains("退选时间窗口未开启"),
                "应该提示退选时间窗口未开启");
    }

    @Test
    @DisplayName("09. 退选申请 - 未选该课程")
    void testApplyWithdrawal_NotEnrolled() {
        // 准备数据（学生未选该课程）
        EnrollmentSupplementRequestDTO request = new EnrollmentSupplementRequestDTO();
        request.setStudentId(studentId);
        request.setCourseId(courseId);
        request.setSemester(semester);
        request.setType(SupplementType.WITHDRAWAL);
        request.setReason("希望退选");

        // Mock学生未选该课程
        when(enrollmentMapper.selectByStudentAndCourse(studentId, courseId, semester)).thenReturn(null);

        // 执行并验证异常
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            supplementService.applyWithdrawal(request);
        });

        assertTrue(exception.getMessage().contains("未选该课程"),
                "应该提示未选该课程");
    }

    @Test
    @DisplayName("10. 退选审批 - 审批通过（自动退选）")
    void testApproveWithdrawal_AutoApproved() {
        // 准备数据（配置为自动通过）
        Long recordId = 2001L;
        String approvalComment = "自动审批通过";

        EnrollmentSupplementRecord pending = new EnrollmentSupplementRecord();
        pending.setId(recordId);
        pending.setStudentId(studentId);
        pending.setCourseId(courseId);
        pending.setSemester(semester);
        pending.setType(SupplementType.WITHDRAWAL);
        pending.setStatus(SupplementStatus.PENDING);
        when(recordMapper.selectById(recordId)).thenReturn(pending);

        // 执行审批
        EnrollmentSupplementRecord record = supplementService.approveWithdrawal(
                recordId, true, approvalComment);

        // 验证
        assertNotNull(record, "审批记录不能为空");
        assertEquals(SupplementStatus.APPROVED, record.getStatus(), "状态应该是已通过");

        verify(enrollmentMapper).deleteByStudentAndCourse(studentId, courseId, semester);
    }

    @Test
    @DisplayName("11. 退选审批 - 审批拒绝")
    void testApproveWithdrawal_Rejected() {
        // 准备数据
        Long recordId = 2002L;
        String approvalComment = "已过退选期限，不允许退选";

        EnrollmentSupplementRecord pending = new EnrollmentSupplementRecord();
        pending.setId(recordId);
        pending.setStudentId(studentId);
        pending.setCourseId(courseId);
        pending.setSemester(semester);
        pending.setType(SupplementType.WITHDRAWAL);
        pending.setStatus(SupplementStatus.PENDING);
        when(recordMapper.selectById(recordId)).thenReturn(pending);

        // 执行审批（拒绝）
        EnrollmentSupplementRecord record = supplementService.approveWithdrawal(
                recordId, false, approvalComment);

        // 验证
        assertNotNull(record, "审批记录不能为空");
        assertEquals(SupplementStatus.REJECTED, record.getStatus(), "状态应该是已拒绝");

        verify(enrollmentMapper, never()).deleteByStudentAndCourse(studentId, courseId, semester);
    }

    @Test
    @DisplayName("12. 退选统计 - 按学期统计")
    void testWithdrawalStatistics_BySemester() {
        when(recordMapper.countByStatus(SupplementStatus.PENDING, semester)).thenReturn(4);
        when(recordMapper.countByStatus(SupplementStatus.APPROVED, semester)).thenReturn(2);
        when(recordMapper.countByStatus(SupplementStatus.REJECTED, semester)).thenReturn(1);

        Map<String, Object> statistics = supplementService.getWithdrawalStatistics(semester);

        // 验证
        assertNotNull(statistics, "统计结果不能为空");
        assertTrue(statistics.containsKey("totalApply"), "应该包含总申请数");
        assertTrue(statistics.containsKey("approved"), "应该包含通过数");
        assertTrue(statistics.containsKey("rejected"), "应该包含拒绝数");

        // 验证数量合理性
        int total = (int) statistics.get("totalApply");
        int approved = (int) statistics.get("approved");
        int rejected = (int) statistics.get("rejected");

        assertTrue(total >= approved + rejected, "总数应该大于等于通过数+拒绝数");
    }

    // ==================== 补退选记录测试（6个） ====================

    @Test
    @DisplayName("13. 查询补退选记录 - 按学生ID")
    void testQueryRecords_ByStudentId() {
        EnrollmentSupplementRecord record1 = new EnrollmentSupplementRecord();
        record1.setStudentId(studentId);
        record1.setCourseId(courseId);
        record1.setSemester(semester);
        EnrollmentSupplementRecord record2 = new EnrollmentSupplementRecord();
        record2.setStudentId(studentId);
        record2.setCourseId(courseId + 1);
        record2.setSemester(semester);
        when(recordMapper.selectByStudentId(studentId, semester)).thenReturn(List.of(record1, record2));

        List<EnrollmentSupplementRecord> records = supplementService.getRecordsByStudent(studentId, semester);

        // 验证
        assertNotNull(records, "记录列表不能为空");
        assertFalse(records.isEmpty(), "应该有补退选记录");

        // 验证每条记录的学生ID
        for (EnrollmentSupplementRecord record : records) {
            assertEquals(studentId, record.getStudentId(), "学生ID应该匹配");
        }
    }

    @Test
    @DisplayName("14. 查询补退选记录 - 按课程ID")
    void testQueryRecords_ByCourseId() {
        EnrollmentSupplementRecord record = new EnrollmentSupplementRecord();
        record.setStudentId(studentId);
        record.setCourseId(courseId);
        record.setSemester(semester);
        when(recordMapper.selectByCourseId(courseId, semester)).thenReturn(List.of(record));

        List<EnrollmentSupplementRecord> records = supplementService.getRecordsByCourse(courseId, semester);

        // 验证
        assertNotNull(records, "记录列表不能为空");

        // 验证每条记录的课程ID
        for (EnrollmentSupplementRecord rec : records) {
            assertEquals(courseId, rec.getCourseId(), "课程ID应该匹配");
        }
    }

    @Test
    @DisplayName("15. 查询补退选记录 - 按状态")
    void testQueryRecords_ByStatus() {
        EnrollmentSupplementRecord record = new EnrollmentSupplementRecord();
        record.setStudentId(studentId);
        record.setCourseId(courseId);
        record.setSemester(semester);
        record.setStatus(SupplementStatus.PENDING);
        when(recordMapper.selectByStatus(SupplementStatus.PENDING, semester)).thenReturn(List.of(record));

        List<EnrollmentSupplementRecord> records = supplementService.getRecordsByStatus(
                SupplementStatus.PENDING, semester);

        // 验证
        assertNotNull(records, "记录列表不能为空");

        // 验证每条记录的状态
        for (EnrollmentSupplementRecord rec : records) {
            assertEquals(SupplementStatus.PENDING, rec.getStatus(), "状态应该是待审批");
        }
    }

    @Test
    @DisplayName("16. 补退选审批流程追踪")
    void testApprovalProcessTracking() {
        Long recordId = 3001L;
        EnrollmentSupplementRecord exist = new EnrollmentSupplementRecord();
        exist.setId(recordId);
        exist.setStudentId(studentId);
        exist.setCourseId(courseId);
        exist.setSemester(semester);
        exist.setType(SupplementType.SUPPLEMENT);
        exist.setStatus(SupplementStatus.APPROVED);
        exist.setApplyTime(LocalDateTime.now().minusDays(2));
        exist.setApprovalTime(LocalDateTime.now().minusDays(1));
        exist.setApprovalComment("审批通过");
        when(recordMapper.selectById(recordId)).thenReturn(exist);

        EnrollmentSupplementRecord record = supplementService.getRecordById(recordId);

        // 验证审批流程信息
        assertNotNull(record, "记录不能为空");
        assertNotNull(record.getApplyTime(), "申请时间不能为空");

        if (record.getStatus() != SupplementStatus.PENDING) {
            assertNotNull(record.getApprovalTime(), "已审批记录应该有审批时间");
            assertNotNull(record.getApprovalComment(), "已审批记录应该有审批意见");
        }
    }

    @Test
    @DisplayName("17. 补选记录详情查询")
    void testSupplementRecordDetail() {
        Long recordId = 3002L;
        EnrollmentSupplementRecord detail = new EnrollmentSupplementRecord();
        detail.setId(recordId);
        detail.setStudentId(studentId);
        detail.setCourseId(courseId);
        detail.setSemester(semester);
        detail.setType(SupplementType.WITHDRAWAL);
        detail.setStatus(SupplementStatus.PENDING);
        detail.setReason("课程冲突");
        when(recordMapper.selectById(recordId)).thenReturn(detail);

        EnrollmentSupplementRecord record = supplementService.getRecordDetail(recordId);

        // 验证
        assertNotNull(record, "记录不能为空");
        assertNotNull(record.getStudentId(), "应该包含学生ID");
        assertNotNull(record.getCourseId(), "应该包含课程ID");
        assertNotNull(record.getType(), "应该包含类型");
        assertNotNull(record.getStatus(), "应该包含状态");
        assertNotNull(record.getReason(), "应该包含申请理由");

        // 验证关联数据（如果加载了）
        // assertNotNull(record.getStudentName(), "应该包含学生姓名");
        // assertNotNull(record.getCourseName(), "应该包含课程名称");
    }

    @Test
    @DisplayName("18. 批量审批补退选")
    void testBatchApproval() {
        List<Long> recordIds = List.of(4001L, 4002L, 4003L);
        boolean approved = true;
        String approvalComment = "批量审批通过";

        for (Long recordId : recordIds) {
            EnrollmentSupplementRecord pending = new EnrollmentSupplementRecord();
            pending.setId(recordId);
            pending.setStudentId(studentId);
            pending.setCourseId(courseId);
            pending.setSemester(semester);
            pending.setType(SupplementType.SUPPLEMENT);
            pending.setStatus(SupplementStatus.PENDING);
            when(recordMapper.selectById(recordId)).thenReturn(pending);
        }

        int count = supplementService.batchApprove(recordIds, approved, approvalComment);

        // 验证
        assertEquals(recordIds.size(), count, "审批数量应该匹配");

        // 验证每条记录的状态
        for (Long recordId : recordIds) {
            verify(recordMapper, atLeastOnce()).selectById(recordId);
        }

        verify(enrollmentMapper, times(recordIds.size())).insert(any(Enrollment.class));
    }
}
