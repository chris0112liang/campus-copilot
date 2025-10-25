package com.smartcampus.common.core.constant;

/**
 * 缓存Key常量定义
 *
 * <p>统一管理Redis缓存Key，避免Key冲突和维护困难</p>
 *
 * <h3>缓存Key命名规范：</h3>
 * <ul>
 *   <li>格式：{模块}:{业务}:{参数}</li>
 *   <li>示例：user:info:1001（用户ID为1001的用户信息）</li>
 *   <li>使用冒号分隔，小写字母</li>
 * </ul>
 *
 * <h3>TTL（过期时间）设计原则：</h3>
 * <ul>
 *   <li>热点数据（用户信息、权限）：30分钟</li>
 *   <li>准静态数据（菜单树、角色）：1小时</li>
 *   <li>静态数据（字典）：1天</li>
 *   <li>临时数据（验证码、Token）：5-15分钟</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-09
 */
public class CacheConstants {

    // ========================================
    // 系统模块缓存Key
    // ========================================

    /**
     * 用户信息缓存Key前缀
     * <p>格式：user:info:{userId}</p>
     * <p>示例：user:info:1001</p>
     * <p>TTL：30分钟</p>
     */
    public static final String USER_INFO_KEY = "user:info:";

    /**
     * 用户权限缓存Key前缀
     * <p>格式：user:perms:{userId}</p>
     * <p>示例：user:perms:1001</p>
     * <p>TTL：30分钟</p>
     * <p>缓存内容：Set&lt;String&gt;（权限标识集合）</p>
     */
    public static final String USER_PERMS_KEY = "user:perms:";

    /**
     * 用户角色缓存Key前缀
     * <p>格式：user:roles:{userId}</p>
     * <p>示例：user:roles:1001</p>
     * <p>TTL：30分钟</p>
     * <p>缓存内容：Set&lt;String&gt;（角色Key集合）</p>
     */
    public static final String USER_ROLES_KEY = "user:roles:";

    /**
     * 角色信息缓存Key前缀
     * <p>格式：role:info:{roleId}</p>
     * <p>示例：role:info:1</p>
     * <p>TTL：1小时</p>
     */
    public static final String ROLE_INFO_KEY = "role:info:";

    /**
     * 菜单树缓存Key
     * <p>格式：menu:tree</p>
     * <p>TTL：1小时</p>
     * <p>缓存内容：List&lt;MenuVO&gt;（完整菜单树）</p>
     */
    public static final String MENU_TREE_KEY = "menu:tree";

    /**
     * 用户菜单树缓存Key前缀
     * <p>格式：user:menu:{userId}</p>
     * <p>示例：user:menu:1001</p>
     * <p>TTL：30分钟</p>
     * <p>缓存内容：List&lt;MenuVO&gt;（用户的菜单树）</p>
     */
    public static final String USER_MENU_KEY = "user:menu:";

    // ========================================
    // 认证模块缓存Key
    // ========================================

    /**
     * 登录验证码缓存Key前缀
     * <p>格式：captcha:{uuid}</p>
     * <p>示例：captcha:a1b2c3d4</p>
     * <p>TTL：5分钟</p>
     */
    public static final String CAPTCHA_KEY = "captcha:";

    /**
     * JWT Token缓存Key前缀
     * <p>格式：token:{userId}</p>
     * <p>示例：token:1001</p>
     * <p>TTL：与JWT过期时间一致（如24小时）</p>
     */
    public static final String TOKEN_KEY = "token:";

    /**
     * Refresh Token缓存Key前缀
     * <p>格式：refresh_token:{userId}</p>
     * <p>示例：refresh_token:1001</p>
     * <p>TTL：7天</p>
     */
    public static final String REFRESH_TOKEN_KEY = "refresh_token:";

    /**
     * 登录失败次数缓存Key前缀（用于防暴力破解）
     * <p>格式：login:fail:{username}</p>
     * <p>示例：login:fail:admin</p>
     * <p>TTL：15分钟</p>
     */
    public static final String LOGIN_FAIL_COUNT_KEY = "login:fail:";

    // ========================================
    // 教务模块缓存Key
    // ========================================

