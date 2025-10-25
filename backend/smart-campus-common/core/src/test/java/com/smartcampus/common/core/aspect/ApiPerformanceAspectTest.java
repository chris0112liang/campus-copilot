package com.smartcampus.common.core.aspect;

import com.smartcampus.common.CommonTestApplication;
import com.smartcampus.common.model.entity.monitor.ApiPerformance;
import com.smartcampus.common.persistence.service.ApiPerformanceService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

import static org.assertj.core.api.Assertions.*;


/**
 * 接口性能监控切面测试类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description TDD开发 - 测试接口性能监控功能
 */
@SpringBootTest(classes = CommonTestApplication.class)
@ActiveProfiles("test")
@Transactional
@DisplayName("接口性能监控测试")
class ApiPerformanceAspectTest {

    @Autowired
    private ApiPerformanceService apiPerformanceService;

    @Test
    @DisplayName("测试1: API调用应记录性能数据")
    void testApiCall_shouldRecordPerformance() {
        // Given: 模拟API调用
        ApiPerformance perf = new ApiPerformance();
        perf.setTraceId("TRACE-API-001");
        perf.setApiUri("/api/users/1");
        perf.setHttpMethod("GET");
        perf.setControllerMethod("com.smartcampus.system.controller.UserController.getUser");
        perf.setExecutionTime(50);
        perf.setResponseTime(60);
        perf.setStatusCode(200);
        perf.setSuccess(true);

        // When: 保存性能数据
        apiPerformanceService.save(perf);

        // Then: 验证性能记录
        List<ApiPerformance> logs = apiPerformanceService.findByUri("/api/users/1");
        assertThat(logs).isNotEmpty();
        assertThat(logs.get(0).getExecutionTime()).isEqualTo(50);
        assertThat(logs.get(0).getStatusCode()).isEqualTo(200);
    }

    @Test
    @DisplayName("测试2: 慢接口应被标记")
    void testSlowApi_shouldBeMarked() {
        // Given: 一个慢接口（执行时间 > 3秒）
        ApiPerformance perf = new ApiPerformance();
        perf.setTraceId("TRACE-API-002");
        perf.setApiUri("/api/reports/export");
        perf.setHttpMethod("POST");
        perf.setControllerMethod("com.smartcampus.system.controller.ReportController.export");
        perf.setExecutionTime(5000); // 5秒
        perf.setResponseTime(5100);
        perf.setStatusCode(200);
        perf.setSuccess(true);

        // When: 保存性能数据
        apiPerformanceService.save(perf);

        // Then: 验证慢接口记录
        List<ApiPerformance> slowApis = apiPerformanceService.findSlowApis(3000, 10);
        assertThat(slowApis).isNotEmpty();
        assertThat(slowApis).anyMatch(api -> api.getExecutionTime() > 3000);
    }

