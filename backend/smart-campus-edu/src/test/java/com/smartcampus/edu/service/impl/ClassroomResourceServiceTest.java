package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.edu.dto.ClassroomEquipmentDTO;
import com.smartcampus.edu.entity.Classroom;
import com.smartcampus.edu.entity.ClassroomEquipment;
import com.smartcampus.edu.enums.EquipmentStatus;
import com.smartcampus.edu.enums.EquipmentType;
import com.smartcampus.edu.service.ClassroomResourceService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 教室资源管理服务测试
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 6: 教室资源管理增强 - TDD测试
 */
@Slf4j
@DisplayName("Phase 6: 教室资源管理增强测试")
class ClassroomResourceServiceTest extends BaseTest {

    private ClassroomResourceService resourceService;

    //测试数据
    private Long classroomId;
    private String semester;
    // 使用固定时间作为基准，避免时间动态变化导致测试不稳定
    // 注意：必须设置分秒为00，因为业务代码会把时间"向下取整"到整点
    private static final LocalDateTime BASE_TIME = LocalDateTime.of(2025, 10, 24, 0, 0, 0);

    @BeforeEach
    public void setUp() {
        super.setUp();
        log.info("===== 初始化测试环境 =====");
        
        // 初始化服务
        resourceService = new ClassroomResourceServiceImpl();
        
        // 初始化测试数据
        classroomId = 101L;
        semester = "2024-2025-1";
        
        log.info("测试数据初始化完成");
    }

    // ==================== 设备管理（5个测试） ====================

    @Test
    @DisplayName("01. 添加教室设备 - 新增设备信息")
    void testAddEquipment_Success() {
        log.info("测试：添加教室设备");
        
        // 准备数据
        ClassroomEquipmentDTO dto = new ClassroomEquipmentDTO();
        dto.setType(EquipmentType.PROJECTOR);
        dto.setModel("Epson CB-X05");
        dto.setQuantity(1);
        dto.setPurchaseDate(LocalDate.now().minusYears(1));
        
        // 执行
        assertDoesNotThrow(() -> {
            resourceService.addEquipment(classroomId, dto);
        });
        
        log.info("设备添加成功");
    }

    @Test
    @DisplayName("02. 更新设备状态 - 修改设备状态")
    void testUpdateEquipmentStatus_Success() {
        log.info("测试：更新设备状态");
        
        // 先添加设备
        ClassroomEquipmentDTO dto = new ClassroomEquipmentDTO();
        dto.setType(EquipmentType.COMPUTER);
        dto.setModel("Dell OptiPlex");
        dto.setQuantity(2);
        
        resourceService.addEquipment(classroomId, dto);
        
        // 更新状态
        Long equipmentId = 1001L;
        assertDoesNotThrow(() -> {
            resourceService.updateEquipmentStatus(equipmentId, EquipmentStatus.MAINTENANCE);
        });
        
        log.info("设备状态更新成功");
    }

    @Test
    @DisplayName("03. 删除设备 - 移除设备")
    void testRemoveEquipment_Success() {
        log.info("测试：删除设备");
        
        Long equipmentId = 1002L;
        
        assertDoesNotThrow(() -> {
            resourceService.removeEquipment(equipmentId);
        });
        
        log.info("设备删除成功");
    }

    @Test
    @DisplayName("04. 查询教室设备 - 按教室查询")
    void testGetEquipments_Success() {
        log.info("测试：查询教室设备");
        
        // 查询设备
        List<ClassroomEquipment> equipments = resourceService.getEquipments(classroomId);
        
        // 验证
        assertNotNull(equipments, "设备列表不能为null");
        
        log.info("查询到{}个设备", equipments.size());
    }

    @Test
    @DisplayName("05. 设备统计 - 各类设备数量")
    void testEquipmentStatistics() {
        log.info("测试：设备统计");
        
        // 获取统计信息
        Map<String, Object> statistics = resourceService.getEquipmentStatistics();
        
        // 验证
        assertNotNull(statistics, "统计结果不能为null");
        
        log.info("设备统计完成：{}", statistics);
    }

    // ==================== 容量管理（3个测试） ====================

    @Test
    @DisplayName("06. 调整教室容量 - 动态修改容量")
    void testAdjustCapacity_Success() {
        log.info("测试：调整教室容量");

        Integer firstCapacity = 40;
        Integer secondCapacity = 60;

        resourceService.adjustCapacity(classroomId, firstCapacity, "初始容量");
        resourceService.adjustCapacity(classroomId, secondCapacity, "扩容");

        List<Map<String, Object>> history = resourceService.getCapacityHistory(classroomId);

        assertEquals(2, history.size(), "应该记录两条容量变更历史");
        assertEquals(firstCapacity, history.get(0).get("newCapacity"));
        assertNull(history.get(0).get("oldCapacity"));
        assertEquals(secondCapacity, history.get(1).get("newCapacity"));
        assertEquals(firstCapacity, history.get(1).get("oldCapacity"));

        log.info("容量调整成功");
    }

