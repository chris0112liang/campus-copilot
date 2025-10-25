package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.ApproverConfig;
import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.entity.Major;
import com.smartcampus.edu.entity.Score;
import com.smartcampus.edu.entity.ScoreModificationRequest;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.mapper.ApproverConfigMapper;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.CourseScheduleMapper;
import com.smartcampus.edu.mapper.MajorMapper;
import com.smartcampus.edu.mapper.ScoreMapper;
import com.smartcampus.edu.mapper.ScoreModificationRequestMapper;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 成绩修改审批流程测试类（TDD）
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 测试驱动开发 - 成绩修改审批流程
 */
@DisplayName("成绩修改审批流程测试（TDD）")
class ScoreModificationServiceImplTest extends BaseTest {

    @Mock
    private ScoreModificationRequestMapper requestMapper;

    @Mock
    private ScoreMapper scoreMapper;

    @Mock
    private CourseScheduleMapper courseScheduleMapper;

    @Mock
    private CourseMapper courseMapper;

    @Mock
    private ApproverConfigMapper approverConfigMapper;

    @Mock
    private StudentProfileMapper studentProfileMapper;

    @Mock
    private MajorMapper majorMapper;

    @InjectMocks
    private ScoreModificationServiceImpl scoreModificationService;

    @BeforeEach
    public void setUp() {
        super.setUp();
    }

    // ========== 01. 创建成绩修改申请 - 成功场景 ==========

    @Test
    @DisplayName("01. 创建成绩修改申请 - 成功场景")
    void testCreateRequest_Success() {
        // Given: 教师是授课教师，成绩未锁定
        Long scoreId = 1L;
        Long teacherId = 100L;
        
        Score score = new Score();
        score.setId(scoreId);
        score.setCourseId(1L);
        score.setStudentId(1001L);
        score.setTotalScore(new BigDecimal("85.00"));
        score.setStatus(1);  // 已发布
        score.setIsLocked(0);  // 未锁定

        CourseSchedule schedule = new CourseSchedule();
        schedule.setTeacherId(teacherId);

        when(scoreMapper.selectById(scoreId)).thenReturn(score);
        when(courseScheduleMapper.selectByCourseId(score.getCourseId())).thenReturn(List.of(schedule));
        when(requestMapper.insert(any(ScoreModificationRequest.class))).thenReturn(1);

        // When: 创建修改申请
        ScoreModificationRequest request = new ScoreModificationRequest();
        request.setScoreId(scoreId);
        request.setNewScore(new BigDecimal("90.00"));
        request.setReason("录入错误，应为90分");
        request.setApplicantId(teacherId);
        request.setApplicantName("张老师");

        ScoreModificationRequest result = scoreModificationService.createRequest(request);

        // Then: 
        //   - 申请创建成功
        //   - 原成绩和新成绩正确填充
        //   - 状态为待审批
        //   - 自动生成申请编号
        assertNotNull(result);
        assertEquals(new BigDecimal("85.00"), result.getOldScore());
        assertEquals(new BigDecimal("90.00"), result.getNewScore());
        assertEquals(0, result.getStatus());  // 待审批
        assertNotNull(result.getRequestNo());
        assertTrue(result.getRequestNo().startsWith("SM"));

        verify(requestMapper, times(1)).insert(any(ScoreModificationRequest.class));
    }

    // ========== 02. 创建成绩修改申请 - 无权限（非授课教师） ==========

