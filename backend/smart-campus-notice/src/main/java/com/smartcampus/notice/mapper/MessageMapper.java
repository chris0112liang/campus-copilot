package com.smartcampus.notice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.notice.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 消息Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供消息的数据库操作方法
 */
@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    /**
     * 统计用户未读消息数量
     *
     * @param userId 用户ID
     * @return 未读消息数量
     */
    @Select("SELECT COUNT(*) FROM sys_message WHERE receiver_id = #{userId} AND read_status = 'UNREAD' AND status = 'ACTIVE'")
    int countUnreadByUserId(@Param("userId") Long userId);
}
