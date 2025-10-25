package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.dorm.dto.AccessLogDTO;
import com.smartcampus.dorm.entity.DormAccessLog;
import com.smartcampus.dorm.mapper.DormAccessLogMapper;
import com.smartcampus.dorm.service.DormAccessLogService;
import com.smartcampus.dorm.vo.DormAccessLogVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 宿舍门禁记录业务逻辑实现
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 实现宿舍门禁记录管理的完整业务逻辑,包括门禁记录查询、统计分析等
 */
@Service
public class DormAccessLogServiceImpl extends ServiceImpl<DormAccessLogMapper, DormAccessLog> implements DormAccessLogService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(AccessLogDTO dto) {
        DormAccessLog log = new DormAccessLog();
        BeanUtils.copyProperties(dto, log);

        // 生成门禁记录ID
        if (log.getAccessId() == null || log.getAccessId().isEmpty()) {
            log.setAccessId("ACCESS_" + System.currentTimeMillis());
        }

        baseMapper.insert(log);
        return log.getId();
    }

    @Override
    public Page<DormAccessLogVO> page(Long current, Long size, Long userId, Long buildingId,
                                       Integer accessType, Integer accessResult,
                                       LocalDateTime startTime, LocalDateTime endTime) {
        Page<DormAccessLog> page = new Page<>(current, size);
        LambdaQueryWrapper<DormAccessLog> wrapper = new LambdaQueryWrapper<>();

        if (userId != null) {
            wrapper.eq(DormAccessLog::getUserId, userId);
        }
        if (buildingId != null) {
            wrapper.eq(DormAccessLog::getBuildingId, buildingId);
        }
        if (accessType != null) {
            wrapper.eq(DormAccessLog::getAccessType, accessType);
        }
        if (accessResult != null) {
            wrapper.eq(DormAccessLog::getAccessResult, accessResult);
        }
        if (startTime != null) {
            wrapper.ge(DormAccessLog::getAccessTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(DormAccessLog::getAccessTime, endTime);
        }

        wrapper.orderByDesc(DormAccessLog::getAccessTime);
        baseMapper.selectPage(page, wrapper);

        Page<DormAccessLogVO> voPage = new Page<>(current, size, page.getTotal());
        List<DormAccessLogVO> voList = page.getRecords().stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public List<DormAccessLogVO> getTodayAccessLogs(Long userId) {
        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        List<DormAccessLog> logs = baseMapper.selectList(
            new LambdaQueryWrapper<DormAccessLog>()
                .eq(DormAccessLog::getUserId, userId)
                .between(DormAccessLog::getAccessTime, startOfDay, endOfDay)
                .orderByDesc(DormAccessLog::getAccessTime)
        );

        return logs.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    @Override
    public Map<String, Long> countTodayAccess(Long buildingId) {
        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        // 统计进入人数
        Long enterCount = baseMapper.selectCount(
            new LambdaQueryWrapper<DormAccessLog>()
                .eq(DormAccessLog::getBuildingId, buildingId)
                .eq(DormAccessLog::getAccessType, 1) // 进入
                .eq(DormAccessLog::getAccessResult, 1) // 成功
                .between(DormAccessLog::getAccessTime, startOfDay, endOfDay)
        );

        // 统计离开人数
        Long leaveCount = baseMapper.selectCount(
            new LambdaQueryWrapper<DormAccessLog>()
                .eq(DormAccessLog::getBuildingId, buildingId)
                .eq(DormAccessLog::getAccessType, 2) // 离开
                .eq(DormAccessLog::getAccessResult, 1) // 成功
                .between(DormAccessLog::getAccessTime, startOfDay, endOfDay)
        );

        Map<String, Long> result = new HashMap<>();
        result.put("enterCount", enterCount);
        result.put("leaveCount", leaveCount);
        result.put("currentCount", enterCount - leaveCount); // 当前在宿舍人数
        return result;
    }

    /**
     * 将门禁记录实体转换为VO对象
     */
    private DormAccessLogVO convertToVO(DormAccessLog log) {
        DormAccessLogVO vo = new DormAccessLogVO();
        BeanUtils.copyProperties(log, vo);
        return vo;
    }
}
