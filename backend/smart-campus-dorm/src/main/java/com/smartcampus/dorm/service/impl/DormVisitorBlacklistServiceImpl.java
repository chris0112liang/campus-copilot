package com.smartcampus.dorm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.dorm.dto.BlacklistDTO;
import com.smartcampus.dorm.entity.DormVisitorBlacklist;
import com.smartcampus.dorm.mapper.DormVisitorBlacklistMapper;
import com.smartcampus.dorm.service.DormVisitorBlacklistService;
import com.smartcampus.dorm.vo.DormVisitorBlacklistVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * 访客黑名单Service实现类
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 访客黑名单业务逻辑实现，提供CRUD、状态管理、黑名单检查等功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DormVisitorBlacklistServiceImpl extends ServiceImpl<DormVisitorBlacklistMapper, DormVisitorBlacklist>
        implements DormVisitorBlacklistService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(BlacklistDTO dto) {
        log.info("添加访客到黑名单: {}", dto);

        // 这个SB逻辑必须检查身份证号是否已存在
        LambdaQueryWrapper<DormVisitorBlacklist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DormVisitorBlacklist::getIdCard, dto.getIdCard());
        if (this.count(wrapper) > 0) {
            throw new BusinessException(400, "该访客已在黑名单中，身份证号: " + dto.getIdCard());
        }

        // 艹，创建黑名单记录
        DormVisitorBlacklist blacklist = new DormVisitorBlacklist();
        BeanUtil.copyProperties(dto, blacklist);
        blacklist.setBlacklistStatus(1); // 默认启用
        blacklist.setViolationCount(0); // 初始违规次数为0
        if (blacklist.getBlacklistDate() == null) {
            blacklist.setBlacklistDate(LocalDate.now()); // 默认今天拉黑
        }

        this.save(blacklist);
        log.info("成功添加访客到黑名单，ID: {}", blacklist.getId());
        return blacklist.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        log.info("移除黑名单，ID: {}", id);

        DormVisitorBlacklist blacklist = this.getById(id);
        if (blacklist == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // 这个憨批逻辑删除就完事了
        this.removeById(id);
        log.info("成功移除黑名单，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(BlacklistDTO dto) {
        log.info("更新黑名单信息: {}", dto);

        DormVisitorBlacklist blacklist = this.getById(dto.getId());
        if (blacklist == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // 艹，更新黑名单信息
        BeanUtil.copyProperties(dto, blacklist, "id", "blacklistStatus", "violationCount");
        this.updateById(blacklist);
        log.info("成功更新黑名单，ID: {}", blacklist.getId());
    }

    @Override
    public DormVisitorBlacklistVO getDetail(Long id) {
        log.info("查询黑名单详情，ID: {}", id);

        DormVisitorBlacklist blacklist = this.getById(id);
        if (blacklist == null) {
            return null;
        }

        return convertToVO(blacklist);
    }

    @Override
    public Page<DormVisitorBlacklistVO> page(Long current, Long size, String visitorName, String idCard, Integer blacklistStatus) {
        log.info("分页查询黑名单列表: current={}, size={}, visitorName={}, idCard={}, status={}",
                 current, size, visitorName, idCard, blacklistStatus);

        // 这个SB构建查询条件
        LambdaQueryWrapper<DormVisitorBlacklist> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(visitorName), DormVisitorBlacklist::getVisitorName, visitorName)
               .eq(StrUtil.isNotBlank(idCard), DormVisitorBlacklist::getIdCard, idCard)
               .eq(blacklistStatus != null, DormVisitorBlacklist::getBlacklistStatus, blacklistStatus)
               .orderByDesc(DormVisitorBlacklist::getCreateTime);

        Page<DormVisitorBlacklist> page = this.page(new Page<>(current, size), wrapper);

        // 艹，转换成VO对象
        Page<DormVisitorBlacklistVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(this::convertToVO).toList());

        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enable(Long id) {
        log.info("启用黑名单，ID: {}", id);

        DormVisitorBlacklist blacklist = this.getById(id);
        if (blacklist == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        blacklist.setBlacklistStatus(1); // 1-启用
        this.updateById(blacklist);
        log.info("成功启用黑名单，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disable(Long id) {
        log.info("禁用黑名单，ID: {}", id);

        DormVisitorBlacklist blacklist = this.getById(id);
        if (blacklist == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        blacklist.setBlacklistStatus(2); // 2-禁用
        this.updateById(blacklist);
        log.info("成功禁用黑名单，ID: {}", id);
    }

    @Override
    public boolean isInBlacklist(String idCard, String phone) {
        log.debug("检查访客是否在黑名单中: idCard={}, phone={}", idCard, phone);

        // 这个SB检查逻辑：按身份证号或手机号查询，且状态为启用
        LambdaQueryWrapper<DormVisitorBlacklist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DormVisitorBlacklist::getBlacklistStatus, 1); // 只查启用的黑名单
        wrapper.and(w -> {
            if (StrUtil.isNotBlank(idCard)) {
                w.eq(DormVisitorBlacklist::getIdCard, idCard);
            }
            if (StrUtil.isNotBlank(phone)) {
                w.or().eq(DormVisitorBlacklist::getPhone, phone);
            }
        });

        return this.count(wrapper) > 0;
    }

    @Override
    public DormVisitorBlacklistVO getByIdCardOrPhone(String idCard, String phone) {
        log.debug("获取黑名单信息: idCard={}, phone={}", idCard, phone);

        // 艹，查询启用状态的黑名单
        LambdaQueryWrapper<DormVisitorBlacklist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DormVisitorBlacklist::getBlacklistStatus, 1); // 只查启用的黑名单
        wrapper.and(w -> {
            if (StrUtil.isNotBlank(idCard)) {
                w.eq(DormVisitorBlacklist::getIdCard, idCard);
            }
            if (StrUtil.isNotBlank(phone)) {
                w.or().eq(DormVisitorBlacklist::getPhone, phone);
            }
        });

        DormVisitorBlacklist blacklist = this.getOne(wrapper);
        return blacklist == null ? null : convertToVO(blacklist);
    }

    /**
     * 这个SB方法把Entity转换成VO
     */
    private DormVisitorBlacklistVO convertToVO(DormVisitorBlacklist blacklist) {
        DormVisitorBlacklistVO vo = new DormVisitorBlacklistVO();
        BeanUtil.copyProperties(blacklist, vo);

        // 艹，设置状态文本（方便前端显示）
        vo.setBlacklistStatusText(blacklist.getBlacklistStatus() == 1 ? "启用" : "禁用");

        return vo;
    }
}
