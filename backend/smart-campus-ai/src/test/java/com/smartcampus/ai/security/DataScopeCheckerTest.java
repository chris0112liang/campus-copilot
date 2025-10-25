package com.smartcampus.ai.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * 数据范围权限校验器测试
 *
 * @author BaSui
 * @date 2025-10-23
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("数据范围权限校验器测试")
class DataScopeCheckerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private DataScopeChecker dataScopeChecker;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Nested
    @DisplayName("isTeacher - 判断是否为教师")
    class IsTeacherTests {

        @Test
        @DisplayName("应该正确识别教师用户")
        void shouldIdentifyTeacher() {
            // Given: 创建教师用户（没有className，有departmentId）
            User teacher = new User();
            teacher.setId(1L);
            teacher.setUsername("teacher001");
            teacher.setRealName("张老师");
            // 教师标识：没有className（学生有）
            teacher.setClassName(null);
            teacher.setDepartmentId(1L);

            // When: 判断是否为教师
            boolean result = dataScopeChecker.isTeacher(teacher);

            // Then: 应识别为教师
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("应该正确识别非教师用户")
        void shouldIdentifyNonTeacher() {
            // Given: 创建学生用户（有className）
            User student = new User();
            student.setId(2L);
            student.setUsername("student001");
            student.setClassName("2021级计算机1班");

            // When: 判断是否为教师
            boolean result = dataScopeChecker.isTeacher(student);

            // Then: 应识别为非教师
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("应该正确识别管理员（视为教师）")
        void shouldIdentifyAdminAsTeacher() {
            // Given: 创建管理员用户
            User admin = new User();
            admin.setId(3L);
            admin.setUsername("admin");
            admin.setClassName(null);
            admin.setDepartmentId(0L); // 管理员通常departmentId为0或null

            // When: 判断是否为教师
            boolean result = dataScopeChecker.isTeacher(admin);

            // Then: 管理员也视为教师（有查看权限）
            assertThat(result).isTrue();
        }
    }

    @Nested
    @DisplayName("checkResourceOwnership - 检查资源所有权")
    class CheckResourceOwnershipTests {

        @Test
        @DisplayName("应该拒绝userId为null的请求")
        void shouldRejectNullUserId() {
            // When: userId为null
            boolean result = dataScopeChecker.checkResourceOwnership(null, "score", 1L);

            // Then: 应拒绝
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("应该拒绝resourceType为null的请求")
        void shouldRejectNullResourceType() {
            // When: resourceType为null
            boolean result = dataScopeChecker.checkResourceOwnership(1L, null, 1L);

            // Then: 应拒绝
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("应该拒绝resourceId为null的请求")
        void shouldRejectNullResourceId() {
            // When: resourceId为null
            boolean result = dataScopeChecker.checkResourceOwnership(1L, "score", null);

            // Then: 应拒绝
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("应该拒绝未知资源类型")
        void shouldRejectUnknownResourceType() {
            // When: resourceType未知
            boolean result = dataScopeChecker.checkResourceOwnership(1L, "unknown_type", 1L);

            // Then: 应拒绝
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("应该正确检查成绩资源所有权")
        void shouldCheckScoreOwnership() {
            // Given: 用户ID和成绩ID都非null

            // When: 检查成绩资源所有权（简化实现：只检查参数非null）
            boolean result = dataScopeChecker.checkResourceOwnership(1L, "score", 1L);

            // Then: 简化实现返回true（参数都非null）
            // 注意：实际项目中应查询Score表判断score.studentId是否等于userId
            assertThat(result).isTrue();
        }
    }

    @Nested
    @DisplayName("checkDataScope - 教务模块数据范围检查")
    class CheckEduDataScopeTests {

        @Test
        @DisplayName("学生应该能够查询自己的成绩")
        void studentShouldAccessOwnScore() {
            // Given: 学生用户
            User student = new User();
            student.setId(1L);
            student.setClassName("2021级计算机1班");

            when(userService.getUserById(1L)).thenReturn(student);

            // Given: 查询自己的成绩
            ObjectNode params = objectMapper.createObjectNode();
            params.put("student_id", 1);

            // When: 检查数据范围
            boolean result = dataScopeChecker.checkDataScope(1L, "edu", params);

            // Then: 应允许
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("学生不应该能够查询其他学生的成绩")
        void studentShouldNotAccessOthersScore() {
            // Given: 学生用户
            User student = new User();
            student.setId(1L);
            student.setClassName("2021级计算机1班");

            when(userService.getUserById(1L)).thenReturn(student);

            // Given: 查询其他学生的成绩
            ObjectNode params = objectMapper.createObjectNode();
            params.put("student_id", 2);

            // When: 检查数据范围
            boolean result = dataScopeChecker.checkDataScope(1L, "edu", params);

            // Then: 应拒绝
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("教师应该能够查询所教学生的成绩")
        void teacherShouldAccessTeachingStudentScore() {
            // Given: 教师用户
            User teacher = new User();
            teacher.setId(10L);
            teacher.setClassName(null);
            teacher.setDepartmentId(1L);

            when(userService.getUserById(10L)).thenReturn(teacher);

            // Given: 查询所教学生的成绩（假设学生ID=1是所教学生）
            ObjectNode params = objectMapper.createObjectNode();
            params.put("student_id", 1);

            // When: 检查数据范围
            boolean result = dataScopeChecker.checkDataScope(10L, "edu", params);

            // Then: 应允许（实际需要检查teacher-student关系）
            assertThat(result).isTrue();
        }
    }

    @Nested
    @DisplayName("checkDataScope - 财务模块数据范围检查")
    class CheckFinanceDataScopeTests {

        @Test
        @DisplayName("学生应该能够查询自己的学费")
        void studentShouldAccessOwnFee() {
            // Given: 学生用户
            User student = new User();
            student.setId(1L);
            student.setClassName("2021级计算机1班");

            when(userService.getUserById(1L)).thenReturn(student);

            // Given: 查询自己的学费
            ObjectNode params = objectMapper.createObjectNode();
            params.put("student_id", 1);

            // When: 检查数据范围
            boolean result = dataScopeChecker.checkDataScope(1L, "finance", params);

            // Then: 应允许
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("学生不应该能够为其他用户缴费")
        void studentShouldNotPayForOthers() {
            // Given: 学生用户
            User student = new User();
            student.setId(1L);
            student.setClassName("2021级计算机1班");

            when(userService.getUserById(1L)).thenReturn(student);

            // Given: 为其他用户缴费
            ObjectNode params = objectMapper.createObjectNode();
            params.put("user_id", 2);

            // When: 检查数据范围
            boolean result = dataScopeChecker.checkDataScope(1L, "finance", params);

            // Then: 应拒绝
            assertThat(result).isFalse();
        }
    }

    @Nested
    @DisplayName("checkDataScope - 考勤模块数据范围检查")
    class CheckAttendanceDataScopeTests {

        @Test
        @DisplayName("学生应该能够查询自己的考勤")
        void studentShouldAccessOwnAttendance() {
            // Given: 学生用户
            User student = new User();
            student.setId(1L);
            student.setClassName("2021级计算机1班");

            when(userService.getUserById(1L)).thenReturn(student);

            // Given: 查询自己的考勤
            ObjectNode params = objectMapper.createObjectNode();
            params.put("student_id", 1);

            // When: 检查数据范围
            boolean result = dataScopeChecker.checkDataScope(1L, "attendance", params);

            // Then: 应允许
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("学生不应该能够查询其他学生的考勤")
        void studentShouldNotAccessOthersAttendance() {
            // Given: 学生用户
            User student = new User();
            student.setId(1L);
            student.setClassName("2021级计算机1班");

            when(userService.getUserById(1L)).thenReturn(student);

            // Given: 查询其他学生的考勤
            ObjectNode params = objectMapper.createObjectNode();
            params.put("student_id", 2);

            // When: 检查数据范围
            boolean result = dataScopeChecker.checkDataScope(1L, "attendance", params);

            // Then: 应拒绝
            assertThat(result).isFalse();
        }
    }

    @Nested
    @DisplayName("checkDataScope - 宿舍模块数据范围检查")
    class CheckDormDataScopeTests {

        @Test
        @DisplayName("学生应该能够查询自己的宿舍")
        void studentShouldAccessOwnDorm() {
            // Given: 学生用户
            User student = new User();
            student.setId(1L);
            student.setClassName("2021级计算机1班");

            when(userService.getUserById(1L)).thenReturn(student);

            // Given: 查询自己的宿舍
            ObjectNode params = objectMapper.createObjectNode();
            params.put("student_id", 1);

            // When: 检查数据范围
            boolean result = dataScopeChecker.checkDataScope(1L, "dorm", params);

            // Then: 应允许
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("学生不应该能够查询其他学生的宿舍")
        void studentShouldNotAccessOthersDorm() {
            // Given: 学生用户
            User student = new User();
            student.setId(1L);
            student.setClassName("2021级计算机1班");

            when(userService.getUserById(1L)).thenReturn(student);

            // Given: 查询其他学生的宿舍
            ObjectNode params = objectMapper.createObjectNode();
            params.put("student_id", 2);

            // When: 检查数据范围
            boolean result = dataScopeChecker.checkDataScope(1L, "dorm", params);

            // Then: 应拒绝
            assertThat(result).isFalse();
        }
    }
}