    @Test
    @DisplayName("07. 容量预警 - 容量不足预警")
    void testCapacityWarning() {
        log.info("测试：容量预警");
        
        resourceService.adjustCapacity(201L, 25, "初始化容量不足");
        resourceService.adjustCapacity(202L, 80, "初始化容量充足");

        List<Classroom> classrooms = resourceService.checkCapacityWarning(40);

        assertEquals(1, classrooms.size(), "应只有一个教室触发容量预警");
        assertEquals(25, classrooms.get(0).getCapacity());
        assertEquals(201L, classrooms.get(0).getId());

        log.info("容量预警：{}个教室容量不足", classrooms.size());
    }

    @Test
    @DisplayName("08. 容量历史 - 容量变更记录")
    void testCapacityHistory() {
        log.info("测试：容量历史");
        
        resourceService.adjustCapacity(classroomId, 40, "初始化容量");
        resourceService.adjustCapacity(classroomId, 45, "微调容量");
        resourceService.adjustCapacity(classroomId, 55, "扩容");

        List<Map<String, Object>> history = resourceService.getCapacityHistory(classroomId);

        assertEquals(3, history.size(), "应返回全部历史记录");
        assertEquals("扩容", history.get(2).get("reason"));
        assertEquals(45, history.get(2).get("oldCapacity"));
        assertTrue(history.get(2).containsKey("changeTime"), "历史记录应包含变更时间");
        
        log.info("查询到{}条容量变更记录", history.size());
    }

    // ==================== 占用状态（4个测试） ====================

    @Test
    @DisplayName("09. 更新占用状态 - 实时更新")
    void testUpdateOccupancy_Success() {
        log.info("测试：更新占用状态");
        
        LocalDateTime startTime = LocalDateTime.now().withHour(10).withMinute(0);
        LocalDateTime endTime = LocalDateTime.now().withHour(11).withMinute(40);
        
        assertDoesNotThrow(() -> {
            resourceService.updateOccupancy(classroomId, startTime, endTime, true);
        });
        
        log.info("占用状态更新成功");
    }

    @Test
    @DisplayName("10. 查询空闲教室 - 按时段查询")
    void testFindAvailableClassrooms() {
        log.info("测试：查询空闲教室");
        
        resourceService.adjustCapacity(301L, 60, "教室A容量");
        resourceService.adjustCapacity(302L, 45, "教室B容量");

        LocalDateTime startTime = BASE_TIME.plusDays(1).withHour(14).withMinute(0);
        LocalDateTime endTime = BASE_TIME.plusDays(1).withHour(15).withMinute(40);

        resourceService.updateOccupancy(301L, startTime, endTime, true);

        List<Classroom> available = resourceService.findAvailableClassrooms(startTime, endTime);

        assertEquals(1, available.size(), "应只返回未占用的教室");
        assertEquals(302L, available.get(0).getId());
        
        log.info("找到{}个空闲教室", available.size());
    }