    /**
     * 课程列表缓存Key前缀
     * <p>格式：course:list:{semester}</p>
     * <p>示例：course:list:2025-1</p>
     * <p>TTL：10分钟</p>
     */
    public static final String COURSE_LIST_KEY = "course:list:";

    /**
     * 课程详情缓存Key前缀
     * <p>格式：course:info:{courseId}</p>
     * <p>示例：course:info:1001</p>
     * <p>TTL：30分钟</p>
     */
    public static final String COURSE_INFO_KEY = "course:info:";

    /**
     * 学生选课列表缓存Key前缀
     * <p>格式：enrollment:student:{studentId}</p>
     * <p>示例：enrollment:student:2001</p>
     * <p>TTL：10分钟</p>
     */
    public static final String STUDENT_ENROLLMENT_KEY = "enrollment:student:";

    /**
     * 学生成绩列表缓存Key前缀
     * <p>格式：score:student:{studentId}</p>
     * <p>示例：score:student:2001</p>
     * <p>TTL：30分钟</p>
     */
    public static final String STUDENT_SCORE_KEY = "score:student:";

    // ========================================
    // 宿舍模块缓存Key
    // ========================================

    /**
     * 宿舍楼列表缓存Key
     * <p>格式：dorm:buildings</p>
     * <p>TTL：1小时</p>
     */
    public static final String DORM_BUILDINGS_KEY = "dorm:buildings";

    /**
     * 宿舍房间列表缓存Key前缀
     * <p>格式：dorm:rooms:{buildingId}</p>
     * <p>示例：dorm:rooms:1</p>
     * <p>TTL：30分钟</p>
     */
    public static final String DORM_ROOMS_KEY = "dorm:rooms:";

    /**
     * 学生宿舍分配缓存Key前缀
     * <p>格式：dorm:assignment:{studentId}</p>
     * <p>示例：dorm:assignment:2001</p>
     * <p>TTL：1小时</p>
     */
    public static final String STUDENT_DORM_KEY = "dorm:assignment:";

    // ========================================
    // 字典数据缓存Key
    // ========================================

    /**
     * 字典数据缓存Key前缀
     * <p>格式：dict:{dictType}</p>
     * <p>示例：dict:major（专业字典）</p>
     * <p>TTL：1天</p>
     */
    public static final String DICT_KEY = "dict:";

    // ========================================
    // API限流缓存Key
    // ========================================

    /**
     * API限流计数器缓存Key前缀
     * <p>格式：rate_limit:{api}:{userId}</p>
     * <p>示例：rate_limit:/api/users:1001</p>
     * <p>TTL：1分钟（滑动窗口）</p>
     */
    public static final String RATE_LIMIT_KEY = "rate_limit:";

    // ========================================
    // 缓存TTL常量（单位：秒）
    // ========================================

    /**
     * 热点数据TTL：30分钟
     * <p>适用于：用户信息、用户权限、用户菜单</p>
     */
    public static final long TTL_HOT_DATA = 30 * 60;

    /**
     * 准静态数据TTL：1小时
     * <p>适用于：菜单树、角色信息、宿舍楼列表</p>
     */
    public static final long TTL_QUASI_STATIC = 60 * 60;

    /**
     * 静态数据TTL：1天
     * <p>适用于：字典数据</p>
     */
    public static final long TTL_STATIC_DATA = 24 * 60 * 60;

    /**
     * 短期数据TTL：10分钟
     * <p>适用于：课程列表、选课列表</p>
     */
    public static final long TTL_SHORT_TERM = 10 * 60;

    /**
     * 临时数据TTL：5分钟
     * <p>适用于：验证码</p>
     */
    public static final long TTL_TEMPORARY = 5 * 60;

    /**
     * 登录失败计数TTL：15分钟
     * <p>用于防暴力破解</p>
     */
    public static final long TTL_LOGIN_FAIL = 15 * 60;

    /**
     * Token TTL：24小时
     * <p>JWT Token有效期</p>
     */
    public static final long TTL_TOKEN = 24 * 60 * 60;

