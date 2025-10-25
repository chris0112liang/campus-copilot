package com.smartcampus.data.service;

import com.smartcampus.data.dto.DashboardDataDTO;
import com.smartcampus.data.entity.BiDashboard;
import com.smartcampus.data.mapper.BiDashboardMapper;
import com.smartcampus.data.service.impl.BiDashboardServiceImpl;
import com.smartcampus.edu.mapper.ScoreMapper;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import com.smartcampus.edu.mapper.TeacherEvaluationMapper;
import com.smartcampus.attendance.mapper.AttendanceMapper;
import com.smartcampus.finance.mapper.BudgetMapper;
import com.smartcampus.finance.mapper.PaymentRecordMapper;
import com.smartcampus.finance.mapper.StudentFeeMapper;
import com.smartcampus.system.mapper.UserMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * BI看板服务测试
 *
 * @author BaSui
 * @date 2025-10-17
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BI看板服务测试")
class BiDashboardServiceTest {

    private BiDashboardService biDashboardService;

    @Mock private BiDashboardMapper biDashboardMapper;
    @Mock private StudentProfileMapper studentProfileMapper;
    @Mock private ScoreMapper scoreMapper;
    @Mock private PaymentRecordMapper paymentRecordMapper;
    @Mock private StudentFeeMapper studentFeeMapper;
    @Mock private BudgetMapper budgetMapper;
    @Mock private UserMapper userMapper;
    @Mock private TeacherEvaluationMapper teacherEvaluationMapper;
    @Mock private AttendanceMapper attendanceMapper;

    @BeforeEach
    void setUp() {
        biDashboardService = new BiDashboardServiceImpl(
                biDashboardMapper,
                studentProfileMapper,
                scoreMapper,
                paymentRecordMapper,
                studentFeeMapper,
                budgetMapper,
                userMapper,
                teacherEvaluationMapper,
                attendanceMapper
        );
        // 默认返回空数据，确保服务能够在空数据下稳定运行
        lenient().when(studentProfileMapper.selectList(any())).thenReturn(Collections.emptyList());
        lenient().when(scoreMapper.selectList(any())).thenReturn(Collections.emptyList());
        lenient().when(paymentRecordMapper.selectList(any())).thenReturn(Collections.emptyList());
        lenient().when(studentFeeMapper.selectCount(any())).thenReturn(0L);
        lenient().when(budgetMapper.selectList(any())).thenReturn(Collections.emptyList());
        lenient().when(userMapper.selectList(any())).thenReturn(Collections.emptyList());
        lenient().when(teacherEvaluationMapper.selectList(any())).thenReturn(Collections.emptyList());
        lenient().when(attendanceMapper.selectCount(any())).thenReturn(0L);
        // 自定义看板：返回启用的定义，避免抛异常
        BiDashboard dashboard = new BiDashboard();
        dashboard.setDashboardCode("CUSTOM_DASHBOARD_001");
        dashboard.setDashboardName("自定义看板");
        dashboard.setDashboardType("CUSTOM");
        dashboard.setEnabled(true);
        lenient().when(biDashboardMapper.selectByCode(eq("CUSTOM_DASHBOARD_001"))).thenReturn(dashboard);
    }

    @Test
    @DisplayName("测试获取招生数据看板")
    void testGetEnrollmentDashboard() {
        // Given: 年份
        Integer year = 2025;

        // When: 获取招生看板数据
        DashboardDataDTO result = biDashboardService.getEnrollmentDashboard(year);

        // Then: 应返回招生数据
        assertNotNull(result);
        assertEquals("ENROLLMENT", result.getDashboardType());
        assertNotNull(result.getTotalData());
        assertNotNull(result.getStatisticsData());
        assertNotNull(result.getTrendData());
        assertNotNull(result.getTimestamp());

        // 验证总计数据包含关键指标
        Map<String, Object> totalData = result.getTotalData();
        assertTrue(totalData.containsKey("totalEnrollment"), "应包含总招生人数");
        assertTrue(totalData.containsKey("targetEnrollment"), "应包含招生目标");
        assertTrue(totalData.containsKey("enrollmentRate"), "应包含招生完成率");
    }

