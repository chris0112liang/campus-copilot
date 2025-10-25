package com.smartcampus.system.service.impl;

import com.smartcampus.system.entity.Department;
import com.smartcampus.system.mapper.DepartmentMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 部门用户统计功能测试
 *
 * @author BaSui
 * @date 2025-10-23
 * @description TDD开发 - 测试优先编写
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("部门用户统计功能测试")
class DepartmentUserCountTest {

    @Mock
    private DepartmentMapper departmentMapper;

    @InjectMocks
    private DepartmentServiceImpl departmentService;

    @Test
    @DisplayName("测试1：获取部门统计 - 包含教师和学生数量")
    void testGetDepartmentUserCount_WithTeachersAndStudents() {
        // Given: 准备测试数据
        List<Department> departments = new ArrayList<>();

        // 部门1：计算机学院
        Department dept1 = new Department();
        dept1.setId(1L);
        dept1.setName("计算机学院");
        dept1.setCode("CS");
        dept1.setStatus(1);
        dept1.setDeleted(0);
        departments.add(dept1);

        // 部门2：数学学院
        Department dept2 = new Department();
        dept2.setId(2L);
        dept2.setName("数学学院");
        dept2.setCode("MATH");
        dept2.setStatus(1);
        dept2.setDeleted(0);
        departments.add(dept2);

        // Mock查询
        when(departmentMapper.selectCount(any())).thenReturn(2L); // 总部门数
        when(departmentMapper.selectList(any())).thenReturn(departments);

        // When: 执行测试
        Object result = departmentService.getDepartmentUserCount();

        // Then: 验证结果
        assertThat(result).isInstanceOf(Map.class);
        @SuppressWarnings("unchecked")
        Map<String, Object> statistics = (Map<String, Object>) result;

        // 验证基本统计信息
        assertThat(statistics).containsKeys(
                "totalDepartments",
                "activeDepartments",
                "departmentDetails",
                "timestamp"
        );

        // 验证部门详情列表
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> details = (List<Map<String, Object>>) statistics.get("departmentDetails");
        assertThat(details).isNotNull();
        assertThat(details).hasSize(2);

        // 验证第一个部门的详情
        Map<String, Object> dept1Detail = details.get(0);
        assertThat(dept1Detail.get("id")).isEqualTo(1L);
        assertThat(dept1Detail.get("name")).isEqualTo("计算机学院");
        assertThat(dept1Detail.get("code")).isEqualTo("CS");
        assertThat(dept1Detail).containsKeys("teacherCount", "studentCount", "userCount");
    }

    @Test
    @DisplayName("测试2：部门用户数量字段存在")
    void testDepartmentDetail_HasUserCountFields() {
        // Given: 准备测试数据
        Department dept = new Department();
        dept.setId(1L);
        dept.setName("测试部门");
        dept.setCode("TEST");
        dept.setStatus(1);
        dept.setDeleted(0);

        when(departmentMapper.selectCount(any())).thenReturn(1L);
        when(departmentMapper.selectList(any())).thenReturn(List.of(dept));

        // When: 执行测试
        Object result = departmentService.getDepartmentUserCount();

        // Then: 验证部门详情包含用户统计字段
        @SuppressWarnings("unchecked")
        Map<String, Object> statistics = (Map<String, Object>) result;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> details = (List<Map<String, Object>>) statistics.get("departmentDetails");

        Map<String, Object> deptDetail = details.get(0);
        
        // 验证必须包含的字段
        assertThat(deptDetail).containsKeys(
                "id", "name", "code",
                "teacherCount",  // 教师数量
                "studentCount",  // 学生数量
                "userCount",     // 总用户数
                "childCount"
        );

        // 验证数值类型正确
        assertThat(deptDetail.get("teacherCount")).isInstanceOf(Integer.class);
        assertThat(deptDetail.get("studentCount")).isInstanceOf(Integer.class);
        assertThat(deptDetail.get("userCount")).isInstanceOf(Integer.class);
    }

    @Test
    @DisplayName("测试3：用户总数=教师数+学生数")
    void testUserCount_EqualsTeacherPlusStudent() {
        // Given: 准备测试数据
        Department dept = new Department();
        dept.setId(1L);
        dept.setName("计算机学院");
        dept.setStatus(1);
        dept.setDeleted(0);

        when(departmentMapper.selectCount(any())).thenReturn(1L);
        when(departmentMapper.selectList(any())).thenReturn(List.of(dept));

        // When: 执行测试
        Object result = departmentService.getDepartmentUserCount();

        // Then: 验证用户总数=教师数+学生数
        @SuppressWarnings("unchecked")
        Map<String, Object> statistics = (Map<String, Object>) result;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> details = (List<Map<String, Object>>) statistics.get("departmentDetails");

        Map<String, Object> deptDetail = details.get(0);
        int teacherCount = (Integer) deptDetail.get("teacherCount");
        int studentCount = (Integer) deptDetail.get("studentCount");
        int userCount = (Integer) deptDetail.get("userCount");

        // 验证总数等于教师数+学生数
        assertThat(userCount).isEqualTo(teacherCount + studentCount);
    }

