package com.smartcampus.edu.service.impl;

import com.smartcampus.edu.dto.ClassroomEquipmentDTO;
import com.smartcampus.edu.entity.Classroom;
import com.smartcampus.edu.entity.ClassroomEquipment;
import com.smartcampus.edu.enums.EquipmentStatus;
import com.smartcampus.edu.enums.EquipmentType;
import com.smartcampus.edu.service.ClassroomResourceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 教室资源管理服务实现
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 6: 教室资源管理增强 - TDD实现
 */
@Slf4j
@Service
public class ClassroomResourceServiceImpl implements ClassroomResourceService {

    private static final int DEFAULT_WEEKLY_SLOTS = 40;

    private final AtomicLong idGenerator = new AtomicLong(1000);
    private final List<ClassroomEquipment> equipments = new ArrayList<>();
    private final Map<Long, List<OccupancyRecord>> occupancyRecords = new ConcurrentHashMap<>();
    private final Map<Long, Integer> classroomCapacityCache = new ConcurrentHashMap<>();
    private final Map<Long, List<CapacityHistory>> capacityHistories = new ConcurrentHashMap<>();
    private final Map<Long, Classroom> classroomStore = new ConcurrentHashMap<>();

    public ClassroomResourceServiceImpl() {
    }

    // ==================== 设备管理 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addEquipment(Long classroomId, ClassroomEquipmentDTO dto) {
        log.info("添加教室设备，教室ID: {}, 设备类型: {}", classroomId, dto.getType());
        
        ClassroomEquipment equipment = new ClassroomEquipment();
        equipment.setId(idGenerator.incrementAndGet());
        equipment.setClassroomId(classroomId);
        equipment.setType(dto.getType());
        equipment.setModel(dto.getModel());
        equipment.setQuantity(dto.getQuantity());
        equipment.setStatus(EquipmentStatus.NORMAL);
        equipment.setPurchaseDate(dto.getPurchaseDate());
        equipment.setCreateTime(LocalDateTime.now());
        equipment.setUpdateTime(LocalDateTime.now());
        
        equipments.add(equipment);
        
