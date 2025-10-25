package com.smartcampus.common.core.context;
import com.smartcampus.common.test.BaseUnitTest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DataScopeContextHolder测试
 *
 * @author BaSui
 * @date 2025-10-16
 */
class DataScopeContextHolderTest extends BaseUnitTest {

    @AfterEach
    void tearDown() {
        // 每个测试后清理ThreadLocal
        DataScopeContextHolder.clear();
    }

    @Test
    void testSetAndGetCondition() {
        // 设置SQL条件
        String condition = "dept_id = 1";
        DataScopeContextHolder.setCondition(condition);

        // 验证获取的条件正确
        assertEquals(condition, DataScopeContextHolder.getCondition());
    }

    @Test
    void testHasCondition() {
        // 初始状态应该没有条件
        assertFalse(DataScopeContextHolder.hasCondition());

        // 设置条件后应该存在
        DataScopeContextHolder.setCondition("dept_id = 1");
        assertTrue(DataScopeContextHolder.hasCondition());

        // 清除后应该不存在
        DataScopeContextHolder.clear();
        assertFalse(DataScopeContextHolder.hasCondition());
    }

    @Test
    void testClear() {
        // 设置条件
        DataScopeContextHolder.setCondition("dept_id = 1");
        assertNotNull(DataScopeContextHolder.getCondition());

        // 清除
        DataScopeContextHolder.clear();

        // 验证已清除
        assertNull(DataScopeContextHolder.getCondition());
        assertFalse(DataScopeContextHolder.hasCondition());
    }

    @Test
    void testThreadIsolation() throws InterruptedException {
        // 主线程设置条件
        DataScopeContextHolder.setCondition("main_thread_condition");

        // 创建新线程
        Thread thread = new Thread(() -> {
            // 新线程应该获取不到主线程的条件
            assertNull(DataScopeContextHolder.getCondition());

            // 新线程设置自己的条件
            DataScopeContextHolder.setCondition("sub_thread_condition");
            assertEquals("sub_thread_condition", DataScopeContextHolder.getCondition());

            // 清理
            DataScopeContextHolder.clear();
        });

        thread.start();
        thread.join();

        // 主线程的条件应该不受影响
        assertEquals("main_thread_condition", DataScopeContextHolder.getCondition());
    }

    @Test
    void testOverwriteCondition() {
        // 第一次设置
        DataScopeContextHolder.setCondition("condition1");
        assertEquals("condition1", DataScopeContextHolder.getCondition());

        // 第二次设置（覆盖）
        DataScopeContextHolder.setCondition("condition2");
        assertEquals("condition2", DataScopeContextHolder.getCondition());
    }

    @Test
    void testNullCondition() {
        // 设置null条件
        DataScopeContextHolder.setCondition(null);

        // 应该返回null
        assertNull(DataScopeContextHolder.getCondition());
        assertFalse(DataScopeContextHolder.hasCondition());
    }
}
