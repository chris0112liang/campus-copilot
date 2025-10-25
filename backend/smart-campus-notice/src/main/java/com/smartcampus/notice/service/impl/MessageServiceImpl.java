package com.smartcampus.notice.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import com.smartcampus.notice.dto.MessageQueryDTO;
import com.smartcampus.notice.entity.Message;
import com.smartcampus.notice.entity.Notice;
import com.smartcampus.notice.enums.MessageReadStatus;
import com.smartcampus.notice.enums.NoticeTargetType;
import com.smartcampus.notice.enums.NoticeType;
import com.smartcampus.notice.mapper.MessageMapper;
import com.smartcampus.notice.mapper.NoticeMapper;
import com.smartcampus.notice.service.MessageService;
import com.smartcampus.notice.vo.MessageVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.entity.UserRole;
import com.smartcampus.system.mapper.UserMapper;
import com.smartcampus.system.mapper.UserRoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 消息中心服务实现
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供消息推送、查询、标记已读等功能的实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    private final MessageMapper messageMapper;
    private final NoticeMapper noticeMapper;
    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final StudentProfileMapper studentProfileMapper;
    
    @Value("${message.recall-time-limit:5}")
    private int recallTimeLimit; // 撤回时限（分钟）

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pushNoticeToUsers(Notice notice) {
        // 根据目标类型查询目标用户列表
        List<User> targetUsers = getTargetUsers(notice);

        if (targetUsers.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "未找到目标用户");
        }

        // 为每个用户创建消息记录
        List<Message> messages = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        String[] channels = notice.getPushChannels().split(",");
        String primaryChannel = channels[0]; // 使用第一个推送渠道

        for (User user : targetUsers) {
            Message message = new Message();
            message.setNoticeId(notice.getId());
            message.setReceiverId(user.getId());
            message.setReceiverName(user.getRealName());
            message.setTitle(notice.getTitle());
            message.setContent(notice.getContent());
            message.setMessageType(notice.getNoticeType());
            message.setReadStatus(MessageReadStatus.UNREAD.name());
            message.setPushStatus("SUCCESS"); // 站内信默认推送成功
            message.setPushChannel(primaryChannel);
            message.setPushTime(now);
            message.setStatus("ACTIVE");
            message.setCreateTime(now);
            message.setUpdateTime(now);

            messages.add(message);
        }

        // 批量插入消息记录
        this.saveBatch(messages);

        // 更新通知的总接收人数
        noticeMapper.updateTotalReceivers(notice.getId(), targetUsers.size());
    }

    /**
     * 根据通知的目标类型查询目标用户
     *
     * @param notice 通知对象
     * @return 目标用户列表
     */
    private List<User> getTargetUsers(Notice notice) {
        String targetType = notice.getTargetType();
        String targetValue = notice.getTargetValue();

        // 全部用户
        if (NoticeTargetType.ALL.name().equals(targetType)) {
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getStatus, 1); // 仅查询启用的用户
            return userMapper.selectList(wrapper);
        }

        // 自定义用户列表
        if (NoticeTargetType.CUSTOM.name().equals(targetType)) {
            if (StrUtil.isBlank(targetValue)) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "自定义推送目标不能为空");
            }
            // 解析用户ID列表（JSON数组格式）
            List<Long> userIds = JSONUtil.toList(targetValue, Long.class);
            if (userIds.isEmpty()) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "自定义推送目标为空");
            }
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(User::getId, userIds);
            wrapper.eq(User::getStatus, 1);
            return userMapper.selectList(wrapper);
        }

        // 按角色推送
        if (NoticeTargetType.ROLE.name().equals(targetType)) {
            if (StrUtil.isBlank(targetValue)) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "推送角色不能为空");
            }
            // 解析角色ID列表（JSON数组格式）
            List<Long> roleIds = JSONUtil.toList(targetValue, Long.class);
            if (roleIds.isEmpty()) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "推送角色为空");
            }

            // 查询角色关联的用户ID列表
            LambdaQueryWrapper<UserRole> urWrapper = new LambdaQueryWrapper<>();
            urWrapper.in(UserRole::getRoleId, roleIds);
            List<UserRole> userRoles = userRoleMapper.selectList(urWrapper);

            if (userRoles.isEmpty()) {
                return new ArrayList<>();
            }

            // 提取用户ID列表（去重）
            List<Long> userIds = userRoles.stream()
                    .map(UserRole::getUserId)
                    .distinct()
                    .collect(Collectors.toList());

            // 查询用户列表
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(User::getId, userIds);
            wrapper.eq(User::getStatus, 1);
            return userMapper.selectList(wrapper);
        }

        // 按专业推送（已实现）
        if (NoticeTargetType.MAJOR.name().equals(targetType)) {
            if (StrUtil.isBlank(targetValue)) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "推送专业不能为空");
            }
            // 解析专业ID列表（JSON数组格式）
            List<Long> majorIds = JSONUtil.toList(targetValue, Long.class);
            if (majorIds.isEmpty()) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "推送专业为空");
            }

            // 查询符合专业条件的学生档案
            LambdaQueryWrapper<StudentProfile> spWrapper = new LambdaQueryWrapper<>();
            spWrapper.in(StudentProfile::getMajorId, majorIds);
            spWrapper.eq(StudentProfile::getStatus, 1); // 仅在读状态的学生
            List<StudentProfile> profiles = studentProfileMapper.selectList(spWrapper);

            if (profiles.isEmpty()) {
                return new ArrayList<>();
            }

            // 提取学生ID列表
            List<Long> studentIds = profiles.stream()
                    .map(StudentProfile::getStudentId)
                    .distinct()
                    .collect(Collectors.toList());

            // 查询用户列表
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(User::getId, studentIds);
            wrapper.eq(User::getStatus, 1);
            return userMapper.selectList(wrapper);
        }

        // 按年级推送（已实现）
        if (NoticeTargetType.GRADE.name().equals(targetType)) {
            if (StrUtil.isBlank(targetValue)) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "推送年级不能为空");
            }
            // 解析年级列表（JSON数组格式）
            List<Integer> grades = JSONUtil.toList(targetValue, Integer.class);
            if (grades.isEmpty()) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "推送年级为空");
            }

            // 查询符合年级条件的学生档案
            LambdaQueryWrapper<StudentProfile> spWrapper = new LambdaQueryWrapper<>();
            spWrapper.in(StudentProfile::getGrade, grades);
            spWrapper.eq(StudentProfile::getStatus, 1); // 仅在读状态的学生
            List<StudentProfile> profiles = studentProfileMapper.selectList(spWrapper);

            if (profiles.isEmpty()) {
                return new ArrayList<>();
            }

            // 提取学生ID列表
            List<Long> studentIds = profiles.stream()
                    .map(StudentProfile::getStudentId)
                    .distinct()
                    .collect(Collectors.toList());

            // 查询用户列表
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(User::getId, studentIds);
            wrapper.eq(User::getStatus, 1);
            return userMapper.selectList(wrapper);
        }

        // 按班级推送（已实现）
        if (NoticeTargetType.CLASS.name().equals(targetType)) {
            if (StrUtil.isBlank(targetValue)) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "推送班级不能为空");
            }
            // 解析班级名称列表（JSON数组格式）
            List<String> classNames = JSONUtil.toList(targetValue, String.class);
            if (classNames.isEmpty()) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "推送班级为空");
            }

            // 查询符合班级条件的学生档案
            LambdaQueryWrapper<StudentProfile> spWrapper = new LambdaQueryWrapper<>();
            spWrapper.in(StudentProfile::getClassName, classNames);
            spWrapper.eq(StudentProfile::getStatus, 1); // 仅在读状态的学生
            List<StudentProfile> profiles = studentProfileMapper.selectList(spWrapper);

            if (profiles.isEmpty()) {
                return new ArrayList<>();
            }

            // 提取学生ID列表
            List<Long> studentIds = profiles.stream()
                    .map(StudentProfile::getStudentId)
                    .distinct()
                    .collect(Collectors.toList());

            // 查询用户列表
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(User::getId, studentIds);
            wrapper.eq(User::getStatus, 1);
            return userMapper.selectList(wrapper);
        }

        throw new BusinessException(ErrorCode.PARAM_ERROR, "不支持的推送目标类型: " + targetType);
    }

    @Override
    public PageResult<MessageVO> pageQuery(MessageQueryDTO queryDTO) {
        // 获取当前用户ID（消息中心只能查询自己的消息）
        Long currentUserId = SecurityUtils.getCurrentUserId();

        // 构造查询条件
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, currentUserId);
        wrapper.eq(Message::getStatus, "ACTIVE"); // 仅查询未删除的消息

        // 消息类型过滤
        if (StrUtil.isNotBlank(queryDTO.getMessageType())) {
            wrapper.eq(Message::getMessageType, queryDTO.getMessageType());
        }

        // 阅读状态过滤
        if (StrUtil.isNotBlank(queryDTO.getReadStatus())) {
            wrapper.eq(Message::getReadStatus, queryDTO.getReadStatus());
        }

        // 按创建时间倒序
        wrapper.orderByDesc(Message::getCreateTime);

        // 分页查询
        Page<Message> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        IPage<Message> pageResult = this.page(page, wrapper);

        // 转换为VO
        List<MessageVO> voList = pageResult.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, pageResult.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long messageId) {
        // 查询消息
        Message message = this.getById(messageId);
        if (message == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "消息不存在");
        }

        // 验证消息所有者
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!message.getReceiverId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作该消息");
        }

        // 如果已读，直接返回
        if (MessageReadStatus.READ.name().equals(message.getReadStatus())) {
            return;
        }

        // 标记为已读
        message.setReadStatus(MessageReadStatus.READ.name());
        message.setReadTime(LocalDateTime.now());
        this.updateById(message);

        // 增加通知的已读人数
        noticeMapper.incrementReadCount(message.getNoticeId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchMarkAsRead(Long[] messageIds) {
        if (messageIds == null || messageIds.length == 0) {
            return;
        }

        Long currentUserId = SecurityUtils.getCurrentUserId();

        // 查询消息列表
        List<Message> messages = this.listByIds(List.of(messageIds));

        // 验证所有消息都属于当前用户
        boolean allOwned = messages.stream()
                .allMatch(msg -> msg.getReceiverId().equals(currentUserId));
        if (!allOwned) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "存在不属于当前用户的消息");
        }

        // 批量更新为已读
        LocalDateTime now = LocalDateTime.now();
        List<Message> toUpdate = messages.stream()
                .filter(msg -> MessageReadStatus.UNREAD.name().equals(msg.getReadStatus()))
                .peek(msg -> {
                    msg.setReadStatus(MessageReadStatus.READ.name());
                    msg.setReadTime(now);
                })
                .collect(Collectors.toList());

        if (!toUpdate.isEmpty()) {
            this.updateBatchById(toUpdate);

            // 增加每个通知的已读人数
            toUpdate.forEach(msg -> noticeMapper.incrementReadCount(msg.getNoticeId()));
        }
    }

    @Override
    public int countUnread(Long userId) {
        return messageMapper.countUnreadByUserId(userId);
    }

    @Override
    public MessageVO getMessageVoById(Long messageId) {
        Message message = this.getById(messageId);
        if (message == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "消息不存在");
        }

        // 验证消息所有者
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!message.getReceiverId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权查看该消息");
        }

        return convertToVO(message);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long messageId) {
        // 查询消息
        Message message = this.getById(messageId);
        if (message == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "消息不存在");
        }

        // 验证消息所有者
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!message.getReceiverId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权删除该消息");
        }

        // 软删除
        message.setStatus("DELETED");
        this.updateById(message);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(Long[] messageIds) {
        if (messageIds == null || messageIds.length == 0) {
            return;
        }

        Long currentUserId = SecurityUtils.getCurrentUserId();

        // 查询消息列表
        List<Message> messages = this.listByIds(List.of(messageIds));

        // 验证所有消息都属于当前用户
        boolean allOwned = messages.stream()
                .allMatch(msg -> msg.getReceiverId().equals(currentUserId));
        if (!allOwned) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "存在不属于当前用户的消息");
        }

        // 批量软删除
        messages.forEach(msg -> msg.setStatus("DELETED"));
        this.updateBatchById(messages);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllAsRead() {
        // 获取当前用户ID
        Long currentUserId = SecurityUtils.getCurrentUserId();

        // 查询当前用户的所有未读消息
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, currentUserId);
        wrapper.eq(Message::getReadStatus, MessageReadStatus.UNREAD.name());
        wrapper.eq(Message::getStatus, "ACTIVE"); // 仅查询未删除的消息
        List<Message> unreadMessages = this.list(wrapper);

        // 如果没有未读消息，直接返回
        if (unreadMessages.isEmpty()) {
            return;
        }

        // 批量更新为已读
        LocalDateTime now = LocalDateTime.now();
        unreadMessages.forEach(msg -> {
            msg.setReadStatus(MessageReadStatus.READ.name());
            msg.setReadTime(now);
        });
        this.updateBatchById(unreadMessages);

        // 增加每个通知的已读人数
        unreadMessages.forEach(msg -> noticeMapper.incrementReadCount(msg.getNoticeId()));
    }

    /**
     * 转换为VO对象
     *
     * @param message 消息实体
     * @return MessageVO
     */
    private MessageVO convertToVO(Message message) {
        MessageVO vo = BeanUtil.copyProperties(message, MessageVO.class);

        // 设置消息类型描述
        try {
            NoticeType noticeType = NoticeType.valueOf(message.getMessageType());
            vo.setMessageTypeDesc(noticeType.getDescription());
        } catch (IllegalArgumentException e) {
            vo.setMessageTypeDesc(message.getMessageType());
        }

        // 设置阅读状态描述
        try {
            MessageReadStatus readStatus = MessageReadStatus.valueOf(message.getReadStatus());
            vo.setReadStatusDesc(readStatus.getDescription());
        } catch (IllegalArgumentException e) {
            vo.setReadStatusDesc(message.getReadStatus());
        }

        return vo;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recallMessage(Long messageId, String reason) {
        // 1. 查询消息
        Message message = messageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "消息不存在");
        }
        
        // 2. 检查是否已撤回
        if (Boolean.TRUE.equals(message.getRecalled())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "消息已被撤回");
        }
        
        // 3. 检查是否是消息发送者（这里假设是通过noticeId关联的通知创建者）
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Notice notice = noticeMapper.selectById(message.getNoticeId());
        if (notice != null && !currentUserId.equals(notice.getPublisherId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只能撤回自己发送的消息");
        }
        
        // 4. 检查撤回时限
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime createTime = message.getCreateTime();
        if (createTime != null && createTime.plusMinutes(recallTimeLimit).isBefore(now)) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, 
                    String.format("超过撤回时限（%d分钟）", recallTimeLimit));
        }
        
        // 5. 执行撤回
        message.setRecalled(true);
        message.setRecallTime(now);
        message.setRecallReason(reason);
        messageMapper.updateById(message);
        
        log.info("消息撤回成功, messageId={}, userId={}, reason={}", messageId, currentUserId, reason);
    }
    
    @Override
    public boolean canRecall(Long messageId) {
        // 1. 查询消息
        Message message = messageMapper.selectById(messageId);
        if (message == null) {
            return false;
        }
        
        // 2. 已撤回的不能再撤回
        if (Boolean.TRUE.equals(message.getRecalled())) {
            return false;
        }
        
        // 3. 检查是否是消息发送者
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Notice notice = noticeMapper.selectById(message.getNoticeId());
        if (notice != null && !currentUserId.equals(notice.getPublisherId())) {
            return false;
        }
        
        // 4. 检查是否在撤回时限内
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime createTime = message.getCreateTime();
        if (createTime != null && createTime.plusMinutes(recallTimeLimit).isBefore(now)) {
            return false;
        }
        
        return true;
    }
}
