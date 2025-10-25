package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.entity.DormHygieneInspection;
import com.smartcampus.dorm.mapper.DormHygieneInspectionMapper;
import com.smartcampus.dorm.service.DormHygieneInspectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 宿舍卫生检查服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Service
@RequiredArgsConstructor
public class DormHygieneInspectionServiceImpl implements DormHygieneInspectionService {

    private final DormHygieneInspectionMapper hygieneInspectionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createInspection(DormHygieneInspection inspection) {
        validateInspection(inspection);
        return hygieneInspectionMapper.insert(inspection) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRectificationStatus(Long id, Integer status, String note) {
        DormHygieneInspection inspection = hygieneInspectionMapper.selectById(id);
        if (inspection == null) {
            throw new IllegalArgumentException("检查记录不存在: " + id);
        }
        
        inspection.setRectificationStatus(status);
        inspection.setRectificationNote(note);
        
        return hygieneInspectionMapper.updateById(inspection) > 0;
    }

    @Override
    public List<DormHygieneInspection> getRoomInspections(Long roomId) {
        return hygieneInspectionMapper.selectByRoomId(roomId);
    }

    @Override
    public Page<DormHygieneInspection> getPendingRectifications(Page<DormHygieneInspection> page) {
        return hygieneInspectionMapper.selectPendingRectifications(page);
    }

    @Override
    public List<DormHygieneInspection> getInspectionsByDateRange(LocalDate startDate, LocalDate endDate) {
        return hygieneInspectionMapper.selectByDateRange(startDate, endDate);
    }

    @Override
    public double calculateAverageScore(Long roomId, LocalDate startDate, LocalDate endDate) {
        Double avgScore = hygieneInspectionMapper.selectAverageScoreByRoomId(roomId, startDate, endDate);
        return avgScore != null ? avgScore : 0.0;
    }

    @Override
    public List<Object> getHygieneRanking(LocalDate startDate, LocalDate endDate, Integer limit) {
        return hygieneInspectionMapper.selectHygieneRanking(startDate, endDate, limit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteInspection(Long id) {
        return hygieneInspectionMapper.deleteById(id) > 0;
    }

    private void validateInspection(DormHygieneInspection inspection) {
        if (inspection.getRoomId() == null) {
            throw new IllegalArgumentException("房间ID不能为空");
        }
        if (inspection.getScore() == null || inspection.getScore() < 0 || inspection.getScore() > 100) {
            throw new IllegalArgumentException("分数必须在0-100之间");
        }
    }
}
