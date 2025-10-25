package com.smartcampus.publicinfo.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.publicinfo.dto.RecruitmentInfoQueryDTO;
import com.smartcampus.publicinfo.entity.RecruitmentInfo;
import com.smartcampus.publicinfo.mapper.RecruitmentInfoMapper;
import com.smartcampus.publicinfo.service.RecruitmentInfoService;
import com.smartcampus.publicinfo.vo.RecruitmentInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 招生信息服务实现类
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecruitmentInfoServiceImpl extends ServiceImpl<RecruitmentInfoMapper, RecruitmentInfo> 
        implements RecruitmentInfoService {

    private final RecruitmentInfoMapper recruitmentInfoMapper;

    @Override
    public Page<RecruitmentInfoVO> pagePublic(RecruitmentInfoQueryDTO dto) {
        Page<RecruitmentInfo> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        
        LambdaQueryWrapper<RecruitmentInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitmentInfo::getStatus, "published")
                .eq(dto.getYear() != null, RecruitmentInfo::getYear, dto.getYear())
                .eq(StringUtils.hasText(dto.getCategory()), RecruitmentInfo::getCategory, dto.getCategory())
                .like(StringUtils.hasText(dto.getTitle()), RecruitmentInfo::getTitle, dto.getTitle())
                .eq(StringUtils.hasText(dto.getProvince()), RecruitmentInfo::getProvince, dto.getProvince())
                .eq(StringUtils.hasText(dto.getMajor()), RecruitmentInfo::getMajor, dto.getMajor())
                .orderByDesc(RecruitmentInfo::getIsTop)
                .orderByDesc(RecruitmentInfo::getSortOrder)
                .orderByDesc(RecruitmentInfo::getPublishDate);
        
        Page<RecruitmentInfo> resultPage = recruitmentInfoMapper.selectPage(page, wrapper);
        
        Page<RecruitmentInfoVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        voPage.setRecords(resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));
        
        return voPage;
    }

    @Override
    @Cacheable(value = "public:recruitment", key = "#id", unless = "#result == null")
    public RecruitmentInfoVO getPublicById(Long id) {
        RecruitmentInfo info = recruitmentInfoMapper.selectById(id);
        if (info == null || !"published".equals(info.getStatus())) {
            throw new BusinessException("招生信息不存在或已下架");
        }
        return convertToVO(info);
    }

    @Override
    public void incrementViews(Long id) {
        recruitmentInfoMapper.incrementViews(id);
    }

    @Override
    @Cacheable(value = "public:recruitment:latest", key = "#limit", unless = "#result == null")
    public List<RecruitmentInfoVO> listLatest(Integer limit) {
        LambdaQueryWrapper<RecruitmentInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitmentInfo::getStatus, "published")
                .orderByDesc(RecruitmentInfo::getPublishDate)
                .last("LIMIT " + limit);
        
        return recruitmentInfoMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "public:recruitment:top", unless = "#result == null")
    public List<RecruitmentInfoVO> listTop() {
        LambdaQueryWrapper<RecruitmentInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitmentInfo::getStatus, "published")
                .eq(RecruitmentInfo::getIsTop, true)
                .orderByDesc(RecruitmentInfo::getSortOrder)
                .orderByDesc(RecruitmentInfo::getPublishDate);
        
        return recruitmentInfoMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "public:recruitment:year", key = "#year", unless = "#result == null")
    public List<RecruitmentInfoVO> listByYear(Integer year) {
        LambdaQueryWrapper<RecruitmentInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitmentInfo::getStatus, "published")
                .eq(RecruitmentInfo::getYear, year)
                .orderByDesc(RecruitmentInfo::getIsTop)
                .orderByDesc(RecruitmentInfo::getSortOrder)
                .orderByDesc(RecruitmentInfo::getPublishDate);
        
        return recruitmentInfoMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "public:recruitment:years", unless = "#result == null")
    public List<Integer> listAvailableYears() {
        return recruitmentInfoMapper.selectAvailableYears();
    }

    @Override
    @Cacheable(value = "public:recruitment:category", key = "#category + ':' + #limit", unless = "#result == null")
    public List<RecruitmentInfoVO> listByCategory(String category, Integer limit) {
        LambdaQueryWrapper<RecruitmentInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitmentInfo::getStatus, "published")
                .eq(RecruitmentInfo::getCategory, category)
                .orderByDesc(RecruitmentInfo::getIsTop)
                .orderByDesc(RecruitmentInfo::getSortOrder)
                .orderByDesc(RecruitmentInfo::getPublishDate)
                .last("LIMIT " + limit);
        
        return recruitmentInfoMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 转换为VO
     */
    private RecruitmentInfoVO convertToVO(RecruitmentInfo entity) {
        RecruitmentInfoVO vo = new RecruitmentInfoVO();
        BeanUtil.copyProperties(entity, vo);
        return vo;
    }
}
