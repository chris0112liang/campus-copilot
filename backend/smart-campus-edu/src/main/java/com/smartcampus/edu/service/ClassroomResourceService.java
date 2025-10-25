package com.smartcampus.edu.service;

import com.smartcampus.edu.dto.ClassroomEquipmentDTO;
import com.smartcampus.edu.entity.Classroom;
import com.smartcampus.edu.entity.ClassroomEquipment;
import com.smartcampus.edu.enums.EquipmentStatus;
import com.smartcampus.edu.enums.EquipmentType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 教室资源管理服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 6: 教室资源管理增强
 */
public interface ClassroomResourceService {
    
    // ==================== 设备管理 ====================
    
    /**
     * 添加教室设备
     */
    void addEquipment(Long classroomId, ClassroomEquipmentDTO dto);
    
    /**
     * 更新设备状态
     */
    void updateEquipmentStatus(Long equipmentId, EquipmentStatus status);
    
    /**
     * 移除设备
     */
    void removeEquipment(Long equipmentId);
    
    /**
     * 查询教室设备
     */
    List<ClassroomEquipment> getEquipments(Long classroomId);
    
    /**
     * 设备统计
     */
    Map<String, Object> getEquipmentStatistics();
    
    // ==================== 容量管理 ====================
    
    /**
     * 调整教室容量
     */
    void adjustCapacity(Long classroomId, Integer newCapacity, String reason);
    
    /**
     * 容量预警
     */
    List<Classroom> checkCapacityWarning(Integer minCapacity);
    
    /**
     * 容量历史
     */
    List<Map<String, Object>> getCapacityHistory(Long classroomId);
    
    // ==================== 占用状态 ====================
    
    /**
     * 更新占用状态
     */
    void updateOccupancy(Long classroomId, LocalDateTime startTime, LocalDateTime endTime, boolean occupied);
    
    /**
     * 查询空闲教室
     */
    List<Classroom> findAvailableClassrooms(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 自动释放超时预约
     */
    int autoReleaseExpiredOccupancy();
    
    // ==================== 使用率统计 ====================
    
    /**
     * 计算使用率
     */
    Map<String, Object> calculateUtilization(String semester);
    
    /**
     * 峰值时段分析
     */
    List<Map<String, Object>> analyzePeakHours(String semester);
    
    /**
     * 设备使用统计
     */
    Map<String, Object> getEquipmentUtilization(String semester);
    
    /**
     * 智能推荐教室
     */
    List<Classroom> recommendClassrooms(Integer requiredCapacity, List<EquipmentType> requiredEquipments);
}
