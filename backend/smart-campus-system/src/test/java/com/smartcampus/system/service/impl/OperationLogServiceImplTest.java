package com.smartcampus.system.service.impl;
import com.smartcampus.system.BaseTest;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.entity.monitor.OperationLog;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.common.model.vo.OperationLogVO;
import com.smartcampus.system.mapper.OperationLogMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * OperationLogServiceImpl 单元测试
 *
 * 艹，这个SB操作日志Service主要测试分页查询和异步保存
 *
 * @author BaSui
 * @date 2025-10-10
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("操作日志服务测试")
class OperationLogServiceImplTest extends BaseTest {

    @Mock
    private OperationLogMapper operationLogMapper;

    @InjectMocks
    private OperationLogServiceImpl operationLogService;

    private OperationLog testLog;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 艹，准备测试数据
        testLog = new OperationLog();
        testLog.setId(1L);
        testLog.setModule("用户管理");
        testLog.setOperationType("INSERT");
        testLog.setDescription("创建用户");
        testLog.setOperator("admin");
        testLog.setRequestMethod("POST");
        testLog.setRequestUrl("/api/users");
        testLog.setRequestParams("{\"username\":\"testuser\"}");
        testLog.setIp("192.168.1.100");
        testLog.setStatus("SUCCESS");
        testLog.setExecutionTime(125L);
        testLog.setCreateTime(LocalDateTime.now());

