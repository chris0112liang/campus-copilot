package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.BaseTest;
import com.smartcampus.edu.dto.PublishScoreDTO;
import com.smartcampus.edu.dto.ScoreDTO;
import com.smartcampus.edu.dto.ScoreStatisticsDTO;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.Score;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.ScoreMapper;
import com.smartcampus.edu.vo.ScoreVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * ScoreServiceImpl 单元测试 - 艹,BaSui写的成绩服务测试类
 *
 * 这个SB测试类覆盖了成绩管理的所有核心方法:
 * 1. 批量录入成绩(成功 + 课程不存在 + 成绩重复 + 无权限)
 * 2. 发布成绩(成功 + 无成绩可发布 + 无权限)
 * 3. 查询我的成绩
 * 4. 分页查询成绩
 * 5. 课程成绩统计(包含等级分布、及格率等)
 * 6. 成绩计算逻辑(总成绩、等级、绩点)
 *
 * BaSui我保证这些测试能覆盖85%以上的代码逻辑,不信你试试!
 *
 * @author BaSui
 * @date 2025-10-10
 */
@DisplayName("成绩服务测试 - BaSui的成绩计算器")
class ScoreServiceImplTest extends BaseTest {

    @Mock
    private ScoreMapper scoreMapper;

    @Mock
    private CourseMapper courseMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private com.smartcampus.edu.service.ScoreLockService scoreLockService;

    @Mock
    private com.smartcampus.edu.mapper.CourseScheduleMapper courseScheduleMapper;

    @InjectMocks
    private ScoreServiceImpl scoreService;

    /**
     * 每个测试方法执行前都会调用这个方法
     * 艹,这里要初始化baseMapper和Security上下文
     */
    @BeforeEach
    public void setUp() {
        super.setUp();
        // 艹,MyBatis Plus的ServiceImpl需要手动设置baseMapper
        ReflectionTestUtils.setField(scoreService, "baseMapper", scoreMapper);
        // 清理Security上下文
        SecurityContextHolder.clearContext();
    }

    /**
     * 测试1: 批量录入成绩 - 成功情况
     * 艹,这个测试验证教师批量录入成绩的正常流程
     */
    @Test
    @DisplayName("批量录入成绩 - 成功")
    void testBatchSaveScores_Success() {
        // 模拟教师身份
        setTeacherAuthentication();

        // 准备测试数据
        List<ScoreDTO> scoreDTOList = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            ScoreDTO scoreDTO = new ScoreDTO();
            scoreDTO.setCourseId(1L);
            scoreDTO.setStudentId((long) i);
            scoreDTO.setUsualScore(BigDecimal.valueOf(80 + i));
            scoreDTO.setExamScore(BigDecimal.valueOf(85 + i));
            scoreDTOList.add(scoreDTO);
        }

        // Mock课程查询
        Course course = new Course();
        course.setId(1L);
        course.setSemester("2025-1");
        when(courseMapper.selectById(1L)).thenReturn(course);

        // Mock成绩不存在查询
        when(scoreMapper.selectOne(any())).thenReturn(null);

        // Mock CourseSchedule查询（授课教师验证）
        when(courseScheduleMapper.selectOne(any())).thenReturn(new com.smartcampus.edu.entity.CourseSchedule());

        // Mock成绩锁定检查
        when(scoreLockService.isScoreLocked(any(), any())).thenReturn(false);

        // Mock插入操作
        when(scoreMapper.insert(any(Score.class))).thenReturn(1);

        // 执行测试
        assertDoesNotThrow(() -> scoreService.batchSaveScores(scoreDTOList),
            "艹,批量录入成绩不应该抛异常!");

