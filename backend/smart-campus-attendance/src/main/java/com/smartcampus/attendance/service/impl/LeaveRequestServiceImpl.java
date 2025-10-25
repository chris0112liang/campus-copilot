package com.smartcampus.attendance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.attendance.dto.LeaveRequestCreateDTO;
import com.smartcampus.attendance.entity.LeaveRequest;
import com.smartcampus.attendance.mapper.LeaveRequestMapper;
import com.smartcampus.attendance.service.LeaveRequestService;
import com.smartcampus.attendance.vo.LeaveRequestVO;
import com.smartcampus.common.model.dto.request.PageQuery;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 请假服务实现类
 *
 * 艹，这个服务负责处理学生请假申请、审批、取消等功能
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LeaveRequestServiceImpl extends ServiceImpl<LeaveRequestMapper, LeaveRequest> implements LeaveRequestService {

    private final UserService userService;

    /**
     * 提交请假申请
     *
     * 艹，学生提交请假申请，自动计算请假天数
     *
     * @param dto 请假信息
     * @return 请假申请ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createLeaveRequest(LeaveRequestCreateDTO dto) {
        // 1. 获取当前登录学生信息
        Long studentId = SecurityUtils.getCurrentUserId();
        User student = userService.getUserById(studentId);
        if (student == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 2. 验证时间范围
        if (dto.getStartTime().isAfter(dto.getEndTime())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "开始时间不能晚于结束时间，这个憨批逻辑都不懂？");
        }

        // 3. 计算请假天数（小时数 / 24，保留1位小数）
        Duration duration = Duration.between(dto.getStartTime(), dto.getEndTime());
        double hours = duration.toHours();
        BigDecimal leaveDays = BigDecimal.valueOf(hours / 24.0).setScale(1, RoundingMode.HALF_UP);

        // 4. 创建请假申请
        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setStudentId(studentId);
        leaveRequest.setStudentName(student.getRealName());
        leaveRequest.setStudentNo(student.getUsername()); // 假设username是学号
        leaveRequest.setClassName(student.getClassName()); // 从User实体获取班级名称
        leaveRequest.setLeaveType(dto.getLeaveType());
        leaveRequest.setStartTime(dto.getStartTime());
        leaveRequest.setEndTime(dto.getEndTime());
        leaveRequest.setLeaveDays(leaveDays);
        leaveRequest.setReason(dto.getReason());
        leaveRequest.setAttachmentIds(dto.getAttachmentIds());
        leaveRequest.setStatus("PENDING"); // 默认待审批
        leaveRequest.setIsUsed(false);
        leaveRequest.setUsedCount(0);

        this.save(leaveRequest);

        log.info("提交请假申请成功: studentId={}, leaveType={}, days={}", studentId, dto.getLeaveType(), leaveDays);
        return leaveRequest.getId();
    }

    /**
     * 审批请假申请
     *
     * 艹，辅导员/班主任审批学生的请假申请
     *
     * @param id 请假ID
     * @param approved 是否通过
     * @param comment 审批意见
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveLeaveRequest(Long id, Boolean approved, String comment) {
        // 1. 查询请假申请
        LeaveRequest leaveRequest = this.getById(id);
        if (leaveRequest == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请假申请不存在");
        }

        // 2. 验证状态（只有待审批的才能审批）
        if (!"PENDING".equals(leaveRequest.getStatus())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "该请假申请已审批，别tm重复审批");
        }

        // 3. 获取当前审批人信息
        Long approverId = SecurityUtils.getCurrentUserId();
        User approver = userService.getUserById(approverId);
        if (approver == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 4. 更新审批信息
        leaveRequest.setStatus(approved ? "APPROVED" : "REJECTED");
        leaveRequest.setApproverId(approverId);
        leaveRequest.setApproverName(approver.getRealName());
        leaveRequest.setApproveTime(LocalDateTime.now());
        leaveRequest.setApproveComment(comment);

        this.updateById(leaveRequest);

        log.info("审批请假申请: id={}, approved={}, approverId={}", id, approved, approverId);
    }

    /**
     * 取消请假申请
     *
     * 艹，学生自己取消请假申请（只能取消待审批或已通过但未使用的）
     *
     * @param id 请假ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelLeaveRequest(Long id) {
        // 1. 查询请假申请
        LeaveRequest leaveRequest = this.getById(id);
        if (leaveRequest == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请假申请不存在");
        }

        // 2. 验证是否是本人的申请
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!currentUserId.equals(leaveRequest.getStudentId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只能取消自己的请假申请");
        }

        // 3. 验证状态（只有待审批或已通过但未使用的才能取消）
        if ("CANCELLED".equals(leaveRequest.getStatus())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "该请假申请已取消");
        }

        if ("REJECTED".equals(leaveRequest.getStatus())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "已拒绝的申请无需取消");
        }

        if (Boolean.TRUE.equals(leaveRequest.getIsUsed())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "已使用的请假申请不能取消");
        }

        // 4. 更新状态为已取消
        leaveRequest.setStatus("CANCELLED");
        this.updateById(leaveRequest);

        log.info("取消请假申请: id={}, studentId={}", id, currentUserId);
    }

    /**
     * 分页查询请假记录（教师端）
     *
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @Override
    public PageResult<LeaveRequestVO> pageQuery(PageQuery pageQuery) {
        // 构建查询条件（按创建时间倒序）
        LambdaQueryWrapper<LeaveRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(LeaveRequest::getCreateTime);

        // 分页查询
        Page<LeaveRequest> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        Page<LeaveRequest> resultPage = this.page(page, wrapper);

        // 转换为VO
        List<LeaveRequestVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, resultPage.getTotal());
    }

    /**
     * 查询我的请假记录（学生端）
     *
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @Override
    public PageResult<LeaveRequestVO> myLeaveRequests(PageQuery pageQuery) {
        Long studentId = SecurityUtils.getCurrentUserId();

        // 构建查询条件（只查询自己的，按创建时间倒序）
        LambdaQueryWrapper<LeaveRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LeaveRequest::getStudentId, studentId)
               .orderByDesc(LeaveRequest::getCreateTime);

        // 分页查询
        Page<LeaveRequest> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        Page<LeaveRequest> resultPage = this.page(page, wrapper);

        // 转换为VO
        List<LeaveRequestVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, resultPage.getTotal());
    }

    /**
     * 根据ID查询请假详情（返回VO）
     *
     * @param id 请假ID
     * @return 请假详情VO
     */
    @Override
    public LeaveRequestVO getVOById(Long id) {
        LeaveRequest leaveRequest = this.getById(id);
        if (leaveRequest == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "请假记录不存在");
        }
        return convertToVO(leaveRequest);
    }

    /**
     * 转换为VO
     *
     * @param leaveRequest 请假实体
     * @return VO
     */
    private LeaveRequestVO convertToVO(LeaveRequest leaveRequest) {
        LeaveRequestVO vo = new LeaveRequestVO();
        BeanUtils.copyProperties(leaveRequest, vo);
        return vo;
    }
}
