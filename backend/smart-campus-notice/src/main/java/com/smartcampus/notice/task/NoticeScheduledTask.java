package com.smartcampus.notice.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.notice.entity.Notice;
import com.smartcampus.notice.enums.NoticePublishStatus;
import com.smartcampus.notice.mapper.NoticeMapper;
import com.smartcampus.notice.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知定时任务
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 定时检查并发布定时通知
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NoticeScheduledTask {

    private final NoticeMapper noticeMapper;
    private final MessageService messageService;

    /**
     * 定时发布通知任务
     * <p>每分钟执行一次，检查是否有到达发布时间的定时通知</p>
     */
    @Scheduled(cron = "0 * * * * ?") // 每分钟执行一次
    @Transactional(rollbackFor = Exception.class)
    public void publishScheduledNotices() {
        log.debug("定时任务：开始检查定时发布通知");

        try {
            // 查询所有定时发布状态且发布时间已到的通知
            LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Notice::getPublishStatus, NoticePublishStatus.SCHEDULED.name())
                    .le(Notice::getPublishTime, LocalDateTime.now())
                    .eq(Notice::getStatus, "ACTIVE");

            List<Notice> scheduledNotices = noticeMapper.selectList(wrapper);

            if (scheduledNotices.isEmpty()) {
                log.debug("定时任务：未发现需要发布的定时通知");
                return;
            }

            log.info("定时任务：发现 {} 条需要发布的定时通知", scheduledNotices.size());

            // 逐个发布通知
            for (Notice notice : scheduledNotices) {
                try {
                    publishNotice(notice);
                    log.info("定时任务：通知发布成功，通知ID: {}, 标题: {}", notice.getId(), notice.getTitle());
                } catch (Exception e) {
                    log.error("定时任务：通知发布失败，通知ID: {}, 错误: {}", notice.getId(), e.getMessage(), e);
                    // 继续处理下一条通知
                }
            }

            log.info("定时任务：本轮定时发布任务完成，成功发布 {} 条通知", scheduledNotices.size());

        } catch (Exception e) {
            log.error("定时任务：定时发布任务执行失败", e);
        }
    }

    /**
     * 发布单条通知
     *
     * @param notice 通知对象
     */
    private void publishNotice(Notice notice) {
        // 更新通知状态为已发布
        notice.setPublishStatus(NoticePublishStatus.PUBLISHED.name());
        noticeMapper.updateById(notice);

        // 推送消息给目标用户
        messageService.pushNoticeToUsers(notice);

        log.info("定时发布通知成功，通知ID: {}, 推送人数: {}", notice.getId(), notice.getTotalReceivers());
    }
}