        log.info("设备添加成功，设备ID: {}", equipment.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEquipmentStatus(Long equipmentId, EquipmentStatus status) {
        log.info("更新设备状态，设备ID: {}, 新状态: {}", equipmentId, status);
        
        ClassroomEquipment equipment = findEquipmentById(equipmentId);
        equipment.setStatus(status);
        equipment.setUpdateTime(LocalDateTime.now());
        
        log.info("设备状态更新成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeEquipment(Long equipmentId) {
        log.info("删除设备，设备ID: {}", equipmentId);
        
        equipments.removeIf(e -> e.getId().equals(equipmentId));
        
        log.info("设备删除成功");
    }

    @Override
    public List<ClassroomEquipment> getEquipments(Long classroomId) {
        log.info("查询教室设备，教室ID: {}", classroomId);
        
        return equipments.stream()
            .filter(e -> e.getClassroomId().equals(classroomId))
            .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getEquipmentStatistics() {
        log.info("统计设备信息");
        
        Map<String, Object> statistics = new HashMap<>();
        
        // 按类型统计
        Map<EquipmentType, Long> byType = equipments.stream()
            .collect(Collectors.groupingBy(ClassroomEquipment::getType, Collectors.counting()));
        
        // 按状态统计
        Map<EquipmentStatus, Long> byStatus = equipments.stream()
            .collect(Collectors.groupingBy(ClassroomEquipment::getStatus, Collectors.counting()));
        
        statistics.put("totalCount", equipments.size());
        statistics.put("byType", byType);
        statistics.put("byStatus", byStatus);
        
        log.info("设备统计完成");
        return statistics;
    }

    // ==================== 容量管理 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustCapacity(Long classroomId, Integer newCapacity, String reason) {
        log.info("调整教室容量，教室ID: {}, 新容量: {}, 原因: {}", classroomId, newCapacity, reason);

        Classroom classroom = classroomStore.computeIfAbsent(classroomId, key -> null);

        Integer oldCapacity = classroom != null ? classroom.getCapacity() : null;

        if (classroom == null) {
            classroom = new Classroom();
            classroom.setId(classroomId);
            classroom.setCreateTime(LocalDateTime.now());
        }

        classroom.setCapacity(newCapacity);
        classroom.setUpdateTime(LocalDateTime.now());
        classroomCapacityCache.put(classroomId, newCapacity);

        CapacityHistory history = new CapacityHistory();
        history.oldCapacity = oldCapacity;
        history.newCapacity = newCapacity;
        history.reason = reason;
        history.changeTime = LocalDateTime.now();

        capacityHistories.computeIfAbsent(classroomId, key -> Collections.synchronizedList(new ArrayList<>())).add(history);

        classroomStore.put(classroomId, classroom);

        log.info("容量调整成功，旧容量: {}", oldCapacity);
    }

    @Override
    public List<Classroom> checkCapacityWarning(Integer minCapacity) {
        log.info("检查容量预警，最小容量: {}", minCapacity);

        return classroomStore.values().stream()
            .map(this::cloneClassroom)
            .filter(classroom -> classroom.getCapacity() != null && classroom.getCapacity() < minCapacity)
            .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getCapacityHistory(Long classroomId) {
        log.info("查询容量历史，教室ID: {}", classroomId);

        List<Map<String, Object>> history = capacityHistories.getOrDefault(classroomId, Collections.emptyList()).stream()
            .map(record -> {
                Map<String, Object> item = new HashMap<>();
                item.put("oldCapacity", record.oldCapacity);
                item.put("newCapacity", record.newCapacity);
                item.put("reason", record.reason);
                item.put("changeTime", record.changeTime);
                return item;
            })
            .collect(Collectors.toList());

        log.info("容量历史查询完成，记录数: {}", history.size());
        return history;
    }

    // ==================== 占用状态 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOccupancy(Long classroomId, LocalDateTime startTime, LocalDateTime endTime, boolean occupied) {
        log.info("更新占用状态，教室ID: {}, 开始时间: {}, 结束时间: {}, 占用: {}", 
            classroomId, startTime, endTime, occupied);
        
        // 检测冲突
        List<OccupancyRecord> records = occupancyRecords.getOrDefault(classroomId, new ArrayList<>());
        
        for (OccupancyRecord record : records) {
            if (isTimeOverlap(startTime, endTime, record.startTime, record.endTime)) {
                throw new IllegalStateException("该时段教室已被占用，存在冲突");
            }
        }
        
        // 添加占用记录
        if (occupied) {
            OccupancyRecord record = new OccupancyRecord();
            record.classroomId = classroomId;
            record.startTime = startTime;
            record.endTime = endTime;
            record.createTime = LocalDateTime.now();

            records.add(record);
            occupancyRecords.put(classroomId, records);
        }
        
        log.info("占用状态更新成功");
    }

    @Override
    public List<Classroom> findAvailableClassrooms(LocalDateTime startTime, LocalDateTime endTime) {
        log.info("查询空闲教室，开始时间: {}, 结束时间: {}", startTime, endTime);

        List<Classroom> result = new ArrayList<>();
        classroomStore.forEach((id, classroom) -> {
            if (isClassroomFree(id, startTime, endTime)) {
                Classroom clone = cloneClassroom(classroom);
                Integer cachedCapacity = classroomCapacityCache.get(id);
                if (cachedCapacity != null) {
                    clone.setCapacity(cachedCapacity);
                }
                result.add(clone);
            }
        });
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int autoReleaseExpiredOccupancy() {
        log.info("自动释放超时预约");
        
        LocalDateTime now = LocalDateTime.now();
        int releasedCount = 0;

        synchronized (occupancyRecords) {
            Iterator<Map.Entry<Long, List<OccupancyRecord>>> iterator = occupancyRecords.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<Long, List<OccupancyRecord>> entry = iterator.next();
                Long classroomId = entry.getKey();
                List<OccupancyRecord> records = entry.getValue();
                int sizeBefore = records.size();
                
                // 记录即将释放的占用信息（用于审计和调试）
                records.stream()
                    .filter(record -> record.endTime.isBefore(now))
                    .forEach(record -> log.debug("释放教室 {} 的过期占用，占用ID: {}, 创建时间: {}, 结束时间: {}", 
                        record.classroomId, classroomId, record.createTime, record.endTime));
                
                records.removeIf(record -> record.endTime.isBefore(now));
                releasedCount += sizeBefore - records.size();
                if (records.isEmpty()) {
                    iterator.remove();
                }
            }
        }

        log.info("释放{}个超时预约", releasedCount);
        return releasedCount;
    }

    // ==================== 使用率统计 ====================

    @Override
    public Map<String, Object> calculateUtilization(String semester) {
        log.info("计算使用率，学期: {}", semester);
        
        int totalClassrooms = Math.max(classroomStore.size(), occupancyRecords.size());
        if (totalClassrooms == 0) {
            return Map.of(
                "averageUtilization", 0.0,
                "totalClassrooms", 0,
                "utilizationRate", "0%"
            );
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime weekStart = now.minusDays(7);

        Map<Long, Long> usageCounts = occupancyRecords.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream()
                    .filter(record -> !record.endTime.isBefore(weekStart))
                    .count()
            ));

        long totalUsage = usageCounts.values().stream().mapToLong(Long::longValue).sum();
        double averageUtilization = totalClassrooms == 0 ? 0 : (double) totalUsage / (totalClassrooms * DEFAULT_WEEKLY_SLOTS);
        String utilizationRate = String.format(Locale.ROOT, "%d%%", Math.round(averageUtilization * 100));

        Map<String, Object> utilization = new HashMap<>();
        utilization.put("averageUtilization", averageUtilization);
        utilization.put("totalClassrooms", totalClassrooms);
        utilization.put("utilizationRate", utilizationRate);

        log.info("使用率计算完成");
        return utilization;
    }

    @Override
    public List<Map<String, Object>> analyzePeakHours(String semester) {
        log.info("分析峰值时段，学期: {}", semester);

        Map<String, Long> slotCount = new HashMap<>();
        occupancyRecords.values().forEach(records ->
            records.forEach(record -> {
                String key = record.startTime.withMinute(0) + "~" + record.endTime.withMinute(0);
                slotCount.merge(key, 1L, Long::sum);
            })
        );

        return slotCount.entrySet().stream()
            .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
            .map(entry -> {
                Map<String, Object> map = new HashMap<>();
                map.put("timeRange", entry.getKey());
                map.put("count", entry.getValue());
                return map;
            })
            .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getEquipmentUtilization(String semester) {
        log.info("统计设备使用情况，学期: {}", semester);

        Map<EquipmentType, Long> equipmentClassroomCounts = equipments.stream()
            .collect(Collectors.groupingBy(ClassroomEquipment::getType,
                Collectors.mapping(ClassroomEquipment::getClassroomId, Collectors.toSet())))
            .entrySet().stream()
            .collect(Collectors.toMap(Map.Entry::getKey, entry -> (long) entry.getValue().size()));

        Map<EquipmentType, Long> activeClassrooms = new EnumMap<>(EquipmentType.class);
        occupancyRecords.forEach((classroomId, records) -> {
            if (!records.isEmpty()) {
                equipments.stream()
                    .filter(equipment -> equipment.getClassroomId().equals(classroomId))
                    .map(ClassroomEquipment::getType)
                    .distinct()
                    .forEach(type -> activeClassrooms.merge(type, 1L, Long::sum));
            }
        });

        Map<String, Object> utilization = new HashMap<>();
        equipmentClassroomCounts.forEach((type, classroomCount) -> {
            long busy = activeClassrooms.getOrDefault(type, 0L);
            double rate = classroomCount == 0 ? 0.0 : (double) busy / classroomCount;
            utilization.put(type.name(), rate);
        });

        log.info("设备使用统计完成");
        return utilization;
    }

    @Override
    public List<Classroom> recommendClassrooms(Integer requiredCapacity, List<EquipmentType> requiredEquipments) {
        log.info("推荐教室，要求容量: {}, 要求设备: {}", requiredCapacity, requiredEquipments);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = now.plusHours(2);

        List<Classroom> recommended = new ArrayList<>();
        classroomStore.forEach((id, classroom) -> {
            Integer capacity = classroomCapacityCache.getOrDefault(id, classroom.getCapacity());
            if (capacity != null
                && capacity >= requiredCapacity
                && hasRequiredEquipment(id, requiredEquipments)
                && isClassroomFree(id, now, end)) {
                Classroom clone = cloneClassroom(classroom);
                clone.setCapacity(capacity);
                recommended.add(clone);
            }
        });
        return recommended;
    }

    // ==================== 辅助方法 ====================

    private ClassroomEquipment findEquipmentById(Long equipmentId) {
        return equipments.stream()
            .filter(e -> e.getId().equals(equipmentId))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("设备不存在，ID: " + equipmentId));
    }

    private boolean isTimeOverlap(LocalDateTime start1, LocalDateTime end1, 
                                   LocalDateTime start2, LocalDateTime end2) {
        if (start1 == null || end1 == null || start2 == null || end2 == null) {
            return false;
        }
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    private boolean hasRequiredEquipment(Long classroomId, List<EquipmentType> requiredTypes) {
        if (requiredTypes == null || requiredTypes.isEmpty()) {
            return true;
        }
        Set<EquipmentType> existing = equipments.stream()
            .filter(equipment -> equipment.getClassroomId().equals(classroomId))
            .map(ClassroomEquipment::getType)
            .collect(Collectors.toSet());
        return existing.containsAll(requiredTypes);
    }

    private boolean isClassroomFree(Long classroomId, LocalDateTime start, LocalDateTime end) {
        List<OccupancyRecord> records = occupancyRecords.getOrDefault(classroomId, Collections.emptyList());
        return records.stream().noneMatch(record -> isTimeOverlap(start, end, record.startTime, record.endTime));
    }

    private Classroom cloneClassroom(Classroom classroom) {
        Classroom clone = new Classroom();
        clone.setId(classroom.getId());
        clone.setName(classroom.getName());
        clone.setBuilding(classroom.getBuilding());
        clone.setFloor(classroom.getFloor());
        clone.setCapacity(classroom.getCapacity());
        clone.setType(classroom.getType());
        clone.setFacilities(classroom.getFacilities());
        clone.setStatus(classroom.getStatus());
        clone.setAvailableTime(classroom.getAvailableTime());
        clone.setUnavailablePeriods(classroom.getUnavailablePeriods());
        clone.setPriority(classroom.getPriority());
        clone.setUsageRate(classroom.getUsageRate());
        clone.setRemark(classroom.getRemark());
        clone.setCreateTime(classroom.getCreateTime());
        clone.setUpdateTime(classroom.getUpdateTime());
        clone.setDeleted(classroom.getDeleted());
        return clone;
    }

    // 占用记录内部类
    private static class OccupancyRecord {
        Long classroomId;
        LocalDateTime startTime;
        LocalDateTime endTime;
        LocalDateTime createTime;
    }

    private static class CapacityHistory {
        Integer oldCapacity;
        Integer newCapacity;
        String reason;
        LocalDateTime changeTime;
    }
}
