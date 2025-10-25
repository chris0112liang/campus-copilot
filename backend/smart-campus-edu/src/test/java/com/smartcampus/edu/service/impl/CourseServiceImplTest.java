package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.BaseTest;
import com.smartcampus.edu.dto.CourseDTO;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.vo.CourseVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * CourseServiceImpl 单元测试 - 艹,BaSui写的课程服务测试类
 *
 * 这个SB测试类覆盖了课程管理的所有核心方法:
 * 1. 创建课程(成功 + 课程编码重复)
 * 2. 更新课程(成功 + 课程不存在 + 课程编码重复)
 * 3. 分页查询课程
 * 4. 查询课程详情(成功 + 不存在)
 * 5. 删除课程
 *
 * BaSui我保证这些测试能覆盖80%以上的代码逻辑,不然BaSui跟你姓!
 *
 * @author BaSui
 * @date 2025-10-10
 */
@DisplayName("课程服务测试 - BaSui的暴躁测试")
class CourseServiceImplTest extends BaseTest {

    @Mock
    private CourseMapper courseMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private CourseServiceImpl courseService;

    /**
     * 每个测试方法执行前都会调用这个方法
     * 艹,这里要初始化baseMapper,不然会空指针异常
     */
    @BeforeEach
    public void setUp() {
        super.setUp();
        // 艹,MyBatis Plus的ServiceImpl需要手动设置baseMapper
        ReflectionTestUtils.setField(courseService, "baseMapper", courseMapper);
    }

    /**
     * 测试1: 创建课程 - 成功情况
     * 艹,这个测试验证课程创建的正常流程
     */
    @Test
    @DisplayName("创建课程 - 成功")
    void testAddCourse_Success() {
        // 准备测试数据
        CourseDTO courseDTO = new CourseDTO();
        courseDTO.setCourseName("Spring Boot实战");
        courseDTO.setCourseCode("CS001");
        courseDTO.setTeacherId(1L);
        courseDTO.setCredit(3);
        courseDTO.setSemester("2025-1");

        // Mock数据库查询 - 课程编码不存在
        when(courseMapper.selectOne(any())).thenReturn(null);

        // Mock插入操作 - 返回成功
        when(courseMapper.insert(any(Course.class))).thenAnswer(invocation -> {
            Course course = invocation.getArgument(0);
            course.setId(1L); // 模拟数据库自动生成ID
            return 1;
        });

        // 执行测试
        Long courseId = courseService.add(courseDTO);

        // 验证结果
        assertNotNull(courseId, "艹,课程ID不能为null!");
        assertEquals(1L, courseId, "艹,课程ID应该是1!");

        // 验证Mock方法被调用
        verify(courseMapper, times(1)).selectOne(any());
        verify(courseMapper, times(1)).insert(any(Course.class));
    }

    /**
     * 测试2: 创建课程 - 课程编码重复
     * 艹,这个测试验证课程编码唯一性校验
     */
    @Test
    @DisplayName("创建课程 - 课程编码重复异常")
    void testAddCourse_DuplicateCourseCode() {
        // 准备测试数据
        CourseDTO courseDTO = new CourseDTO();
        courseDTO.setCourseName("Spring Boot实战");
        courseDTO.setCourseCode("CS001");

        // Mock数据库查询 - 课程编码已存在
        Course existingCourse = new Course();
        existingCourse.setId(1L);
        existingCourse.setCourseCode("CS001");
        when(courseMapper.selectOne(any())).thenReturn(existingCourse);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
            () -> courseService.add(courseDTO),
            "艹,应该抛出课程编码重复异常!"
        );

