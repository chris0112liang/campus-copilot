package com.smartcampus.notice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.notice.entity.MailHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 邮件发送历史Mapper接口
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 提供邮件发送历史的数据库操作方法，支持历史记录查询和重发功能
 */
@Mapper
public interface MailHistoryMapper extends BaseMapper<MailHistory> {

    /**
     * 更新邮件发送状态（用于重发邮件时更新状态）
     *
     * @param id     邮件历史记录ID
     * @param status 新状态（SENDING/SENT/FAILED）
     * @return 影响的行数
     */
    @Update("UPDATE mail_history SET status = #{status}, update_time = CURRENT_TIMESTAMP WHERE id = #{id} AND deleted = 0")
    int updateMailStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 更新邮件发送成功信息
     *
     * @param id     邮件历史记录ID
     * @param status 状态（SENT）
     * @param sentAt 实际发送时间
     * @return 影响的行数
     */
    @Update("UPDATE mail_history SET status = #{status}, sent_at = #{sentAt}, update_time = CURRENT_TIMESTAMP WHERE id = #{id} AND deleted = 0")
    int updateMailSent(@Param("id") Long id, @Param("status") String status, @Param("sentAt") java.time.LocalDateTime sentAt);

    /**
     * 更新邮件发送失败信息
     *
     * @param id           邮件历史记录ID
     * @param status       状态（FAILED）
     * @param errorMessage 错误信息
     * @return 影响的行数
     */
    @Update("UPDATE mail_history SET status = #{status}, error_message = #{errorMessage}, update_time = CURRENT_TIMESTAMP WHERE id = #{id} AND deleted = 0")
    int updateMailFailed(@Param("id") Long id, @Param("status") String status, @Param("errorMessage") String errorMessage);
}