    @Test
    @DisplayName("02. 创建成绩修改申请 - 无权限（非授课教师）")
    void testCreateRequest_NotTeacher() {
        // Given: 申请人不是授课教师
        Long scoreId = 1L;
        Long nonTeacherId = 999L;
        
        Score score = new Score();
        score.setId(scoreId);
        score.setCourseId(1L);
        score.setStudentId(1001L);
        score.setTotalScore(new BigDecimal("85.00"));

        CourseSchedule schedule = new CourseSchedule();
        schedule.setTeacherId(100L);  // 授课教师是100，而不是999

        when(scoreMapper.selectById(scoreId)).thenReturn(score);
        when(courseScheduleMapper.selectByCourseId(score.getCourseId())).thenReturn(List.of(schedule));

        // When & Then: 抛出权限异常
        ScoreModificationRequest request = new ScoreModificationRequest();
        request.setScoreId(scoreId);
        request.setNewScore(new BigDecimal("90.00"));
        request.setReason("录入错误");
        request.setApplicantId(nonTeacherId);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            scoreModificationService.createRequest(request);
        });

        assertEquals("无权修改该成绩，只有授课教师可以申请", exception.getMessage());
        verify(requestMapper, never()).insert(any(ScoreModificationRequest.class));
    }

    // ========== 03. 创建成绩修改申请 - 成绩已锁定 ==========

    @Test
    @DisplayName("03. 创建成绩修改申请 - 成绩已锁定")
    void testCreateRequest_ScoreLocked() {
        // Given: 成绩已锁定
        Long scoreId = 1L;
        Long teacherId = 100L;
        
        Score score = new Score();
        score.setId(scoreId);
        score.setCourseId(1L);
        score.setIsLocked(1);  // 已锁定

        when(scoreMapper.selectById(scoreId)).thenReturn(score);

        // When & Then: 抛出业务异常（锁定检查在权限检查之前）
        ScoreModificationRequest request = new ScoreModificationRequest();
        request.setScoreId(scoreId);
        request.setNewScore(new BigDecimal("90.00"));
        request.setReason("录入错误");
        request.setApplicantId(teacherId);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            scoreModificationService.createRequest(request);
        });

        assertEquals("成绩已锁定，无法申请修改。如需修改，请联系教务处解锁", exception.getMessage());
        verify(requestMapper, never()).insert(any(ScoreModificationRequest.class));
    }

    // ========== 04. 系主任审批 - 通过 ==========

    @Test
    @DisplayName("04. 系主任审批 - 通过")
    void testDepartmentApprove_Approved() {
        // Given: 待审批的申请
        Long requestId = 1L;
        Long approverId = 200L;  // 系主任ID
        
        ScoreModificationRequest request = new ScoreModificationRequest();
        request.setId(requestId);
        request.setStatus(0);  // 待审批
        request.setScoreId(1L);

        when(requestMapper.selectById(requestId)).thenReturn(request);
        when(requestMapper.updateById(any(ScoreModificationRequest.class))).thenReturn(1);

        // When: 系主任审批通过
        scoreModificationService.approve(requestId, approverId, "同意修改", true, 1);

        // Then: 
        //   - 状态变为"系主任已通过"（中间状态）
        //   - 流程继续到教务处
        verify(requestMapper, times(1)).updateById(argThat((ScoreModificationRequest req) -> 
            req.getId().equals(requestId) && 
            req.getApprovalLevel() == 1  // 系主任级别
        ));
    }

    // ========== 05. 系主任审批 - 拒绝 ==========

    @Test
    @DisplayName("05. 系主任审批 - 拒绝")
    void testDepartmentApprove_Rejected() {
        // Given: 待审批的申请
        Long requestId = 1L;
        Long approverId = 200L;
        
        ScoreModificationRequest request = new ScoreModificationRequest();
        request.setId(requestId);
        request.setStatus(0);  // 待审批

        when(requestMapper.selectById(requestId)).thenReturn(request);
        when(requestMapper.updateById(any(ScoreModificationRequest.class))).thenReturn(1);

        // When: 系主任审批拒绝
        scoreModificationService.approve(requestId, approverId, "修改理由不充分", false, 1);

        // Then: 
        //   - 状态变为"已拒绝"
        //   - 流程结束
        verify(requestMapper, times(1)).updateById(argThat((ScoreModificationRequest req) -> 
            req.getId().equals(requestId) && 
            req.getStatus() == 2  // 已拒绝
        ));
    }

    // ========== 06. 教务处审批 - 通过（自动修改成绩） ==========

    @Test
    @DisplayName("06. 教务处审批 - 通过（自动修改成绩）")
    void testAcademicApprove_Approved() {
        // Given: 系主任已通过的申请
        Long requestId = 1L;
        Long approverId = 300L;  // 教务处ID
        
        ScoreModificationRequest request = new ScoreModificationRequest();
        request.setId(requestId);
        request.setStatus(0);  // 待审批（系主任已通过）
        request.setApprovalLevel(1);  // 系主任级别
        request.setScoreId(1L);
        request.setOldScore(new BigDecimal("85.00"));
        request.setNewScore(new BigDecimal("90.00"));

        Score score = new Score();
        score.setId(1L);
        score.setTotalScore(new BigDecimal("85.00"));

        when(requestMapper.selectById(requestId)).thenReturn(request);
        when(scoreMapper.selectById(request.getScoreId())).thenReturn(score);
        when(requestMapper.updateById(any(ScoreModificationRequest.class))).thenReturn(1);
        when(scoreMapper.updateById(any(Score.class))).thenReturn(1);

        // When: 教务处审批通过
        scoreModificationService.approve(requestId, approverId, "同意修改", true, 2);

        // Then: 
        //   - 状态变为"已通过"
        //   - 成绩自动修改为新成绩
        //   - 流程结束
        verify(requestMapper, times(1)).updateById(argThat((ScoreModificationRequest req) -> 
            req.getId().equals(requestId) && 
            req.getStatus() == 1  // 已通过
        ));
        
        verify(scoreMapper, times(1)).updateById(argThat((Score s) -> 
            s.getId().equals(1L) && 
            s.getTotalScore().compareTo(new BigDecimal("90.00")) == 0
        ));
    }

    // ========== 07. 教务处审批 - 拒绝 ==========

    @Test
    @DisplayName("07. 教务处审批 - 拒绝")
    void testAcademicApprove_Rejected() {
        // Given: 系主任已通过的申请
        Long requestId = 1L;
        Long approverId = 300L;
        
        ScoreModificationRequest request = new ScoreModificationRequest();
        request.setId(requestId);
        request.setStatus(0);  // 待审批
        request.setApprovalLevel(1);  // 系主任级别
        request.setScoreId(1L);

        when(requestMapper.selectById(requestId)).thenReturn(request);
        when(requestMapper.updateById(any(ScoreModificationRequest.class))).thenReturn(1);

        // When: 教务处审批拒绝
        scoreModificationService.approve(requestId, approverId, "证明材料不足", false, 2);

        // Then: 
        //   - 状态变为"已拒绝"
        //   - 成绩不修改
        //   - 流程结束
        verify(requestMapper, times(1)).updateById(argThat((ScoreModificationRequest req) -> 
            req.getId().equals(requestId) && 
            req.getStatus() == 2  // 已拒绝
        ));
        
        verify(scoreMapper, never()).updateById(any(Score.class));
    }

    // ========== 08. 查询我的申请记录 ==========

    @Test
    @DisplayName("08. 查询我的申请记录")
    void testQueryMyRequests() {
        // Given: 教师ID
        Long teacherId = 100L;
        
        ScoreModificationRequest request1 = new ScoreModificationRequest();
        request1.setId(1L);
        request1.setApplicantId(teacherId);
        request1.setStatus(0);  // 待审批
        
        ScoreModificationRequest request2 = new ScoreModificationRequest();
        request2.setId(2L);
        request2.setApplicantId(teacherId);
        request2.setStatus(1);  // 已通过

        when(requestMapper.selectByApplicantId(teacherId)).thenReturn(List.of(request1, request2));

        // When: 查询我的申请
        List<ScoreModificationRequest> myRequests = scoreModificationService.queryMyRequests(teacherId);

        // Then: 返回该教师的所有申请
        assertNotNull(myRequests);
        assertEquals(2, myRequests.size());
        assertEquals(teacherId, myRequests.get(0).getApplicantId());
    }

    // ========== 09. 查询待我审批的申请 ==========

    @Test
    @DisplayName("09. 查询待我审批的申请")
    void testQueryPendingApprovals() {
        // Given: 审批人ID和审批级别
        Long approverId = 200L;
        Integer approvalLevel = 1;  // 系主任（参数）

        // Mock审批人配置（拥有ALL权限）
        ApproverConfig config = ApproverConfig.builder()
                .userId(approverId)
                .approvalLevel(approvalLevel)
                .scopeType("ALL")
                .scopeValue(null)
                .isActive(1)
                .build();

        ScoreModificationRequest request1 = new ScoreModificationRequest();
        request1.setId(1L);
        request1.setStatus(0);  // 待审批
        request1.setApprovalLevel(0);  // 待系主任审批（数据库值）

        // 注意：传入approvalLevel=1，但查询数据库时需要-1（因为数据库中0=待系主任）
        when(approverConfigMapper.selectByUserIdAndLevel(approverId, approvalLevel))
                .thenReturn(List.of(config));
        when(requestMapper.selectPendingByLevel(0)).thenReturn(List.of(request1));

        // When: 查询待审批列表
        List<ScoreModificationRequest> pendingList = scoreModificationService.queryPendingApprovals(approverId, approvalLevel);

        // Then: 返回待该级别审批的申请
        assertNotNull(pendingList);
        assertEquals(1, pendingList.size());
        assertEquals(0, pendingList.get(0).getStatus());
    }

    // ========== 10. 查询申请详情（含审批历史） ==========

    @Test
    @DisplayName("10. 查询申请详情（含审批历史）")
    void testQueryRequestDetail() {
        // Given: 申请ID
        Long requestId = 1L;

        ScoreModificationRequest request = new ScoreModificationRequest();
        request.setId(requestId);
        request.setScoreId(1L);
        request.setOldScore(new BigDecimal("85.00"));
        request.setNewScore(new BigDecimal("90.00"));
        request.setReason("录入错误");
        request.setStatus(1);  // 已通过

        when(requestMapper.selectById(requestId)).thenReturn(request);

        // When: 查询详情
        ScoreModificationRequest detail = scoreModificationService.queryRequestDetail(requestId);

        // Then: 返回完整的申请详情
        assertNotNull(detail);
        assertEquals(requestId, detail.getId());
        assertEquals(new BigDecimal("85.00"), detail.getOldScore());
        assertEquals(new BigDecimal("90.00"), detail.getNewScore());
    }

    // ========== 11. 查询待审批申请 - 审批人无权限配置 ==========

    @Test
    @DisplayName("11. 查询待审批申请 - 审批人无权限配置")
    void testQueryPendingApprovals_NoPermission() {
        // Given: 审批人没有配置审批权限
        Long approverId = 999L;
        Integer approvalLevel = 1;

        when(approverConfigMapper.selectByUserIdAndLevel(approverId, approvalLevel))
                .thenReturn(List.of());

        // When: 查询待审批列表
        List<ScoreModificationRequest> pendingList =
                scoreModificationService.queryPendingApprovals(approverId, approvalLevel);

        // Then: 返回空列表
        assertNotNull(pendingList);
        assertTrue(pendingList.isEmpty());
        verify(requestMapper, never()).selectPendingByLevel(anyInt());
    }

    // ========== 12. 查询待审批申请 - 审批人拥有ALL权限 ==========

    @Test
    @DisplayName("12. 查询待审批申请 - 审批人拥有ALL权限")
    void testQueryPendingApprovals_AllPermission() {
        // Given: 审批人拥有ALL权限
        Long approverId = 300L;
        Integer approvalLevel = 2;  // 教务处

        ApproverConfig config = ApproverConfig.builder()
                .userId(approverId)
                .approvalLevel(approvalLevel)
                .scopeType("ALL")
                .scopeValue(null)
                .isActive(1)
                .build();

        ScoreModificationRequest request1 = new ScoreModificationRequest();
        request1.setId(1L);
        request1.setStatus(0);
        request1.setApprovalLevel(1);  // 待教务处审批

        ScoreModificationRequest request2 = new ScoreModificationRequest();
        request2.setId(2L);
        request2.setStatus(0);
        request2.setApprovalLevel(1);

        when(approverConfigMapper.selectByUserIdAndLevel(approverId, approvalLevel))
                .thenReturn(List.of(config));
        when(requestMapper.selectPendingByLevel(1))
                .thenReturn(List.of(request1, request2));

        // When: 查询待审批列表
        List<ScoreModificationRequest> pendingList =
                scoreModificationService.queryPendingApprovals(approverId, approvalLevel);

        // Then: 返回所有待审批申请
        assertNotNull(pendingList);
        assertEquals(2, pendingList.size());
    }

    // ========== 13. 查询待审批申请 - 审批人拥有部门权限 ==========

    @Test
    @DisplayName("13. 查询待审批申请 - 审批人拥有部门权限")
    void testQueryPendingApprovals_DepartmentPermission() {
        // Given: 审批人拥有部门权限
        Long approverId = 200L;
        Integer approvalLevel = 1;  // 系主任

        ApproverConfig config = ApproverConfig.builder()
                .userId(approverId)
                .approvalLevel(approvalLevel)
                .scopeType("DEPARTMENT")
                .scopeValue("1")  // 计算机系
                .isActive(1)
                .build();

        ScoreModificationRequest request1 = new ScoreModificationRequest();
        request1.setId(1L);
        request1.setStudentId(1001L);  // 设置学生ID
        request1.setStatus(0);
        request1.setApprovalLevel(0);  // 待系主任审批

        // Mock学生档案（学生属于计算机专业）
        StudentProfile studentProfile = new StudentProfile();
        studentProfile.setStudentId(1001L);
        studentProfile.setMajorId(10L);  // 计算机专业

        // Mock专业信息（专业属于计算机系）
        Major major = new Major();
        major.setId(10L);
        major.setDepartmentId(1L);  // 计算机系

        when(approverConfigMapper.selectByUserIdAndLevel(approverId, approvalLevel))
                .thenReturn(List.of(config));
        when(requestMapper.selectPendingByLevel(0))
                .thenReturn(List.of(request1));
        when(studentProfileMapper.selectByStudentId(1001L))
                .thenReturn(studentProfile);
        when(majorMapper.selectById(10L))
                .thenReturn(major);

        // When: 查询待审批列表
        List<ScoreModificationRequest> pendingList =
                scoreModificationService.queryPendingApprovals(approverId, approvalLevel);

        // Then: 返回该部门的待审批申请（学生属于计算机系，审批人有计算机系权限）
        assertNotNull(pendingList);
        assertEquals(1, pendingList.size());
        assertEquals(1001L, pendingList.get(0).getStudentId());
    }
}
