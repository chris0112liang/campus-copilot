package com.smartcampus.publicinfo.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.publicinfo.dto.PublicFaqQueryDTO;
import com.smartcampus.publicinfo.entity.PublicFaq;
import com.smartcampus.publicinfo.mapper.PublicFaqMapper;
import com.smartcampus.publicinfo.service.PublicFaqService;
import com.smartcampus.publicinfo.vo.PublicFaqVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 常见问题服务实现类
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PublicFaqServiceImpl extends ServiceImpl<PublicFaqMapper, PublicFaq> 
        implements PublicFaqService {

    private final PublicFaqMapper publicFaqMapper;

    @Override
    public Page<PublicFaqVO> pagePublic(PublicFaqQueryDTO dto) {
        Page<PublicFaq> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        
        LambdaQueryWrapper<PublicFaq> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PublicFaq::getStatus, "published")
                .eq(StringUtils.hasText(dto.getCategory()), PublicFaq::getCategory, dto.getCategory());
        
        // 关键词搜索（问题或答案包含关键词）
        if (StringUtils.hasText(dto.getKeyword())) {
            wrapper.and(w -> w.like(PublicFaq::getQuestion, dto.getKeyword())
                    .or()
                    .like(PublicFaq::getAnswer, dto.getKeyword()));
        }
        
        wrapper.orderByDesc(PublicFaq::getSortOrder)
                .orderByDesc(PublicFaq::getViews);
        
        Page<PublicFaq> resultPage = publicFaqMapper.selectPage(page, wrapper);
        
        Page<PublicFaqVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        voPage.setRecords(resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));
        
        return voPage;
    }

    @Override
    @Cacheable(value = "public:faq", key = "#id", unless = "#result == null")
    public PublicFaqVO getPublicById(Long id) {
        PublicFaq faq = publicFaqMapper.selectById(id);
        if (faq == null || !"published".equals(faq.getStatus())) {
            throw new BusinessException("FAQ不存在或已下架");
        }
        return convertToVO(faq);
    }

    @Override
    public void incrementViews(Long id) {
        publicFaqMapper.incrementViews(id);
    }

    @Override
    public void markHelpful(Long id) {
        publicFaqMapper.incrementHelpfulCount(id);
    }

    @Override
    @Cacheable(value = "public:faq:category", key = "#category", unless = "#result == null")
    public List<PublicFaqVO> listByCategory(String category) {
        LambdaQueryWrapper<PublicFaq> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PublicFaq::getStatus, "published")
                .eq(PublicFaq::getCategory, category)
                .orderByDesc(PublicFaq::getSortOrder)
                .orderByDesc(PublicFaq::getViews);
        
        return publicFaqMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "public:faq:hot", key = "#limit", unless = "#result == null")
    public List<PublicFaqVO> listHot(Integer limit) {
        LambdaQueryWrapper<PublicFaq> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PublicFaq::getStatus, "published")
                .orderByDesc(PublicFaq::getViews)
                .orderByDesc(PublicFaq::getHelpfulCount)
                .last("LIMIT " + limit);
        
        return publicFaqMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 转换为VO
     */
    private PublicFaqVO convertToVO(PublicFaq entity) {
        PublicFaqVO vo = new PublicFaqVO();
        BeanUtil.copyProperties(entity, vo);
        return vo;
    }
}
