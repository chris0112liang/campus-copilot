package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.dto.MakeupScoreInput;
import com.smartcampus.edu.entity.Exam;
import com.smartcampus.edu.entity.MakeupExamApplication;
import com.smartcampus.edu.entity.Score;
import com.smartcampus.edu.mapper.ExamMapper;
import com.smartcampus.edu.mapper.MakeupExamApplicationMapper;
import com.smartcampus.edu.mapper.ScoreMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doReturn;

/**
 * 补考/缓考管理服务测试类（TDD）
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 测试驱动开发 - 补考/缓考业务逻辑验证
 */
@DisplayName("补考/缓考管理测试（TDD）")
class MakeupExamServiceImplTest extends BaseTest {

    @Mock
    private MakeupExamApplicationMapper makeupExamMapper;

    @Mock
    private ScoreMapper scoreMapper;

    @Mock
    private ExamMapper examMapper;

    @InjectMocks
    private MakeupExamServiceImpl makeupExamService;

    @BeforeEach
    public void setUp() {
        super.setUp();
    }

    // ========== 1. 补考申请测试 ==========

    @Test
    @DisplayName("测试1：学生申请补考（成绩<60分）- 成功")
    void testApplyMakeup_Success() {
        // Given: 学生期末考试成绩为45分（不及格）
        Long studentId = 1L;
        String studentNo = "2024001";
        Long courseId = 100L;
        Long examId = 1000L;

        Score score = new Score();
        score.setStudentId(studentId);
        score.setStudentNo(studentNo);
        score.setCourseId(courseId);
        score.setExamId(examId);
        score.setScore(BigDecimal.valueOf(45.0));

        when(scoreMapper.findByStudentAndExam(studentId, examId)).thenReturn(score);
        when(makeupExamMapper.countByStudentAndExam(studentId, examId, 1)).thenReturn(0);
        when(makeupExamMapper.insert(any(MakeupExamApplication.class))).thenReturn(1);

        // When: 学生申请补考
        MakeupExamApplication application = new MakeupExamApplication();
        application.setStudentId(studentId);
        application.setStudentNo(studentNo);
        application.setCourseId(courseId);
        application.setExamId(examId);
        application.setExamType(1);  // 1-补考
        application.setReason("期末考试不及格，申请补考");

        MakeupExamApplication result = makeupExamService.applyMakeup(application);

        // Then: 申请成功，状态为待审批
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(45.0), result.getOriginalScore());
        assertEquals(1, result.getExamType());
        assertEquals(0, result.getApprovalStatus());  // 待审批
        verify(makeupExamMapper, times(1)).insert(any(MakeupExamApplication.class));
    }

    @Test
    @DisplayName("测试2：系统自动生成补考资格（成绩<60分）- 成功")
    void testGenerateMakeupEligibility_Success() {
        // Given: 一批期末考试成绩，其中有2个不及格
        Long examId = 1000L;
        List<Score> scores = Arrays.asList(
            createScore(1L, "2024001", 100L, examId, 45.0),
            createScore(2L, "2024002", 100L, examId, 55.0),
            createScore(3L, "2024003", 100L, examId, 75.0)
        );

        when(scoreMapper.findByExamId(examId)).thenReturn(scores);
        when(makeupExamMapper.countByStudentAndExam(anyLong(), eq(examId), eq(1))).thenReturn(0);
        when(makeupExamMapper.insert(any(MakeupExamApplication.class))).thenReturn(1);

        // When: 系统自动生成补考资格
        int count = makeupExamService.generateMakeupEligibility(examId);

        // Then: 生成2条补考记录（成绩<60分的学生）
        assertEquals(2, count);
        verify(makeupExamMapper, times(2)).insert(any(MakeupExamApplication.class));
    }

    @Test
    @DisplayName("测试3：学生查询自己的补考申请记录 - 成功")
    void testQueryMyMakeupRecords_Success() {
        // Given: 学生有2条补考记录
        Long studentId = 1L;
        List<MakeupExamApplication> records = Arrays.asList(
            createApplication(1L, studentId, "2024001", 100L, 1000L, 1, 0),
            createApplication(2L, studentId, "2024001", 101L, 1001L, 1, 1)
        );

        when(makeupExamMapper.findByStudentId(studentId)).thenReturn(records);

        // When: 学生查询自己的补考记录
        List<MakeupExamApplication> result = makeupExamService.queryMyMakeupRecords(studentId);

        // Then: 返回2条记录
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("测试4：成绩>=60分，不能申请补考 - 失败")
    void testApplyMakeup_ScoreGreaterThan60_Failed() {
        // Given: 学生期末考试成绩为75分（及格）
        Long studentId = 1L;
        String studentNo = "2024001";
        Long courseId = 100L;
        Long examId = 1000L;

        Score score = new Score();
        score.setStudentId(studentId);
        score.setStudentNo(studentNo);
        score.setCourseId(courseId);
        score.setExamId(examId);
        score.setScore(BigDecimal.valueOf(75.0));

        when(scoreMapper.findByStudentAndExam(studentId, examId)).thenReturn(score);

        // When & Then: 申请补考时抛出异常
        MakeupExamApplication application = new MakeupExamApplication();
        application.setStudentId(studentId);
        application.setStudentNo(studentNo);
        application.setCourseId(courseId);
        application.setExamId(examId);
        application.setExamType(1);  // 1-补考
        application.setReason("申请补考");

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> makeupExamService.applyMakeup(application));
        assertEquals("成绩已及格（75.0分），不能申请补考", exception.getMessage());
    }

    @Test
    @DisplayName("测试5：已经申请过补考，不能重复申请 - 失败")
    void testApplyMakeup_Duplicate_Failed() {
        // Given: 学生已经申请过补考
        Long studentId = 1L;
        String studentNo = "2024001";
        Long courseId = 100L;
        Long examId = 1000L;

        Score score = new Score();
        score.setStudentId(studentId);
        score.setStudentNo(studentNo);
        score.setCourseId(courseId);
        score.setExamId(examId);
        score.setScore(BigDecimal.valueOf(45.0));

        when(scoreMapper.findByStudentAndExam(studentId, examId)).thenReturn(score);
        when(makeupExamMapper.countByStudentAndExam(studentId, examId, 1)).thenReturn(1);  // 已存在

        // When & Then: 申请补考时抛出异常
        MakeupExamApplication application = new MakeupExamApplication();
        application.setStudentId(studentId);
        application.setStudentNo(studentNo);
        application.setCourseId(courseId);
        application.setExamId(examId);
        application.setExamType(1);  // 1-补考
        application.setReason("申请补考");

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> makeupExamService.applyMakeup(application));
        assertEquals("已存在补考申请记录，不能重复申请", exception.getMessage());
    }

    @Test
    @DisplayName("测试6：参数校验（studentId为空）- 失败")
    void testApplyMakeup_NullStudentId_Failed() {
        // Given: studentId为空
        MakeupExamApplication application = new MakeupExamApplication();
        application.setStudentId(null);
        application.setStudentNo("2024001");
        application.setCourseId(100L);
        application.setExamId(1000L);
        application.setExamType(1);

        // When & Then: 抛出参数异常
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> makeupExamService.applyMakeup(application));
        assertEquals("学生ID不能为空", exception.getMessage());
    }

    // ========== 2. 缓考申请测试 ==========

    @Test
    @DisplayName("测试7：学生申请缓考（考试前）- 成功")
    void testApplyDeferred_Success() {
        // Given: 考试尚未开始
        Long studentId = 2L;
        String studentNo = "2024002";
        Long courseId = 100L;
        Long examId = 1000L;

        Exam exam = new Exam();
        exam.setId(examId);
        exam.setExamTime(LocalDateTime.now().plusDays(3));  // 3天后考试

        when(examMapper.selectById(examId)).thenReturn(exam);
        when(scoreMapper.findByStudentAndExam(studentId, examId)).thenReturn(null);  // 未参加考试
        when(makeupExamMapper.countByStudentAndExam(studentId, examId, 2)).thenReturn(0);
        when(makeupExamMapper.insert(any(MakeupExamApplication.class))).thenReturn(1);

        // When: 学生申请缓考
        MakeupExamApplication application = new MakeupExamApplication();
        application.setStudentId(studentId);
        application.setStudentNo(studentNo);
        application.setCourseId(courseId);
        application.setExamId(examId);
        application.setExamType(2);  // 2-缓考
        application.setReason("因病无法参加考试");
        application.setAttachmentUrl("http://example.com/sick-leave.pdf");

        MakeupExamApplication result = makeupExamService.applyDeferred(application);

        // Then: 申请成功，状态为待审批
        assertNotNull(result);
        assertEquals(2, result.getExamType());
        assertEquals(0, result.getApprovalStatus());  // 待审批
        verify(makeupExamMapper, times(1)).insert(any(MakeupExamApplication.class));
    }

    @Test
    @DisplayName("测试8：学生上传证明材料（病假条）- 成功")
    void testUploadAttachment_Success() {
        // Given: 存在缓考申请记录
        Long applicationId = 1L;
        MakeupExamApplication application = new MakeupExamApplication();
        application.setId(applicationId);
        application.setStudentId(2L);
        application.setExamType(2);  // 缓考
        application.setApprovalStatus(0);  // 待审批

        when(makeupExamMapper.selectById(applicationId)).thenReturn(application);
        doReturn(1).when(makeupExamMapper).updateById(any(MakeupExamApplication.class));

        // When: 学生上传证明材料
        String attachmentUrl = "http://example.com/medical-proof.pdf";
        makeupExamService.uploadAttachment(applicationId, attachmentUrl);

        // Then: 附件URL更新成功
        verify(makeupExamMapper, times(1)).updateById(argThat((MakeupExamApplication app) -> 
            attachmentUrl.equals(app.getAttachmentUrl())
        ));
    }

    @Test
    @DisplayName("测试9：学生查询自己的缓考申请记录 - 成功")
    void testQueryMyDeferredRecords_Success() {
        // Given: 学生有1条缓考记录
        Long studentId = 2L;
        List<MakeupExamApplication> records = Arrays.asList(
            createApplication(1L, studentId, "2024002", 100L, 1000L, 2, 0)
        );

        when(makeupExamMapper.findByStudentIdAndType(studentId, 2)).thenReturn(records);

        // When: 学生查询自己的缓考记录
        List<MakeupExamApplication> result = makeupExamService.queryMyDeferredRecords(studentId);

        // Then: 返回1条记录
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("测试10：考试已结束，不能申请缓考 - 失败")
    void testApplyDeferred_ExamEnded_Failed() {
        // Given: 考试已经结束
        Long studentId = 2L;
        String studentNo = "2024002";
        Long courseId = 100L;
        Long examId = 1000L;

        Exam exam = new Exam();
        exam.setId(examId);
        exam.setExamTime(LocalDateTime.now().minusDays(1));  // 1天前考试

        when(examMapper.selectById(examId)).thenReturn(exam);

        // When & Then: 申请缓考时抛出异常
        MakeupExamApplication application = new MakeupExamApplication();
        application.setStudentId(studentId);
        application.setStudentNo(studentNo);
        application.setCourseId(courseId);
        application.setExamId(examId);
        application.setExamType(2);  // 2-缓考
        application.setReason("申请缓考");

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> makeupExamService.applyDeferred(application));
        assertEquals("考试已结束，不能申请缓考", exception.getMessage());
    }

    @Test
    @DisplayName("测试11：已经参加过考试，不能申请缓考 - 失败")
    void testApplyDeferred_AlreadyAttended_Failed() {
        // Given: 学生已经参加过考试（有成绩记录）
        Long studentId = 2L;
        String studentNo = "2024002";
        Long courseId = 100L;
        Long examId = 1000L;

        Exam exam = new Exam();
        exam.setId(examId);
        exam.setExamTime(LocalDateTime.now().plusDays(3));  // 3天后考试

        Score score = new Score();
        score.setStudentId(studentId);
        score.setExamId(examId);
        score.setScore(BigDecimal.valueOf(75.0));

        when(examMapper.selectById(examId)).thenReturn(exam);
        when(scoreMapper.findByStudentAndExam(studentId, examId)).thenReturn(score);  // 已有成绩

        // When & Then: 申请缓考时抛出异常
        MakeupExamApplication application = new MakeupExamApplication();
        application.setStudentId(studentId);
        application.setStudentNo(studentNo);
        application.setCourseId(courseId);
        application.setExamId(examId);
        application.setExamType(2);  // 2-缓考
        application.setReason("申请缓考");

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> makeupExamService.applyDeferred(application));
        assertEquals("已参加考试，不能申请缓考", exception.getMessage());
    }

    @Test
    @DisplayName("测试12：参数校验（reason为空）- 失败")
    void testApplyDeferred_NullReason_Failed() {
        // Given: reason为空
        MakeupExamApplication application = new MakeupExamApplication();
        application.setStudentId(2L);
        application.setStudentNo("2024002");
        application.setCourseId(100L);
        application.setExamId(1000L);
        application.setExamType(2);
        application.setReason(null);  // 原因为空

        // When & Then: 抛出参数异常
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> makeupExamService.applyDeferred(application));
        assertEquals("缓考原因不能为空", exception.getMessage());
    }

    // ========== 3. 补考/缓考审批测试 ==========

    @Test
    @DisplayName("测试13：教师审批补考申请（通过）- 成功")
    void testApprove_Pass_Success() {
        // Given: 存在待审批的补考申请
        Long applicationId = 1L;
        Long approverId = 100L;
        String approverName = "张老师";

        MakeupExamApplication application = new MakeupExamApplication();
        application.setId(applicationId);
        application.setStudentId(1L);
        application.setExamType(1);  // 补考
        application.setApprovalStatus(0);  // 待审批

        when(makeupExamMapper.selectById(applicationId)).thenReturn(application);
        doReturn(1).when(makeupExamMapper).updateById(any(MakeupExamApplication.class));

        // When: 教师审批通过
        makeupExamService.approve(applicationId, 1, "同意补考申请", approverId, approverName);

        // Then: 审批状态更新为通过
        verify(makeupExamMapper, times(1)).updateById(argThat((MakeupExamApplication app) -> 
            app.getApprovalStatus() == 1 && 
            app.getApproverId().equals(approverId) &&
            app.getApproverName().equals(approverName)
        ));
    }

    @Test
    @DisplayName("测试14：教师审批缓考申请（拒绝）- 成功")
    void testApprove_Reject_Success() {
        // Given: 存在待审批的缓考申请
        Long applicationId = 2L;
        Long approverId = 100L;
        String approverName = "张老师";

        MakeupExamApplication application = new MakeupExamApplication();
        application.setId(applicationId);
        application.setStudentId(2L);
        application.setExamType(2);  // 缓考
        application.setApprovalStatus(0);  // 待审批

        when(makeupExamMapper.selectById(applicationId)).thenReturn(application);
        doReturn(1).when(makeupExamMapper).updateById(any(MakeupExamApplication.class));

        // When: 教师审批拒绝
        makeupExamService.approve(applicationId, 2, "证明材料不足", approverId, approverName);

        // Then: 审批状态更新为拒绝
        verify(makeupExamMapper, times(1)).updateById(argThat((MakeupExamApplication app) -> 
            app.getApprovalStatus() == 2
        ));
    }

    @Test
    @DisplayName("测试15：查询待审批记录 - 成功")
    void testQueryPendingApprovals_Success() {
        // Given: 有3条待审批记录
        List<MakeupExamApplication> records = Arrays.asList(
            createApplication(1L, 1L, "2024001", 100L, 1000L, 1, 0),
            createApplication(2L, 2L, "2024002", 100L, 1000L, 1, 0),
            createApplication(3L, 3L, "2024003", 100L, 1000L, 2, 0)
        );

        when(makeupExamMapper.findByApprovalStatus(0)).thenReturn(records);

        // When: 查询待审批记录
        List<MakeupExamApplication> result = makeupExamService.queryPendingApprovals();

        // Then: 返回3条记录
        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    @DisplayName("测试16：重复审批（幂等性）- 失败")
    void testApprove_Duplicate_Failed() {
        // Given: 记录已经审批通过
        Long applicationId = 1L;

        MakeupExamApplication application = new MakeupExamApplication();
        application.setId(applicationId);
        application.setApprovalStatus(1);  // 已审批

        when(makeupExamMapper.selectById(applicationId)).thenReturn(application);

        // When & Then: 再次审批时抛出异常
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> makeupExamService.approve(applicationId, 1, "同意", 100L, "张老师"));
        assertEquals("记录已审批，不能重复审批", exception.getMessage());
    }

    @Test
    @DisplayName("测试17：非指定审批人审批 - 失败")
    void testApprove_WrongApprover_Failed() {
        // Given: 指定了审批人
        Long applicationId = 1L;
        Long specifiedApproverId = 100L;
        Long currentUserId = 200L;  // 当前用户不是指定审批人

        MakeupExamApplication application = new MakeupExamApplication();
        application.setId(applicationId);
        application.setApproverId(specifiedApproverId);
        application.setApprovalStatus(0);  // 待审批

        when(makeupExamMapper.selectById(applicationId)).thenReturn(application);

        // When & Then: 非指定审批人审批时抛出异常
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> makeupExamService.approve(applicationId, 1, "同意", currentUserId, "李老师"));
        assertEquals("无权审批该记录，请联系指定的审批人", exception.getMessage());
    }

    // ========== 4. 补考/缓考成绩录入测试 ==========

    @Test
    @DisplayName("测试18：教师录入补考成绩（原成绩40分，补考85分，最终60分）- 成功")
    void testSubmitMakeupScore_Success() {
        // Given: 补考申请已审批通过
        Long applicationId = 1L;
        Long studentId = 1L;
        Long examId = 1000L;

        MakeupExamApplication application = new MakeupExamApplication();
        application.setId(applicationId);
        application.setStudentId(studentId);
        application.setExamId(examId);
        application.setExamType(1);  // 补考
        application.setOriginalScore(BigDecimal.valueOf(40.0));
        application.setApprovalStatus(1);  // 已审批通过

        Score originalScore = new Score();
        originalScore.setStudentId(studentId);
        originalScore.setExamId(examId);
        originalScore.setScore(BigDecimal.valueOf(40.0));

        when(makeupExamMapper.selectById(applicationId)).thenReturn(application);
        when(scoreMapper.findByStudentAndExam(studentId, examId)).thenReturn(originalScore);
        doReturn(1).when(makeupExamMapper).updateById(any(MakeupExamApplication.class));
        doReturn(1).when(scoreMapper).updateById(any(Score.class));

        // When: 教师录入补考成绩85分
        makeupExamService.submitMakeupScore(applicationId, BigDecimal.valueOf(85.0));

        // Then: 补考成绩记录为85分，最终成绩为60分（补考最高60分）
        verify(makeupExamMapper, times(1)).updateById(argThat((MakeupExamApplication app) -> 
            app.getMakeupScore().compareTo(BigDecimal.valueOf(85.0)) == 0 &&
            app.getFinalScore().compareTo(BigDecimal.valueOf(60.0)) == 0
        ));
        verify(scoreMapper, times(1)).updateById(argThat((Score score) -> 
            score.getScore().compareTo(BigDecimal.valueOf(60.0)) == 0
        ));
    }

    @Test
    @DisplayName("测试19：教师录入缓考成绩（缓考85分，最终85分）- 成功")
    void testSubmitDeferredScore_Success() {
        // Given: 缓考申请已审批通过
        Long applicationId = 2L;
        Long studentId = 2L;
        Long examId = 1000L;

        MakeupExamApplication application = new MakeupExamApplication();
        application.setId(applicationId);
        application.setStudentId(studentId);
        application.setExamId(examId);
        application.setExamType(2);  // 缓考
        application.setApprovalStatus(1);  // 已审批通过

        when(makeupExamMapper.selectById(applicationId)).thenReturn(application);
        when(scoreMapper.findByStudentAndExam(studentId, examId)).thenReturn(null);  // 原来没有成绩
        doReturn(1).when(makeupExamMapper).updateById(any(MakeupExamApplication.class));
        doReturn(1).when(scoreMapper).insert(any(Score.class));

        // When: 教师录入缓考成绩85分
        makeupExamService.submitMakeupScore(applicationId, BigDecimal.valueOf(85.0));

        // Then: 缓考成绩和最终成绩都为85分（缓考按实际成绩计算）
        verify(makeupExamMapper, times(1)).updateById(argThat((MakeupExamApplication app) -> 
            app.getMakeupScore().compareTo(BigDecimal.valueOf(85.0)) == 0 &&
            app.getFinalScore().compareTo(BigDecimal.valueOf(85.0)) == 0
        ));
        verify(scoreMapper, times(1)).insert(argThat((Score score) -> 
            score.getScore().compareTo(BigDecimal.valueOf(85.0)) == 0
        ));
    }

    @Test
    @DisplayName("测试20：批量录入补考成绩 - 成功")
    void testBatchSubmitMakeupScores_Success() {
        // Given: 3个学生的补考申请
        Long courseId = 100L;
        Long examId = 1000L;

        List<MakeupExamApplication> applications = Arrays.asList(
            createApprovedApplication(1L, 1L, courseId, examId, 1, 40.0),
            createApprovedApplication(2L, 2L, courseId, examId, 1, 50.0),
            createApprovedApplication(3L, 3L, courseId, examId, 1, 55.0)
        );

        // Mock selectById - 批量操作会逐个查询，不需要findByCourseAndExam
        when(makeupExamMapper.selectById(1L)).thenReturn(applications.get(0));
        when(makeupExamMapper.selectById(2L)).thenReturn(applications.get(1));
        when(makeupExamMapper.selectById(3L)).thenReturn(applications.get(2));
        doReturn(1).when(makeupExamMapper).updateById(any(MakeupExamApplication.class));
        when(scoreMapper.findByStudentAndExam(anyLong(), eq(examId))).thenAnswer(invocation -> {
            Long studentId = invocation.getArgument(0);
            Score score = new Score();
            score.setStudentId(studentId);
            score.setExamId(examId);
            score.setScore(BigDecimal.valueOf(40.0));  // 模拟原始成绩
            return score;
        });
        doReturn(1).when(scoreMapper).updateById(any(Score.class));

        // When: 批量录入补考成绩
        List<MakeupScoreInput> inputs = Arrays.asList(
            new MakeupScoreInput(1L, BigDecimal.valueOf(70.0)),
            new MakeupScoreInput(2L, BigDecimal.valueOf(80.0)),
            new MakeupScoreInput(3L, BigDecimal.valueOf(90.0))
        );

        int count = makeupExamService.batchSubmitMakeupScores(courseId, examId, inputs);

        // Then: 3条成绩录入成功
        assertEquals(3, count);
        verify(makeupExamMapper, times(3)).updateById(any(MakeupExamApplication.class));
        verify(scoreMapper, times(3)).updateById(any(Score.class));
    }

    @Test
    @DisplayName("测试21：未审批通过，不能录入成绩 - 失败")
    void testSubmitMakeupScore_NotApproved_Failed() {
        // Given: 补考申请未审批
        Long applicationId = 1L;

        MakeupExamApplication application = new MakeupExamApplication();
        application.setId(applicationId);
        application.setApprovalStatus(0);  // 待审批

        when(makeupExamMapper.selectById(applicationId)).thenReturn(application);

        // When & Then: 录入成绩时抛出异常
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> makeupExamService.submitMakeupScore(applicationId, BigDecimal.valueOf(70.0)));
        assertEquals("申请未审批通过，不能录入成绩", exception.getMessage());
    }

    @Test
    @DisplayName("测试22：补考成绩>60分，自动降为60分 - 成功")
    void testSubmitMakeupScore_CapAt60_Success() {
        // Given: 补考申请已审批通过
        Long applicationId = 1L;
        Long studentId = 1L;
        Long examId = 1000L;

        MakeupExamApplication application = new MakeupExamApplication();
        application.setId(applicationId);
        application.setStudentId(studentId);
        application.setExamId(examId);
        application.setExamType(1);  // 补考
        application.setOriginalScore(BigDecimal.valueOf(40.0));
        application.setApprovalStatus(1);  // 已审批通过

        Score originalScore = new Score();
        originalScore.setStudentId(studentId);
        originalScore.setExamId(examId);
        originalScore.setScore(BigDecimal.valueOf(40.0));

        when(makeupExamMapper.selectById(applicationId)).thenReturn(application);
        when(scoreMapper.findByStudentAndExam(studentId, examId)).thenReturn(originalScore);
        doReturn(1).when(makeupExamMapper).updateById(any(MakeupExamApplication.class));
        doReturn(1).when(scoreMapper).updateById(any(Score.class));

        // When: 教师录入补考成绩95分
        makeupExamService.submitMakeupScore(applicationId, BigDecimal.valueOf(95.0));

        // Then: 最终成绩自动降为60分
        verify(makeupExamMapper, times(1)).updateById(argThat((MakeupExamApplication app) -> 
            app.getFinalScore().compareTo(BigDecimal.valueOf(60.0)) == 0
        ));
    }

    @Test
    @DisplayName("测试23：参数校验（成绩<0）- 失败")
    void testSubmitMakeupScore_NegativeScore_Failed() {
        // Given: 成绩为负数
        Long applicationId = 1L;

        // When & Then: 录入负数成绩时抛出异常（参数校验在查询数据库前执行）
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> makeupExamService.submitMakeupScore(applicationId, BigDecimal.valueOf(-10.0)));
        assertEquals("成绩必须在0-100之间", exception.getMessage());
    }

    // ========== 5. 补考/缓考记录查询测试 ==========

    @Test
    @DisplayName("测试24：学生查询自己的补考记录 - 成功")
    void testQueryStudentMakeupRecords_Success() {
        // Given: 学生有2条补考记录
        Long studentId = 1L;
        List<MakeupExamApplication> records = Arrays.asList(
            createApplication(1L, studentId, "2024001", 100L, 1000L, 1, 1),
            createApplication(2L, studentId, "2024001", 101L, 1001L, 1, 2)
        );

        when(makeupExamMapper.findByStudentIdAndType(studentId, 1)).thenReturn(records);

        // When: 学生查询补考记录
        List<MakeupExamApplication> result = makeupExamService.queryStudentMakeupRecords(studentId);

        // Then: 返回2条记录
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("测试25：教师查询课程的补考记录 - 成功")
    void testQueryCourseMakeupRecords_Success() {
        // Given: 课程有3条补考记录
        Long courseId = 100L;
        List<MakeupExamApplication> records = Arrays.asList(
            createApplication(1L, 1L, "2024001", courseId, 1000L, 1, 1),
            createApplication(2L, 2L, "2024002", courseId, 1000L, 1, 1),
            createApplication(3L, 3L, "2024003", courseId, 1000L, 1, 0)
        );

        when(makeupExamMapper.findByCourseId(courseId)).thenReturn(records);

        // When: 教师查询课程补考记录
        List<MakeupExamApplication> result = makeupExamService.queryCourseMakeupRecords(courseId);

        // Then: 返回3条记录
        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    @DisplayName("测试26：教务处查询所有补考记录 - 成功")
    void testQueryAllMakeupRecords_Success() {
        // Given: 系统有5条补考记录
        List<MakeupExamApplication> records = Arrays.asList(
            createApplication(1L, 1L, "2024001", 100L, 1000L, 1, 1),
            createApplication(2L, 2L, "2024002", 100L, 1000L, 1, 1),
            createApplication(3L, 3L, "2024003", 101L, 1001L, 1, 0),
            createApplication(4L, 4L, "2024004", 102L, 1002L, 2, 1),
            createApplication(5L, 5L, "2024005", 102L, 1002L, 2, 2)
        );

        when(makeupExamMapper.findAll()).thenReturn(records);

        // When: 教务处查询所有补考记录
        List<MakeupExamApplication> result = makeupExamService.queryAllMakeupRecords();

        // Then: 返回5条记录
        assertNotNull(result);
        assertEquals(5, result.size());
    }

    // ========== 辅助方法 ==========

    private Score createScore(Long studentId, String studentNo, Long courseId, Long examId, double score) {
        Score s = new Score();
        s.setStudentId(studentId);
        s.setStudentNo(studentNo);
        s.setCourseId(courseId);
        s.setExamId(examId);
        s.setScore(BigDecimal.valueOf(score));
        return s;
    }

    private MakeupExamApplication createApplication(Long id, Long studentId, String studentNo, 
                                                     Long courseId, Long examId, 
                                                     Integer examType, Integer approvalStatus) {
        MakeupExamApplication app = new MakeupExamApplication();
        app.setId(id);
        app.setStudentId(studentId);
        app.setStudentNo(studentNo);
        app.setCourseId(courseId);
        app.setExamId(examId);
        app.setExamType(examType);
        app.setApprovalStatus(approvalStatus);
        return app;
    }

    private MakeupExamApplication createApprovedApplication(Long id, Long studentId, 
                                                             Long courseId, Long examId, 
                                                             Integer examType, double originalScore) {
        MakeupExamApplication app = createApplication(id, studentId, null, courseId, examId, examType, 1);
        app.setOriginalScore(BigDecimal.valueOf(originalScore));
        return app;
    }

}
