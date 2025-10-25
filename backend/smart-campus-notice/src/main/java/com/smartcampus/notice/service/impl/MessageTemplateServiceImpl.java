package com.smartcampus.notice.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.notice.entity.MessageTemplate;
import com.smartcampus.notice.mapper.MessageTemplateMapper;
import com.smartcampus.notice.service.MessageTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 消息模板服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageTemplateServiceImpl implements MessageTemplateService {

    private final MessageTemplateMapper messageTemplateMapper;

    /**
     * 模板变量正则表达式: {{variableName}}
     */
    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{(\\w+)}}");

    @Override
    public Page<MessageTemplate> pageTemplates(Page<MessageTemplate> page, String templateCode,
                                                String templateName, String templateType, Integer status) {
        LambdaQueryWrapper<MessageTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(templateCode), MessageTemplate::getTemplateCode, templateCode)
                .like(StrUtil.isNotBlank(templateName), MessageTemplate::getTemplateName, templateName)
                .eq(StrUtil.isNotBlank(templateType), MessageTemplate::getTemplateType, templateType)
                .eq(status != null, MessageTemplate::getStatus, status)
                .orderByDesc(MessageTemplate::getCreateTime);

        return messageTemplateMapper.selectPage(page, wrapper);
    }

    @Override
    public MessageTemplate getTemplateById(Long id) {
        MessageTemplate template = messageTemplateMapper.selectById(id);
        if (template == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "模板不存在");
        }
        return template;
    }

    @Override
    public MessageTemplate getTemplateByCode(String templateCode) {
        LambdaQueryWrapper<MessageTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MessageTemplate::getTemplateCode, templateCode);
        MessageTemplate template = messageTemplateMapper.selectOne(wrapper);
        if (template == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "模板编码不存在: " + templateCode);
        }
        return template;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MessageTemplate createTemplate(MessageTemplate template) {
        // 检查模板编码唯一性
        LambdaQueryWrapper<MessageTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MessageTemplate::getTemplateCode, template.getTemplateCode());
        if (messageTemplateMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "模板编码已存在");
        }

        // 自动提取模板中的变量
        if (StrUtil.isBlank(template.getVariables())) {
            List<String> extractedVars = extractVariables(template.getTitle(), template.getContent());
            if (!extractedVars.isEmpty()) {
                template.setVariables(JSONUtil.toJsonStr(extractedVars));
            }
        }

        // 默认状态为启用
        if (template.getStatus() == null) {
            template.setStatus(1);
        }

        messageTemplateMapper.insert(template);
        log.info("创建消息模板成功，ID: {}, 编码: {}", template.getId(), template.getTemplateCode());
        return template;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MessageTemplate updateTemplate(Long id, MessageTemplate template) {
        MessageTemplate existingTemplate = getTemplateById(id);

        // 如果修改了模板编码，检查唯一性
        if (StrUtil.isNotBlank(template.getTemplateCode())
                && !template.getTemplateCode().equals(existingTemplate.getTemplateCode())) {
            LambdaQueryWrapper<MessageTemplate> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MessageTemplate::getTemplateCode, template.getTemplateCode());
            if (messageTemplateMapper.selectCount(wrapper) > 0) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "模板编码已存在");
            }
            existingTemplate.setTemplateCode(template.getTemplateCode());
        }

        // 更新字段
        if (StrUtil.isNotBlank(template.getTemplateName())) {
            existingTemplate.setTemplateName(template.getTemplateName());
        }
        if (StrUtil.isNotBlank(template.getTemplateType())) {
            existingTemplate.setTemplateType(template.getTemplateType());
        }
        if (StrUtil.isNotBlank(template.getTitle())) {
            existingTemplate.setTitle(template.getTitle());
        }
        if (StrUtil.isNotBlank(template.getContent())) {
            existingTemplate.setContent(template.getContent());
        }
        if (StrUtil.isNotBlank(template.getDescription())) {
            existingTemplate.setDescription(template.getDescription());
        }

        // 重新提取变量
        List<String> extractedVars = extractVariables(existingTemplate.getTitle(), existingTemplate.getContent());
        if (!extractedVars.isEmpty()) {
            existingTemplate.setVariables(JSONUtil.toJsonStr(extractedVars));
        }

        messageTemplateMapper.updateById(existingTemplate);
        log.info("更新消息模板成功，ID: {}", id);
        return existingTemplate;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTemplate(Long id) {
        MessageTemplate template = getTemplateById(id);
        messageTemplateMapper.deleteById(id);
        log.info("删除消息模板成功，ID: {}, 编码: {}", id, template.getTemplateCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTemplateStatus(Long id, Integer status) {
        MessageTemplate template = getTemplateById(id);
        template.setStatus(status);
        messageTemplateMapper.updateById(template);
        log.info("更新模板状态成功，ID: {}, 状态: {}", id, status == 1 ? "启用" : "禁用");
    }

    @Override
    public Map<String, String> renderTemplate(String templateCode, Map<String, Object> variables) {
        MessageTemplate template = getTemplateByCode(templateCode);

        // 检查模板状态
        if (template.getStatus() != 1) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "模板未启用");
        }

        Map<String, String> result = new HashMap<>();
        result.put("title", replaceVariables(template.getTitle(), variables));
        result.put("content", replaceVariables(template.getContent(), variables));

        return result;
    }

    /**
     * 从模板内容中提取变量
     *
     * @param title 标题模板
     * @param content 内容模板
     * @return 变量列表
     */
    private List<String> extractVariables(String title, String content) {
        String combined = (title != null ? title : "") + " " + (content != null ? content : "");
        List<String> variables = new java.util.ArrayList<>();

        Matcher matcher = VARIABLE_PATTERN.matcher(combined);
        while (matcher.find()) {
            String varName = matcher.group(1);
            if (!variables.contains(varName)) {
                variables.add(varName);
            }
        }

        return variables;
    }

    /**
     * 替换模板中的变量
     *
     * @param template 模板字符串
     * @param variables 变量Map
     * @return 替换后的字符串
     */
    private String replaceVariables(String template, Map<String, Object> variables) {
        if (StrUtil.isBlank(template)) {
            return "";
        }

        String result = template;
        Matcher matcher = VARIABLE_PATTERN.matcher(template);

        while (matcher.find()) {
            String varName = matcher.group(1);
            String placeholder = "{{" + varName + "}}";

            Object value = variables.get(varName);
            String replacement = value != null ? value.toString() : placeholder;

            result = result.replace(placeholder, replacement);
        }

        return result;
    }
}
