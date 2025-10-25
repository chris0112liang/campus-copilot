package com.smartcampus.edu.service.impl;

import com.smartcampus.edu.dto.EnrollmentSupplementRequestDTO;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.Enrollment;
import com.smartcampus.edu.entity.EnrollmentSupplementRecord;
import com.smartcampus.edu.entity.SupplementWindowConfig;
import com.smartcampus.edu.enums.SupplementStatus;
import com.smartcampus.edu.enums.SupplementType;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.EnrollmentMapper;
import com.smartcampus.edu.mapper.EnrollmentSupplementRecordMapper;
import com.smartcampus.edu.service.EnrollmentSupplementService;
import com.smartcampus.edu.service.SupplementWindowConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 补退选管理服务实现
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 3: 补退选管理 - TDD实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnrollmentSupplementServiceImpl implements EnrollmentSupplementService {

    private final EnrollmentSupplementRecordMapper recordMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final CourseMapper courseMapper;
    private final SupplementWindowConfigService configService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EnrollmentSupplementRecord applySupplement(EnrollmentSupplementRequestDTO request) {
        log.info("提交补选申请，学生ID: {}, 课程ID: {}", request.getStudentId(), request.getCourseId());

        SupplementWindowConfig config = getWindowConfig(request.getSemester());

        validateSupplementWindow(config);
        
        // 验证课程容量
        validateCourseCapacity(request.getCourseId(), request.getSemester());

        // 创建补选记录
        EnrollmentSupplementRecord record = new EnrollmentSupplementRecord();
        record.setStudentId(request.getStudentId());
        record.setCourseId(request.getCourseId());
        record.setSemester(request.getSemester());
        record.setType(SupplementType.SUPPLEMENT);
        record.setReason(request.getReason());
        record.setStatus(SupplementStatus.PENDING);
        LocalDateTime now = LocalDateTime.now();
        record.setApplyTime(now);
        record.setCreateTime(now);
        record.setUpdateTime(now);

        recordMapper.insert(record);

        log.info("补选申请提交成功，记录ID: {}", record.getId());
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EnrollmentSupplementRecord applyWithdrawal(EnrollmentSupplementRequestDTO request) {
        log.info("提交退选申请，学生ID: {}, 课程ID: {}", request.getStudentId(), request.getCourseId());

        SupplementWindowConfig config = getWindowConfig(request.getSemester());

        validateWithdrawalWindow(config);
        
        // 验证学生是否已选该课程
        validateStudentEnrolled(request.getStudentId(), request.getCourseId(), request.getSemester());

        // 创建退选记录
        EnrollmentSupplementRecord record = new EnrollmentSupplementRecord();
        record.setStudentId(request.getStudentId());
        record.setCourseId(request.getCourseId());
        record.setSemester(request.getSemester());
        record.setType(SupplementType.WITHDRAWAL);
        record.setReason(request.getReason());
        record.setStatus(SupplementStatus.PENDING);
        LocalDateTime now = LocalDateTime.now();
        record.setApplyTime(now);
        record.setCreateTime(now);
        record.setUpdateTime(now);

        recordMapper.insert(record);

        log.info("退选申请提交成功，记录ID: {}", record.getId());
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EnrollmentSupplementRecord approveSupplement(Long recordId, boolean approved, String comment) {
        log.info("审批补选申请，记录ID: {}, 是否通过: {}", recordId, approved);

        EnrollmentSupplementRecord record = recordMapper.selectById(recordId);
        if (record == null) {
            throw new IllegalArgumentException("补选记录不存在");
        }

        if (record.getStatus() != SupplementStatus.PENDING) {
            throw new IllegalStateException("补选记录已审批，无法重复审批");
        }

        if (approved) {
            validateCourseCapacity(record.getCourseId(), record.getSemester());
        }

        // 更新审批状态
        record.setStatus(approved ? SupplementStatus.APPROVED : SupplementStatus.REJECTED);
        record.setApprovalComment(comment);
        LocalDateTime now = LocalDateTime.now();
        record.setApprovalTime(now);
        record.setUpdateTime(now);

        recordMapper.updateById(record);

        if (approved) {
            Enrollment enrollment = new Enrollment();
            enrollment.setStudentId(record.getStudentId());
            enrollment.setCourseId(record.getCourseId());
            enrollment.setSemester(record.getSemester());
            enrollment.setEnrollTime(now);
            enrollment.setStatus(1);
            enrollment.setCreateTime(now);

            enrollmentMapper.insert(enrollment);
            log.info("补选审批通过，已创建选课记录");

            courseMapper.incrementEnrolled(record.getCourseId(), 1);
        }

        log.info("补选审批完成，状态: {}", record.getStatus());
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EnrollmentSupplementRecord approveWithdrawal(Long recordId, boolean approved, String comment) {
        log.info("审批退选申请，记录ID: {}, 是否通过: {}", recordId, approved);

        EnrollmentSupplementRecord record = recordMapper.selectById(recordId);
        if (record == null) {
            throw new IllegalArgumentException("退选记录不存在");
        }

        if (record.getStatus() != SupplementStatus.PENDING) {
            throw new IllegalStateException("退选记录已审批，无法重复审批");
        }

        // 更新审批状态
        record.setStatus(approved ? SupplementStatus.APPROVED : SupplementStatus.REJECTED);
        record.setApprovalComment(comment);
        LocalDateTime now = LocalDateTime.now();
        record.setApprovalTime(now);
        record.setUpdateTime(now);

        recordMapper.updateById(record);

        if (approved) {
            int deleted = enrollmentMapper.deleteByStudentAndCourse(
                record.getStudentId(),
                record.getCourseId(),
                record.getSemester());
            if (deleted == 0) {
                throw new IllegalStateException("退选审批失败，选课记录不存在");
            }

            courseMapper.incrementEnrolled(record.getCourseId(), -1);
            log.info("退选审批通过，已删除选课记录并释放容量");
        }

        log.info("退选审批完成，状态: {}", record.getStatus());
        return record;
    }

    @Override
    public Map<String, Object> getSupplementStatistics(String semester) {
        log.info("获取补选统计数据，学期: {}", semester);

        Map<String, Object> statistics = new HashMap<>();

        // 统计各状态数量
        int pending = recordMapper.countByStatus(SupplementStatus.PENDING, semester);
        int approved = recordMapper.countByStatus(SupplementStatus.APPROVED, semester);
        int rejected = recordMapper.countByStatus(SupplementStatus.REJECTED, semester);

        statistics.put("totalApply", pending + approved + rejected);
        statistics.put("pending", pending);
        statistics.put("approved", approved);
        statistics.put("rejected", rejected);

        return statistics;
    }

    @Override
    public Map<String, Object> getWithdrawalStatistics(String semester) {
        log.info("获取退选统计数据，学期: {}", semester);

        Map<String, Object> statistics = new HashMap<>();

        // 统计各状态数量
        int pending = recordMapper.countByStatus(SupplementStatus.PENDING, semester);
        int approved = recordMapper.countByStatus(SupplementStatus.APPROVED, semester);
        int rejected = recordMapper.countByStatus(SupplementStatus.REJECTED, semester);

        statistics.put("totalApply", pending + approved + rejected);
        statistics.put("pending", pending);
        statistics.put("approved", approved);
        statistics.put("rejected", rejected);

        return statistics;
    }

    @Override
    public List<EnrollmentSupplementRecord> getRecordsByStudent(Long studentId, String semester) {
        log.info("查询学生补退选记录，学生ID: {}, 学期: {}", studentId, semester);
        return recordMapper.selectByStudentId(studentId, semester);
    }

    @Override
    public List<EnrollmentSupplementRecord> getRecordsByCourse(Long courseId, String semester) {
        log.info("查询课程补退选记录，课程ID: {}, 学期: {}", courseId, semester);
        return recordMapper.selectByCourseId(courseId, semester);
    }

    @Override
    public List<EnrollmentSupplementRecord> getRecordsByStatus(SupplementStatus status, String semester) {
        log.info("查询指定状态补退选记录，状态: {}, 学期: {}", status, semester);
        return recordMapper.selectByStatus(status, semester);
    }

    @Override
    public EnrollmentSupplementRecord getRecordById(Long recordId) {
        log.info("查询补退选记录，记录ID: {}", recordId);
        return recordMapper.selectById(recordId);
    }

    @Override
    public EnrollmentSupplementRecord getRecordDetail(Long recordId) {
        log.info("查询补退选记录详情，记录ID: {}", recordId);
        
        // 查询基础记录
        EnrollmentSupplementRecord record = recordMapper.selectById(recordId);
        if (record == null) {
            throw new IllegalArgumentException("补退选记录不存在，记录ID: " + recordId);
        }
        
        // 加载关联数据（学生姓名、课程名称等）
        // 1. 加载学生信息
        // Student student = studentMapper.selectById(record.getStudentId());
        // if (student != null) {
        //     record.setStudentName(student.getName());
        //     record.setStudentNo(student.getStudentNo());
        // }
        
        // 2. 加载课程信息
        Course course = courseMapper.selectById(record.getCourseId());
        if (course != null) {
            record.setCourseName(course.getCourseName());
            record.setCourseCode(course.getCourseCode());
            log.debug("已加载课程信息: {}", course.getCourseName());
        }
        
        // 3. 如果有审批人，加载审批人信息
        // if (record.getApprovalUserId() != null) {
        //     User approver = userMapper.selectById(record.getApprovalUserId());
        //     if (approver != null) {
        //         record.setApprovalUserName(approver.getName());
        //     }
        // }
        
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchApprove(List<Long> recordIds, boolean approved, String comment) {
        log.info("批量审批补退选，记录数: {}, 是否通过: {}", recordIds.size(), approved);

        int count = 0;
        for (Long recordId : recordIds) {
            EnrollmentSupplementRecord record = recordMapper.selectById(recordId);
            if (record != null && record.getStatus() == SupplementStatus.PENDING) {
                // 根据类型调用不同的审批方法
                if (record.getType() == SupplementType.SUPPLEMENT) {
                    approveSupplement(recordId, approved, comment);
                } else {
                    approveWithdrawal(recordId, approved, comment);
                }
                count++;
            }
        }

        log.info("批量审批完成，成功审批: {}条", count);
        return count;
    }

    /**
     * 验证补选时间窗口
     */
    private SupplementWindowConfig getWindowConfig(String semester) {
        SupplementWindowConfig config = configService.getConfigBySemester(semester);
        if (config == null) {
            throw new IllegalStateException("未配置补退选时间窗口，学期: " + semester);
        }
        return config;
    }

    private void validateSupplementWindow(SupplementWindowConfig config) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = config.getSupplementStartTime();
        LocalDateTime end = config.getSupplementEndTime();

        if (start == null || end == null) {
            throw new IllegalStateException("未配置补选时间窗口");
        }

        if (now.isBefore(start) || now.isAfter(end)) {
            throw new IllegalStateException(String.format(
                    "补选时间窗口未开启，开放时间：%s 至 %s", start, end));
        }
    }

    /**
     * 验证退选时间窗口
     */
    private void validateWithdrawalWindow(SupplementWindowConfig config) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = config.getWithdrawalStartTime();
        LocalDateTime end = config.getWithdrawalEndTime();

        if (start == null || end == null) {
            throw new IllegalStateException("未配置退选时间窗口");
        }

        if (now.isBefore(start) || now.isAfter(end)) {
            throw new IllegalStateException(String.format(
                    "退选时间窗口未开启，开放时间：%s 至 %s", start, end));
        }
    }

    /**
     * 验证课程容量
     */
    private void validateCourseCapacity(Long courseId, String semester) {
        // 查询课程信息
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new IllegalArgumentException("课程不存在，课程ID: " + courseId);
        }
        
        int currentCount = enrollmentMapper.countByCourseId(courseId);
        if (course.getCapacity() == null) {
            throw new IllegalStateException("课程未配置容量，课程ID: " + courseId);
        }
        if (currentCount >= course.getCapacity()) {
            throw new IllegalStateException(String.format(
                "课程容量已满，课程名称: %s，容量: %d，当前选课人数: %d",
                course.getCourseName(), course.getCapacity(), currentCount));
        }
        
        log.debug("课程容量验证通过，课程: {}, 当前人数: {}, 容量: {}",
            course.getCourseName(), currentCount, course.getCapacity());
    }

    /**
     * 验证学生是否已选该课程
     */
    private void validateStudentEnrolled(Long studentId, Long courseId, String semester) {
        Enrollment enrollment = enrollmentMapper.selectByStudentAndCourse(studentId, courseId, semester);
        if (enrollment == null) {
            throw new IllegalStateException(String.format(
                "学生未选该课程，无法退选，学生ID: %d，课程ID: %d", studentId, courseId));
        }
        
        log.debug("学生选课验证通过，学生ID: {}, 课程ID: {}", studentId, courseId);
    }
}
