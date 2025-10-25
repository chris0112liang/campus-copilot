package com.smartcampus.feedback.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.feedback.entity.Complaint;
import org.apache.ibatis.annotations.Mapper;

/**
 * 投诉建议Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface ComplaintMapper extends BaseMapper<Complaint> {
}
