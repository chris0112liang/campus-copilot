package com.smartcampus.notice.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.smartcampus.notice.entity.Notice;
import com.smartcampus.system.entity.User;
import com.smartcampus.edu.vo.StudentProfileVO;
import com.smartcampus.edu.service.StudentProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 通知目标过滤服务
 * <p>根据通知的目标类型和当前用户信息，判断通知是否对用户可见</p>
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NoticeTargetFilterService {

    private final StudentProfileService studentProfileService;

    /**
     * 判断通知是否对当前用户可见
     *
     * @param notice 通知对象
     * @param currentUser 当前用户
     * @param userRoles 用户角色列表
     * @return true-可见，false-不可见
     */
    public boolean isNoticeVisibleToUser(Notice notice, User currentUser, List<String> userRoles) {
        String targetType = notice.getTargetType();
        String targetValue = notice.getTargetValue();

        // 1-全体用户，所有人可见
        if (targetType == null || targetType.equals("1")) {
            log.debug("通知 {} 目标类型为全体用户，当前用户 {} 可见", notice.getId(), currentUser.getUsername());
            return true;
        }

        // 解析目标值（JSON数组）
        List<String> targets = parseTargetValue(targetValue);
        if (targets.isEmpty()) {
            log.debug("通知 {} 目标值为空，默认对当前用户 {} 可见", notice.getId(), currentUser.getUsername());
            return true; // 目标值为空，默认可见
        }

        return switch (targetType) {
            case "2" -> // 按角色筛选
                filterByRole(notice, currentUser, userRoles, targets);
            case "3" -> // 按专业筛选（需要从student_profile或User扩展字段获取）
                filterByMajor(notice, currentUser, targets);
            case "4" -> // 按年级筛选（需要从student_profile或User扩展字段获取）
                filterByGrade(notice, currentUser, targets);
            case "5" -> // 指定用户
                filterByUserId(notice, currentUser, targets);
            default -> {
                log.warn("未知的通知目标类型: {}, 通知ID: {}", targetType, notice.getId());
                yield true; // 未知类型，默认可见
            }
        };
    }

    /**
     * 按角色筛选
     *
     * @param notice 通知对象
     * @param currentUser 当前用户
     * @param userRoles 用户角色列表
     * @param targetRoles 目标角色列表
     * @return true-可见，false-不可见
     */
    private boolean filterByRole(Notice notice, User currentUser, List<String> userRoles, List<String> targetRoles) {
        boolean visible = userRoles.stream().anyMatch(targetRoles::contains);
        log.debug("通知 {} 按角色筛选，用户 {} 角色 {} 是否匹配目标角色 {}: {}",
                notice.getId(), currentUser.getUsername(), userRoles, targetRoles, visible);
        return visible;
    }

    /**
     * 按专业筛选
     * <p>注意：当前User实体没有major字段，需要从student_profile表关联查询</p>
     *
     * @param notice 通知对象
     * @param currentUser 当前用户
     * @param targetMajors 目标专业列表
     * @return true-可见，false-不可见
     */
    private boolean filterByMajor(Notice notice, User currentUser, List<String> targetMajors) {
        // 查询学生档案获取专业信息
        StudentProfileVO studentProfile = studentProfileService.getByStudentId(currentUser.getId());
        
        if (studentProfile == null || StrUtil.isBlank(studentProfile.getMajorName())) {
            log.warn("学生档案不存在或专业信息为空,通知ID: {}, 用户ID: {}", notice.getId(), currentUser.getId());
            return false; // 非学生或专业信息缺失,不可见
        }
        
        String userMajor = studentProfile.getMajorName();
        boolean visible = targetMajors.contains(userMajor);
        log.debug("通知 {} 按专业筛选,用户 {} 专业 {} 是否匹配目标专业 {}: {}",
                notice.getId(), currentUser.getUsername(), userMajor, targetMajors, visible);
        return visible;
    }
    /**
     * 按年级筛选
     * <p>注意：当前User实体没有grade字段，需要从student_profile表关联查询</p>
     *
     * @param notice 通知对象
     * @param currentUser 当前用户
     * @param targetGrades 目标年级列表
     * @return true-可见，false-不可见
     */
    private boolean filterByGrade(Notice notice, User currentUser, List<String> targetGrades) {
        // 查询学生档案获取年级信息
        StudentProfileVO studentProfile = studentProfileService.getByStudentId(currentUser.getId());
        
        if (studentProfile == null || studentProfile.getGrade() == null) {
            log.warn("学生档案不存在或年级信息为空,通知ID: {}, 用户ID: {}", notice.getId(), currentUser.getId());
            return false; // 非学生或年级信息缺失,不可见
        }
        
        String userGrade = String.valueOf(studentProfile.getGrade());
        boolean visible = targetGrades.contains(userGrade);
        log.debug("通知 {} 按年级筛选,用户 {} 年级 {} 是否匹配目标年级 {}: {}",
                notice.getId(), currentUser.getUsername(), userGrade, targetGrades, visible);
        return visible;
    }
    /**
     * 按用户ID筛选
     *
     * @param notice 通知对象
     * @param currentUser 当前用户
     * @param targetUserIds 目标用户ID列表
     * @return true-可见，false-不可见
     */
    private boolean filterByUserId(Notice notice, User currentUser, List<String> targetUserIds) {
        boolean visible = targetUserIds.contains(String.valueOf(currentUser.getId()));
        log.debug("通知 {} 按用户ID筛选，用户 {} (ID: {}) 是否匹配目标用户ID列表 {}: {}",
                notice.getId(), currentUser.getUsername(), currentUser.getId(), targetUserIds, visible);
        return visible;
    }

    /**
     * 解析目标值（JSON数组）
     *
     * @param targetValue 目标值JSON字符串
     * @return 目标列表
     */
    private List<String> parseTargetValue(String targetValue) {
        if (StrUtil.isBlank(targetValue)) {
            return Collections.emptyList();
        }

        try {
            // 使用Hutool的JSON工具解析
            return JSONUtil.toList(targetValue, String.class);
        } catch (Exception e) {
            log.error("解析通知目标值失败：{}", targetValue, e);
            return Collections.emptyList();
        }
    }
}