    /**
     * Refresh Token TTL：7天
     * <p>用于Token刷新</p>
     */
    public static final long TTL_REFRESH_TOKEN = 7 * 24 * 60 * 60;

    /**
     * API限流窗口：1分钟
     * <p>滑动窗口时长</p>
     */
    public static final long TTL_RATE_LIMIT = 60;

    // ========================================
    // 缓存Key生成工具方法
    // ========================================

    /**
     * 生成用户信息缓存Key
     *
     * @param userId 用户ID
     * @return 缓存Key
     */
    public static String getUserInfoKey(Long userId) {
        return USER_INFO_KEY + userId;
    }

    /**
     * 生成用户权限缓存Key
     *
     * @param userId 用户ID
     * @return 缓存Key
     */
    public static String getUserPermsKey(Long userId) {
        return USER_PERMS_KEY + userId;
    }

    /**
     * 生成用户角色缓存Key
     *
     * @param userId 用户ID
     * @return 缓存Key
     */
    public static String getUserRolesKey(Long userId) {
        return USER_ROLES_KEY + userId;
    }

    /**
     * 生成角色信息缓存Key
     *
     * @param roleId 角色ID
     * @return 缓存Key
     */
    public static String getRoleInfoKey(Long roleId) {
        return ROLE_INFO_KEY + roleId;
    }

    /**
     * 生成用户菜单树缓存Key
     *
     * @param userId 用户ID
     * @return 缓存Key
     */
    public static String getUserMenuKey(Long userId) {
        return USER_MENU_KEY + userId;
    }

    /**
     * 生成验证码缓存Key
     *
     * @param uuid UUID
     * @return 缓存Key
     */
    public static String getCaptchaKey(String uuid) {
        return CAPTCHA_KEY + uuid;
    }

    /**
     * 生成Token缓存Key
     *
     * @param userId 用户ID
     * @return 缓存Key
     */
    public static String getTokenKey(Long userId) {
        return TOKEN_KEY + userId;
    }

    /**
     * 生成课程列表缓存Key
     *
     * @param semester 学期（如：2025-1）
     * @return 缓存Key
     */
    public static String getCourseListKey(String semester) {
        return COURSE_LIST_KEY + semester;
    }

    /**
     * 生成课程详情缓存Key
     *
     * @param courseId 课程ID
     * @return 缓存Key
     */
    public static String getCourseInfoKey(Long courseId) {
        return COURSE_INFO_KEY + courseId;
    }

    /**
     * 生成学生选课列表缓存Key
     *
     * @param studentId 学生ID
     * @return 缓存Key
     */
    public static String getStudentEnrollmentKey(Long studentId) {
        return STUDENT_ENROLLMENT_KEY + studentId;
    }

    /**
     * 生成学生成绩列表缓存Key
     *
     * @param studentId 学生ID
     * @return 缓存Key
     */
    public static String getStudentScoreKey(Long studentId) {
        return STUDENT_SCORE_KEY + studentId;
    }

    /**
     * 生成宿舍房间列表缓存Key
     *
     * @param buildingId 宿舍楼ID
     * @return 缓存Key
     */
    public static String getDormRoomsKey(Long buildingId) {
        return DORM_ROOMS_KEY + buildingId;
    }

    /**
     * 生成学生宿舍分配缓存Key
     *
     * @param studentId 学生ID
     * @return 缓存Key
     */
    public static String getStudentDormKey(Long studentId) {
        return STUDENT_DORM_KEY + studentId;
    }

    /**
     * 生成字典数据缓存Key
     *
     * @param dictType 字典类型
     * @return 缓存Key
     */
    public static String getDictKey(String dictType) {
        return DICT_KEY + dictType;
    }

    /**
     * 生成API限流缓存Key
     *
     * @param api    API路径
     * @param userId 用户ID
     * @return 缓存Key
     */
    public static String getRateLimitKey(String api, Long userId) {
        return RATE_LIMIT_KEY + api + ":" + userId;
    }

    /**
     * 生成登录失败计数缓存Key
     *
     * @param username 用户名
     * @return 缓存Key
     */
    public static String getLoginFailCountKey(String username) {
        return LOGIN_FAIL_COUNT_KEY + username;
    }
}
