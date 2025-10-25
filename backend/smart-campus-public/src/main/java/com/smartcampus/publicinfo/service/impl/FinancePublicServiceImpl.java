package com.smartcampus.publicinfo.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.publicinfo.dto.FinancePublicQueryDTO;
import com.smartcampus.publicinfo.entity.FinancePublic;
import com.smartcampus.publicinfo.mapper.FinancePublicMapper;
import com.smartcampus.publicinfo.service.FinancePublicService;
import com.smartcampus.publicinfo.vo.FinancePublicVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 财务公开服务实现类
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FinancePublicServiceImpl extends ServiceImpl<FinancePublicMapper, FinancePublic> 
        implements FinancePublicService {

    private final FinancePublicMapper financePublicMapper;

    @Override
    public Page<FinancePublicVO> pagePublic(FinancePublicQueryDTO dto) {
        Page<FinancePublic> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        
        LambdaQueryWrapper<FinancePublic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinancePublic::getStatus, "published")
                .eq(dto.getYear() != null, FinancePublic::getYear, dto.getYear())
                .eq(StringUtils.hasText(dto.getType()), FinancePublic::getType, dto.getType())
                .like(StringUtils.hasText(dto.getTitle()), FinancePublic::getTitle, dto.getTitle())
                .orderByDesc(FinancePublic::getIsTop)
                .orderByDesc(FinancePublic::getSortOrder)
                .orderByDesc(FinancePublic::getPublishDate);
        
        Page<FinancePublic> resultPage = financePublicMapper.selectPage(page, wrapper);
        
        Page<FinancePublicVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        voPage.setRecords(resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));
        
        return voPage;
    }

    @Override
    @Cacheable(value = "public:finance", key = "#id", unless = "#result == null")
    public FinancePublicVO getPublicById(Long id) {
        FinancePublic finance = financePublicMapper.selectById(id);
        if (finance == null || !"published".equals(finance.getStatus())) {
            throw new BusinessException("财务信息不存在或已下架");
        }
        return convertToVO(finance);
    }

    @Override
    public void incrementViews(Long id) {
        financePublicMapper.incrementViews(id);
    }

    @Override
    @Cacheable(value = "public:finance:latest", key = "#limit", unless = "#result == null")
    public List<FinancePublicVO> listLatest(Integer limit) {
        LambdaQueryWrapper<FinancePublic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinancePublic::getStatus, "published")
                .orderByDesc(FinancePublic::getPublishDate)
                .last("LIMIT " + limit);
        
        return financePublicMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "public:finance:top", unless = "#result == null")
    public List<FinancePublicVO> listTop() {
        LambdaQueryWrapper<FinancePublic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinancePublic::getStatus, "published")
                .eq(FinancePublic::getIsTop, true)
                .orderByDesc(FinancePublic::getSortOrder)
                .orderByDesc(FinancePublic::getPublishDate);
        
        return financePublicMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "public:finance:year", key = "#year", unless = "#result == null")
    public List<FinancePublicVO> listByYear(Integer year) {
        LambdaQueryWrapper<FinancePublic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinancePublic::getStatus, "published")
                .eq(FinancePublic::getYear, year)
                .orderByDesc(FinancePublic::getIsTop)
                .orderByDesc(FinancePublic::getSortOrder)
                .orderByDesc(FinancePublic::getPublishDate);
        
        return financePublicMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "public:finance:years", unless = "#result == null")
    public List<Integer> listAvailableYears() {
        return financePublicMapper.selectAvailableYears();
    }

    @Override
    @Cacheable(value = "public:finance:type", key = "#type + ':' + #limit", unless = "#result == null")
    public List<FinancePublicVO> listByType(String type, Integer limit) {
        LambdaQueryWrapper<FinancePublic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinancePublic::getStatus, "published")
                .eq(FinancePublic::getType, type)
                .orderByDesc(FinancePublic::getIsTop)
                .orderByDesc(FinancePublic::getSortOrder)
                .orderByDesc(FinancePublic::getPublishDate)
                .last("LIMIT " + limit);
        
        return financePublicMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 转换为VO
     */
    private FinancePublicVO convertToVO(FinancePublic entity) {
        FinancePublicVO vo = new FinancePublicVO();
        BeanUtil.copyProperties(entity, vo);
        return vo;
    }
}
