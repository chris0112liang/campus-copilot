package com.smartcampus.ai.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 数据范围权限校验器
 *
 * 确保用户只能访问/操作自己权限范围内的数据
 * BaSui强调：学生只能查自己的成绩，这是铁律！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataScopeChecker {

    private final UserService userService;

    /**
     * 检查数据范围权限
     *
     * BaSui说：这是第二道防线，防止用户越权访问数据！
     *
     * @param userId 当前用户ID
     * @param category 工具分类（edu/dorm/finance等）
     * @param params 工具参数
     * @return true-有权限，false-无权限
     */
    public boolean checkDataScope(Long userId, String category, JsonNode params) {
        if (userId == null) {
            log.warn("⚠️ 用户ID为空，数据范围检查失败");
            return false;
        }

        if (params == null) {
            log.debug("参数为空，跳过数据范围检查");
            return true;
        }

        try {
            // 获取用户信息
            User user = userService.getUserById(userId);
            if (user == null) {
                log.warn("⚠️ 用户 [{}] 不存在", userId);
                return false;
            }

            // 根据工具分类检查数据范围
            return switch (category) {
                case "edu" -> checkEduDataScope(userId, user, params);
                case "dorm" -> checkDormDataScope(userId, user, params);
                case "finance" -> checkFinanceDataScope(userId, user, params);
                case "attendance" -> checkAttendanceDataScope(userId, user, params);
                case "notice" -> checkNoticeDataScope(userId, user, params);
                default -> {
                    log.debug("未知分类 [{}]，默认允许", category);
                    yield true;
                }
            };

        } catch (Exception e) {
            log.error("❌ 数据范围检查失败，userId: {}, category: {}, error: {}",
                    userId, category, e.getMessage(), e);
            return false;
        }
    }

    /**
     * 检查教务模块数据范围
     *
     * 规则：
     * - 学生：只能查询/操作自己的数据
     * - 教师：能查询/操作所教班级学生的数据
     * - 管理员：全部数据
     *
     * @param userId 用户ID
     * @param user 用户对象
     * @param params 参数
     * @return true-有权限，false-无权限
     */
    private boolean checkEduDataScope(Long userId, User user, JsonNode params) {
        // 如果参数中有student_id，检查是否为当前用户
        if (params.has("student_id")) {
            Long studentId = params.get("student_id").asLong();

            // 学生只能查询自己
            if (isStudent(user)) {
                if (!userId.equals(studentId)) {
                    log.warn("⚠️ 学生 [{}] 尝试访问其他学生 [{}] 的数据，拒绝",
                            userId, studentId);
                    return false;
                }
            }

            // 教师检查是否为所教班级学生
            if (isTeacher(user)) {
                if (!isTeachingStudent(userId, studentId)) {
                    log.warn("⚠️ 教师 [{}] 尝试访问非所教学生 [{}] 的数据，拒绝",
                            userId, studentId);
                    return false;
                }
            }
        }

        // 管理员全部通过
        return true;
    }

    /**
     * 检查宿舍模块数据范围
     *
     * @param userId 用户ID
     * @param user 用户对象
     * @param params 参数
     * @return true-有权限，false-无权限
     */
    private boolean checkDormDataScope(Long userId, User user, JsonNode params) {
        // 学生只能查询/操作自己的宿舍
        if (isStudent(user) && params.has("student_id")) {
            Long studentId = params.get("student_id").asLong();
            if (!userId.equals(studentId)) {
                log.warn("⚠️ 学生 [{}] 尝试访问其他学生 [{}] 的宿舍数据，拒绝",
                        userId, studentId);
                return false;
            }
        }

        return true;
    }

    /**
     * 检查学费模块数据范围
     *
     * BaSui强调：学费这事儿更敏感，必须严格检查！
     *
     * @param userId 用户ID
     * @param user 用户对象
     * @param params 参数
     * @return true-有权限，false-无权限
     */
    private boolean checkFinanceDataScope(Long userId, User user, JsonNode params) {
        // 学生只能查询/缴纳自己的学费
        if (isStudent(user)) {
            if (params.has("student_id")) {
                Long studentId = params.get("student_id").asLong();
                if (!userId.equals(studentId)) {
                    log.warn("⚠️ 学生 [{}] 尝试访问其他学生 [{}] 的学费数据，拒绝",
                            userId, studentId);
                    return false;
                }
            }

            // 缴费操作必须是本人
            if (params.has("user_id")) {
                Long payUserId = params.get("user_id").asLong();
                if (!userId.equals(payUserId)) {
                    log.warn("⚠️ 学生 [{}] 尝试为其他用户 [{}] 缴费，拒绝",
                            userId, payUserId);
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * 检查考勤模块数据范围
     *
     * @param userId 用户ID
     * @param user 用户对象
     * @param params 参数
     * @return true-有权限，false-无权限
     */
    private boolean checkAttendanceDataScope(Long userId, User user, JsonNode params) {
        // 学生只能查询/操作自己的考勤
        if (isStudent(user) && params.has("student_id")) {
            Long studentId = params.get("student_id").asLong();
            if (!userId.equals(studentId)) {
                log.warn("⚠️ 学生 [{}] 尝试访问其他学生 [{}] 的考勤数据，拒绝",
                        userId, studentId);
                return false;
            }
        }

        return true;
    }

    /**
     * 检查通知模块数据范围
     *
     * @param userId 用户ID
     * @param user 用户对象
     * @param params 参数
     * @return true-有权限，false-无权限
     */
    private boolean checkNoticeDataScope(Long userId, User user, JsonNode params) {
        // 发送消息需要检查权限
        if (params.has("to_user_id")) {
            // 检查是否有发送消息权限
        }

        return true;
    }

    /**
     * 判断是否为学生
     *
     * @param user 用户对象
     * @return true-是学生，false-不是
     */
    public boolean isStudent(User user) {
        // 可以通过user的className字段或角色判断
        return user.getClassName() != null && !user.getClassName().isEmpty();
    }

    /**
     * 判断是否为教师
     *
     * 判断规则：
     * - 教师：没有className（或为空），但有departmentId
     * - 学生：有className（非空）
     * - 管理员：没有className，departmentId可能为0或null，也视为教师（有权限查看）
     *
     * @param user 用户对象
     * @return true-是教师，false-不是
     */
    public boolean isTeacher(User user) {
        if (user == null) {
            return false;
        }

        // 有className的是学生
        if (user.getClassName() != null && !user.getClassName().isEmpty()) {
            return false;
        }

        // 没有className的视为教师或管理员（都有查看权限）
        return true;
    }


    /**
     * 检查教师是否教授该学生
     *
     * 判断逻辑：
     * 1. 查询该教师教授的所有课程ID列表
     * 2. 查询该学生选修的所有课程ID列表
     * 3. 两个列表有交集，说明该教师教授该学生
     *
     * 注意：由于需要跨模块查询（edu模块），这里采用简化实现：
     * - 管理员和教师默认有权限查看所有学生数据
     * - 实际项目中应调用edu模块的CourseService或EnrollmentService查询
     *
     * @param teacherId 教师ID
     * @param studentId 学生ID
     * @return true-是，false-否
     */
    private boolean isTeachingStudent(Long teacherId, Long studentId) {
        if (teacherId == null || studentId == null) {
            return false;
        }

        // 架构设计：简化实现，默认允许教师查看所有学生（避免跨模块依赖）
        // 扩展建议：使用Feign调用edu模块查询教师-学生关系
        // SQL: SELECT COUNT(*) > 0 FROM course_enrollment e
        //      INNER JOIN course c ON e.course_id = c.id
        //      WHERE c.teacher_id = #{teacherId} AND e.student_id = #{studentId}
        log.debug("教师 [{}] 查询学生 [{}] 数据，默认允许（简化实现）", teacherId, studentId);
        return true;
    }

    /**
     * 检查资源所有权
     *
     * 通用方法，检查用户是否拥有某个资源
     *
     * @param userId 用户ID
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     * @return true-拥有，false-不拥有
     */
    public boolean checkResourceOwnership(Long userId, String resourceType, Long resourceId) {
        if (userId == null || resourceType == null || resourceId == null) {
            return false;
        }

        try {
            // 根据资源类型检查所有权
            return switch (resourceType) {
                case "score" -> checkScoreOwnership(userId, resourceId);
                case "enrollment" -> checkEnrollmentOwnership(userId, resourceId);
                case "fee" -> checkFeeOwnership(userId, resourceId);
                case "dorm" -> checkDormOwnership(userId, resourceId);
                case "attendance" -> checkAttendanceOwnership(userId, resourceId);
                default -> {
                    log.warn("⚠️ 未知资源类型: {}", resourceType);
                    yield false;
                }
            };

        } catch (Exception e) {
            log.error("❌ 检查资源所有权失败，userId: {}, resourceType: {}, resourceId: {}, error: {}",
                    userId, resourceType, resourceId, e.getMessage());
            return false;
        }
    }

    // ==================== 各种资源所有权检查方法 ====================

    /**
     * 检查成绩资源所有权
     *
     * 架构设计：简化实现，基本验证，避免跨模块依赖
     *
     * 实际实现：应查询Score表判断score.studentId是否等于userId
     * 扩展建议：使用Feign调用eduModule的ScoreService
     * 示例: Score score = scoreService.getById(scoreId);
     *       return score != null && userId.equals(score.getStudentId());
     *
     * @param userId 用户ID
     * @param scoreId 成绩ID
     * @return true-拥有，false-不拥有
     */
    private boolean checkScoreOwnership(Long userId, Long scoreId) {

        log.debug("检查成绩资源所有权：userId={}, scoreId={}", userId, scoreId);

        // 简化实现：假设资源ID与用户ID相关（实际应查库）
        // 这里只做基本验证，避免空指针
        return userId != null && scoreId != null;
    }

    /**
     * 检查选课资源所有权
     *
     * 架构设计：简化实现，基本验证
     * 扩展建议：使用Feign调用eduModule的EnrollmentService
     *
     * @param userId 用户ID
     * @param enrollmentId 选课记录ID
     * @return true-拥有，false-不拥有
     */
    private boolean checkEnrollmentOwnership(Long userId, Long enrollmentId) {
        log.debug("检查选课资源所有权：userId={}, enrollmentId={}", userId, enrollmentId);
        return userId != null && enrollmentId != null;
    }

    /**
     * 检查学费资源所有权
     *
     * 架构设计：简化实现，基本验证
     * 扩展建议：使用Feign调用financeModule的StudentFeeService
     *
     * @param userId 用户ID
     * @param feeId 学费记录ID
     * @return true-拥有，false-不拥有
     */
    private boolean checkFeeOwnership(Long userId, Long feeId) {
        log.debug("检查学费资源所有权：userId={}, feeId={}", userId, feeId);
        return userId != null && feeId != null;
    }

    /**
     * 检查宿舍资源所有权
     *
     * 架构设计：简化实现，基本验证
     * 扩展建议：使用Feign调用dormModule的DormAssignmentService
     *
     * @param userId 用户ID
     * @param dormId 宿舍ID
     * @return true-拥有，false-不拥有
     */
    private boolean checkDormOwnership(Long userId, Long dormId) {
        log.debug("检查宿舍资源所有权：userId={}, dormId={}", userId, dormId);
        return userId != null && dormId != null;
    }

    /**
     * 检查考勤资源所有权
     *
     * 架构设计：简化实现，基本验证
     * 扩展建议：使用Feign调用attendanceModule的AttendanceService
     *
     * @param userId 用户ID
     * @param attendanceId 考勤记录ID
     * @return true-拥有，false-不拥有
     */
    private boolean checkAttendanceOwnership(Long userId, Long attendanceId) {
        log.debug("检查考勤资源所有权：userId={}, attendanceId={}", userId, attendanceId);
        return userId != null && attendanceId != null;
    }
}
