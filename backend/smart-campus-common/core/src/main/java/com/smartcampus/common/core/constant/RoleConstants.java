package com.smartcampus.common.core.constant;

/**
 * 角色常量定义
 *
 * <p>统一管理系统角色ID和角色编码，避免硬编码</p>
 *
 * <h3>角色设计说明：</h3>
 * <ul>
 *   <li>角色ID：数据库中的角色主键，用于权限判断</li>
 *   <li>角色编码：角色的唯一标识符，用于业务逻辑</li>
 *   <li>角色名称：用于界面展示</li>
 * </ul>
 *
 * <h3>角色权限层级：</h3>
 * <ul>
 *   <li>超级管理员 > 管理员 > 教师 > 学生</li>
 *   <li>宿管：独立权限体系，仅负责宿舍管理</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-10
 */
public class RoleConstants {

    // ========================================
    // 角色ID常量（与数据库sys_role表的id对应）
    // ========================================

    /**
     * 超级管理员角色ID
     * <p>拥有所有权限，包括系统配置</p>
     */
    public static final Long ROLE_ID_SUPER_ADMIN = 1L;

    /**
     * 教师角色ID
     * <p>拥有教务管理、成绩录入、课程管理等权限</p>
     */
    public static final Long ROLE_ID_TEACHER = 2L;

    /**
     * 学生角色ID
     * <p>拥有选课、查看成绩、查看课程表等权限</p>
     */
    public static final Long ROLE_ID_STUDENT = 3L;

    /**
     * 宿管角色ID
     * <p>拥有宿舍分配、报修管理等权限</p>
     */
    public static final Long ROLE_ID_DORM_MANAGER = 4L;

    /**
     * 教务管理员角色ID
     * <p>拥有教务管理权限，但没有系统管理权限</p>
     */
    public static final Long ROLE_ID_EDU_ADMIN = 5L;

    // ========================================
    // 角色编码常量（与数据库sys_role表的role_key对应）
    // ========================================

    /**
     * 超级管理员角色编码
     */
    public static final String ROLE_KEY_SUPER_ADMIN = "super_admin";

    /**
     * 教师角色编码
     */
    public static final String ROLE_KEY_TEACHER = "teacher";

    /**
     * 学生角色编码
     */
    public static final String ROLE_KEY_STUDENT = "student";

    /**
     * 宿管角色编码
     */
    public static final String ROLE_KEY_DORM_MANAGER = "dorm_manager";

    /**
     * 教务管理员角色编码
     */
    public static final String ROLE_KEY_EDU_ADMIN = "edu_admin";

    // ========================================
    // 角色名称常量（与数据库sys_role表的role_name对应）
    // ========================================

    /**
     * 超级管理员角色名称
     */
    public static final String ROLE_NAME_SUPER_ADMIN = "超级管理员";

    /**
     * 教师角色名称
     */
    public static final String ROLE_NAME_TEACHER = "教师";

    /**
     * 学生角色名称
     */
    public static final String ROLE_NAME_STUDENT = "学生";

    /**
     * 宿管角色名称
     */
    public static final String ROLE_NAME_DORM_MANAGER = "宿管";

    /**
     * 教务管理员角色名称
     */
    public static final String ROLE_NAME_EDU_ADMIN = "教务管理员";

    // ========================================
    // 工具方法
    // ========================================

    /**
     * 判断是否为超级管理员角色ID
     *
     * @param roleId 角色ID
     * @return 是否为超级管理员
     */
    public static boolean isSuperAdmin(Long roleId) {
        return ROLE_ID_SUPER_ADMIN.equals(roleId);
    }

    /**
     * 判断是否为教师角色ID
     *
     * @param roleId 角色ID
     * @return 是否为教师
     */
    public static boolean isTeacher(Long roleId) {
        return ROLE_ID_TEACHER.equals(roleId);
    }

    /**
     * 判断是否为学生角色ID
     *
     * @param roleId 角色ID
     * @return 是否为学生
     */
    public static boolean isStudent(Long roleId) {
        return ROLE_ID_STUDENT.equals(roleId);
    }

    /**
     * 判断是否为宿管角色ID
     *
     * @param roleId 角色ID
     * @return 是否为宿管
     */
    public static boolean isDormManager(Long roleId) {
        return ROLE_ID_DORM_MANAGER.equals(roleId);
    }

    /**
     * 判断是否为教务管理员角色ID
     *
     * @param roleId 角色ID
     * @return 是否为教务管理员
     */
    public static boolean isEduAdmin(Long roleId) {
        return ROLE_ID_EDU_ADMIN.equals(roleId);
    }

    /**
     * 根据角色ID获取角色名称
     *
     * @param roleId 角色ID
     * @return 角色名称，未知角色返回"未知角色"
     */
    public static String getRoleName(Long roleId) {
        if (isSuperAdmin(roleId)) {
            return ROLE_NAME_SUPER_ADMIN;
        } else if (isTeacher(roleId)) {
            return ROLE_NAME_TEACHER;
        } else if (isStudent(roleId)) {
            return ROLE_NAME_STUDENT;
        } else if (isDormManager(roleId)) {
            return ROLE_NAME_DORM_MANAGER;
        } else if (isEduAdmin(roleId)) {
            return ROLE_NAME_EDU_ADMIN;
        }
        return "未知角色";
    }

    /**
     * 根据角色ID获取角色编码
     *
     * @param roleId 角色ID
     * @return 角色编码，未知角色返回"unknown"
     */
    public static String getRoleKey(Long roleId) {
        if (isSuperAdmin(roleId)) {
            return ROLE_KEY_SUPER_ADMIN;
        } else if (isTeacher(roleId)) {
            return ROLE_KEY_TEACHER;
        } else if (isStudent(roleId)) {
            return ROLE_KEY_STUDENT;
        } else if (isDormManager(roleId)) {
            return ROLE_KEY_DORM_MANAGER;
        } else if (isEduAdmin(roleId)) {
            return ROLE_KEY_EDU_ADMIN;
        }
        return "unknown";
    }

    /**
     * 判断是否为管理员类角色（超级管理员或教务管理员）
     *
     * @param roleId 角色ID
     * @return 是否为管理员类角色
     */
    public static boolean isAdminRole(Long roleId) {
        return isSuperAdmin(roleId) || isEduAdmin(roleId);
    }
}