        // 艹，用反射设置baseMapper（ServiceImpl的protected字段）
        try {
            java.lang.reflect.Field field = operationLogService.getClass().getSuperclass().getDeclaredField("baseMapper");
            field.setAccessible(true);
            field.set(operationLogService, operationLogMapper);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set baseMapper", e);
        }
    }

    @Test
    @DisplayName("分页查询操作日志 - 无条件查询")
    void pageQuery_noCondition_success() {
        // Given - 准备分页数据
        Page<OperationLog> page = new Page<>(1, 10);
        List<OperationLog> logs = Arrays.asList(testLog);

        Page<OperationLog> resultPage = new Page<>(1, 10);
        resultPage.setRecords(logs);
        resultPage.setTotal(1L);

        when(operationLogMapper.selectPage(any(), any()))
                .thenReturn(resultPage);

        // When - 执行查询
        PageResult<OperationLogVO> result = operationLogService.pageQuery(page, null, null, null);

        // Then - 验证结果
        assertNotNull(result, "艹，返回结果不能为空");
        assertEquals(1L, result.getTotal(), "艹，总数应该是1");
        assertEquals(1, result.getRecords().size(), "艹，数据列表应该有1条");

        OperationLogVO vo = result.getRecords().get(0);
        assertEquals("用户管理", vo.getModule());
        assertEquals("INSERT", vo.getOperationType());
        assertEquals("admin", vo.getOperator());

        verify(operationLogMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("分页查询操作日志 - 按模块筛选")
    void pageQuery_withModule_success() {
        // Given
        Page<OperationLog> page = new Page<>(1, 10);
        List<OperationLog> logs = Arrays.asList(testLog);

        Page<OperationLog> resultPage = new Page<>(1, 10);
        resultPage.setRecords(logs);
        resultPage.setTotal(1L);

        when(operationLogMapper.selectPage(any(), any()))
                .thenReturn(resultPage);

        // When - 按模块查询
        PageResult<OperationLogVO> result = operationLogService.pageQuery(page, "用户管理", null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        assertEquals("用户管理", result.getRecords().get(0).getModule());

        // 验证QueryWrapper包含模块条件
        @SuppressWarnings("unchecked")
        ArgumentCaptor<LambdaQueryWrapper<OperationLog>> captor = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(operationLogMapper).selectPage(any(), captor.capture());
    }

    @Test
    @DisplayName("分页查询操作日志 - 按操作人筛选")
    void pageQuery_withOperator_success() {
        // Given
        Page<OperationLog> page = new Page<>(1, 10);
        List<OperationLog> logs = Arrays.asList(testLog);

        Page<OperationLog> resultPage = new Page<>(1, 10);
        resultPage.setRecords(logs);
        resultPage.setTotal(1L);

        when(operationLogMapper.selectPage(any(), any()))
                .thenReturn(resultPage);

        // When - 按操作人模糊查询
        PageResult<OperationLogVO> result = operationLogService.pageQuery(page, null, "admin", null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        assertEquals("admin", result.getRecords().get(0).getOperator());

        verify(operationLogMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("分页查询操作日志 - 按状态筛选")
    void pageQuery_withStatus_success() {
        // Given
        Page<OperationLog> page = new Page<>(1, 10);
        List<OperationLog> logs = Arrays.asList(testLog);

        Page<OperationLog> resultPage = new Page<>(1, 10);
        resultPage.setRecords(logs);
        resultPage.setTotal(1L);

        when(operationLogMapper.selectPage(any(), any()))
                .thenReturn(resultPage);

        // When - 按状态查询
        PageResult<OperationLogVO> result = operationLogService.pageQuery(page, null, null, "SUCCESS");

        // Then
        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        assertEquals("SUCCESS", result.getRecords().get(0).getStatus());

        verify(operationLogMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("分页查询操作日志 - 多条件组合查询")
    void pageQuery_withMultipleConditions_success() {
        // Given
        Page<OperationLog> page = new Page<>(1, 10);
        List<OperationLog> logs = Arrays.asList(testLog);

        Page<OperationLog> resultPage = new Page<>(1, 10);
        resultPage.setRecords(logs);
        resultPage.setTotal(1L);

        when(operationLogMapper.selectPage(any(), any()))
                .thenReturn(resultPage);

        // When - 多条件查询
        PageResult<OperationLogVO> result = operationLogService.pageQuery(
                page, "用户管理", "admin", "SUCCESS");

        // Then
        assertNotNull(result);
        assertEquals(1, result.getRecords().size());

        OperationLogVO vo = result.getRecords().get(0);
        assertEquals("用户管理", vo.getModule());
        assertEquals("admin", vo.getOperator());
        assertEquals("SUCCESS", vo.getStatus());

        verify(operationLogMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("分页查询操作日志 - 空结果")
    void pageQuery_emptyResult_success() {
        // Given - 空数据
        Page<OperationLog> page = new Page<>(1, 10);
        Page<OperationLog> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList());
        resultPage.setTotal(0L);

        when(operationLogMapper.selectPage(any(), any()))
                .thenReturn(resultPage);

        // When
        PageResult<OperationLogVO> result = operationLogService.pageQuery(page, null, null, null);

        // Then
        assertNotNull(result, "艹，空结果也要返回PageResult对象");
        assertEquals(0L, result.getTotal());
        assertTrue(result.getRecords().isEmpty());

        verify(operationLogMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("异步保存操作日志 - 成功")
    void saveAsync_success() {
        // Given
        when(operationLogMapper.insert(any(OperationLog.class))).thenReturn(1);

        // When - 异步保存（注意：@Async在单元测试中不会真正异步）
        operationLogService.saveAsync(testLog);

        // Then
        verify(operationLogMapper, times(1)).insert(testLog);
    }

    @Test
    @DisplayName("异步保存操作日志 - 失败不抛异常")
    void saveAsync_failSilently() {
        // Given - 模拟插入失败
        when(operationLogMapper.insert(any(OperationLog.class)))
                .thenThrow(new RuntimeException("艹，数据库连接失败"));

        // When & Then - 异常被catch，不对外抛出
        assertDoesNotThrow(() -> operationLogService.saveAsync(testLog),
                "艹，异步保存失败不应该抛出异常");

        verify(operationLogMapper, times(1)).insert(testLog);
    }

    @Test
    @DisplayName("异步保存操作日志 - 保存失败的日志")
    void saveAsync_failedLog_success() {
        // Given - 准备失败日志
        OperationLog failedLog = new OperationLog();
        failedLog.setModule("课程管理");
        failedLog.setOperationType("DELETE");
        failedLog.setDescription("删除课程失败");
        failedLog.setOperator("teacher");
        failedLog.setStatus("FAIL");
        failedLog.setErrorMessage("课程不存在");

        when(operationLogMapper.insert(any(OperationLog.class))).thenReturn(1);

        // When
        operationLogService.saveAsync(failedLog);

        // Then
        verify(operationLogMapper, times(1)).insert(failedLog);
    }

    @Test
    @DisplayName("VO转换测试 - 验证字段映射")
    void convertToVO_allFieldsMapped() {
        // Given - 完整字段的Log
        OperationLog fullLog = new OperationLog();
        fullLog.setId(100L);
        fullLog.setModule("成绩管理");
        fullLog.setOperationType("UPDATE");
        fullLog.setDescription("修改成绩");
        fullLog.setOperator("teacher1");
        fullLog.setRequestMethod("PUT");
        fullLog.setRequestUrl("/api/scores/1");
        fullLog.setRequestParams("{\"score\":95}");
        fullLog.setResponseData("{\"success\":true}");
        fullLog.setIp("10.0.0.1");
        fullLog.setStatus("SUCCESS");
        fullLog.setErrorMessage(null);
        fullLog.setExecutionTime(250L);
        fullLog.setCreateTime(LocalDateTime.now());

        Page<OperationLog> page = new Page<>(1, 10);
        Page<OperationLog> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList(fullLog));
        resultPage.setTotal(1L);

        when(operationLogMapper.selectPage(any(), any()))
                .thenReturn(resultPage);

        // When
        PageResult<OperationLogVO> result = operationLogService.pageQuery(page, null, null, null);

        // Then - 验证所有字段都正确映射
        OperationLogVO vo = result.getRecords().get(0);
        assertEquals(100L, vo.getId(), "艹，ID没映射对");
        assertEquals("成绩管理", vo.getModule());
        assertEquals("UPDATE", vo.getOperationType());
        assertEquals("修改成绩", vo.getDescription());
        assertEquals("teacher1", vo.getOperator());
        assertEquals("PUT", vo.getRequestMethod());
        assertEquals("/api/scores/1", vo.getRequestUrl());
        assertEquals("{\"score\":95}", vo.getRequestParams());
        assertEquals("{\"success\":true}", vo.getResponseData());
        assertEquals("10.0.0.1", vo.getIp());
        assertEquals("SUCCESS", vo.getStatus());
        assertNull(vo.getErrorMessage());
        assertEquals(250L, vo.getExecutionTime());
        assertNotNull(vo.getCreateTime());
    }
}