    @Test
    @DisplayName("测试获取教学质量看板")
    void testGetTeachingQualityDashboard() {
        // Given: 学期
        String semester = "2025-1";

        // When: 获取教学质量看板数据
        DashboardDataDTO result = biDashboardService.getTeachingQualityDashboard(semester);

        // Then: 应返回教学质量数据
        assertNotNull(result);
        assertEquals("TEACHING", result.getDashboardType());
        assertNotNull(result.getTotalData());
        assertNotNull(result.getStatisticsData());

        // 验证总计数据包含关键指标
        Map<String, Object> totalData = result.getTotalData();
        assertTrue(totalData.containsKey("averageAttendanceRate"), "应包含平均出勤率");
        assertTrue(totalData.containsKey("averageGpa"), "应包含平均GPA");
        assertTrue(totalData.containsKey("failRate"), "应包含挂科率");
        assertTrue(totalData.containsKey("evaluationScore"), "应包含评教分数");
    }

    @Test
    @DisplayName("测试获取就业数据看板")
    void testGetEmploymentDashboard() {
        // Given: 毕业年份
        Integer year = 2025;

        // When: 获取就业看板数据
        DashboardDataDTO result = biDashboardService.getEmploymentDashboard(year);

        // Then: 应返回就业数据
        assertNotNull(result);
        assertEquals("EMPLOYMENT", result.getDashboardType());
        assertNotNull(result.getTotalData());
        assertNotNull(result.getStatisticsData());

        // 验证总计数据包含关键指标
        Map<String, Object> totalData = result.getTotalData();
        assertTrue(totalData.containsKey("totalGraduates"), "应包含毕业生总数");
        assertTrue(totalData.containsKey("employedCount"), "应包含就业人数");
        assertTrue(totalData.containsKey("employmentRate"), "应包含就业率");
    }

    @Test
    @DisplayName("测试获取财务数据看板")
    void testGetFinanceDashboard() {
        // Given: 年份
        Integer year = 2025;

        // When: 获取财务看板数据
        DashboardDataDTO result = biDashboardService.getFinanceDashboard(year);

        // Then: 应返回财务数据
        assertNotNull(result);
        assertEquals("FINANCE", result.getDashboardType());
        assertNotNull(result.getTotalData());
        assertNotNull(result.getStatisticsData());

        // 验证总计数据包含关键指标
        Map<String, Object> totalData = result.getTotalData();
        assertTrue(totalData.containsKey("totalRevenue"), "应包含总收入");
        assertTrue(totalData.containsKey("totalExpense"), "应包含总支出");
        assertTrue(totalData.containsKey("paymentRate"), "应包含缴费率");
    }

    @Test
    @DisplayName("测试获取自定义看板数据")
    void testGetCustomDashboard() {
        // Given: 看板编码和参数
        String dashboardCode = "CUSTOM_DASHBOARD_001";
        Map<String, Object> params = new HashMap<>();
        params.put("year", 2025);
        params.put("semester", "2025-1");

        // When: 获取自定义看板数据
        DashboardDataDTO result = biDashboardService.getCustomDashboard(dashboardCode, params);

        // Then: 应返回看板数据
        assertNotNull(result);
        assertEquals(dashboardCode, result.getDashboardCode());
        assertNotNull(result.getTotalData());
        assertNotNull(result.getTimestamp());
    }

    @Test
    @DisplayName("测试刷新看板缓存")
    void testRefreshDashboardCache() {
        // Given: 看板编码
        String dashboardCode = "ENROLLMENT";

        // When & Then: 应成功刷新缓存，不抛出异常
        assertDoesNotThrow(() -> {
            biDashboardService.refreshDashboardCache(dashboardCode);
        });
    }

    @Test
    @DisplayName("测试空年份参数 - 应抛出异常")
    void testGetEnrollmentDashboard_NullYear() {
        // Given: 空年份
        Integer year = null;

        // When & Then: 应抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            biDashboardService.getEnrollmentDashboard(year);
        });
    }

    @Test
    @DisplayName("测试无效年份参数 - 应抛出异常")
    void testGetEnrollmentDashboard_InvalidYear() {
        // Given: 无效年份（如未来很远的年份）
        Integer year = 3000;

        // When & Then: 应抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            biDashboardService.getEnrollmentDashboard(year);
        });
    }

    @Test
    @DisplayName("测试空学期参数 - 应抛出异常")
    void testGetTeachingQualityDashboard_NullSemester() {
        // Given: 空学期
        String semester = null;

        // When & Then: 应抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            biDashboardService.getTeachingQualityDashboard(semester);
        });
    }
}
