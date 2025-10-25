package com.smartcampus.attendance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.attendance.dto.AttendanceQueryDTO;
import com.smartcampus.attendance.dto.CheckInDTO;
import com.smartcampus.attendance.entity.Attendance;
import com.smartcampus.attendance.entity.SignCode;
import com.smartcampus.attendance.mapper.AttendanceMapper;
import com.smartcampus.attendance.service.AttendanceService;
import com.smartcampus.attendance.service.SignCodeService;
import com.smartcampus.attendance.vo.AttendanceVO;
import com.smartcampus.attendance.vo.AttendanceStatisticsVO;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.service.CourseService;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.RoleService;
import com.smartcampus.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 考勤服务实现类
 *
 * 艹，这个服务负责处理学生签到、考勤记录查询、手动录入等功能
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl extends ServiceImpl<AttendanceMapper, Attendance> implements AttendanceService {

    private final SignCodeService signCodeService;
    private final UserService userService;
    private final RoleService roleService;
    private final CourseService courseService;

    /**
     * 学生签到
     *
     * 艹，这个憨批方法处理学生的签到请求，验证签到码、判断迟到、记录考勤
     *
     * @param dto 签到信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkIn(CheckInDTO dto) {
        // 1. 获取当前登录学生信息
        Long studentId = SecurityUtils.getCurrentUserId();
        User student = userService.getUserById(studentId);
        if (student == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 2. 验证签到码是否有效
        SignCode signCode = signCodeService.validateSignCode(dto.getCourseId(), dto.getSignCode());
        if (signCode == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "签到码无效或已过期");
        }

        // 3. 检查是否已经签到过（今天 + 这节课）
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attendance::getStudentId, studentId)
               .eq(Attendance::getCourseId, dto.getCourseId())
               .eq(Attendance::getAttendanceDate, LocalDate.now());

        long count = this.count(wrapper);
        if (count > 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "今天这节课你已经签到过了，别tm重复签");
        }

        // 4. 判断是否迟到（签到时间超过有效开始时间5分钟）
        LocalDateTime now = LocalDateTime.now();
        long lateMinutes = ChronoUnit.MINUTES.between(signCode.getValidStartTime(), now);
        String attendanceStatus = "PRESENT"; // 默认正常
        if (lateMinutes > 5) {
            attendanceStatus = "LATE"; // 迟到
        }

        // 5. 创建考勤记录
        Attendance attendance = new Attendance();
        attendance.setCourseId(dto.getCourseId());
        attendance.setStudentId(studentId);
        attendance.setStudentName(student.getRealName());
        attendance.setTeacherId(signCode.getTeacherId());
        attendance.setAttendanceDate(LocalDate.now());
        attendance.setAttendanceStatus(attendanceStatus);
        attendance.setCheckInMethod("SIGN_CODE");
        attendance.setCheckInTime(now);
        attendance.setCheckInLocation(dto.getLocation());
        attendance.setSignCode(dto.getSignCode());
        attendance.setLateMinutes(lateMinutes > 5 ? (int) lateMinutes : 0);
        attendance.setIsWarned(false);

        this.save(attendance);

        // 6. 更新签到码的已签到学生数
        signCode.setCheckedStudents(signCode.getCheckedStudents() + 1);
        signCodeService.updateById(signCode);

        log.info("学生签到成功: studentId={}, courseId={}, status={}", studentId, dto.getCourseId(), attendanceStatus);
    }

    /**
     * 分页查询考勤记录（教师端）
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @Override
    public PageResult<AttendanceVO> pageQuery(AttendanceQueryDTO queryDTO) {
        // 构建查询条件
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(queryDTO.getCourseId() != null, Attendance::getCourseId, queryDTO.getCourseId())
               .eq(queryDTO.getStudentId() != null, Attendance::getStudentId, queryDTO.getStudentId())
               .eq(queryDTO.getAttendanceStatus() != null, Attendance::getAttendanceStatus, queryDTO.getAttendanceStatus())
               .ge(queryDTO.getStartDate() != null, Attendance::getAttendanceDate, queryDTO.getStartDate())
               .le(queryDTO.getEndDate() != null, Attendance::getAttendanceDate, queryDTO.getEndDate())
               .orderByDesc(Attendance::getAttendanceDate)
               .orderByDesc(Attendance::getCheckInTime);

        // 分页查询
        Page<Attendance> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        Page<Attendance> resultPage = this.page(page, wrapper);

        // 转换为VO
        List<AttendanceVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, resultPage.getTotal());
    }

    /**
     * 查询我的考勤记录（学生端）
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @Override
    public PageResult<AttendanceVO> myAttendance(AttendanceQueryDTO queryDTO) {
        Long studentId = SecurityUtils.getCurrentUserId();

        // 强制设置为当前学生ID
        queryDTO.setStudentId(studentId);

        return this.pageQuery(queryDTO);
    }

    /**
     * 教师手动录入考勤
     *
     * 艹，这个方法用于教师手动点名录入考勤，比如旷课、补签等
     *
     * @param courseId 课程ID
     * @param studentId 学生ID
     * @param status 考勤状态
     * @param remark 备注
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void manualRecord(Long courseId, Long studentId, LocalDate attendanceDate, String status, String remark) {
        // 1. 验证当前用户是否是教师，并验证是否有权限操作该课程
        Long teacherId = SecurityUtils.getCurrentUserId();
        
        User currentUser = userService.getUserById(teacherId);
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        
        // 验证是否是教师或管理员
        List<String> roleKeys = roleService.getRoleKeysByUserId(teacherId);
        boolean isTeacherOrAdmin = roleKeys.stream()
                .anyMatch(roleKey -> "TEACHER".equals(roleKey) || "ADMIN".equals(roleKey));
        
        if (!isTeacherOrAdmin) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只有教师和管理员可以手动记录考勤");
        }
        
        log.info("手动记录考勤权限验证：userId={}, roles={}", teacherId, roleKeys);
        
        // 如果是教师（非管理员），验证是否是该课程的任课教师
        boolean isAdmin = roleKeys.contains("ADMIN");
        if (!isAdmin) {
            // 查询课程信息验证教师权限
            Course course = courseService.getById(courseId);
            if (course == null) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "课程不存在");
            }
            
            if (!course.getTeacherId().equals(teacherId)) {
                throw new BusinessException(ErrorCode.FORBIDDEN, "您不是该课程的任课教师");
            }
            
            log.info("教师权限验证通过：teacherId={}, courseId={}", teacherId, courseId);
        } else {
            log.info("管理员权限，跳过课程教师验证");
        }

        // 2. 获取学生信息
        User student = userService.getUserById(studentId);
        if (student == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 3. 检查今天是否已有记录
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attendance::getStudentId, studentId)
               .eq(Attendance::getCourseId, courseId)
               .eq(Attendance::getAttendanceDate, attendanceDate);

        Attendance existing = this.getOne(wrapper);
        if (existing != null) {
            // 如果已存在记录，更新状态
            existing.setAttendanceStatus(status);
            existing.setRemark(remark);
            this.updateById(existing);
            log.info("更新考勤记录: studentId={}, courseId={}, status={}", studentId, courseId, status);
        } else {
            // 创建新记录
            Attendance attendance = new Attendance();
            attendance.setCourseId(courseId);
            attendance.setStudentId(studentId);
            attendance.setStudentName(student.getRealName());
            attendance.setTeacherId(teacherId);
            attendance.setAttendanceDate(attendanceDate);
            attendance.setAttendanceStatus(status);
            attendance.setCheckInMethod("MANUAL");
            attendance.setRemark(remark);
            attendance.setIsWarned(false);

            this.save(attendance);
            log.info("手动录入考勤: studentId={}, courseId={}, status={}", studentId, courseId, status);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAttendanceStatus(Long id, String status, String remark) {
        Attendance attendance = this.getById(id);
        if (attendance == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "考勤记录不存在");
        }
        attendance.setAttendanceStatus(status);
        attendance.setRemark(remark);
        this.updateById(attendance);
        log.info("更新考勤记录状态: id={}, status={}", id, status);
    }

    @Override
    public AttendanceStatisticsVO getStatistics(Long studentId, Long courseId, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(studentId != null, Attendance::getStudentId, studentId)
               .eq(courseId != null, Attendance::getCourseId, courseId)
               .ge(startDate != null, Attendance::getAttendanceDate, startDate)
               .le(endDate != null, Attendance::getAttendanceDate, endDate);

        List<Attendance> records = this.list(wrapper);
        int total = records.size();

        if (total == 0) {
            return AttendanceStatisticsVO.builder()
                    .total(0).present(0).late(0).earlyLeave(0).absent(0).leave(0)
                    .attendanceRate(java.math.BigDecimal.ZERO)
                    .lateRate(java.math.BigDecimal.ZERO)
                    .absentRate(java.math.BigDecimal.ZERO)
                    .build();
        }

        int present = (int) records.stream().filter(r -> "PRESENT".equals(r.getAttendanceStatus())).count();
        int late = (int) records.stream().filter(r -> "LATE".equals(r.getAttendanceStatus())).count();
        int earlyLeave = (int) records.stream().filter(r -> "EARLY_LEAVE".equals(r.getAttendanceStatus())).count();
        int absent = (int) records.stream().filter(r -> "ABSENT".equals(r.getAttendanceStatus())).count();
        int leave = (int) records.stream().filter(r -> "LEAVE".equals(r.getAttendanceStatus())).count();

        java.math.BigDecimal attendanceRate = java.math.BigDecimal.valueOf(present).multiply(java.math.BigDecimal.valueOf(100))
                .divide(java.math.BigDecimal.valueOf(total), 2, java.math.RoundingMode.HALF_UP);
        java.math.BigDecimal lateRate = java.math.BigDecimal.valueOf(late).multiply(java.math.BigDecimal.valueOf(100))
                .divide(java.math.BigDecimal.valueOf(total), 2, java.math.RoundingMode.HALF_UP);
        java.math.BigDecimal absentRate = java.math.BigDecimal.valueOf(absent).multiply(java.math.BigDecimal.valueOf(100))
                .divide(java.math.BigDecimal.valueOf(total), 2, java.math.RoundingMode.HALF_UP);

        return AttendanceStatisticsVO.builder()
                .total(total).present(present).late(late).earlyLeave(earlyLeave).absent(absent).leave(leave)
                .attendanceRate(attendanceRate).lateRate(lateRate).absentRate(absentRate)
                .build();
    }

    private AttendanceVO convertToVO(Attendance attendance) {
        AttendanceVO vo = new AttendanceVO();
        BeanUtils.copyProperties(attendance, vo);
        return vo;
    }
}
