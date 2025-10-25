package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.dto.ApproveDTO;
import com.smartcampus.edu.dto.EnrollDTO;
import com.smartcampus.edu.dto.WithdrawDTO;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.Enrollment;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.EnrollmentMapper;
import com.smartcampus.edu.service.EnrollmentService;
import com.smartcampus.edu.service.EnrollmentValidationService;
import com.smartcampus.edu.vo.EnrollmentVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import com.smartcampus.common.util.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 选课业务逻辑实现
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class EnrollmentServiceImpl extends ServiceImpl<EnrollmentMapper, Enrollment> implements EnrollmentService {

    private final CourseMapper courseMapper;
    private final UserMapper userMapper;
    private final EnrollmentValidationService validationService;
    private final RedissonClient redissonClient;

    @Override
    @Transactional
    public void enroll(EnrollDTO enrollDTO) {
        // 获取当前登录学生ID
        Long studentId = SecurityUtils.getCurrentUserId();
        log.info("学生选课，学生ID：{}，课程ID：{}", studentId, enrollDTO.getCourseId());

        // ========== Redisson分布式锁保护（防止并发冲突） ==========
        String lockKey = "course:enroll:lock:" + enrollDTO.getCourseId();
        RLock lock = redissonClient.getLock(lockKey);

        try {
            // 尝试获取锁，最多等待10秒，锁自动过期时间30秒
            boolean locked = lock.tryLock(10, 30, TimeUnit.SECONDS);
            if (!locked) {
                throw new BusinessException("系统繁忙，请稍后重试");
            }

            try {
                // ========== 基础校验 ==========
                // 校验1：课程是否存在
                Course course = courseMapper.selectById(enrollDTO.getCourseId());
                if (course == null) {
                    throw new BusinessException("课程不存在");
                }

                // 校验2：选课时间是否在有效期内
                validateEnrollTime(course);

                // 校验3：课程容量是否已满（乐观锁检查）
                int updated = courseMapper.incrementEnrolledWithCapacityCheck(course.getId());
                if (updated == 0) {
                    throw new BusinessException(ErrorCode.COURSE_CAPACITY_FULL);
                }

                // 校验4：是否已选过此课程
                LambdaQueryWrapper<Enrollment> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(Enrollment::getStudentId, studentId)
                            .eq(Enrollment::getCourseId, enrollDTO.getCourseId())
                            .ne(Enrollment::getStatus, 2);  // 排除已退选状态
                Enrollment existingEnrollment = baseMapper.selectOne(queryWrapper);
                if (existingEnrollment != null) {
                    // 回滚课程人数
                    courseMapper.decrementEnrolled(course.getId());
                    throw new BusinessException("您已选过该课程");
                }

                // ========== 高级校验（11项校验逻辑）==========
                try {
                    // 校验5-12：专业限制、年级限制、前置课程、互斥课程、学分上限、数量上限、时间冲突、欠费检查
                    validationService.validateEnrollment(studentId, course);
                } catch (BusinessException e) {
                    // 校验失败，回滚课程人数
                    courseMapper.decrementEnrolled(course.getId());
                    throw e;
                }

                // ========== 全部校验通过，创建选课记录 ==========
                Enrollment enrollment = new Enrollment();
                enrollment.setCourseId(enrollDTO.getCourseId());
                enrollment.setStudentId(studentId);
                enrollment.setSemester(course.getSemester());
                enrollment.setStatus(0); // 待审核状态
                enrollment.setEnrollTime(LocalDateTime.now());
                baseMapper.insert(enrollment);

                log.info("选课成功，选课ID：{}，已通过11项校验（分布式锁保护）", enrollment.getId());

            } finally {
                // 释放锁
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException("选课被中断，请重试");
        } catch (BusinessException e) {
            // 业务异常直接抛出
            throw e;
        } catch (Exception e) {
            log.error("选课异常，学生ID：{}，课程ID：{}", studentId, enrollDTO.getCourseId(), e);
            throw new BusinessException("选课失败，请联系管理员");
        }
    }

    @Override
    @Transactional
    public void withdraw(WithdrawDTO withdrawDTO) {
        // 获取当前登录学生ID
        Long studentId = SecurityUtils.getCurrentUserId();
        log.info("学生退课，学生ID：{}，选课ID：{}", studentId, withdrawDTO.getEnrollmentId());

        Enrollment enrollment = baseMapper.selectById(withdrawDTO.getEnrollmentId());
        if (enrollment == null || !enrollment.getStudentId().equals(studentId)) {
            throw new BusinessException("选课记录不存在或无权操作");
        }

        if (enrollment.getStatus() != 1) {
            throw new BusinessException("选课状态不允许退课");
        }

        // 校验退课时间（如果课程设置了退课截止时间）
        Course course = courseMapper.selectById(enrollment.getCourseId());
        validateDropTime(course);

        courseMapper.decrementEnrolled(enrollment.getCourseId());

        enrollment.setStatus(2); // 标记为已退选
        enrollment.setWithdrawTime(LocalDateTime.now());
        baseMapper.updateById(enrollment);

        log.info("退课成功，选课ID：{}", enrollment.getId());
    }

    @Override
    @Transactional
    public void approve(ApproveDTO approveDTO) {
        log.info("教务审批选课，选课ID：{}，审批状态：{}", approveDTO.getEnrollmentId(), approveDTO.getStatus());
        
        // 权限校验，只有教务管理员能操作
        if (!SecurityUtils.hasAdminRole()) {
            throw new BusinessException("无权限进行审批操作");
        }
        
        Enrollment enrollment = baseMapper.selectById(approveDTO.getEnrollmentId());
        if (enrollment == null) {
            throw new BusinessException("选课记录不存在");
        }
        
        if (enrollment.getStatus() != 0) {
            throw new BusinessException("选课记录状态不是待审核，无法审批");
        }

        enrollment.setStatus(approveDTO.getStatus());
        enrollment.setRemark(approveDTO.getRemark());
        baseMapper.updateById(enrollment);
        
        // 如果审批通过，增加课程已选人数
        if (approveDTO.getStatus() == 1) {
            courseMapper.incrementEnrolled(enrollment.getCourseId(), 1);
        }
    }

    @Override
    public PageResult<EnrollmentVO> getMyEnrollments(Page<Enrollment> page) {
        // 获取当前登录学生ID
        Long studentId = SecurityUtils.getCurrentUserId();
        
        LambdaQueryWrapper<Enrollment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Enrollment::getStudentId, studentId);
        
        Page<Enrollment> enrollmentPage = baseMapper.selectPage(page, queryWrapper);
        List<EnrollmentVO> voList = enrollmentPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, enrollmentPage.getTotal());
    }

    @Override
    public PageResult<EnrollmentVO> pageQuery(Page<Enrollment> page) {
        Page<Enrollment> enrollmentPage = baseMapper.selectPage(page, null);
        List<EnrollmentVO> voList = enrollmentPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, enrollmentPage.getTotal());
    }
    
    /**
     * 将Enrollment实体转换为EnrollmentVO
     *
     * @param enrollment 选课实体
     * @return 选课视图对象
     */
    private EnrollmentVO convertToVO(Enrollment enrollment) {
        EnrollmentVO vo = new EnrollmentVO();
        BeanUtils.copyProperties(enrollment, vo);

        // 查询课程信息
        Course course = courseMapper.selectById(enrollment.getCourseId());
        if (course != null) {
            vo.setCourseName(course.getCourseName());
            vo.setCourseCode(course.getCourseCode());
        }

        // 查询学生信息并设置studentName
        User student = userMapper.selectById(enrollment.getStudentId());
        if (student != null) {
            vo.setStudentName(student.getRealName());
        }

        return vo;
    }

    /**
     * 校验选课时间
     *
     * @param course 课程信息
     * @throws BusinessException 不在选课时段时抛出异常
     */
    private void validateEnrollTime(Course course) {
        // 如果课程没有设置选课时间限制，则不校验
        if (course.getEnrollStartTime() == null && course.getEnrollEndTime() == null) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        // 选课尚未开始
        if (course.getEnrollStartTime() != null && now.isBefore(course.getEnrollStartTime())) {
            throw new BusinessException(ErrorCode.ENROLL_NOT_STARTED);
        }

        // 选课已结束
        if (course.getEnrollEndTime() != null && now.isAfter(course.getEnrollEndTime())) {
            throw new BusinessException(ErrorCode.ENROLL_ENDED);
        }

        log.debug("选课时间校验通过，课程ID：{}，当前时间：{}", course.getId(), now);
    }

    /**
     * 校验退课时间
     *
     * @param course 课程信息
     * @throws BusinessException 超过退课截止时间时抛出异常
     */
    private void validateDropTime(Course course) {
        // 如果课程没有设置退课截止时间，则不校验
        if (course.getDropEndTime() == null) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        // 已超过退课截止时间
        if (now.isAfter(course.getDropEndTime())) {
            throw new BusinessException(ErrorCode.DROP_COURSE_TIMEOUT);
        }

        log.debug("退课时间校验通过，课程ID：{}，当前时间：{}", course.getId(), now);
    }
}