package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.dto.StudentProfileDTO;
import com.smartcampus.edu.entity.Major;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.mapper.MajorMapper;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import com.smartcampus.edu.service.StudentProfileService;
import com.smartcampus.edu.vo.StudentProfileVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import com.smartcampus.common.util.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 学生档案管理服务实现
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供学生档案的CRUD、查询、统计等功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StudentProfileServiceImpl implements StudentProfileService {

    private final StudentProfileMapper profileMapper;
    private final UserMapper userMapper;
    private final MajorMapper majorMapper;

    @Override
    public PageResult<StudentProfileVO> pageQuery(Page<Object> page, Long majorId, Integer grade, Integer status, String keyword) {
        log.info("分页查询学生档案，专业ID: {}, 年级: {}, 状态: {}, 关键词: {}", majorId, grade, status, keyword);

        LambdaQueryWrapper<StudentProfile> query = new LambdaQueryWrapper<>();

        // 条件筛选
        if (majorId != null) {
            query.eq(StudentProfile::getMajorId, majorId);
        }
        if (grade != null) {
            query.eq(StudentProfile::getGrade, grade);
        }
        if (status != null) {
            query.eq(StudentProfile::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            query.and(wrapper -> wrapper
                    .like(StudentProfile::getStudentNo, keyword)
                    .or().like(StudentProfile::getIdCard, keyword)
            );
        }

        query.orderByDesc(StudentProfile::getCreateTime);

        Page<StudentProfile> profilePage = new Page<>(page.getCurrent(), page.getSize());
        profilePage = profileMapper.selectPage(profilePage, query);

        List<StudentProfileVO> voList = profilePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, profilePage.getTotal());
    }

    @Override
    public StudentProfileVO getByStudentId(Long studentId) {
        log.info("根据学生ID查询档案，学生ID: {}", studentId);

        StudentProfile profile = profileMapper.selectByStudentId(studentId);
        if (profile == null) {
            throw new BusinessException("学生档案不存在");
        }

        return convertToVO(profile);
    }

    @Override
    public StudentProfileVO getByStudentNo(String studentNo) {
        log.info("根据学号查询档案，学号: {}", studentNo);

        LambdaQueryWrapper<StudentProfile> query = new LambdaQueryWrapper<>();
        query.eq(StudentProfile::getStudentNo, studentNo);

        StudentProfile profile = profileMapper.selectOne(query);
        if (profile == null) {
            throw new BusinessException("学生档案不存在");
        }

        return convertToVO(profile);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StudentProfileVO create(StudentProfileDTO dto) {
        log.info("创建学生档案，学生ID: {}, 学号: {}", dto.getStudentId(), dto.getStudentNo());

        // 校验学号唯一性
        LambdaQueryWrapper<StudentProfile> query = new LambdaQueryWrapper<>();
        query.eq(StudentProfile::getStudentNo, dto.getStudentNo());
        long count = profileMapper.selectCount(query);
        if (count > 0) {
            throw new BusinessException("学号已存在");
        }

        // 校验学生用户是否存在
        if (dto.getStudentId() != null) {
            User user = userMapper.selectById(dto.getStudentId());
            if (user == null) {
                throw new BusinessException("学生用户不存在");
            }
        }

        StudentProfile profile = new StudentProfile();
        BeanUtils.copyProperties(dto, profile);
        profile.setCreateTime(LocalDateTime.now());
        profile.setUpdateTime(LocalDateTime.now());

        // 默认状态为在读
        if (profile.getStatus() == null) {
            profile.setStatus(1);
        }

        profileMapper.insert(profile);

        log.info("学生档案创建成功，档案ID: {}", profile.getId());
        return convertToVO(profile);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StudentProfileVO update(Long studentId, StudentProfileDTO dto) {
        log.info("更新学生档案，学生ID: {}", studentId);

        StudentProfile profile = profileMapper.selectByStudentId(studentId);
        if (profile == null) {
            throw new BusinessException("学生档案不存在");
        }

        // 如果修改了学号，校验新学号唯一性
        if (StringUtils.hasText(dto.getStudentNo()) && !dto.getStudentNo().equals(profile.getStudentNo())) {
            LambdaQueryWrapper<StudentProfile> query = new LambdaQueryWrapper<>();
            query.eq(StudentProfile::getStudentNo, dto.getStudentNo());
            long count = profileMapper.selectCount(query);
            if (count > 0) {
                throw new BusinessException("学号已存在");
            }
        }

        BeanUtils.copyProperties(dto, profile, "id", "createTime");
        profile.setUpdateTime(LocalDateTime.now());

        profileMapper.updateById(profile);

        log.info("学生档案更新成功，学生ID: {}", studentId);
        return convertToVO(profile);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long studentId) {
        log.info("删除学生档案，学生ID: {}", studentId);

        StudentProfile profile = profileMapper.selectByStudentId(studentId);
        if (profile == null) {
            throw new BusinessException("学生档案不存在");
        }

        profileMapper.deleteById(profile.getId());

        log.info("学生档案删除成功，学生ID: {}", studentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(List<Long> studentIds) {
        log.info("批量删除学生档案，学生数量: {}", studentIds.size());

        if (studentIds == null || studentIds.isEmpty()) {
            throw new BusinessException("学生ID列表不能为空");
        }

        for (Long studentId : studentIds) {
            StudentProfile profile = profileMapper.selectByStudentId(studentId);
            if (profile != null) {
                profileMapper.deleteById(profile.getId());
            }
        }

        log.info("批量删除学生档案成功，删除数量: {}", studentIds.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long studentId, Integer status) {
        log.info("更新学籍状态，学生ID: {}, 状态: {}", studentId, status);

        if (status < 1 || status > 4) {
            throw new BusinessException("学籍状态值无效，允许值：1-在读，2-休学，3-退学，4-毕业");
        }

        StudentProfile profile = profileMapper.selectByStudentId(studentId);
        if (profile == null) {
            throw new BusinessException("学生档案不存在");
        }

        profile.setStatus(status);
        profile.setUpdateTime(LocalDateTime.now());

        profileMapper.updateById(profile);

        log.info("学籍状态更新成功，学生ID: {}, 新状态: {}", studentId, status);
    }

    @Override
    public long count(Long majorId, Integer grade, Integer status) {
        log.info("统计学生档案数量，专业ID: {}, 年级: {}, 状态: {}", majorId, grade, status);

        LambdaQueryWrapper<StudentProfile> query = new LambdaQueryWrapper<>();

        if (majorId != null) {
            query.eq(StudentProfile::getMajorId, majorId);
        }
        if (grade != null) {
            query.eq(StudentProfile::getGrade, grade);
        }
        if (status != null) {
            query.eq(StudentProfile::getStatus, status);
        }

        return profileMapper.selectCount(query);
    }

    @Override
    public List<StudentProfileVO> getGraduatingStudents() {
        log.info("查询即将毕业的学生");

        // 1. 获取当前年份
        int currentYear = java.time.Year.now().getValue();
        
        // 2. 查询所有在读学生
        LambdaQueryWrapper<StudentProfile> query = new LambdaQueryWrapper<>();
        query.eq(StudentProfile::getStatus, 1) // 在读状态
             .orderByAsc(StudentProfile::getMajorId)
             .orderByAsc(StudentProfile::getStudentNo);
        
        List<StudentProfile> profiles = profileMapper.selectList(query);
        
        // 3. 筛选即将毕业的学生（根据专业学制计算预期毕业年份）
        List<StudentProfileVO> graduatingStudents = new ArrayList<>();
        for (StudentProfile profile : profiles) {
            // 查询专业信息获取学制
            Major major = majorMapper.selectById(profile.getMajorId());
            if (major == null || major.getDuration() == null) {
                log.warn("学生档案专业信息缺失，studentId: {}, majorId: {}", 
                        profile.getStudentId(), profile.getMajorId());
                continue;
            }
            
            // 计算预期毕业年份 = 入学年份 + 学制
            int expectedGraduationYear = profile.getEnrollmentYear() + major.getDuration();
            
            // 如果预期毕业年份是当前年份，则即将毕业
            if (expectedGraduationYear == currentYear) {
                graduatingStudents.add(convertToVO(profile));
            }
        }
        
        log.info("查询到{}名即将毕业的学生", graduatingStudents.size());
        return graduatingStudents;
    }

    @Override
    public StudentProfileVO getMyProfile() {
        Long studentId = SecurityUtils.getCurrentUserId();
        log.info("查询我的档案，学生ID: {}", studentId);

        return getByStudentId(studentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StudentProfileVO updateMyProfile(StudentProfileDTO dto) {
        Long studentId = SecurityUtils.getCurrentUserId();
        log.info("更新我的档案，学生ID: {}", studentId);

        // 学生只能更新部分字段（手机号、邮箱、家庭住址、紧急联系人）
        StudentProfile profile = profileMapper.selectByStudentId(studentId);
        if (profile == null) {
            throw new BusinessException("学生档案不存在");
        }

        // 只允许更新个人联系信息
        if (StringUtils.hasText(dto.getPhone())) {
            profile.setPhone(dto.getPhone());
        }
        if (StringUtils.hasText(dto.getEmail())) {
            profile.setEmail(dto.getEmail());
        }
        if (StringUtils.hasText(dto.getFamilyAddress())) {
            profile.setFamilyAddress(dto.getFamilyAddress());
        }
        if (StringUtils.hasText(dto.getEmergencyContact())) {
            profile.setEmergencyContact(dto.getEmergencyContact());
        }
        if (StringUtils.hasText(dto.getEmergencyPhone())) {
            profile.setEmergencyPhone(dto.getEmergencyPhone());
        }

        profile.setUpdateTime(LocalDateTime.now());
        profileMapper.updateById(profile);

        log.info("我的档案更新成功，学生ID: {}", studentId);
        return convertToVO(profile);
    }

    /**
     * 转换为VO
     *
     * @param profile 学生档案实体
     * @return 学生档案VO
     */
    private StudentProfileVO convertToVO(StudentProfile profile) {
        StudentProfileVO vo = new StudentProfileVO();
        BeanUtils.copyProperties(profile, vo);

        // 查询学生姓名
        if (profile.getStudentId() != null) {
            User user = userMapper.selectById(profile.getStudentId());
            if (user != null) {
                vo.setStudentName(user.getRealName());
            }
        }

        // 学籍状态文本
        if (profile.getStatus() != null) {
            switch (profile.getStatus()) {
                case 1:
                    vo.setStatusText("在读");
                    break;
                case 2:
                    vo.setStatusText("休学");
                    break;
                case 3:
                    vo.setStatusText("退学");
                    break;
                case 4:
                    vo.setStatusText("已毕业");
                    break;
                default:
                    vo.setStatusText("未知");
            }
        }

        // 计算当前年级（入学年份到现在的年数）
        if (profile.getEnrollmentYear() != null) {
            int currentYear = java.time.Year.now().getValue();
            int gradeYear = currentYear - profile.getEnrollmentYear() + 1;
            vo.setCurrentGrade(gradeYear > 0 ? gradeYear : 1);
        }

        return vo;
    }
}
