package com.smartcampus.publicinfo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.publicinfo.entity.PublicFaq;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 常见问题Mapper接口
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface PublicFaqMapper extends BaseMapper<PublicFaq> {

    /**
     * 原子性增加浏览次数
     * 
     * @param id FAQ ID
     * @return 更新行数
     */
    @Update("UPDATE public_faq SET views = views + 1 WHERE id = #{id}")
    int incrementViews(@Param("id") Long id);

    /**
     * 原子性增加"有帮助"次数
     * 
     * @param id FAQ ID
     * @return 更新行数
     */
    @Update("UPDATE public_faq SET helpful_count = helpful_count + 1 WHERE id = #{id}")
    int incrementHelpfulCount(@Param("id") Long id);
}