    @Test
    @DisplayName("测试4：无教师无学生的部门")
    void testDepartment_WithNoUsers() {
        // Given: 准备测试数据 - 空部门
        Department dept = new Department();
        dept.setId(1L);
        dept.setName("新建部门");
        dept.setStatus(1);
        dept.setDeleted(0);

        when(departmentMapper.selectCount(any())).thenReturn(1L);
        when(departmentMapper.selectList(any())).thenReturn(List.of(dept));

        // When: 执行测试
        Object result = departmentService.getDepartmentUserCount();

        // Then: 验证空部门的统计数据
        @SuppressWarnings("unchecked")
        Map<String, Object> statistics = (Map<String, Object>) result;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> details = (List<Map<String, Object>>) statistics.get("departmentDetails");

        Map<String, Object> deptDetail = details.get(0);
        
        // 验证数量都是0
        assertThat(deptDetail.get("teacherCount")).isEqualTo(0);
        assertThat(deptDetail.get("studentCount")).isEqualTo(0);
        assertThat(deptDetail.get("userCount")).isEqualTo(0);
    }

    @Test
    @DisplayName("测试5：统计信息包含时间戳")
    void testStatistics_ContainsTimestamp() {
        // Given: 准备测试数据
        when(departmentMapper.selectCount(any())).thenReturn(0L);
        when(departmentMapper.selectList(any())).thenReturn(new ArrayList<>());

        // When: 执行测试
        Object result = departmentService.getDepartmentUserCount();

        // Then: 验证包含时间戳
        @SuppressWarnings("unchecked")
        Map<String, Object> statistics = (Map<String, Object>) result;
        
        assertThat(statistics.get("timestamp")).isNotNull();
        assertThat(statistics.get("timestamp")).isInstanceOf(Long.class);
        
        Long timestamp = (Long) statistics.get("timestamp");
        assertThat(timestamp).isGreaterThan(0L);
    }

    @Test
    @DisplayName("测试6：多个部门的统计")
    void testMultipleDepartments_Statistics() {
        // Given: 准备3个部门
        List<Department> departments = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Department dept = new Department();
            dept.setId((long) i);
            dept.setName("部门" + i);
            dept.setCode("DEPT" + i);
            dept.setStatus(1);
            dept.setDeleted(0);
            departments.add(dept);
        }

        when(departmentMapper.selectCount(any())).thenReturn(3L);
        when(departmentMapper.selectList(any())).thenReturn(departments);

        // When: 执行测试
        Object result = departmentService.getDepartmentUserCount();

        // Then: 验证统计了所有部门
        @SuppressWarnings("unchecked")
        Map<String, Object> statistics = (Map<String, Object>) result;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> details = (List<Map<String, Object>>) statistics.get("departmentDetails");

        assertThat(details).hasSize(3);
        
        // 验证每个部门都有完整的统计信息
        for (Map<String, Object> detail : details) {
            assertThat(detail).containsKeys(
                    "id", "name", "code",
                    "teacherCount", "studentCount", "userCount"
            );
        }
    }

    @Test
    @DisplayName("测试7：不包含已删除note字段")
    void testDepartmentDetail_NotContainsNoteField() {
        // Given: 准备测试数据
        Department dept = new Department();
        dept.setId(1L);
        dept.setName("计算机学院");
        dept.setStatus(1);
        dept.setDeleted(0);

        when(departmentMapper.selectCount(any())).thenReturn(1L);
        when(departmentMapper.selectList(any())).thenReturn(List.of(dept));

        // When: 执行测试
        Object result = departmentService.getDepartmentUserCount();

        // Then: 验证不包含"note"字段（占位符提示已移除）
        @SuppressWarnings("unchecked")
        Map<String, Object> statistics = (Map<String, Object>) result;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> details = (List<Map<String, Object>>) statistics.get("departmentDetails");

        Map<String, Object> deptDetail = details.get(0);
        
        // 验证不包含占位符提示
        assertThat(deptDetail).doesNotContainKey("note");
    }
}
