package com.smartcampus.notice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.notice.dto.MailHistoryQueryDTO;
import com.smartcampus.notice.dto.MailHistorySaveDTO;
import com.smartcampus.notice.entity.MailHistory;

/**
 * 邮件发送历史服务接口
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 提供邮件发送历史的保存、查询、重发等功能，用于邮件审计和故障排查
 */
public interface MailHistoryService extends IService<MailHistory> {

    /**
     * 保存邮件发送历史记录
     * <p>在邮件发送前/后调用，记录邮件基本信息和发送状态</p>
     *
     * @param dto 邮件历史保存DTO
     * @return 历史记录ID
     */
    Long saveMailHistory(MailHistorySaveDTO dto);

    /**
     * 分页查询邮件发送历史
     * <p>支持按发件人、收件人、主题、状态、日期范围筛选</p>
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<MailHistory> pageHistory(MailHistoryQueryDTO queryDTO);

    /**
     * 重发邮件
     * <p>根据历史记录ID查询原邮件内容，重新发送邮件</p>
     * <p>重发前会更新历史记录状态为SENDING，发送后更新为SENT或FAILED</p>
     *
     * @param id 邮件历史记录ID
     * @return 是否重发成功
     */
    boolean resendMail(Long id);

    /**
     * 根据ID查询邮件历史详情
     * <p>用于查看邮件内容、发送状态、错误信息等</p>
     *
     * @param id 邮件历史记录ID
     * @return 邮件历史实体
     */
    MailHistory getHistoryById(Long id);

    /**
     * 批量发送邮件并保存历史
     * <p>适用于批量通知、营销邮件等场景</p>
     *
     * @param dtoList 邮件历史保存DTO列表
     * @return 成功发送的邮件数量
     */
    int batchSendAndSave(java.util.List<MailHistorySaveDTO> dtoList);
}
