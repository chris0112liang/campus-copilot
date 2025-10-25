package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.entity.DormDisciplineViolation;
import com.smartcampus.dorm.mapper.DormDisciplineViolationMapper;
import com.smartcampus.dorm.service.DormDisciplineViolationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 宿舍违纪记录服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Service
@RequiredArgsConstructor
public class DormDisciplineViolationServiceImpl implements DormDisciplineViolationService {

    private final DormDisciplineViolationMapper violationMapper;

    private static final List<Integer> VALID_VIOLATION_TYPES = Arrays.asList(1, 2, 3, 4, 5);

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createViolation(DormDisciplineViolation violation) {
        validateViolation(violation);
        return violationMapper.insert(violation) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateHandleStatus(Long id, Integer status, String handleNote, Long handlerId, String handlerName) {
        DormDisciplineViolation violation = violationMapper.selectById(id);
        if (violation == null) {
            throw new IllegalArgumentException("违纪记录不存在: " + id);
        }
        
        violation.setStatus(status);
        violation.setHandleNote(handleNote);
        violation.setHandlerId(handlerId);
        violation.setHandlerName(handlerName);
        violation.setHandleTime(LocalDateTime.now());
        
        return violationMapper.updateById(violation) > 0;
    }

    @Override
    public List<DormDisciplineViolation> getStudentViolations(Long studentId) {
        return violationMapper.selectByStudentId(studentId);
    }

    @Override
    public List<DormDisciplineViolation> getRoomViolations(Long roomId) {
        return violationMapper.selectByRoomId(roomId);
    }

    @Override
    public Page<DormDisciplineViolation> getViolationsByType(Page<DormDisciplineViolation> page, Integer type) {
        return violationMapper.selectByType(page, type);
    }

    @Override
    public Page<DormDisciplineViolation> getPendingViolations(Page<DormDisciplineViolation> page) {
        return violationMapper.selectPending(page);
    }

    @Override
    public int countStudentViolations(Long studentId, LocalDateTime startTime, LocalDateTime endTime) {
        Integer count = violationMapper.countByStudentId(studentId, startTime, endTime);
        return count != null ? count : 0;
    }

    @Override
    public List<Object> getFrequentViolators(LocalDateTime startTime, LocalDateTime endTime, Integer limit) {
        return violationMapper.selectFrequentViolators(startTime, endTime, limit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteViolation(Long id) {
        return violationMapper.deleteById(id) > 0;
    }

    private void validateViolation(DormDisciplineViolation violation) {
        if (violation.getStudentId() == null) {
            throw new IllegalArgumentException("学生ID不能为空");
        }
        if (violation.getViolationType() == null || !VALID_VIOLATION_TYPES.contains(violation.getViolationType())) {
            throw new IllegalArgumentException("违纪类型无效，必须是1-5之间");
        }
    }
}