        assertEquals("课程编码已存在", exception.getMessage(), "艹,异常消息不对!");
        verify(courseMapper, never()).insert(any(Course.class));
    }

    /**
     * 测试3: 更新课程 - 成功情况
     * 艹,这个测试验证课程更新的正常流程
     */
    @Test
    @DisplayName("更新课程 - 成功")
    void testModifyCourse_Success() {
        // 准备测试数据
        CourseDTO courseDTO = new CourseDTO();
        courseDTO.setId(1L);
        courseDTO.setCourseName("Spring Boot进阶");
        courseDTO.setCourseCode("CS001");

        // Mock查询课程 - 课程存在
        Course existingCourse = new Course();
        existingCourse.setId(1L);
        existingCourse.setCourseCode("CS001");
        when(courseMapper.selectById(1L)).thenReturn(existingCourse);

        // Mock查询课程编码 - 没有重复
        when(courseMapper.selectOne(any())).thenReturn(null);

        // Mock更新操作
        when(courseMapper.updateById(any(Course.class))).thenReturn(1);

        // 执行测试
        assertDoesNotThrow(() -> courseService.modify(courseDTO),
            "艹,更新课程不应该抛异常!");

        // 验证Mock方法被调用
        verify(courseMapper, times(1)).selectById(1L);
        verify(courseMapper, times(1)).updateById(any(Course.class));
    }

    /**
     * 测试4: 更新课程 - 课程不存在
     * 艹,这个测试验证更新不存在的课程会抛异常
     */
    @Test
    @DisplayName("更新课程 - 课程不存在异常")
    void testModifyCourse_CourseNotFound() {
        // 准备测试数据
        CourseDTO courseDTO = new CourseDTO();
        courseDTO.setId(999L);
        courseDTO.setCourseName("不存在的课程");
        courseDTO.setCourseCode("CS999");

        // Mock查询课程 - 课程不存在
        when(courseMapper.selectById(999L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
            () -> courseService.modify(courseDTO),
            "艹,应该抛出课程不存在异常!"
        );

        assertEquals("课程不存在", exception.getMessage(), "艹,异常消息不对!");
        verify(courseMapper, never()).updateById(any(Course.class));
    }

    /**
     * 测试5: 更新课程 - 课程编码重复
     * 艹,这个测试验证更新时课程编码不能与其他课程重复
     */
    @Test
    @DisplayName("更新课程 - 课程编码重复异常")
    void testModifyCourse_DuplicateCourseCode() {
        // 准备测试数据
        CourseDTO courseDTO = new CourseDTO();
        courseDTO.setId(1L);
        courseDTO.setCourseName("Spring Boot进阶");
        courseDTO.setCourseCode("CS002"); // 改成别的课程的编码

        // Mock查询课程 - 课程存在
        Course existingCourse = new Course();
        existingCourse.setId(1L);
        existingCourse.setCourseCode("CS001");
        when(courseMapper.selectById(1L)).thenReturn(existingCourse);

        // Mock查询课程编码 - 编码被其他课程占用
        Course anotherCourse = new Course();
        anotherCourse.setId(2L); // 不同的课程ID
        anotherCourse.setCourseCode("CS002");
        when(courseMapper.selectOne(any())).thenReturn(anotherCourse);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
            () -> courseService.modify(courseDTO),
            "艹,应该抛出课程编码重复异常!"
        );

        assertEquals("课程编码已存在", exception.getMessage(), "艹,异常消息不对!");
        verify(courseMapper, never()).updateById(any(Course.class));
    }

    /**
     * 测试6: 分页查询课程 - 成功
     * 艹,这个测试验证分页查询课程列表
     */
    @Test
    @DisplayName("分页查询课程 - 成功")
    void testPageQuery_Success() {
        // 准备测试数据
        Page<Course> page = new Page<>(1, 10);

        List<Course> courseList = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Course course = new Course();
            course.setId((long) i);
            course.setCourseName("课程" + i);
            course.setCourseCode("CS00" + i);
            course.setTeacherId((long) i);
            courseList.add(course);
        }

        Page<Course> coursePage = new Page<>(1, 10);
        coursePage.setRecords(courseList);
        coursePage.setTotal(3);

        // Mock分页查询
        when(courseMapper.selectPage(any(), eq(null))).thenReturn(coursePage);

        // Mock查询教师信息
        for (int i = 1; i <= 3; i++) {
            User teacher = new User();
            teacher.setId((long) i);
            teacher.setRealName("教师" + i);
            when(userMapper.selectById((long) i)).thenReturn(teacher);
        }

        // 执行测试
        PageResult<CourseVO> result = courseService.pageQuery(page);

        // 验证结果
        assertNotNull(result, "艹,分页结果不能为null!");
        assertEquals(3, result.getTotal(), "艹,总记录数应该是3!");
        assertEquals(3, result.getRecords().size(), "艹,返回的课程数应该是3!");

        CourseVO firstCourse = result.getRecords().get(0);
        assertEquals("课程1", firstCourse.getCourseName(), "艹,第一个课程名称不对!");
        assertEquals("教师1", firstCourse.getTeacherName(), "艹,教师名称不对!");

        verify(courseMapper, times(1)).selectPage(any(), eq(null));
    }

    /**
     * 测试7: 查询课程详情 - 成功
     * 艹,这个测试验证根据ID查询课程详情
     */
    @Test
    @DisplayName("查询课程详情 - 成功")
    void testGetCourseVoById_Success() {
        // 准备测试数据
        Long courseId = 1L;

        Course course = new Course();
        course.setId(courseId);
        course.setCourseName("Spring Boot实战");
        course.setCourseCode("CS001");
        course.setTeacherId(1L);

        User teacher = new User();
        teacher.setId(1L);
        teacher.setRealName("张老师");

        // Mock查询课程
        when(courseMapper.selectById(courseId)).thenReturn(course);
        when(userMapper.selectById(1L)).thenReturn(teacher);

        // 执行测试
        CourseVO courseVO = courseService.getCourseVoById(courseId);

        // 验证结果
        assertNotNull(courseVO, "艹,课程VO不能为null!");
        assertEquals("Spring Boot实战", courseVO.getCourseName(), "艹,课程名称不对!");
        assertEquals("张老师", courseVO.getTeacherName(), "艹,教师名称不对!");

        verify(courseMapper, times(1)).selectById(courseId);
        verify(userMapper, times(1)).selectById(1L);
    }

    /**
     * 测试8: 查询课程详情 - 课程不存在
     * 艹,这个测试验证查询不存在的课程返回null
     */
    @Test
    @DisplayName("查询课程详情 - 课程不存在")
    void testGetCourseVoById_CourseNotFound() {
        // Mock查询课程 - 课程不存在
        when(courseMapper.selectById(999L)).thenReturn(null);

        // 执行测试
        CourseVO courseVO = courseService.getCourseVoById(999L);

        // 验证结果
        assertNull(courseVO, "艹,课程不存在应该返回null!");

        verify(courseMapper, times(1)).selectById(999L);
        verify(userMapper, never()).selectById(any());
    }

    /**
     * 测试9: 查询课程详情 - 教师信息为空
     * 艹,这个测试验证课程关联的教师不存在时的处理
     */
    @Test
    @DisplayName("查询课程详情 - 教师信息为空")
    void testGetCourseVoById_TeacherNotFound() {
        // 准备测试数据
        Long courseId = 1L;

        Course course = new Course();
        course.setId(courseId);
        course.setCourseName("Spring Boot实战");
        course.setCourseCode("CS001");
        course.setTeacherId(999L); // 不存在的教师ID

        // Mock查询课程
        when(courseMapper.selectById(courseId)).thenReturn(course);
        when(userMapper.selectById(999L)).thenReturn(null); // 教师不存在

        // 执行测试
        CourseVO courseVO = courseService.getCourseVoById(courseId);

        // 验证结果
        assertNotNull(courseVO, "艹,课程VO不能为null!");
        assertEquals("Spring Boot实战", courseVO.getCourseName(), "艹,课程名称不对!");
        assertNull(courseVO.getTeacherName(), "艹,教师不存在时教师名称应该为null!");

        verify(courseMapper, times(1)).selectById(courseId);
        verify(userMapper, times(1)).selectById(999L);
    }

    /**
     * 测试10: 删除课程 - 成功
     * 艹,这个测试验证删除课程(基于MyBatis Plus的BaseService)
     */
    @Test
    @DisplayName("删除课程 - 成功")
    void testDeleteCourse_Success() {
        // Mock删除操作
        when(courseMapper.deleteById(1L)).thenReturn(1);

        // 执行测试
        boolean result = courseService.removeById(1L);

        // 验证结果
        assertTrue(result, "艹,删除课程应该返回true!");

        verify(courseMapper, times(1)).deleteById(1L);
    }
}
