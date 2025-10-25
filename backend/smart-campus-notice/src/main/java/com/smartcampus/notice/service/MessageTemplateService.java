package com.smartcampus.notice.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.notice.entity.MessageTemplate;

import java.util.Map;

/**
 * 消息模板服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
public interface MessageTemplateService {

    /**
     * 分页查询消息模板
     *
     * @param page 分页参数
     * @param templateCode 模板编码（可选）
     * @param templateName 模板名称（可选）
     * @param templateType 模板类型（可选）
     * @param status 状态（可选）
     * @return 分页结果
     */
    Page<MessageTemplate> pageTemplates(Page<MessageTemplate> page, String templateCode,
                                        String templateName, String templateType, Integer status);

    /**
     * 根据ID查询模板详情
     *
     * @param id 模板ID
     * @return 模板详情
     */
    MessageTemplate getTemplateById(Long id);

    /**
     * 根据模板编码查询模板
     *
     * @param templateCode 模板编码
     * @return 模板详情
     */
    MessageTemplate getTemplateByCode(String templateCode);

    /**
     * 创建消息模板
     *
     * @param template 模板信息
     * @return 创建后的模板
     */
    MessageTemplate createTemplate(MessageTemplate template);

    /**
     * 更新消息模板
     *
     * @param id 模板ID
     * @param template 模板信息
     * @return 更新后的模板
     */
    MessageTemplate updateTemplate(Long id, MessageTemplate template);

    /**
     * 删除消息模板
     *
     * @param id 模板ID
     */
    void deleteTemplate(Long id);

    /**
     * 启用/禁用模板
     *
     * @param id 模板ID
     * @param status 状态（0禁用 1启用）
     */
    void updateTemplateStatus(Long id, Integer status);

    /**
     * 渲染模板（变量替换）
     *
     * @param templateCode 模板编码
     * @param variables 变量Map
     * @return 渲染后的内容（包含title和content）
     */
    Map<String, String> renderTemplate(String templateCode, Map<String, Object> variables);
}