    @Test
    @DisplayName("测试3: 失败的API调用应记录错误信息")
    void testFailedApi_shouldRecordError() {
        // Given: 一个失败的API调用
        ApiPerformance perf = new ApiPerformance();
        perf.setTraceId("TRACE-API-003");
        perf.setApiUri("/api/users/999");
        perf.setHttpMethod("GET");
        perf.setControllerMethod("com.smartcampus.system.controller.UserController.getUser");
        perf.setExecutionTime(10);
        perf.setResponseTime(15);
        perf.setStatusCode(404);
        perf.setSuccess(false);
        perf.setErrorMessage("User not found: id=999");

        // When: 保存性能数据
        apiPerformanceService.save(perf);

        // Then: 验证错误记录
        List<ApiPerformance> logs = apiPerformanceService.findByUri("/api/users/999");
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getSuccess()).isFalse();
        assertThat(logs.get(0).getErrorMessage()).contains("User not found");
    }

    @Test
    @DisplayName("测试4: 应记录请求参数")
    void testApiCall_shouldRecordRequestParams() {
        // Given: 一个带参数的API调用
        ApiPerformance perf = new ApiPerformance();
        perf.setTraceId("TRACE-API-004");
        perf.setApiUri("/api/users/search");
        perf.setHttpMethod("POST");
        perf.setControllerMethod("com.smartcampus.system.controller.UserController.search");
        perf.setRequestParams("{\"username\": \"admin\", \"status\": 1}");
        perf.setExecutionTime(80);
        perf.setResponseTime(90);
        perf.setStatusCode(200);
        perf.setSuccess(true);

        // When: 保存性能数据
        apiPerformanceService.save(perf);

        // Then: 验证参数记录
        List<ApiPerformance> logs = apiPerformanceService.findByUri("/api/users/search");
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getRequestParams()).isNotNull();
        assertThat(logs.get(0).getRequestParams()).contains("admin");
    }

    @Test
    @DisplayName("测试5: 根据TraceId查询API性能数据")
    void testFindByTraceId_shouldReturnLogs() {
        // Given: 保存同一TraceId的多个API调用
        String traceId = "TRACE-API-005";

        ApiPerformance perf1 = new ApiPerformance();
        perf1.setTraceId(traceId);
        perf1.setApiUri("/api/users/1");
        perf1.setHttpMethod("GET");
        perf1.setExecutionTime(50);
        perf1.setResponseTime(60);
        perf1.setStatusCode(200);
        perf1.setSuccess(true);
        apiPerformanceService.save(perf1);

        ApiPerformance perf2 = new ApiPerformance();
        perf2.setTraceId(traceId);
        perf2.setApiUri("/api/users/1/roles");
        perf2.setHttpMethod("GET");
        perf2.setExecutionTime(30);
        perf2.setResponseTime(40);
        perf2.setStatusCode(200);
        perf2.setSuccess(true);
        apiPerformanceService.save(perf2);

        // When: 根据TraceId查询
        List<ApiPerformance> logs = apiPerformanceService.findByTraceId(traceId);

        // Then: 应返回2条记录
        assertThat(logs).hasSize(2);
        assertThat(logs).allMatch(log -> log.getTraceId().equals(traceId));
    }

    @Test
    @DisplayName("测试6: 统计API性能指标")
    void testApiPerformanceStatistics() {
        // Given: 保存多次同一API的调用
        String apiUri = "/api/users/list";

        for (int i = 1; i <= 10; i++) {
            ApiPerformance perf = new ApiPerformance();
            perf.setTraceId("TRACE-STAT-" + i);
            perf.setApiUri(apiUri);
            perf.setHttpMethod("GET");
            perf.setExecutionTime(50 + i * 10); // 60 ~ 150ms
            perf.setResponseTime(60 + i * 10);
            perf.setStatusCode(200);
            perf.setSuccess(true);
            apiPerformanceService.save(perf);
        }

        // When: 统计性能指标
        Integer avgTime = apiPerformanceService.getAverageExecutionTime(apiUri);
        Integer maxTime = apiPerformanceService.getMaxExecutionTime(apiUri);
        Integer minTime = apiPerformanceService.getMinExecutionTime(apiUri);

        // Then: 验证统计结果
        assertThat(avgTime).isGreaterThan(50);
        assertThat(maxTime).isGreaterThanOrEqualTo(avgTime);
        assertThat(minTime).isLessThanOrEqualTo(avgTime);
    }

    @Test
    @DisplayName("测试7: 查询最近的API性能数据")
    void testFindRecent_shouldReturnLatestLogs() {
        // Given: 保存多条API性能数据
        for (int i = 1; i <= 5; i++) {
            ApiPerformance perf = new ApiPerformance();
            perf.setTraceId("TRACE-RECENT-" + i);
            perf.setApiUri("/api/test/" + i);
            perf.setHttpMethod("GET");
            perf.setExecutionTime(50 + i * 10);
            perf.setResponseTime(60 + i * 10);
            perf.setStatusCode(200);
            perf.setSuccess(true);
            apiPerformanceService.save(perf);

            // 确保时间有差异
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // When: 查询最近3条
        List<ApiPerformance> logs = apiPerformanceService.findRecent(3);

        // Then: 应返回最新的3条记录（按时间倒序）
        assertThat(logs).hasSizeLessThanOrEqualTo(3);
    }

    @Test
    @DisplayName("测试8: 统计API错误率")
    void testApiErrorRate() {
        // Given: 保存成功和失败的API调用
        String apiUri = "/api/orders/create";

        // 7次成功
        for (int i = 1; i <= 7; i++) {
            ApiPerformance perf = new ApiPerformance();
            perf.setTraceId("TRACE-SUCCESS-" + i);
            perf.setApiUri(apiUri);
            perf.setHttpMethod("POST");
            perf.setExecutionTime(100);
            perf.setResponseTime(110);
            perf.setStatusCode(200);
            perf.setSuccess(true);
            apiPerformanceService.save(perf);
        }

        // 3次失败
        for (int i = 1; i <= 3; i++) {
            ApiPerformance perf = new ApiPerformance();
            perf.setTraceId("TRACE-FAIL-" + i);
            perf.setApiUri(apiUri);
            perf.setHttpMethod("POST");
            perf.setExecutionTime(50);
            perf.setResponseTime(60);
            perf.setStatusCode(500);
            perf.setSuccess(false);
            perf.setErrorMessage("Internal Server Error");
            apiPerformanceService.save(perf);
        }

        // When: 统计错误率
        Double errorRate = apiPerformanceService.getErrorRate(apiUri);

        // Then: 错误率应为30% (3/10)
        assertThat(errorRate).isCloseTo(0.3, within(0.01));
    }

    @Test
    @DisplayName("测试9: 性能数据应异步保存")
    void testApiPerformance_shouldSaveAsync() {
        // Given: 一个API性能数据
        ApiPerformance perf = new ApiPerformance();
        perf.setTraceId("TRACE-ASYNC-001");
        perf.setApiUri("/api/test/async");
        perf.setHttpMethod("GET");
        perf.setExecutionTime(100);
        perf.setResponseTime(110);
        perf.setStatusCode(200);
        perf.setSuccess(true);

        // When: 异步保存
        long startTime = System.currentTimeMillis();
        apiPerformanceService.saveAsync(perf);
        long endTime = System.currentTimeMillis();

        // Then: 异步操作应立即返回（< 50ms）
        assertThat(endTime - startTime).isLessThan(50);
    }

    @Test
    @DisplayName("测试10: 根据时间范围查询API性能数据")
    void testFindByTimeRange_shouldReturnLogs() {
        // Given: 保存多条不同时间的API性能数据
        for (int i = 1; i <= 5; i++) {
            ApiPerformance perf = new ApiPerformance();
            perf.setTraceId("TRACE-TIME-" + i);
            perf.setApiUri("/api/test/time");
            perf.setHttpMethod("GET");
            perf.setExecutionTime(100);
            perf.setResponseTime(110);
            perf.setStatusCode(200);
            perf.setSuccess(true);
            apiPerformanceService.save(perf);

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // When: 查询最近1小时的数据
        List<ApiPerformance> logs = apiPerformanceService.findByTimeRange(
                java.time.LocalDateTime.now().minusHours(1),
                java.time.LocalDateTime.now()
        );

        // Then: 应返回所有刚保存的记录
        assertThat(logs).hasSizeGreaterThanOrEqualTo(5);
    }
}
