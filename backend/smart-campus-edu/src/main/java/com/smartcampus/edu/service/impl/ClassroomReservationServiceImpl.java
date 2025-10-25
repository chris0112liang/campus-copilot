package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.edu.entity.Classroom;
import com.smartcampus.edu.entity.ClassroomReservation;
import com.smartcampus.edu.mapper.ClassroomMapper;
import com.smartcampus.edu.mapper.ClassroomReservationMapper;
import com.smartcampus.edu.service.ClassroomReservationService;
import com.smartcampus.edu.vo.ClassroomReservationVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 教室预约服务实现
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教室预约业务逻辑实现
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ClassroomReservationServiceImpl implements ClassroomReservationService {

    private final ClassroomReservationMapper reservationMapper;
    private final ClassroomMapper classroomMapper;
    private final UserService userService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createReservation(ClassroomReservation reservation, Long applyBy) {
        log.info("创建教室预约，申请人ID: {}, 教室ID: {}, 日期: {}",
                applyBy, reservation.getClassroomId(), reservation.getReservationDate());

        // 1. 校验教室是否存在
        Classroom classroom = classroomMapper.selectById(reservation.getClassroomId());
        if (classroom == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "教室不存在");
        }

        // 2. 校验教室状态
        if (classroom.getStatus() != 1) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "教室当前不可用");
        }

        // 3. 校验预约日期（不能预约过去的日期）
        if (reservation.getReservationDate().isBefore(LocalDate.now())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "不能预约过去的日期");
        }

        // 4. 校验节次范围
        if (reservation.getPeriodStart() > reservation.getPeriodEnd()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "开始节次不能大于结束节次");
        }

        // 5. 检查冲突
        boolean hasConflict = checkReservationConflict(
                reservation.getClassroomId(),
                reservation.getReservationDate(),
                reservation.getPeriodStart(),
                reservation.getPeriodEnd(),
                null
        );

        if (hasConflict) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "该时段已被预约，请选择其他时段");
        }

        // 6. 校验教室容量
        if (reservation.getParticipantCount() != null && reservation.getParticipantCount() > classroom.getCapacity()) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,
                    "参与人数超过教室容量（教室容量：" + classroom.getCapacity() + "人）");
        }

        // 7. 设置申请信息
        reservation.setApplyBy(applyBy);
        reservation.setApplyTime(LocalDateTime.now());
        reservation.setStatus(0); // 待审批

        // 8. 保存预约记录
        reservationMapper.insert(reservation);

        log.info("教室预约创建成功，预约ID: {}", reservation.getId());
        return reservation.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelReservation(Long id, Long userId) {
        log.info("取消教室预约，预约ID: {}, 操作人ID: {}", id, userId);

        // 1. 查询预约记录
        ClassroomReservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "预约记录不存在");
        }

        // 2. 权限校验（只有申请人可以取消）
        if (!reservation.getApplyBy().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只有申请人可以取消预约");
        }

        // 3. 状态校验（只有待审批和已通过的可以取消）
        if (reservation.getStatus() != 0 && reservation.getStatus() != 1) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "当前状态不支持取消操作");
        }

        // 4. 更新状态为已取消
        reservation.setStatus(3);
        reservationMapper.updateById(reservation);

        log.info("教室预约取消成功，预约ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveReservation(Long id, Boolean approved, Long approveBy, String approveRemark) {
        log.info("审批教室预约，预约ID: {}, 审批人ID: {}, 审批结果: {}", id, approveBy, approved);

        // 1. 查询预约记录
        ClassroomReservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "预约记录不存在");
        }

        // 2. 状态校验（只有待审批的才能审批）
        if (reservation.getStatus() != 0) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "该预约已审批，无需重复操作");
        }

        // 3. 如果通过，再次检查冲突（防止并发预约）
        if (approved) {
            boolean hasConflict = checkReservationConflict(
                    reservation.getClassroomId(),
                    reservation.getReservationDate(),
                    reservation.getPeriodStart(),
                    reservation.getPeriodEnd(),
                    id
            );

            if (hasConflict) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "该时段已被其他预约占用，无法通过审批");
            }
        }

        // 4. 更新审批信息
        reservation.setStatus(approved ? 1 : 2); // 1-已通过，2-已拒绝
        reservation.setApproveBy(approveBy);
        reservation.setApproveTime(LocalDateTime.now());
        reservation.setApproveRemark(approveRemark);

        reservationMapper.updateById(reservation);

        log.info("教室预约审批完成，预约ID: {}, 审批结果: {}", id, approved ? "通过" : "拒绝");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeReservation(Long id, String feedback) {
        log.info("完成教室预约，预约ID: {}", id);

        // 1. 查询预约记录
        ClassroomReservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "预约记录不存在");
        }

        // 2. 状态校验（只有已通过的才能标记完成）
        if (reservation.getStatus() != 1) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "只有已通过的预约才能标记完成");
        }

        // 3. 更新状态为已完成
        reservation.setStatus(4);
        reservation.setFeedback(feedback);
        reservation.setActualEndTime(LocalDateTime.now());

        reservationMapper.updateById(reservation);

        log.info("教室预约标记完成，预约ID: {}", id);
    }

    @Override
    public Page<ClassroomReservationVO> getReservationPage(
            Page<ClassroomReservation> page,
            Long classroomId,
            Integer status,
            Long applyBy,
            LocalDate startDate,
            LocalDate endDate
    ) {
        // 构建查询条件
        LambdaQueryWrapper<ClassroomReservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(classroomId != null, ClassroomReservation::getClassroomId, classroomId)
                .eq(status != null, ClassroomReservation::getStatus, status)
                .eq(applyBy != null, ClassroomReservation::getApplyBy, applyBy)
                .ge(startDate != null, ClassroomReservation::getReservationDate, startDate)
                .le(endDate != null, ClassroomReservation::getReservationDate, endDate)
                .orderByDesc(ClassroomReservation::getCreateTime);

        // 分页查询
        Page<ClassroomReservation> reservationPage = reservationMapper.selectPage(page, wrapper);

        // 转换为VO
        List<ClassroomReservationVO> voList = reservationPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        // 构建分页结果
        Page<ClassroomReservationVO> result = new Page<>(page.getCurrent(), page.getSize(), reservationPage.getTotal());
        result.setRecords(voList);

        return result;
    }

    @Override
    public ClassroomReservationVO getReservationById(Long id) {
        ClassroomReservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "预约记录不存在");
        }
        return convertToVO(reservation);
    }

    @Override
    public List<ClassroomReservationVO> getMyReservations(Long userId, Integer status) {
        LambdaQueryWrapper<ClassroomReservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClassroomReservation::getApplyBy, userId)
                .eq(status != null, ClassroomReservation::getStatus, status)
                .orderByDesc(ClassroomReservation::getCreateTime);

        List<ClassroomReservation> reservations = reservationMapper.selectList(wrapper);
        return reservations.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ClassroomReservationVO> getPendingReservations() {
        LambdaQueryWrapper<ClassroomReservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClassroomReservation::getStatus, 0) // 待审批
                .orderByAsc(ClassroomReservation::getApplyTime);

        List<ClassroomReservation> reservations = reservationMapper.selectList(wrapper);
        return reservations.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public boolean checkReservationConflict(
            Long classroomId,
            LocalDate reservationDate,
            Integer periodStart,
            Integer periodEnd,
            Long excludeId
    ) {
        LambdaQueryWrapper<ClassroomReservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClassroomReservation::getClassroomId, classroomId)
                .eq(ClassroomReservation::getReservationDate, reservationDate)
                .in(ClassroomReservation::getStatus, 0, 1) // 待审批或已通过
                .ne(excludeId != null, ClassroomReservation::getId, excludeId);

        List<ClassroomReservation> existingReservations = reservationMapper.selectList(wrapper);

        // 检查时间段是否重叠
        for (ClassroomReservation existing : existingReservations) {
            if (isPeriodsOverlap(periodStart, periodEnd, existing.getPeriodStart(), existing.getPeriodEnd())) {
                return true;
            }
        }

        return false;
    }

    @Override
    public List<ClassroomReservation> getReservedPeriods(Long classroomId, LocalDate reservationDate) {
        LambdaQueryWrapper<ClassroomReservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClassroomReservation::getClassroomId, classroomId)
                .eq(ClassroomReservation::getReservationDate, reservationDate)
                .in(ClassroomReservation::getStatus, 0, 1) // 待审批或已通过
                .orderByAsc(ClassroomReservation::getPeriodStart);

        return reservationMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReservation(Long id) {
        log.info("删除教室预约，预约ID: {}", id);

        ClassroomReservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "预约记录不存在");
        }

        reservationMapper.deleteById(id);
        log.info("教室预约删除成功，预约ID: {}", id);
    }

    /**
     * 检查两个时间段是否重叠
     *
     * @param start1 时间段1开始
     * @param end1 时间段1结束
     * @param start2 时间段2开始
     * @param end2 时间段2结束
     * @return 是否重叠
     */
    private boolean isPeriodsOverlap(Integer start1, Integer end1, Integer start2, Integer end2) {
        return !(end1 < start2 || start1 > end2);
    }

    /**
     * 实体转VO
     *
     * @param reservation 预约实体
     * @return 预约VO
     */
    private ClassroomReservationVO convertToVO(ClassroomReservation reservation) {
        ClassroomReservationVO vo = new ClassroomReservationVO();
        BeanUtils.copyProperties(reservation, vo);

        // 查询教室信息
        Classroom classroom = classroomMapper.selectById(reservation.getClassroomId());
        if (classroom != null) {
            vo.setClassroomName(classroom.getName());
            vo.setBuilding(classroom.getBuilding());
        }

        // 查询申请人姓名
        if (reservation.getApplyBy() != null) {
            User applyUser = userService.getUserById(reservation.getApplyBy());
            if (applyUser != null) {
                vo.setApplyByName(applyUser.getRealName());
            }
        }

        // 查询审批人姓名
        if (reservation.getApproveBy() != null) {
            User approveUser = userService.getUserById(reservation.getApproveBy());
            if (approveUser != null) {
                vo.setApproveByName(approveUser.getRealName());
            }
        }

        return vo;
    }
}
