package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.dorm.dto.ApproveVisitDTO;
import com.smartcampus.dorm.dto.VisitDTO;
import com.smartcampus.dorm.entity.DormVisit;
import com.smartcampus.dorm.mapper.DormVisitMapper;
import com.smartcampus.dorm.service.DormVisitService;
import com.smartcampus.dorm.vo.DormVisitVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 宿舍来访登记业务逻辑实现
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 实现宿舍来访登记管理的完整业务逻辑,包括来访申请、审批管理、进出管理等
 */
@Service
public class DormVisitServiceImpl extends ServiceImpl<DormVisitMapper, DormVisit> implements DormVisitService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(VisitDTO dto) {
        DormVisit visit = new DormVisit();
        BeanUtils.copyProperties(dto, visit);

        // 生成来访单号
        visit.setVisitNo("VISIT_" + System.currentTimeMillis());
        visit.setVisitStatus(1); // 默认进行中
        visit.setCompanionCount(dto.getCompanionCount() != null ? dto.getCompanionCount() : 0);

        baseMapper.insert(visit);
        return visit.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(ApproveVisitDTO dto) {
        DormVisit visit = baseMapper.selectById(dto.getVisitId());
        if (visit == null) {
            throw new BusinessException("来访记录不存在");
        }

        if ("approve".equals(dto.getAction())) {
            // 批准来访
            visit.setApprovedBy(dto.getApprovedBy());
            visit.setApproveTime(LocalDateTime.now());
        } else if ("reject".equals(dto.getAction())) {
            // 拒绝来访
            visit.setVisitStatus(3); // 已取消
            visit.setApprovedBy(dto.getApprovedBy());
            visit.setApproveTime(LocalDateTime.now());
        } else if ("end".equals(dto.getAction())) {
            // 结束访问
            if (visit.getVisitStatus() != 1) {
                throw new BusinessException("只有进行中的来访可以结束");
            }
            visit.setVisitStatus(2); // 已结束
            visit.setEndTime(LocalDateTime.now());
        }

        if (dto.getRemark() != null) {
            visit.setRemark(dto.getRemark());
        }

        baseMapper.updateById(visit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public DormVisitVO getDetail(Long id) {
        DormVisit visit = baseMapper.selectById(id);
        if (visit == null) {
            return null;
        }
        return convertToVO(visit);
    }

    @Override
    public Page<DormVisitVO> page(Long current, Long size, Long targetStudentId,
                                   Long buildingId, Integer visitStatus) {
        Page<DormVisit> page = new Page<>(current, size);
        LambdaQueryWrapper<DormVisit> wrapper = new LambdaQueryWrapper<>();

        if (targetStudentId != null) {
            wrapper.eq(DormVisit::getTargetStudentId, targetStudentId);
        }
        if (buildingId != null) {
            wrapper.eq(DormVisit::getBuildingId, buildingId);
        }
        if (visitStatus != null) {
            wrapper.eq(DormVisit::getVisitStatus, visitStatus);
        }

        wrapper.orderByDesc(DormVisit::getCreateTime);
        baseMapper.selectPage(page, wrapper);

        Page<DormVisitVO> voPage = new Page<>(current, size, page.getTotal());
        List<DormVisitVO> voList = page.getRecords().stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    /**
     * 将来访登记实体转换为VO对象
     */
    private DormVisitVO convertToVO(DormVisit visit) {
        DormVisitVO vo = new DormVisitVO();
        BeanUtils.copyProperties(visit, vo);
        return vo;
    }
}
