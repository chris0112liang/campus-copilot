package com.smartcampus.notice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.notice.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 通知公告Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供通知公告的数据库操作方法
 */
@Mapper
public interface NoticeMapper extends BaseMapper<Notice> {

    /**
     * 增加已读人数
     *
     * @param noticeId 通知ID
     * @return 影响的行数
     */
    @Update("UPDATE sys_notice SET read_count = read_count + 1 WHERE id = #{noticeId} AND status = 'ACTIVE'")
    int incrementReadCount(@Param("noticeId") Long noticeId);

    /**
     * 更新总接收人数
     *
     * @param noticeId       通知ID
     * @param totalReceivers 总接收人数
     * @return 影响的行数
     */
    @Update("UPDATE sys_notice SET total_receivers = #{totalReceivers} WHERE id = #{noticeId}")
    int updateTotalReceivers(@Param("noticeId") Long noticeId, @Param("totalReceivers") Integer totalReceivers);
}
