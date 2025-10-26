package com.smartcampus.card.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.card.dto.AccessAuthDTO;
import com.smartcampus.card.dto.AccessQueryDTO;
import com.smartcampus.card.dto.AccessVerifyDTO;
import com.smartcampus.card.entity.AccessPoint;
import com.smartcampus.card.entity.AccessRecord;
import com.smartcampus.card.entity.Card;
import com.smartcampus.card.mapper.AccessPointMapper;
import com.smartcampus.card.mapper.AccessRecordMapper;
import com.smartcampus.card.mapper.CardMapper;
import com.smartcampus.card.service.AccessControlService;
import com.smartcampus.card.vo.AccessRecordVO;
import com.smartcampus.card.vo.AccessStatisticsVO;
import com.smartcampus.card.vo.AccessVerifyResultVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 门禁控制服务实现
 *
 * @author BaSui
 * @date 2025-10-14
 * @description 门禁验证、记录查询、权限管理等功能实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccessControlServiceImpl extends ServiceImpl<AccessRecordMapper, AccessRecord> implements AccessControlService {

    private final CardMapper cardMapper;
    private final AccessPointMapper accessPointMapper;
    
    private static final String DIRECTION_ENTRY = "ENTRY";
    private static final String DIRECTION_EXIT = "EXIT";

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public AccessVerifyResultVO verify(AccessVerifyDTO verifyDTO) {
        log.debug("Verifying access for card: {}", verifyDTO.getCardNumber());
        
        AccessVerifyResultVO result = new AccessVerifyResultVO();
        result.setCardNumber(verifyDTO.getCardNumber());
        result.setVerifyTime(LocalDateTime.now());
        
        // 1. Check card validity
        Card card = cardMapper.selectOne(new LambdaQueryWrapper<Card>()
                .eq(Card::getCardNumber, verifyDTO.getCardNumber()));
        AccessPoint accessPoint = accessPointMapper.selectById(verifyDTO.getAccessPointId());
        
        if (card == null) {
            result.setSuccess(false);
            result.setMessage("Invalid card");
            result.setResultCode("CARD_NOT_FOUND");
            return result;
        }
        
        if (!"NORMAL".equals(card.getStatus())) {
            result.setSuccess(false);
            result.setMessage("Card is " + card.getStatus().toLowerCase());
            result.setResultCode("CARD_DISABLED");
            recordAccess(verifyDTO, card, accessPoint, "DENIED", "Card status: " + card.getStatus());
            return result;
        }
        
        // 2. Check blacklist
        if (isInBlacklist(verifyDTO.getCardNumber())) {
            result.setSuccess(false);
            result.setMessage("Card is blacklisted");
            result.setResultCode("BLACKLISTED");
            recordAccess(verifyDTO, card, accessPoint, "DENIED", "Blacklisted");
            return result;
        }
        
        // 3. Check permissions
        if (!checkPermission(card.getId(), verifyDTO.getAccessPointId())) {
            result.setSuccess(false);
            result.setMessage("No permission for this access point");
            result.setResultCode("NO_PERMISSION");
            recordAccess(verifyDTO, card, accessPoint, "DENIED", "No permission");
            return result;
        }
        
        // 4. Check time restrictions
        if (!isAccessTimeAllowed(verifyDTO.getAccessPointId(), LocalDateTime.now(), true)) {
            result.setSuccess(false);
            result.setMessage("Outside allowed time");
            result.setResultCode("TIME_RESTRICTED");
            recordAccess(verifyDTO, card, accessPoint, "DENIED", "Time restriction");
            return result;
        }
        
        // 5. Check whitelist (bypass other checks)
        boolean isWhitelisted = isInWhitelist(verifyDTO.getCardNumber());
        if (isWhitelisted) {
            result.setWarning("Whitelist access");
        }
        
        // Success - record access
        result.setSuccess(true);
        result.setMessage("Access granted");
        result.setResultCode("SUCCESS");
        result.setResult("PASS");
        result.setUserName(card.getHolderName());
        if (accessPoint != null) {
            result.setAccessPointName(accessPoint.getName());
        }
        
        recordAccess(verifyDTO, card, accessPoint, "SUCCESS", null);
        
        return result;
    }
    
    private boolean isInBlacklist(String cardNo) {
        if (redisTemplate == null) return false;
        SetOperations<String, Object> setOps = redisTemplate.opsForSet();
        return Boolean.TRUE.equals(setOps.isMember("access:blacklist", cardNo));
    }
    
    private boolean isInWhitelist(String cardNo) {
        if (redisTemplate == null) return false;
        SetOperations<String, Object> setOps = redisTemplate.opsForSet();
        return Boolean.TRUE.equals(setOps.isMember("access:whitelist", cardNo));
    }
    
    private void recordAccess(AccessVerifyDTO verifyDTO, Card card,
                              AccessPoint accessPoint, String result, String reason) {
        AccessRecord record = new AccessRecord();
        // 显式生成ID，便于单测使用Mock Mapper时仍能获取到ID
        record.setId(com.baomidou.mybatisplus.core.toolkit.IdWorker.getId());
        record.setCardNo(verifyDTO.getCardNumber());
        record.setAccessPointId(verifyDTO.getAccessPointId());
        if (accessPoint != null) {
            record.setAccessPointName(accessPoint.getName());
            record.setAccessType(accessPoint.getType());
        }
        if (card != null) {
            record.setCardId(card.getId());
            record.setUserId(card.getUserId());
            record.setUserName(card.getHolderName());
        }
        record.setDeviceNo(verifyDTO.getDeviceNo());
        record.setAccessTime(LocalDateTime.now());
        record.setDirection(normalizeDirection(verifyDTO.getAccessType()));
        record.setAccessResult(result);
        record.setDenyReason(reason);
        record.setRemark(reason);
        record.setStatus("SUCCESS".equals(result) ? 1 : 2);
        record.setDeleted(0);
        save(record);
    }

    @Override
    @Transactional
    public Long recordEntry(String cardNo, Long accessPointId, String deviceNo) {
        AccessRecord record = new AccessRecord();
        record.setId(com.baomidou.mybatisplus.core.toolkit.IdWorker.getId());
        record.setCardNo(cardNo);
        record.setAccessPointId(accessPointId);
        record.setDeviceNo(deviceNo);
        record.setAccessTime(LocalDateTime.now());
        record.setDirection(DIRECTION_ENTRY);
        record.setStatus(1);
        record.setAccessResult("SUCCESS");
        record.setDeleted(0);
        
        save(record);
        return record.getId();
    }

    @Override
    @Transactional
    public Long recordExit(String cardNo, Long accessPointId, String deviceNo) {
        AccessRecord record = new AccessRecord();
        record.setId(com.baomidou.mybatisplus.core.toolkit.IdWorker.getId());
        record.setCardNo(cardNo);
        record.setAccessPointId(accessPointId);
        record.setDeviceNo(deviceNo);
        record.setAccessTime(LocalDateTime.now());
        record.setDirection(DIRECTION_EXIT);
        record.setStatus(1);
        record.setAccessResult("SUCCESS");
        record.setDeleted(0);
        
        save(record);
        return record.getId();
    }

    @Override
    public Page<AccessRecordVO> pageAccessRecord(AccessQueryDTO queryDTO) {
        Page<AccessRecord> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<AccessRecord> wrapper = new LambdaQueryWrapper<>();
        // Add query conditions based on queryDTO
        
        Page<AccessRecord> recordPage = page(page, wrapper);
        
        // Convert to VO
        Page<AccessRecordVO> voPage = new Page<>();
        voPage.setRecords(new ArrayList<>());
        voPage.setCurrent(recordPage.getCurrent());
        voPage.setSize(recordPage.getSize());
        voPage.setTotal(recordPage.getTotal());
        
        return voPage;
    }

    @Override
    public List<AccessRecordVO> getRecentRecords(Long userId, int limit) {
        // Get card number for the user
        Card card = cardMapper.selectOne(new LambdaQueryWrapper<Card>()
                .eq(Card::getUserId, userId));

        LambdaQueryWrapper<AccessRecord> wrapper = new LambdaQueryWrapper<>();
        if (card != null) {
            wrapper.eq(AccessRecord::getCardNo, card.getCardNumber());
        } else {
            wrapper.eq(AccessRecord::getUserId, userId);
        }
        wrapper.orderByDesc(AccessRecord::getAccessTime);
        if (limit > 0) {
            wrapper.last("LIMIT " + limit);
        }

        List<AccessRecord> records = list(wrapper);

        return convertToVOList(records);
    }

    @Override
    public List<AccessRecordVO> getPresentPersonnel(Long accessPointId) {
        LocalDateTime windowStart = LocalDateTime.now().minusHours(24);

        List<AccessRecord> entryRecords = list(new LambdaQueryWrapper<AccessRecord>()
                .eq(AccessRecord::getAccessPointId, accessPointId)
                .in(AccessRecord::getDirection, Arrays.asList(DIRECTION_ENTRY, "IN"))
                .ge(AccessRecord::getAccessTime, windowStart)
                .orderByDesc(AccessRecord::getAccessTime));

        List<AccessRecord> exitRecords = list(new LambdaQueryWrapper<AccessRecord>()
                .eq(AccessRecord::getAccessPointId, accessPointId)
                .in(AccessRecord::getDirection, Arrays.asList(DIRECTION_EXIT, "OUT"))
                .ge(AccessRecord::getAccessTime, windowStart));

        // 兼容单元测试对同一Mock返回固定列表的情况，这里再做一次方向过滤
        entryRecords = entryRecords == null ? new ArrayList<>() : entryRecords.stream()
                .filter(r -> DIRECTION_ENTRY.equals(normalizeDirection(r.getDirection())))
                .collect(Collectors.toList());
        exitRecords = exitRecords == null ? new ArrayList<>() : exitRecords.stream()
                .filter(r -> DIRECTION_EXIT.equals(normalizeDirection(r.getDirection())))
                .collect(Collectors.toList());

        Map<String, LocalDateTime> lastExitMap = new HashMap<>();
        for (AccessRecord exit : exitRecords) {
            if (exit.getCardNo() == null) {
                continue;
            }
            lastExitMap.merge(exit.getCardNo(), exit.getAccessTime(),
                    (existing, replacement) -> existing.isAfter(replacement) ? existing : replacement);
        }

        List<AccessRecordVO> presentList = new ArrayList<>();
        for (AccessRecord entry : entryRecords) {
            if (entry.getCardNo() == null) {
                continue;
            }
            LocalDateTime exitTime = lastExitMap.get(entry.getCardNo());
            if (exitTime != null && !exitTime.isBefore(entry.getAccessTime())) {
                continue;
            }
            presentList.add(convertToVO(entry));
        }

        return presentList;
    }

    @Override
    public boolean checkPermission(Long cardId, Long accessPointId) {
        if (redisTemplate == null) return true; // Default allow if no Redis
        
        ValueOperations<String, Object> valueOps = redisTemplate.opsForValue();
        String key = "access:permission:" + cardId;
        
        @SuppressWarnings("unchecked")
        List<Long> allowedPoints = (List<Long>) valueOps.get(key);
        
        if (allowedPoints == null || allowedPoints.isEmpty()) {
            return false; // No permissions set
        }
        
        return allowedPoints.contains(accessPointId);
    }

    @Override
    public boolean checkTimeRange(Long accessPointId, LocalDateTime accessTime) {
        return isAccessTimeAllowed(accessPointId, accessTime, false);
    }

    @Override
    public AccessStatisticsVO getStatistics(LocalDate date, Long accessPointId) {
        AccessStatisticsVO statistics = new AccessStatisticsVO();
        statistics.setDate(date);
        
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        
        statistics.setStartTime(startOfDay);
        statistics.setEndTime(endOfDay);
        
        // Query all records for the day
        LambdaQueryWrapper<AccessRecord> wrapper = new LambdaQueryWrapper<AccessRecord>()
                .between(AccessRecord::getAccessTime, startOfDay, endOfDay);
        
        if (accessPointId != null) {
            wrapper.eq(AccessRecord::getAccessPointId, accessPointId);
        }
        
        List<AccessRecord> records = list(wrapper);
        
        // Calculate statistics
        statistics.setTotalAccess(records.size());
        statistics.setSuccessAccess((int) records.stream()
                .filter(r -> "SUCCESS".equals(r.getAccessResult())).count());
        statistics.setDeniedAccess((int) records.stream()
                .filter(r -> "DENIED".equals(r.getAccessResult())).count());
        statistics.setInCount((int) records.stream()
                .filter(r -> DIRECTION_ENTRY.equals(normalizeDirection(r.getDirection())))
                .count());
        statistics.setOutCount((int) records.stream()
                .filter(r -> DIRECTION_EXIT.equals(normalizeDirection(r.getDirection())))
                .count());
        
        // Calculate current present (entries - exits)
        statistics.setCurrentPresent(statistics.getInCount() - statistics.getOutCount());
        
        // Count alerts
        statistics.setAlertCount((int) records.stream()
                .filter(r -> r.getStatus() != null && r.getStatus() >= 2).count());
        
        return statistics;
    }

    @Override
    @Transactional
    public int batchAuthorize(List<Long> cardIds, List<Long> accessPointIds,
                             LocalDateTime startTime, LocalDateTime endTime) {
        if (redisTemplate == null) return 0;
        
        ValueOperations<String, Object> valueOps = redisTemplate.opsForValue();
        int count = 0;
        
        Duration duration = Duration.between(LocalDateTime.now(), endTime);
        
        for (Long cardId : cardIds) {
            String key = "access:permission:" + cardId;
            valueOps.set(key, accessPointIds, duration);
            count++;
        }
        
        log.info("Batch authorized {} cards for {} access points", count, accessPointIds.size());
        return count;
    }

    @Override
    @Transactional
    public boolean addToBlacklist(Long cardId, String reason) {
        Card card = cardMapper.selectById(cardId);
        if (card == null) return false;
        
        if (redisTemplate != null) {
            SetOperations<String, Object> setOps = redisTemplate.opsForSet();
            setOps.add("access:blacklist", card.getCardNumber());
        }
        
        // Record the blacklist action
        AccessRecord record = new AccessRecord();
        record.setCardNo(card.getCardNumber());
        record.setAccessTime(LocalDateTime.now());
        record.setDirection("BLACKLIST_ADD");
        record.setRemark("Blacklisted: " + reason);
        record.setStatus(3); // Alert status
        save(record);
        
        log.warn("Card {} added to blacklist: {}", card.getCardNumber(), reason);
        return true;
    }

    @Override
    @Transactional
    public boolean removeFromBlacklist(Long cardId) {
        Card card = cardMapper.selectById(cardId);
        if (card == null) return false;
        
        if (redisTemplate != null) {
            SetOperations<String, Object> setOps = redisTemplate.opsForSet();
            Long removed = setOps.remove("access:blacklist", card.getCardNumber());
            if (removed != null && removed > 0) {
                log.info("Card {} removed from blacklist", card.getCardNumber());
                return true;
            }
        }
        
        return false;
    }

    @Override
    @Transactional
    public boolean emergencyOpen(Long accessPointId, Long operatorId, String reason) {
        log.warn("Emergency open for access point: {} by operator: {}", accessPointId, operatorId);
        
        AccessPoint accessPoint = accessPointMapper.selectById(accessPointId);
        if (accessPoint == null) return false;
        
        // Record emergency open
        AccessRecord record = new AccessRecord();
        record.setAccessPointId(accessPointId);
        record.setAccessTime(LocalDateTime.now());
        record.setDirection("EMERGENCY");
        record.setUserId(operatorId);
        record.setRemark("Emergency open: " + reason);
        record.setStatus(3); // Alert status
        save(record);
        
        // In real implementation, send signal to access control device
        log.warn("Emergency door opened at {} for reason: {}", accessPoint.getName(), reason);
        
        return true;
    }

    @Override
    public List<AccessRecordVO> getAbnormalRecords(LocalDateTime startTime, LocalDateTime endTime) {
        List<AccessRecord> abnormalRecords = list(new LambdaQueryWrapper<AccessRecord>()
                .between(AccessRecord::getAccessTime, startTime, endTime)
                .and(wrapper -> wrapper
                        .eq(AccessRecord::getAccessResult, "DENIED")
                        .or()
                        .ge(AccessRecord::getStatus, 2))
                .orderByDesc(AccessRecord::getAccessTime));
        
        return convertToVOList(abnormalRecords);
    }

    @Override
    @Transactional
    public Long recordAccess(AccessRecord record) {
        if (record.getId() == null) {
            record.setId(com.baomidou.mybatisplus.core.toolkit.IdWorker.getId());
        }
        if (record.getDeleted() == null) {
            record.setDeleted(0);
        }
        save(record);
        return record.getId();
    }

    @Override
    public Page<AccessRecordVO> pageAccessRecords(AccessQueryDTO queryDTO) {
        return pageAccessRecord(queryDTO);
    }

    @Override
    public Map<String, Object> getMonitorData(Long accessPointId, Integer limit) {
        Map<String, Object> data = new HashMap<>();
        data.put("accessPointId", accessPointId);
        
        // Get recent records
        List<AccessRecord> recentRecords = list(new LambdaQueryWrapper<AccessRecord>()
                .eq(AccessRecord::getAccessPointId, accessPointId)
                .orderByDesc(AccessRecord::getAccessTime)
                .last("LIMIT " + limit));
        
        // Count current present personnel
        List<AccessRecordVO> presentPersonnel = getPresentPersonnel(accessPointId);
        
        data.put("currentCount", presentPersonnel.size());
        data.put("recentRecords", convertToVOList(recentRecords));
        data.put("entryCount", recentRecords.stream()
                .filter(r -> DIRECTION_ENTRY.equals(normalizeDirection(r.getDirection())))
                .count());
        data.put("exitCount", recentRecords.stream()
                .filter(r -> DIRECTION_EXIT.equals(normalizeDirection(r.getDirection())))
                .count());
        
        return data;
    }

    @Override
    @Transactional
    public void setPermission(Long cardId, List<Long> accessPointIds, 
                            LocalDateTime validFrom, LocalDateTime validTo) {
        if (redisTemplate == null) return;
        
        ValueOperations<String, Object> valueOps = redisTemplate.opsForValue();
        String key = "access:permission:" + cardId;
        
        Duration duration = Duration.between(LocalDateTime.now(), validTo);
        valueOps.set(key, accessPointIds, duration);
        
        log.info("Set permission for card {} to access points {}", cardId, accessPointIds);
    }

    @Override
    @Transactional
    public int batchAuth(List<AccessAuthDTO> authList) {
        if (redisTemplate == null) return 0;
        
        ValueOperations<String, Object> valueOps = redisTemplate.opsForValue();
        int count = 0;
        
        for (AccessAuthDTO auth : authList) {
            String key = "access:permission:" + auth.getCardId();
            Duration duration = Duration.between(LocalDateTime.now(), auth.getValidTo());
            valueOps.set(key, auth.getAccessPointIds(), duration);
            count++;
        }
        
        log.info("Batch authorized {} cards", count);
        return count;
    }

    @Override
    @Transactional
    public void addToWhitelist(String cardNo, String reason) {
        if (redisTemplate != null) {
            SetOperations<String, Object> setOps = redisTemplate.opsForSet();
            setOps.add("access:whitelist", cardNo);
            
            log.info("Card {} added to whitelist: {}", cardNo, reason);
        }
    }

    @Override
    @Transactional
    public void removeFromWhitelist(String cardNo) {
        if (redisTemplate != null) {
            SetOperations<String, Object> setOps = redisTemplate.opsForSet();
            setOps.remove("access:whitelist", cardNo);
            
            log.info("Card {} removed from whitelist", cardNo);
        }
    }

    @Override
    @Transactional
    public void setTimeControl(Long accessPointId, String startTime, String endTime, String weekdays) {
        if (redisTemplate != null) {
            ValueOperations<String, Object> valueOps = redisTemplate.opsForValue();
            String key = "access:timecontrol:" + accessPointId;
            
            Map<String, String> timeControl = new HashMap<>();
            timeControl.put("startTime", startTime);
            timeControl.put("endTime", endTime);
            timeControl.put("weekdays", weekdays);
            
            valueOps.set(key, timeControl);
            
            log.info("Set time control for access point {}: {} - {}, days: {}", 
                    accessPointId, startTime, endTime, weekdays);
        }
    }

    @Override
    public AccessStatisticsVO getStatistics(String startDate, String endDate, Long accessPointId) {
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        
        AccessStatisticsVO statistics = new AccessStatisticsVO();
        statistics.setDate(start);
        statistics.setStartTime(start.atStartOfDay());
        statistics.setEndTime(end.atTime(LocalTime.MAX));
        
        // Query all records for date range
        LambdaQueryWrapper<AccessRecord> wrapper = new LambdaQueryWrapper<AccessRecord>()
                .between(AccessRecord::getAccessTime, statistics.getStartTime(), statistics.getEndTime());
        
        if (accessPointId != null) {
            wrapper.eq(AccessRecord::getAccessPointId, accessPointId);
        }
        
        List<AccessRecord> records = list(wrapper);
        
        // Calculate statistics
        statistics.setTotalAccess(records.size());
        statistics.setSuccessAccess((int) records.stream()
                .filter(r -> "SUCCESS".equals(r.getAccessResult())).count());
        statistics.setDeniedAccess((int) records.stream()
                .filter(r -> "DENIED".equals(r.getAccessResult())).count());
        
        return statistics;
    }

    @Override
    public List<Map<String, Object>> getAlerts(Integer hours) {
        List<Map<String, Object>> alerts = new ArrayList<>();
        
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        
        List<AccessRecord> alertRecords = list(new LambdaQueryWrapper<AccessRecord>()
                .ge(AccessRecord::getAccessTime, since)
                .ge(AccessRecord::getStatus, 3)
                .orderByDesc(AccessRecord::getAccessTime));
        
        for (AccessRecord record : alertRecords) {
            Map<String, Object> alert = new HashMap<>();
            alert.put("cardNo", record.getCardNo());
            alert.put("time", record.getAccessTime());
            alert.put("type", record.getDirection());
            alert.put("message", record.getRemark());
            alerts.add(alert);
        }
        
        return alerts;
    }

    @Override
    public List<Map<String, Object>> getDevices(String status) {
        List<Map<String, Object>> devices = new ArrayList<>();
        
        LambdaQueryWrapper<AccessPoint> wrapper = new LambdaQueryWrapper<>();
        if ("active".equalsIgnoreCase(status)) {
            wrapper.eq(AccessPoint::getStatus, 1);
        } else if ("inactive".equalsIgnoreCase(status)) {
            wrapper.eq(AccessPoint::getStatus, 0);
        }
        
        List<AccessPoint> accessPoints = accessPointMapper.selectList(wrapper);
        
        for (AccessPoint point : accessPoints) {
            Map<String, Object> device = new HashMap<>();
            device.put("id", point.getId());
            device.put("name", point.getName());
            device.put("deviceNo", point.getDeviceNo());
            device.put("status", point.getStatus() == 1 ? "active" : "inactive");
            device.put("location", point.getLocation());
            devices.add(device);
        }
        
        return devices;
    }

    @Override
    public List<Map<String, Object>> queryPresence(Long areaId, String building) {
        List<Map<String, Object>> presence = new ArrayList<>();
        
        // Get access points for the area/building
        LambdaQueryWrapper<AccessPoint> pointWrapper = new LambdaQueryWrapper<>();
        if (areaId != null) {
            pointWrapper.eq(AccessPoint::getAreaId, areaId);
        }
        if (building != null && !building.isEmpty()) {
            pointWrapper.like(AccessPoint::getLocation, building);
        }
        
        List<AccessPoint> accessPoints = accessPointMapper.selectList(pointWrapper);
        List<Long> pointIds = accessPoints.stream()
                .map(AccessPoint::getId)
                .collect(Collectors.toList());
        
        if (pointIds.isEmpty()) {
            return presence;
        }
        
        LocalDateTime windowStart = LocalDateTime.now().minusHours(24);

        List<AccessRecord> entryRecords = list(new LambdaQueryWrapper<AccessRecord>()
                .in(AccessRecord::getAccessPointId, pointIds)
                .in(AccessRecord::getDirection, Arrays.asList(DIRECTION_ENTRY, "IN"))
                .ge(AccessRecord::getAccessTime, windowStart));

        List<AccessRecord> exitRecords = list(new LambdaQueryWrapper<AccessRecord>()
                .in(AccessRecord::getAccessPointId, pointIds)
                .in(AccessRecord::getDirection, Arrays.asList(DIRECTION_EXIT, "OUT"))
                .ge(AccessRecord::getAccessTime, windowStart));

        entryRecords = entryRecords == null ? new ArrayList<>() : entryRecords.stream()
                .filter(r -> DIRECTION_ENTRY.equals(normalizeDirection(r.getDirection())))
                .collect(Collectors.toList());
        exitRecords = exitRecords == null ? new ArrayList<>() : exitRecords.stream()
                .filter(r -> DIRECTION_EXIT.equals(normalizeDirection(r.getDirection())))
                .collect(Collectors.toList());

        Map<String, LocalDateTime> lastExitMap = new HashMap<>();
        for (AccessRecord exit : exitRecords) {
            if (exit.getCardNo() == null) {
                continue;
            }
            lastExitMap.merge(exit.getCardNo(), exit.getAccessTime(),
                    (existing, replacement) -> existing.isAfter(replacement) ? existing : replacement);
        }

        Map<String, Card> cardCache = new HashMap<>();
        for (AccessRecord entry : entryRecords) {
            if (entry.getCardNo() == null) {
                continue;
            }
            LocalDateTime lastExit = lastExitMap.get(entry.getCardNo());
            if (lastExit != null && !lastExit.isBefore(entry.getAccessTime())) {
                continue;
            }

            Map<String, Object> person = new HashMap<>();
            person.put("cardNo", entry.getCardNo());
            person.put("entryTime", entry.getAccessTime());
            person.put("duration", Duration.between(entry.getAccessTime(), LocalDateTime.now()).toMinutes());

            if (entry.getUserId() != null) {
                person.put("userId", entry.getUserId());
                person.put("userName", entry.getUserName());
            } else {
                Card cached = cardCache.computeIfAbsent(entry.getCardNo(), key ->
                        cardMapper.selectOne(new LambdaQueryWrapper<Card>().eq(Card::getCardNumber, key)));
                if (cached != null) {
                    person.put("userId", cached.getUserId());
                    person.put("userName", cached.getHolderName());
                }
            }
            presence.add(person);
        }

        return presence;
    }

    private Map<String, String> fetchTimeControl(Long accessPointId) {
        if (redisTemplate == null) {
            return null;
        }
        ValueOperations<String, Object> valueOps = redisTemplate.opsForValue();
        if (valueOps == null) {
            return null;
        }
        String key = "access:timecontrol:" + accessPointId;
        @SuppressWarnings("unchecked")
        Map<String, String> timeControl = (Map<String, String>) valueOps.get(key);
        return timeControl;
    }

    private boolean isAccessTimeAllowed(Long accessPointId, LocalDateTime accessTime, boolean strictWeekday) {
        if (redisTemplate == null) {
            return true;
        }
        Map<String, String> timeControl = fetchTimeControl(accessPointId);
        if (timeControl == null || timeControl.isEmpty()) {
            return true;
        }

        String startTimeStr = timeControl.get("startTime");
        String endTimeStr = timeControl.get("endTime");
        if (startTimeStr == null || endTimeStr == null) {
            return !strictWeekday;
        }

        LocalTime startTime = LocalTime.parse(startTimeStr);
        LocalTime endTime = LocalTime.parse(endTimeStr);
        LocalTime currentTime = accessTime.toLocalTime();

        boolean inRange;
        if (startTime.equals(endTime)) {
            inRange = false;
        } else if (startTime.isBefore(endTime)) {
            inRange = !currentTime.isBefore(startTime) && !currentTime.isAfter(endTime);
        } else {
            inRange = !currentTime.isBefore(startTime) || !currentTime.isAfter(endTime);
        }
        if (!inRange) {
            return false;
        }

        String weekdays = timeControl.get("weekdays");
        if (weekdays == null || weekdays.isBlank()) {
            return !strictWeekday;
        }

        Set<String> allowedDays = Arrays.stream(weekdays.split("[,\\s]+"))
                .filter(s -> !s.isBlank())
                .collect(Collectors.toSet());
        return allowedDays.contains(String.valueOf(accessTime.getDayOfWeek().getValue()));
    }

    private String normalizeDirection(String accessType) {
        if (accessType == null) {
            return DIRECTION_ENTRY;
        }
        String normalized = accessType.trim().toUpperCase();
        if (normalized.startsWith("OUT") || normalized.contains("EXIT") || normalized.equals(DIRECTION_EXIT)) {
            return DIRECTION_EXIT;
        }
        return DIRECTION_ENTRY;
    }

    // Helper methods
    private AccessRecordVO convertToVO(AccessRecord record) {
        if (record == null) return null;
        
        AccessRecordVO vo = new AccessRecordVO();
        vo.setId(record.getId());
        vo.setCardNo(record.getCardNo());
        vo.setUserId(record.getUserId());
        vo.setUserName(record.getUserName());
        vo.setAccessPointId(record.getAccessPointId());
        vo.setAccessPointName(record.getAccessPointName());
        vo.setDirection(record.getDirection());
        vo.setAccessResult(record.getAccessResult());
        vo.setDenyReason(record.getDenyReason());
        vo.setAccessTime(record.getAccessTime());
        vo.setDeviceNo(record.getDeviceNo());
        vo.setRemark(record.getRemark());
        
        return vo;
    }
    
    private List<AccessRecordVO> convertToVOList(List<AccessRecord> records) {
        if (records == null || records.isEmpty()) {
            return new ArrayList<>();
        }
        
        return records.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
}
