package com.smartcampus.system.service.impl;

import com.smartcampus.system.entity.Department;
import com.smartcampus.system.mapper.DepartmentMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * DepartmentQueryService 测试类
 *
 * @author BaSui
 * @date 2025-10-23
 * @description TDD测试 - 部门查询服务
 *              这个测试就像个"部门家谱验证器"，确保能正确找到所有子孙后代！👨‍👩‍👧‍👦
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("部门查询服务测试")
class DepartmentQueryServiceImplTest {

    @Mock
    private DepartmentMapper departmentMapper;

    @InjectMocks
    private DepartmentQueryServiceImpl departmentQueryService;

    // BaSui说：移除未使用的rootDept字段，只保留实际使用的字段
    private Department childDept1;
    private Department childDept2;
    private Department grandChildDept1;

    @BeforeEach
    void setUp() {
        // 构建部门树结构（BaSui说：rootDept只是用来说明树结构，不需要保存）
        // Root (1)
        //   ├── Child1 (2)
        //   │   └── GrandChild1 (4)
        //   └── Child2 (3)

        createDepartment(1L, "根部门", 0L);  // rootDept只用于说明结构，无需存储
        childDept1 = createDepartment(2L, "子部门1", 1L);
        childDept2 = createDepartment(3L, "子部门2", 1L);
        grandChildDept1 = createDepartment(4L, "孙部门1", 2L);
    }

    @Test
    @DisplayName("测试查询直接子部门")
    void testGetDirectChildDeptIds() {
        // Given: 根部门有两个直接子部门
        when(departmentMapper.selectList(any())).thenReturn(Arrays.asList(childDept1, childDept2));

        // When: 查询根部门的直接子部门
        List<Long> childIds = departmentQueryService.getDirectChildDeptIds(1L);

        // Then: 应该返回两个直接子部门ID
        assertThat(childIds).hasSize(2);
        assertThat(childIds).containsExactlyInAnyOrder(2L, 3L);
    }

    @Test
    @DisplayName("测试递归查询所有子部门")
    void testGetChildDeptIds_Recursive() {
        // Given: 设置部门树结构
        // 第一次查询：根部门(1)的子部门 -> [2, 3]
        when(departmentMapper.selectList(any()))
                .thenReturn(Arrays.asList(childDept1, childDept2))  // 第1次：查询1的子部门
                .thenReturn(Arrays.asList(grandChildDept1))         // 第2次：查询2的子部门
                .thenReturn(Arrays.asList())                        // 第3次：查询4的子部门（空）
                .thenReturn(Arrays.asList());                       // 第4次：查询3的子部门（空）

        // When: 递归查询根部门的所有子部门
        List<Long> allChildIds = departmentQueryService.getChildDeptIds(1L);

        // Then: 应该返回所有子孙部门ID
        assertThat(allChildIds).hasSize(3);
        assertThat(allChildIds).containsExactlyInAnyOrder(2L, 3L, 4L);
    }

    @Test
    @DisplayName("测试查询无子部门的情况")
    void testGetChildDeptIds_NoChildren() {
        // Given: 叶子节点没有子部门
        when(departmentMapper.selectList(any())).thenReturn(Arrays.asList());

        // When: 查询叶子节点的子部门
        List<Long> childIds = departmentQueryService.getChildDeptIds(4L);

        // Then: 应该返回空列表
        assertThat(childIds).isEmpty();
    }

    @Test
    @DisplayName("测试批量查询子部门")
    void testGetChildDeptIdsBatch() {
        // Given: 设置部门树结构
        when(departmentMapper.selectList(any()))
                .thenReturn(Arrays.asList(childDept1, childDept2))  // 查询1的子部门
                .thenReturn(Arrays.asList(grandChildDept1))         // 查询2的子部门
                .thenReturn(Arrays.asList())                        // 查询4的子部门
                .thenReturn(Arrays.asList())                        // 查询3的子部门
                .thenReturn(Arrays.asList());                       // 查询3的子部门（重复）

        // When: 批量查询多个部门的子部门
        List<Long> allChildIds = departmentQueryService.getChildDeptIdsBatch(Arrays.asList(1L, 3L));

        // Then: 应该返回所有子孙部门ID（去重）
        assertThat(allChildIds).hasSize(3);
        assertThat(allChildIds).containsExactlyInAnyOrder(2L, 3L, 4L);
    }

    @Test
    @DisplayName("测试无效的父部门ID")
    void testGetChildDeptIds_InvalidParentId() {
        // When: 传入null或负数
        List<Long> result1 = departmentQueryService.getChildDeptIds(null);
        List<Long> result2 = departmentQueryService.getChildDeptIds(-1L);
        List<Long> result3 = departmentQueryService.getChildDeptIds(0L);

        // Then: 应该返回空列表
        assertThat(result1).isEmpty();
        assertThat(result2).isEmpty();
        assertThat(result3).isEmpty();
    }

    @Test
    @DisplayName("测试批量查询空列表")
    void testGetChildDeptIdsBatch_EmptyList() {
        // When: 传入空列表
        List<Long> result = departmentQueryService.getChildDeptIdsBatch(Arrays.asList());

        // Then: 应该返回空列表
        assertThat(result).isEmpty();
    }

    /**
     * 创建部门对象（测试辅助方法）
     */
    private Department createDepartment(Long id, String name, Long parentId) {
        Department dept = new Department();
        dept.setId(id);
        dept.setName(name);
        dept.setParentId(parentId);
        dept.setStatus(1);  // 启用状态
        return dept;
    }
}
