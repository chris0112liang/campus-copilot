package com.smartcampus.attendance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.attendance.dto.GenerateSignCodeDTO;
import com.smartcampus.attendance.entity.SignCode;
import com.smartcampus.attendance.mapper.SignCodeMapper;
import com.smartcampus.attendance.service.SignCodeService;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.mapper.EnrollmentMapper;
import com.smartcampus.edu.service.CourseService;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

/**
 * 签到码服务实现类
 *
 * 艹，这个服务负责生成和验证签到码，教师发起签到时生成6位随机码
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SignCodeServiceImpl extends ServiceImpl<SignCodeMapper, SignCode> implements SignCodeService {

    private final CourseService courseService;
    private final UserService userService;
    private final EnrollmentMapper enrollmentMapper;

    /**
     * 教师发起签到（生成签到码）
     *
     * 艹，这个憨批方法生成6位随机签到码，有效期5分钟
     *
     * @param dto 签到信息
     * @return 签到码
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String generateSignCode(GenerateSignCodeDTO dto) {
        // 1. 获取当前教师信息
        Long teacherId = SecurityUtils.getCurrentUserId();
        User teacher = userService.getUserById(teacherId);
        if (teacher == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 2. 验证课程是否存在
        Course course = courseService.getById(dto.getCourseId());
        if (course == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "课程不存在");
        }

        // 3. 生成6位随机签到码（数字）
        String signCode = generateRandomCode();

        // 4. 计算有效期（默认5分钟）
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime validStartTime = now;
        LocalDateTime validEndTime = now.plusMinutes(dto.getValidMinutes() != null ? dto.getValidMinutes() : 5);

        // 5. 创建签到码记录
        SignCode signCodeEntity = new SignCode();
        signCodeEntity.setCourseId(dto.getCourseId());
        signCodeEntity.setCourseName(course.getCourseName());
        signCodeEntity.setTeacherId(teacherId);
        signCodeEntity.setTeacherName(teacher.getRealName());
        signCodeEntity.setSignCode(signCode);
        signCodeEntity.setValidStartTime(validStartTime);
        signCodeEntity.setValidEndTime(validEndTime);
        signCodeEntity.setIsActive(true);
        
        // 查询应到人数（从选课表统计该课程的选课人数）
        int totalStudents = calculateTotalStudents(dto.getCourseId());
        signCodeEntity.setTotalStudents(totalStudents);
        signCodeEntity.setCheckedStudents(0);

        this.save(signCodeEntity);

        log.info("生成签到码成功: courseId={}, signCode={}, validEndTime={}", dto.getCourseId(), signCode, validEndTime);
        return signCode;
    }

    /**
     * 验证签到码是否有效
     *
     * 艹，这个方法验证签到码是否存在、是否过期、是否激活
     *
     * @param courseId 课程ID
     * @param signCode 签到码
     * @return 签到码实体（如果有效）
     */
    @Override
    public SignCode validateSignCode(Long courseId, String signCode) {
        // 1. 查询签到码
        LambdaQueryWrapper<SignCode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SignCode::getCourseId, courseId)
               .eq(SignCode::getSignCode, signCode)
               .eq(SignCode::getIsActive, true)
               .orderByDesc(SignCode::getCreateTime)
               .last("LIMIT 1");

        SignCode signCodeEntity = this.getOne(wrapper);

        // 2. 验证签到码是否存在
        if (signCodeEntity == null) {
            log.warn("签到码不存在或已失效: courseId={}, signCode={}", courseId, signCode);
            return null;
        }

        // 3. 验证签到码是否在有效期内
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(signCodeEntity.getValidStartTime()) || now.isAfter(signCodeEntity.getValidEndTime())) {
            log.warn("签到码已过期: courseId={}, signCode={}, validEndTime={}", courseId, signCode, signCodeEntity.getValidEndTime());
            return null;
        }

        return signCodeEntity;
    }

    /**
     * 生成6位随机数字签到码
     *
     * @return 6位签到码
     */
    private String generateRandomCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000); // 生成100000-999999之间的随机数
        return String.valueOf(code);
    }

    /**
     * 计算应到人数
     *
     * 从选课表统计该课程的选课人数（排除已退课的学生）
     *
     * @param courseId 课程ID
     * @return 应到人数
     */
    private int calculateTotalStudents(Long courseId) {
        int totalStudents = enrollmentMapper.countByCourseId(courseId);
        log.debug("课程 [{}] 应到人数: {}", courseId, totalStudents);
        return totalStudents;
    }
}
