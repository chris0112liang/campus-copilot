package com.smartcampus.publicinfo.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.publicinfo.dto.PublicDocumentQueryDTO;
import com.smartcampus.publicinfo.entity.PublicDocument;
import com.smartcampus.publicinfo.mapper.PublicDocumentMapper;
import com.smartcampus.publicinfo.service.PublicDocumentService;
import com.smartcampus.publicinfo.vo.PublicDocumentVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 公开文件服务实现类
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PublicDocumentServiceImpl extends ServiceImpl<PublicDocumentMapper, PublicDocument> 
        implements PublicDocumentService {

    private final PublicDocumentMapper publicDocumentMapper;

    @Override
    public Page<PublicDocumentVO> pagePublic(PublicDocumentQueryDTO dto) {
        Page<PublicDocument> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        
        LambdaQueryWrapper<PublicDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PublicDocument::getStatus, "published")
                .like(StringUtils.hasText(dto.getTitle()), PublicDocument::getTitle, dto.getTitle())
                .eq(StringUtils.hasText(dto.getCategory()), PublicDocument::getCategory, dto.getCategory())
                .eq(dto.getPublishYear() != null, PublicDocument::getPublishYear, dto.getPublishYear())
                .ge(dto.getStartDate() != null, PublicDocument::getPublishDate, dto.getStartDate())
                .le(dto.getEndDate() != null, PublicDocument::getPublishDate, dto.getEndDate())
                .orderByDesc(PublicDocument::getIsTop)
                .orderByDesc(PublicDocument::getSortOrder)
                .orderByDesc(PublicDocument::getPublishDate);
        
        Page<PublicDocument> resultPage = publicDocumentMapper.selectPage(page, wrapper);
        
        Page<PublicDocumentVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        voPage.setRecords(resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));
        
        return voPage;
    }

    @Override
    @Cacheable(value = "public:document", key = "#id", unless = "#result == null")
    public PublicDocumentVO getPublicById(Long id) {
        PublicDocument document = publicDocumentMapper.selectById(id);
        if (document == null || !"published".equals(document.getStatus())) {
            throw new BusinessException("文件不存在或已下架");
        }
        return convertToVO(document);
    }

    @Override
    public void incrementViews(Long id) {
        publicDocumentMapper.incrementViews(id);
    }

    @Override
    public void incrementDownloads(Long id) {
        publicDocumentMapper.incrementDownloads(id);
    }

    @Override
    @Cacheable(value = "public:document:latest", key = "#limit", unless = "#result == null")
    public List<PublicDocumentVO> listLatest(Integer limit) {
        LambdaQueryWrapper<PublicDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PublicDocument::getStatus, "published")
                .orderByDesc(PublicDocument::getPublishDate)
                .last("LIMIT " + limit);
        
        return publicDocumentMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "public:document:top", unless = "#result == null")
    public List<PublicDocumentVO> listTop() {
        LambdaQueryWrapper<PublicDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PublicDocument::getStatus, "published")
                .eq(PublicDocument::getIsTop, true)
                .orderByDesc(PublicDocument::getSortOrder)
                .orderByDesc(PublicDocument::getPublishDate);
        
        return publicDocumentMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "public:document:category", key = "#category + ':' + #limit", unless = "#result == null")
    public List<PublicDocumentVO> listByCategory(String category, Integer limit) {
        LambdaQueryWrapper<PublicDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PublicDocument::getStatus, "published")
                .eq(PublicDocument::getCategory, category)
                .orderByDesc(PublicDocument::getIsTop)
                .orderByDesc(PublicDocument::getSortOrder)
                .orderByDesc(PublicDocument::getPublishDate)
                .last("LIMIT " + limit);
        
        return publicDocumentMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 转换为VO
     */
    private PublicDocumentVO convertToVO(PublicDocument entity) {
        PublicDocumentVO vo = new PublicDocumentVO();
        BeanUtil.copyProperties(entity, vo);
        return vo;
    }
}
