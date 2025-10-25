package com.smartcampus.publicinfo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.publicinfo.entity.PublicDocument;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 公开文件Mapper接口
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface PublicDocumentMapper extends BaseMapper<PublicDocument> {

    /**
     * 原子性增加浏览次数
     * 
     * @param id 文件ID
     * @return 更新行数
     */
    @Update("UPDATE public_document SET views = views + 1 WHERE id = #{id}")
    int incrementViews(@Param("id") Long id);

    /**
     * 原子性增加下载次数
     * 
     * @param id 文件ID
     * @return 更新行数
     */
    @Update("UPDATE public_document SET downloads = downloads + 1 WHERE id = #{id}")
    int incrementDownloads(@Param("id") Long id);
}
