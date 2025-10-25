package com.smartcampus.feedback.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.feedback.entity.FeedbackWorkflowLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工单流转日志Mapper
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Mapper
public interface FeedbackWorkflowLogMapper extends BaseMapper<FeedbackWorkflowLog> {
}
