package com.smartcampus.notice.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.notice.dto.NoticeCreateDTO;
import com.smartcampus.notice.dto.NoticePublishDTO;
import com.smartcampus.notice.dto.NoticeQueryDTO;
import com.smartcampus.notice.dto.NoticeUpdateDTO;
import com.smartcampus.notice.entity.Notice;
import com.smartcampus.notice.enums.NoticePublishStatus;
import com.smartcampus.notice.mapper.NoticeMapper;
import com.smartcampus.notice.service.MessageService;
import com.smartcampus.notice.service.NoticeService;
import com.smartcampus.notice.vo.NoticeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知公告业务逻辑实现
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {

    private final NoticeTargetFilterService targetFilterService;
    private final com.smartcampus.system.service.RoleService roleService;
    private final com.smartcampus.system.service.UserRoleService userRoleService;
    private final com.smartcampus.system.service.UserService userService;
    private final MessageService messageService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(NoticeCreateDTO dto) {
        // 创建通知实体
        Notice notice = BeanUtil.copyProperties(dto, Notice.class);
        notice.setPublishStatus(NoticePublishStatus.DRAFT.name());
        notice.setStatus("ACTIVE");
        notice.setTotalReceivers(0);
        notice.setReadCount(0);

        // 设置发布人信息
        Long currentUserId = SecurityUtils.getCurrentUserId();
        String currentUsername = SecurityUtils.getCurrentUsername();
        notice.setPublisherId(currentUserId);
        notice.setPublisherName(currentUsername);

        // 保存通知
        this.save(notice);

        log.info("创建通知成功，通知ID: {}, 标题: {}", notice.getId(), notice.getTitle());
        return notice.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(NoticeUpdateDTO dto) {
        // 查询通知
        Notice notice = this.getById(dto.getId());
        if (notice == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "通知不存在");
        }

        // 仅草稿状态可更新
        if (!NoticePublishStatus.DRAFT.name().equals(notice.getPublishStatus())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "仅草稿状态的通知可以修改");
        }

        // 更新通知信息
        BeanUtil.copyProperties(dto, notice, "id", "publishStatus", "status", "totalReceivers", "readCount");
        this.updateById(notice);

        log.info("更新通知成功，通知ID: {}", dto.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(NoticePublishDTO dto) {
        // 查询通知
        Notice notice = this.getById(dto.getId());
        if (notice == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "通知不存在");
        }

        // 检查通知状态
        if (NoticePublishStatus.PUBLISHED.name().equals(notice.getPublishStatus())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "通知已发布，无需重复发布");
        }

        // 判断是否定时发布
        LocalDateTime publishTime = dto.getPublishTime();
        if (publishTime != null && publishTime.isAfter(LocalDateTime.now())) {
            // 定时发布
            notice.setPublishStatus(NoticePublishStatus.SCHEDULED.name());
            notice.setPublishTime(publishTime);
            this.updateById(notice);
            log.info("定时发布通知成功，通知ID: {}, 发布时间: {}", dto.getId(), publishTime);
        } else {
            // 立即发布
            notice.setPublishStatus(NoticePublishStatus.PUBLISHED.name());
            notice.setPublishTime(LocalDateTime.now());
            this.updateById(notice);

            // 推送消息给目标用户
            messageService.pushNoticeToUsers(notice);

            log.info("发布通知成功，通知ID: {}, 推送人数: {}", dto.getId(), notice.getTotalReceivers());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revoke(Long id) {
        // 查询通知
        Notice notice = this.getById(id);
        if (notice == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "通知不存在");
        }

        // 仅已发布状态可撤回
        if (!NoticePublishStatus.PUBLISHED.name().equals(notice.getPublishStatus())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "仅已发布的通知可以撤回");
        }

        // 更新为草稿状态
        notice.setPublishStatus(NoticePublishStatus.DRAFT.name());
        this.updateById(notice);


        log.info("撤回通知成功，通知ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        // 查询通知
        Notice notice = this.getById(id);
        if (notice == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "通知不存在");
        }

        // 软删除
        notice.setStatus("DELETED");
        this.updateById(notice);

        log.info("删除通知成功，通知ID: {}", id);
    }

    @Override
    public PageResult<NoticeVO> pageQuery(NoticeQueryDTO queryDTO) {
        // 构建查询条件
        LambdaQueryWrapper<Notice> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StrUtil.isNotBlank(queryDTO.getTitle()), Notice::getTitle, queryDTO.getTitle())
                .eq(StrUtil.isNotBlank(queryDTO.getNoticeType()), Notice::getNoticeType, queryDTO.getNoticeType())
                .eq(StrUtil.isNotBlank(queryDTO.getPublishStatus()), Notice::getPublishStatus, queryDTO.getPublishStatus())
                .like(StrUtil.isNotBlank(queryDTO.getPublishDept()), Notice::getPublishDept, queryDTO.getPublishDept())
                .eq(StrUtil.isNotBlank(queryDTO.getStatus()), Notice::getStatus, queryDTO.getStatus())
                .ne(Notice::getStatus, "DELETED")
                .orderByDesc(Notice::getCreateTime);

        // 分页查询
        Page<Notice> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        Page<Notice> resultPage = this.page(page, queryWrapper);

        // 转换为VO
        List<NoticeVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .toList();

        return PageResult.of(voList, resultPage.getTotal());
    }

    @Override
    public NoticeVO getNoticeVoById(Long id) {
        Notice notice = this.getById(id);
        if (notice == null || "DELETED".equals(notice.getStatus())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "通知不存在");
        }
        return convertToVO(notice);
    }

    @Override
    public PageResult<NoticeVO> myNotices(NoticeQueryDTO queryDTO) {
        // 1. 查询所有已发布的通知
        queryDTO.setPublishStatus(NoticePublishStatus.PUBLISHED.name());
        queryDTO.setStatus("ACTIVE");
        PageResult<NoticeVO> allNotices = this.pageQuery(queryDTO);

        // 2. 获取当前用户信息
        Long currentUserId = SecurityUtils.getCurrentUserId();
        com.smartcampus.system.entity.User currentUser = userService.getUserById(currentUserId);
        if (currentUser == null) {
            log.warn("获取当前用户失败, userId: {}", currentUserId);
            return allNotices; // 用户不存在,返回所有通知
        }

        // 3. 获取当前用户的角色列表
        List<String> userRoles = getUserRoleKeys(currentUserId);

        // 4. 过滤通知：仅返回对当前用户可见的通知
        List<NoticeVO> filteredNotices = allNotices.getRecords().stream()
            .filter(noticeVO -> {
                Notice notice = this.getById(noticeVO.getId());
                return notice != null && targetFilterService.isNoticeVisibleToUser(notice, currentUser, userRoles);
            })
            .toList();

        // 5. 返回过滤后的结果
        return PageResult.of(filteredNotices, allNotices.getTotal());
    }

    /**
     * 转换为VO
     *
     * @param notice 通知实体
     * @return 通知VO
     */
    private NoticeVO convertToVO(Notice notice) {
        NoticeVO vo = BeanUtil.copyProperties(notice, NoticeVO.class);

        // 计算阅读率
        if (notice.getTotalReceivers() != null && notice.getTotalReceivers() > 0) {
            double readRate = (double) notice.getReadCount() / notice.getTotalReceivers() * 100;
            vo.setReadRate(Math.round(readRate * 100.0) / 100.0); // 保留两位小数
        } else {
            vo.setReadRate(0.0);
        }

        // 设置描述信息（可选，前端也可以自己转换）
        // vo.setNoticeTypeDesc(getNoticeTypeDesc(notice.getNoticeType()));
        // vo.setPublishStatusDesc(getPublishStatusDesc(notice.getPublishStatus()));

        return vo;
    }

    /**
     * 获取用户的角色键列表
     *
     * @param userId 用户ID
     * @return 用户角色键列表
     */
    private List<String> getUserRoleKeys(Long userId) {
        if (userId == null) {
            return List.of();
        }
        
        return userRoleService.getUserRoleIds(userId).stream()
            .map(roleId -> roleService.getRoleById(roleId))
            .filter(role -> role != null)
            .map(role -> role.getRoleKey())
            .toList();
    }
}
