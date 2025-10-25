package com.smartcampus.publicinfo.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.publicinfo.dto.PublicFaqQueryDTO;
import com.smartcampus.publicinfo.entity.PublicFaq;
import com.smartcampus.publicinfo.vo.PublicFaqVO;

import java.util.List;

/**
 * 常见问题服务接口
 * 
 * @author BaSui
 * @date 2025-10-17
 */
public interface PublicFaqService extends IService<PublicFaq> {

    /**
     * 分页查询FAQ（无需登录）
     * 
     * @param dto 查询条件
     * @return 分页结果
     */
    Page<PublicFaqVO> pagePublic(PublicFaqQueryDTO dto);

    /**
     * 查询FAQ详情（无需登录）
     * 
     * @param id FAQ ID
     * @return 详情
     */
    PublicFaqVO getPublicById(Long id);

    /**
     * 增加浏览次数
     * 
     * @param id FAQ ID
     */
    void incrementViews(Long id);

    /**
     * 标记"有帮助"
     * 
     * @param id FAQ ID
     */
    void markHelpful(Long id);

    /**
     * 按类别查询FAQ（无需登录）
     * 
     * @param category 类别
     * @return FAQ列表
     */
    List<PublicFaqVO> listByCategory(String category);

    /**
     * 查询热门FAQ（无需登录）
     * 
     * @param limit 数量限制
     * @return FAQ列表
     */
    List<PublicFaqVO> listHot(Integer limit);
}
