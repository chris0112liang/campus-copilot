package com.smartcampus.notice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.notice.dto.MailConfigSaveDTO;
import com.smartcampus.notice.dto.MailConfigUpdateDTO;
import com.smartcampus.notice.entity.MailConfig;
import com.smartcampus.notice.factory.MailSenderFactory;
import com.smartcampus.notice.mapper.MailConfigMapper;
import com.smartcampus.notice.service.MailConfigService;
import com.smartcampus.notice.vo.MailConfigVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 邮箱配置服务实现
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MailConfigServiceImpl implements MailConfigService {

    private final MailConfigMapper mailConfigMapper;
    private final MailSenderFactory mailSenderFactory;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveMailConfig(MailConfigSaveDTO dto) {
        log.info("新增邮箱配置，场景: {}, 名称: {}", dto.getScenario(), dto.getName());

        // 校验场景标识唯一性
        LambdaQueryWrapper<MailConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MailConfig::getScenario, dto.getScenario());
        Long count = mailConfigMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "场景标识已存在: " + dto.getScenario());
        }

        // 构造实体
        MailConfig config = new MailConfig();
        BeanUtils.copyProperties(dto, config);
        config.setEnabled(true);
        config.setCreateTime(LocalDateTime.now());
        config.setUpdateTime(LocalDateTime.now());

        // 插入数据库
        int rows = mailConfigMapper.insert(config);
        if (rows > 0) {
            log.info("邮箱配置新增成功，ID: {}", config.getId());
            return config.getId();
        } else {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "邮箱配置新增失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMailConfig(MailConfigUpdateDTO dto) {
        log.info("更新邮箱配置，ID: {}", dto.getId());

        // 查询原配置
        MailConfig existConfig = mailConfigMapper.selectById(dto.getId());
        if (existConfig == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "邮箱配置不存在");
        }

        // 如果修改了场景标识，检查唯一性
        if (dto.getScenario() != null && !dto.getScenario().equals(existConfig.getScenario())) {
            LambdaQueryWrapper<MailConfig> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MailConfig::getScenario, dto.getScenario());
            Long count = mailConfigMapper.selectCount(wrapper);
            if (count > 0) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "场景标识已存在: " + dto.getScenario());
            }
        }

        // 更新字段
        BeanUtils.copyProperties(dto, existConfig, "id", "createTime", "createBy", "deleted");
        existConfig.setUpdateTime(LocalDateTime.now());

        // 更新数据库
        int rows = mailConfigMapper.updateById(existConfig);
        if (rows > 0) {
            // 清除缓存，下次使用时重新创建MailSender
            mailSenderFactory.evictCache(dto.getId());
            log.info("邮箱配置更新成功，ID: {}", dto.getId());
        } else {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "邮箱配置更新失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMailConfig(Long configId) {
        log.info("删除邮箱配置，ID: {}", configId);

        MailConfig config = mailConfigMapper.selectById(configId);
        if (config == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "邮箱配置不存在");
        }

        // 逻辑删除
        int rows = mailConfigMapper.deleteById(configId);
        if (rows > 0) {
            // 清除缓存
            mailSenderFactory.evictCache(configId);
            log.info("邮箱配置删除成功，ID: {}", configId);
        } else {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "邮箱配置删除失败");
        }
    }

    @Override
    public MailConfigVO getMailConfigById(Long configId) {
        log.debug("查询邮箱配置，ID: {}", configId);

        MailConfig config = mailConfigMapper.selectById(configId);
        if (config == null) {
            return null;
        }

        return convertToVO(config);
    }

    @Override
    public MailConfig getMailConfigByScenario(String scenario) {
        log.debug("根据场景查询邮箱配置，场景: {}", scenario);

        LambdaQueryWrapper<MailConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MailConfig::getScenario, scenario)
               .eq(MailConfig::getEnabled, true);

        return mailConfigMapper.selectOne(wrapper);
    }

    @Override
    public Page<MailConfigVO> pageMailConfigs(Integer pageNum, Integer pageSize, String keyword, Boolean enabled) {
        log.debug("分页查询邮箱配置，页码: {}, 每页大小: {}, 关键词: {}, 启用状态: {}", 
            pageNum, pageSize, keyword, enabled);

        Page<MailConfig> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MailConfig> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(MailConfig::getName, keyword)
                             .or()
                             .like(MailConfig::getScenario, keyword)
                             .or()
                             .like(MailConfig::getUsername, keyword));
        }

        // 启用状态过滤
        if (enabled != null) {
            wrapper.eq(MailConfig::getEnabled, enabled);
        }

        // 按创建时间倒序
        wrapper.orderByDesc(MailConfig::getCreateTime);

        Page<MailConfig> resultPage = mailConfigMapper.selectPage(page, wrapper);

        // 转换为VO
        Page<MailConfigVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        List<MailConfigVO> voList = resultPage.getRecords().stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleMailConfigStatus(Long configId, Boolean enabled) {
        log.info("切换邮箱配置状态，ID: {}, 启用: {}", configId, enabled);

        MailConfig config = mailConfigMapper.selectById(configId);
        if (config == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "邮箱配置不存在");
        }

        config.setEnabled(enabled);
        config.setUpdateTime(LocalDateTime.now());

        int rows = mailConfigMapper.updateById(config);
        if (rows > 0) {
            // 清除缓存
            mailSenderFactory.evictCache(configId);
            log.info("邮箱配置状态切换成功，ID: {}, 启用: {}", configId, enabled);
        } else {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "邮箱配置状态切换失败");
        }
    }

    @Override
    public List<MailConfig> listEnabledConfigs() {
        log.debug("查询所有启用的邮箱配置");

        LambdaQueryWrapper<MailConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MailConfig::getEnabled, true)
               .orderByDesc(MailConfig::getCreateTime);

        return mailConfigMapper.selectList(wrapper);
    }

    /**
     * 实体转VO
     */
    private MailConfigVO convertToVO(MailConfig config) {
        MailConfigVO vo = new MailConfigVO();
        BeanUtils.copyProperties(config, vo);
        // 不返回密码
        return vo;
    }
}