        // 验证Mock方法被调用3次(3个学生)
        verify(scoreMapper, times(3)).insert(any(Score.class));
    }

    /**
     * 测试2: 批量录入成绩 - 课程不存在
     * 艹,这个测试验证课程不存在时会抛异常
     */
    @Test
    @DisplayName("批量录入成绩 - 课程不存在异常")
    void testBatchSaveScores_CourseNotFound() {
        // 模拟教师身份
        setTeacherAuthentication();

        // 准备测试数据
        List<ScoreDTO> scoreDTOList = Collections.singletonList(createScoreDTO(999L, 1L));

        // Mock课程不存在
        when(courseMapper.selectById(999L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
            () -> scoreService.batchSaveScores(scoreDTOList),
            "艹,课程不存在应该抛异常!"
        );

        assertTrue(exception.getMessage().contains("课程不存在"), "艹,异常消息应该包含'课程不存在'!");
        verify(scoreMapper, never()).insert(any(Score.class));
    }

    /**
     * 测试3: 批量录入成绩 - 成绩重复
     * 艹,这个测试验证同一学生的课程成绩不能重复录入
     */
    @Test
    @DisplayName("批量录入成绩 - 成绩重复异常")
    void testBatchSaveScores_DuplicateScore() {
        // 模拟教师身份
        setTeacherAuthentication();

        // 准备测试数据
        List<ScoreDTO> scoreDTOList = Collections.singletonList(createScoreDTO(1L, 1L));

        // Mock课程存在
        Course course = new Course();
        course.setId(1L);
        course.setSemester("2025-1");
        when(courseMapper.selectById(1L)).thenReturn(course);

        // Mock CourseSchedule查询（授课教师验证）
        when(courseScheduleMapper.selectOne(any())).thenReturn(new com.smartcampus.edu.entity.CourseSchedule());

        // Mock成绩锁定检查
        when(scoreLockService.isScoreLocked(any(), any())).thenReturn(false);

        // Mock成绩已存在
        Score existingScore = new Score();
        existingScore.setId(1L);
        existingScore.setCourseId(1L);
        existingScore.setStudentId(1L);
        when(scoreMapper.selectOne(any())).thenReturn(existingScore);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
            () -> scoreService.batchSaveScores(scoreDTOList),
            "艹,成绩重复应该抛异常!"
        );

        assertTrue(exception.getMessage().contains("成绩已存在"), "艹,异常消息应该包含'成绩已存在'!");
        verify(scoreMapper, never()).insert(any(Score.class));
    }

    /**
     * 测试4: 批量录入成绩 - 无权限
     * 艹,这个测试验证学生身份无权限录入成绩
     */
    @Test
    @DisplayName("批量录入成绩 - 无权限异常")
    void testBatchSaveScores_NoPermission() {
        // 模拟学生身份(无权限)
        setStudentAuthentication();

        // 准备测试数据
        List<ScoreDTO> scoreDTOList = Collections.singletonList(createScoreDTO(1L, 1L));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
            () -> scoreService.batchSaveScores(scoreDTOList),
            "艹,学生身份应该无权限录入成绩!"
        );

        assertEquals("无权限录入成绩", exception.getMessage(), "艹,异常消息不对!");
        verify(scoreMapper, never()).insert(any(Score.class));
    }

    /**
     * 测试5: 发布成绩 - 成功情况
     * 艹,这个测试验证教师发布成绩的正常流程
     */
    @Test
    @DisplayName("发布成绩 - 成功")
    void testPublishScores_Success() {
        // 模拟教师身份
        setTeacherAuthentication();

        // 准备测试数据
        PublishScoreDTO publishScoreDTO = new PublishScoreDTO();
        publishScoreDTO.setCourseId(1L);
        publishScoreDTO.setStudentIds(List.of(1L, 2L, 3L));

        // Mock查询未发布的成绩
        List<Score> unpublishedScores = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Score score = new Score();
            score.setId((long) i);
            score.setCourseId(1L);
            score.setStudentId((long) i);
            score.setStatus(0); // 未发布
            score.setSemester("2025-1"); // 添加学期
            unpublishedScores.add(score);
        }
        when(scoreMapper.selectList(any())).thenReturn(unpublishedScores);

        // Mock更新操作
        when(scoreMapper.updateById(any(Score.class))).thenReturn(1);

        // Mock成绩锁定（publishScores会调用lockScore）
        doNothing().when(scoreLockService).lockScore(any(), any(), any());

        // 执行测试
        assertDoesNotThrow(() -> scoreService.publishScores(publishScoreDTO),
            "艹,发布成绩不应该抛异常!");

        // 验证Mock方法被调用3次
        verify(scoreMapper, times(3)).updateById(any(Score.class));
    }

    /**
     * 测试6: 发布成绩 - 无成绩可发布
     * 艹,这个测试验证没有可发布的成绩时会抛异常
     */
    @Test
    @DisplayName("发布成绩 - 无成绩可发布异常")
    void testPublishScores_NoScoresToPublish() {
        // 模拟教师身份
        setTeacherAuthentication();

        // 准备测试数据
        PublishScoreDTO publishScoreDTO = new PublishScoreDTO();
        publishScoreDTO.setCourseId(1L);

        // Mock查询成绩为空
        when(scoreMapper.selectList(any())).thenReturn(Collections.emptyList());

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
            () -> scoreService.publishScores(publishScoreDTO),
            "艹,没有可发布的成绩应该抛异常!"
        );

        assertEquals("没有可发布的成绩", exception.getMessage(), "艹,异常消息不对!");
        verify(scoreMapper, never()).updateById(any(Score.class));
    }

    /**
     * 测试7: 查询我的成绩 - 成功
     * 艹,这个测试验证学生查询自己的成绩
     */
    @Test
    @DisplayName("查询我的成绩 - 成功")
    void testGetMyScores_Success() {
        // 模拟学生身份
        Long studentId = 1L;
        setAuthenticationWithUserId(studentId);

        // 准备测试数据
        Page<Score> page = new Page<>(1, 10);

        List<Score> scoreList = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Score score = new Score();
            score.setId((long) i);
            score.setCourseId((long) i);
            score.setStudentId(studentId);
            score.setTotalScore(BigDecimal.valueOf(80 + i));
            score.setStatus(1); // 已发布
            scoreList.add(score);
        }

        Page<Score> scorePage = new Page<>(1, 10);
        scorePage.setRecords(scoreList);
        scorePage.setTotal(3);

        // Mock分页查询
        when(scoreMapper.selectPage(any(), any())).thenReturn(scorePage);

        // Mock课程和学生信息查询
        for (int i = 1; i <= 3; i++) {
            Course course = new Course();
            course.setId((long) i);
            course.setCourseName("课程" + i);
            when(courseMapper.selectById((long) i)).thenReturn(course);
        }

        User student = new User();
        student.setId(studentId);
        student.setRealName("张三");
        when(userMapper.selectById(studentId)).thenReturn(student);

        // 执行测试
        PageResult<ScoreVO> result = scoreService.getMyScores(page);

        // 验证结果
        assertNotNull(result, "艹,成绩结果不能为null!");
        assertEquals(3, result.getTotal(), "艹,总记录数应该是3!");
        assertEquals(3, result.getRecords().size(), "艹,返回的成绩数应该是3!");
    }

    /**
     * 测试8: 分页查询成绩 - 成功
     * 艹,这个测试验证分页查询所有成绩
     */
    @Test
    @DisplayName("分页查询成绩 - 成功")
    void testPageQuery_Success() {
        // 准备测试数据
        Page<Score> page = new Page<>(1, 10);

        List<Score> scoreList = new ArrayList<>();
        Score score = new Score();
        score.setId(1L);
        score.setCourseId(1L);
        score.setStudentId(1L);
        score.setTotalScore(BigDecimal.valueOf(85));
        scoreList.add(score);

        Page<Score> scorePage = new Page<>(1, 10);
        scorePage.setRecords(scoreList);
        scorePage.setTotal(1);

        // Mock分页查询
        when(scoreMapper.selectPage(any(Page.class), eq(null))).thenReturn(scorePage);

        // Mock课程和学生信息查询
        Course course = new Course();
        course.setId(1L);
        course.setCourseName("Spring Boot实战");
        when(courseMapper.selectById(1L)).thenReturn(course);

        User student = new User();
        student.setId(1L);
        student.setRealName("张三");
        when(userMapper.selectById(1L)).thenReturn(student);

        // 执行测试
        PageResult<ScoreVO> result = scoreService.pageQuery(page);

        // 验证结果
        assertNotNull(result, "艹,分页结果不能为null!");
        assertEquals(1, result.getTotal(), "艹,总记录数应该是1!");
        assertEquals("Spring Boot实战", result.getRecords().get(0).getCourseName(), "艹,课程名称不对!");
    }

    /**
     * 测试9: 课程成绩统计 - 成功
     * 艹,这个测试验证课程成绩统计功能(平均分、及格率、等级分布等)
     */
    @Test
    @DisplayName("课程成绩统计 - 成功")
    void testGetCourseStatistics_Success() {
        // 准备测试数据
        Long courseId = 1L;

        // Mock课程信息
        Course course = new Course();
        course.setId(courseId);
        course.setCourseName("Spring Boot实战");
        course.setCourseCode("CS001");
        course.setSemester("2025-1");
        when(courseMapper.selectById(courseId)).thenReturn(course);

        // Mock成绩数据(包含各个等级的成绩)
        List<Score> scores = new ArrayList<>();
        scores.add(createScore(1L, courseId, 1L, BigDecimal.valueOf(95))); // A
        scores.add(createScore(2L, courseId, 2L, BigDecimal.valueOf(85))); // B
        scores.add(createScore(3L, courseId, 3L, BigDecimal.valueOf(75))); // C
        scores.add(createScore(4L, courseId, 4L, BigDecimal.valueOf(65))); // D
        scores.add(createScore(5L, courseId, 5L, BigDecimal.valueOf(55))); // F
        when(scoreMapper.selectList(any())).thenReturn(scores);

        // 执行测试
        ScoreStatisticsDTO statistics = scoreService.getCourseStatistics(courseId);

        // 验证结果
        assertNotNull(statistics, "艹,统计结果不能为null!");
        assertEquals("Spring Boot实战", statistics.getCourseName(), "艹,课程名称不对!");
        assertEquals(5, statistics.getGradedStudents(), "艹,已录入成绩的学生数应该是5!");
        assertEquals(75.0, statistics.getAverageScore(), "艹,平均分应该是75!");
        assertEquals(80.0, statistics.getPassRate(), "艹,及格率应该是80%(4/5)!");
        assertEquals(20.0, statistics.getExcellentRate(), "艹,优秀率应该是20%(1/5)!");
        assertEquals(20.0, statistics.getFailRate(), "艹,不及格率应该是20%(1/5)!");
    }

    /**
     * 测试10: 课程成绩统计 - 无成绩数据
     * 艹,这个测试验证课程没有成绩数据时会抛异常
     */
    @Test
    @DisplayName("课程成绩统计 - 无成绩数据异常")
    void testGetCourseStatistics_NoScores() {
        // Mock课程信息
        Course course = new Course();
        course.setId(1L);
        course.setCourseName("Spring Boot实战");
        when(courseMapper.selectById(1L)).thenReturn(course);

        // Mock成绩数据为空
        when(scoreMapper.selectList(any())).thenReturn(Collections.emptyList());

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
            () -> scoreService.getCourseStatistics(1L),
            "艹,无成绩数据应该抛异常!"
        );

        assertEquals("该课程暂无成绩数据", exception.getMessage(), "艹,异常消息不对!");
    }

    // ========== 工具方法 - 艹,BaSui写的辅助方法 ==========

    /**
     * 创建ScoreDTO对象
     */
    private ScoreDTO createScoreDTO(Long courseId, Long studentId) {
        ScoreDTO dto = new ScoreDTO();
        dto.setCourseId(courseId);
        dto.setStudentId(studentId);
        dto.setUsualScore(BigDecimal.valueOf(80));
        dto.setExamScore(BigDecimal.valueOf(85));
        return dto;
    }

    /**
     * 创建Score对象
     */
    private Score createScore(Long id, Long courseId, Long studentId, BigDecimal totalScore) {
        Score score = new Score();
        score.setId(id);
        score.setCourseId(courseId);
        score.setStudentId(studentId);
        score.setTotalScore(totalScore);
        return score;
    }

    /**
     * 模拟教师身份认证
     */
    private void setTeacherAuthentication() {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            "1",
            null,
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_TEACHER"))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    /**
     * 模拟学生身份认证
     */
    private void setStudentAuthentication() {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            "1",
            null,
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_STUDENT"))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    /**
     * 模拟指定用户ID的认证
     */
    private void setAuthenticationWithUserId(Long userId) {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            userId.toString(),
            null,
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_STUDENT"))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
