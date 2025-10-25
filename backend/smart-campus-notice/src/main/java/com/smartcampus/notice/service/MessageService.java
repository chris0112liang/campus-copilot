package com.smartcampus.notice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.notice.dto.MessageQueryDTO;
import com.smartcampus.notice.entity.Message;
import com.smartcampus.notice.entity.Notice;
import com.smartcampus.notice.vo.MessageVO;

/**
 * 消息中心服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供消息推送、查询、标记已读等功能
 */
public interface MessageService extends IService<Message> {

    /**
     * 推送通知给目标用户
     * <p>根据通知的targetType和targetValue确定目标用户,为每个用户创建消息记录</p>
     *
     * @param notice 通知对象
     */
    void pushNoticeToUsers(Notice notice);

    /**
     * 分页查询用户消息列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<MessageVO> pageQuery(MessageQueryDTO queryDTO);

    /**
     * 标记消息为已读
     *
     * @param messageId 消息ID
     */
    void markAsRead(Long messageId);

    /**
     * 批量标记消息为已读
     *
     * @param messageIds 消息ID列表
     */
    void batchMarkAsRead(Long[] messageIds);

    /**
     * 统计用户未读消息数量
     *
     * @param userId 用户ID
     * @return 未读消息数量
     */
    int countUnread(Long userId);

    /**
     * 获取消息详情
     *
     * @param messageId 消息ID
     * @return 消息VO
     */
    MessageVO getMessageVoById(Long messageId);

    /**
     * 删除消息（软删除）
     *
     * @param messageId 消息ID
     */
    void deleteById(Long messageId);

    /**
     * 批量删除消息（软删除）
     *
     * @param messageIds 消息ID列表
     */
    void batchDelete(Long[] messageIds);

    /**
     * 全部标记为已读
     * <p>将当前用户的所有未读消息标记为已读</p>
     */
    void markAllAsRead();
    
    /**
     * 撤回消息
     * <p>只能撤回自己发送的消息，且在一定时间内（如5分钟）</p>
     *
     * @param messageId 消息ID
     * @param reason 撤回原因
     */
    void recallMessage(Long messageId, String reason);
    
    /**
     * 检查消息是否可以撤回
     *
     * @param messageId 消息ID
     * @return 是否可以撤回
     */
    boolean canRecall(Long messageId);
}
