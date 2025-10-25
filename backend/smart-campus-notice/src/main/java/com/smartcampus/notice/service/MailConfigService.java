package com.smartcampus.notice.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.notice.dto.MailConfigSaveDTO;
import com.smartcampus.notice.dto.MailConfigUpdateDTO;
import com.smartcampus.notice.entity.MailConfig;
import com.smartcampus.notice.vo.MailConfigVO;

import java.util.List;

/**
 * 邮箱配置服务接口
 *
 * @author BaSui
 * @date 2025-10-16
 */
public interface MailConfigService {

    /**
     * 新增邮箱配置
     *
     * @param dto 保存DTO
     * @return 配置ID
     */
    Long saveMailConfig(MailConfigSaveDTO dto);

    /**
     * 更新邮箱配置
     *
     * @param dto 更新DTO
     */
    void updateMailConfig(MailConfigUpdateDTO dto);

    /**
     * 删除邮箱配置
     *
     * @param configId 配置ID
     */
    void deleteMailConfig(Long configId);

    /**
     * 根据ID查询邮箱配置
     *
     * @param configId 配置ID
     * @return MailConfigVO
     */
    MailConfigVO getMailConfigById(Long configId);

    /**
     * 根据场景标识查询邮箱配置
     *
     * @param scenario 场景标识
     * @return MailConfig
     */
    MailConfig getMailConfigByScenario(String scenario);

    /**
     * 分页查询邮箱配置
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param keyword  搜索关键词
     * @param enabled  是否启用
     * @return 分页结果
     */
    Page<MailConfigVO> pageMailConfigs(Integer pageNum, Integer pageSize, String keyword, Boolean enabled);

    /**
     * 启用/禁用邮箱配置
     *
     * @param configId 配置ID
     * @param enabled  是否启用
     */
    void toggleMailConfigStatus(Long configId, Boolean enabled);

    /**
     * 获取所有启用的邮箱配置
     *
     * @return 配置列表
     */
    List<MailConfig> listEnabledConfigs();
}