    @Test
    @DisplayName("11. 占用冲突检测 - 时段冲突")
    void testOccupancyConflict() {
        log.info("测试：占用冲突检测");
        
        LocalDateTime startTime = LocalDateTime.now().withHour(10).withMinute(0);
        LocalDateTime endTime = LocalDateTime.now().withHour(11).withMinute(40);
        
        // 先占用
        resourceService.updateOccupancy(classroomId, startTime, endTime, true);
        
        // 再次尝试占用相同时间段
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            resourceService.updateOccupancy(classroomId, startTime, endTime, true);
        });
        
        assertTrue(exception.getMessage().contains("冲突") || 
                   exception.getMessage().contains("占用"));
        
        log.info("冲突检测正确");
    }

    @Test
    @DisplayName("12. 自动释放 - 超时预约释放")
    void testAutoRelease() {
        log.info("测试：自动释放超时预约");
        
        resourceService.updateOccupancy(classroomId, BASE_TIME.minusHours(3), BASE_TIME.minusHours(1), true);
        resourceService.updateOccupancy(888L, BASE_TIME.plusWeeks(1).plusHours(1), BASE_TIME.plusWeeks(1).plusHours(2), true);

        int releasedCount = resourceService.autoReleaseExpiredOccupancy();

        assertEquals(1, releasedCount, "应该释放一个过期占用");
        
        log.info("自动释放{}个超时预约", releasedCount);
    }

    // ==================== 使用率统计（4个测试） ====================

    @Test
    @DisplayName("13. 教室使用率 - 按学期统计")
    void testCalculateUtilization() {
        log.info("测试：教室使用率统计");
        
        resourceService.adjustCapacity(401L, 50, "教室1容量");
        resourceService.adjustCapacity(402L, 55, "教室2容量");

        for (int i = 0; i < 5; i++) {
            LocalDateTime start = BASE_TIME.plusWeeks(1).plusDays(i).withHour(9);
            resourceService.updateOccupancy(401L, start, start.plusHours(2), true);
        }

        for (int i = 0; i < 3; i++) {
            LocalDateTime start = BASE_TIME.plusWeeks(1).plusDays(i).withHour(13);
            resourceService.updateOccupancy(402L, start, start.plusHours(2), true);
        }

        Map<String, Object> utilization = resourceService.calculateUtilization(semester);

        assertEquals(2, utilization.get("totalClassrooms"));
        assertEquals("10%", utilization.get("utilizationRate"));
        assertEquals(0.1, (Double) utilization.get("averageUtilization"), 0.0001);
        
        log.info("使用率统计完成：{}", utilization);
    }

    @Test
    @DisplayName("14. 峰值时段分析 - 高峰时段")
    void testAnalyzePeakHours() {
        log.info("测试：峰值时段分析");

        resourceService.adjustCapacity(501L, 45, "教室1容量");
        resourceService.adjustCapacity(502L, 45, "教室2容量");

        LocalDateTime morningStart = BASE_TIME.withHour(9);
        LocalDateTime afternoonStart = BASE_TIME.withHour(14);

        resourceService.updateOccupancy(501L, morningStart, morningStart.plusHours(2), true);
        resourceService.updateOccupancy(502L, morningStart, morningStart.plusHours(2), true);
        resourceService.updateOccupancy(501L, afternoonStart, afternoonStart.plusHours(2), true);

        List<Map<String, Object>> peakHours = resourceService.analyzePeakHours(semester);

        assertFalse(peakHours.isEmpty(), "峰值时段不应为空");

        peakHours.sort(Comparator.comparingLong(m -> -((Number) m.get("count")).longValue()));

        // 验证最高峰时段（早上9-11点，2个教室）
        String expectedTimeRange = morningStart + "~" + morningStart.plusHours(2);
        assertEquals(expectedTimeRange, peakHours.get(0).get("timeRange"));
        assertEquals(2L, peakHours.get(0).get("count"));

        log.info("分析到{}个峰值时段", peakHours.size());
    }

    @Test
    @DisplayName("15. 设备使用统计 - 设备利用率")
    void testEquipmentUtilization() {
        log.info("测试：设备使用统计");

        resourceService.adjustCapacity(601L, 40, "教室1容量");
        resourceService.adjustCapacity(602L, 40, "教室2容量");

        ClassroomEquipmentDTO projector = new ClassroomEquipmentDTO();
        projector.setType(EquipmentType.PROJECTOR);
        projector.setModel("Epson");
        projector.setQuantity(1);
        resourceService.addEquipment(601L, projector);

        ClassroomEquipmentDTO projector2 = new ClassroomEquipmentDTO();
        projector2.setType(EquipmentType.PROJECTOR);
        projector2.setModel("BenQ");
        projector2.setQuantity(1);
        resourceService.addEquipment(602L, projector2);

        ClassroomEquipmentDTO computer = new ClassroomEquipmentDTO();
        computer.setType(EquipmentType.COMPUTER);
        computer.setModel("Dell");
        computer.setQuantity(10);
        resourceService.addEquipment(601L, computer);

        LocalDateTime usageTime = BASE_TIME.plusWeeks(1).plusDays(1).withHour(10);
        resourceService.updateOccupancy(601L, usageTime, usageTime.plusHours(2), true);

        Map<String, Object> utilization = resourceService.getEquipmentUtilization(semester);

        // 2个教室有投影仪（601,602），只有601有使用记录，PROJECTOR利用率=1/2=0.5
        // 1个教室有电脑（601），且601有使用记录，COMPUTER利用率=1/1=1.0
        assertEquals(0.5, (Double) utilization.get("PROJECTOR"), 0.0001);
        assertEquals(1.0, (Double) utilization.get("COMPUTER"), 0.0001);

        log.info("设备使用统计完成：{}", utilization);
    }

    @Test
    @DisplayName("16. 教室推荐 - 智能推荐算法")
    void testRecommendClassrooms() {
        log.info("测试：教室智能推荐");

        resourceService.adjustCapacity(701L, 35, "普通教室");
        resourceService.adjustCapacity(702L, 60, "多功能教室");

        ClassroomEquipmentDTO projector = new ClassroomEquipmentDTO();
        projector.setType(EquipmentType.PROJECTOR);
        projector.setModel("Epson");
        projector.setQuantity(1);
        resourceService.addEquipment(701L, projector);

        ClassroomEquipmentDTO projector2 = new ClassroomEquipmentDTO();
        projector2.setType(EquipmentType.PROJECTOR);
        projector2.setModel("Sony");
        projector2.setQuantity(1);
        resourceService.addEquipment(702L, projector2);

        ClassroomEquipmentDTO sound = new ClassroomEquipmentDTO();
        sound.setType(EquipmentType.SOUND_SYSTEM);
        sound.setModel("Yamaha");
        sound.setQuantity(1);
        resourceService.addEquipment(702L, sound);

        LocalDateTime occupyNow = BASE_TIME.withHour(10);
        resourceService.updateOccupancy(701L, occupyNow, occupyNow.plusHours(2), true);

        List<Classroom> recommended = resourceService.recommendClassrooms(
            40, List.of(EquipmentType.PROJECTOR, EquipmentType.SOUND_SYSTEM));

        assertEquals(1, recommended.size(), "应只推荐满足条件的教室");
        assertEquals(702L, recommended.get(0).getId());

        log.info("推荐{}个合适的教室", recommended.size());
    }
}
