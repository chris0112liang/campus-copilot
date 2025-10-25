package com.smartcampus.club.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.entity.Club;
import com.smartcampus.club.enums.ClubLevel;
import com.smartcampus.club.enums.ClubStatus;
import com.smartcampus.club.enums.ClubType;
import com.smartcampus.club.mapper.ClubMapper;
import com.smartcampus.club.service.ClubService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 社团服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团注册管理服务实现（TDD开发）
 */
@Service
@RequiredArgsConstructor
public class ClubServiceImpl implements ClubService {

    private final ClubMapper clubMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createClub(Club club) {
        // 参数校验
        validateClubForCreate(club);

        // 检查社团编号是否重复
        Club existingClub = clubMapper.selectByClubCode(club.getClubCode());
        if (existingClub != null) {
            throw new IllegalArgumentException("社团编号已存在: " + club.getClubCode());
        }

        // 设置初始状态为待审批
        club.setStatus(ClubStatus.PENDING_APPROVAL.getCode());
        club.setMemberCount(0);

        return clubMapper.insert(club) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveClub(Long clubId, boolean approved, String rejectReason) {
        Club club = clubMapper.selectById(clubId);
        if (club == null) {
            throw new IllegalArgumentException("社团不存在: " + clubId);
        }

        if (!club.getStatus().equals(ClubStatus.PENDING_APPROVAL.getCode())) {
            throw new IllegalArgumentException("社团状态不是待审批，无法审批");
        }

        if (approved) {
            // 审批通过
            club.setStatus(ClubStatus.ACTIVE.getCode());
            club.setRejectReason(null);
        } else {
            // 审批不通过
            club.setRejectReason(rejectReason);
        }

        return clubMapper.updateById(club) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean annualReview(Long clubId, boolean passed, String rejectReason) {
        Club club = clubMapper.selectById(clubId);
        if (club == null) {
            throw new IllegalArgumentException("社团不存在: " + clubId);
        }

        club.setAnnualReviewDate(LocalDateTime.now());

        if (passed) {
            // 年审通过
            club.setStatus(ClubStatus.ACTIVE.getCode());
            club.setRejectReason(null);
        } else {
            // 年审不通过
            club.setStatus(ClubStatus.ANNUAL_REVIEW.getCode());
            club.setRejectReason(rejectReason);
        }

        return clubMapper.updateById(club) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateClub(Long clubId, Club updateData) {
        Club club = clubMapper.selectById(clubId);
        if (club == null) {
            throw new IllegalArgumentException("社团不存在: " + clubId);
        }

        // 更新允许修改的字段
        if (StringUtils.hasText(updateData.getDescription())) {
            club.setDescription(updateData.getDescription());
        }
        if (StringUtils.hasText(updateData.getLogoUrl())) {
            club.setLogoUrl(updateData.getLogoUrl());
        }
        if (updateData.getAdvisorId() != null) {
            club.setAdvisorId(updateData.getAdvisorId());
            club.setAdvisorName(updateData.getAdvisorName());
        }
        if (updateData.getPresidentId() != null) {
            club.setPresidentId(updateData.getPresidentId());
            club.setPresidentName(updateData.getPresidentName());
        }

        return clubMapper.updateById(club) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deactivateClub(Long clubId, String reason) {
        Club club = clubMapper.selectById(clubId);
        if (club == null) {
            throw new IllegalArgumentException("社团不存在: " + clubId);
        }

        club.setStatus(ClubStatus.DEACTIVATED.getCode());
        club.setRemark(reason);

        return clubMapper.updateById(club) > 0;
    }

    @Override
    public Page<Club> listClubs(Page<Club> page, Integer clubLevel, Integer clubType, Integer status) {
        LambdaQueryWrapper<Club> queryWrapper = new LambdaQueryWrapper<>();

        if (clubLevel != null) {
            queryWrapper.eq(Club::getClubLevel, clubLevel);
        }
        if (clubType != null) {
            queryWrapper.eq(Club::getClubType, clubType);
        }
        if (status != null) {
            queryWrapper.eq(Club::getStatus, status);
        }

        queryWrapper.orderByDesc(Club::getCreateTime);

        return clubMapper.selectPage(page, queryWrapper);
    }

    @Override
    public Club getClubById(Long clubId) {
        return clubMapper.selectById(clubId);
    }

    /**
     * 校验社团创建参数
     *
     * @param club 社团信息
     */
    private void validateClubForCreate(Club club) {
        if (!StringUtils.hasText(club.getClubName())) {
            throw new IllegalArgumentException("社团名称不能为空");
        }
        if (!StringUtils.hasText(club.getClubCode())) {
            throw new IllegalArgumentException("社团编号不能为空");
        }
        if (club.getClubLevel() == null || !ClubLevel.isValid(club.getClubLevel())) {
            throw new IllegalArgumentException("社团级别无效，必须是1（校级）或2（院级）");
        }
        if (club.getClubType() == null || !ClubType.isValid(club.getClubType())) {
            throw new IllegalArgumentException("社团类型无效，必须是1-5之间");
        }
    }
}
