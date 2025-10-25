package com.smartcampus.notice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.notice.entity.MessageRead;
import org.apache.ibatis.annotations.Mapper;

/**
 * 消息阅读记录Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供消息阅读记录的数据库操作方法
 */
@Mapper
public interface MessageReadMapper extends BaseMapper<MessageRead> {
}
