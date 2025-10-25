package com.smartcampus.publicinfo.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.publicinfo.dto.PublicDocumentQueryDTO;
import com.smartcampus.publicinfo.entity.PublicDocument;
import com.smartcampus.publicinfo.vo.PublicDocumentVO;

import java.util.List;

/**
 * 公开文件服务接口
 * 
 * @author BaSui
 * @date 2025-10-17
 */
public interface PublicDocumentService extends IService<PublicDocument> {

    /**
     * 分页查询公开文件（无需登录）
     * 
     * @param dto 查询条件
     * @return 分页结果
     */
    Page<PublicDocumentVO> pagePublic(PublicDocumentQueryDTO dto);

    /**
     * 查询公开文件详情（无需登录）
     * 
     * @param id 文件ID
     * @return 文件详情
     */
    PublicDocumentVO getPublicById(Long id);

    /**
     * 增加浏览次数
     * 
     * @param id 文件ID
     */
    void incrementViews(Long id);

    /**
     * 增加下载次数
     * 
     * @param id 文件ID
     */
    void incrementDownloads(Long id);

    /**
     * 查询最新文件列表（无需登录）
     * 
     * @param limit 数量限制
     * @return 文件列表
     */
    List<PublicDocumentVO> listLatest(Integer limit);

    /**
     * 查询置顶文件列表（无需登录）
     * 
     * @return 文件列表
     */
    List<PublicDocumentVO> listTop();

    /**
     * 按类别查询文件列表（无需登录）
     * 
     * @param category 类别
     * @param limit 数量限制
     * @return 文件列表
     */
    List<PublicDocumentVO> listByCategory(String category, Integer limit);
}
