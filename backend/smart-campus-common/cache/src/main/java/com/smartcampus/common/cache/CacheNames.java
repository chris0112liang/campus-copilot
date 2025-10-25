package com.smartcampus.common.cache;

/**
 * 缓存名称常量
 * 
 * 统一管理所有缓存Key前缀，避免硬编码
 * 
 * @author BaSui
 * @date 2025-10-25
 */
public interface CacheNames {

    // ==================== 系统模块 ====================
    
    /**
     * 用户缓存：user:{id}
     */
    String USER = "user:";

    /**
     * 角色缓存：role:{id}
     */
    String ROLE = "role:";

    /**
     * 菜单缓存：menu:{id} 或 menu:tree
     */
    String MENU = "menu:";

    /**
     * 字典缓存：dict:{dictCode}
     */
    String DICT = "dict:";

    /**
     * 字典项缓存：dict-item:{dictId}
     */
    String DICT_ITEM = "dict-item:";

    /**
     * 部门缓存：department:{id} 或 department:tree
     */
    String DEPARTMENT = "department:";

    /**
     * 系统配置缓存：config:{key}
     */
    String CONFIG = "config:";

    // ==================== 教务模块 ====================

    /**
     * 课程缓存：course:{id}
     */
    String COURSE = "course:";

    /**
     * 成绩缓存：score:{studentId}:{semesterId}
     */
    String SCORE = "score:";

    /**
     * 考试缓存：exam:{id}
     */
    String EXAM = "exam:";

    /**
     * 选课缓存：enrollment:{studentId}:{semesterId}
     */
    String ENROLLMENT = "enrollment:";

    /**
     * 班级缓存：class:{id}
     */
    String CLASS = "class:";

    /**
     * 专业缓存：major:{id}
     */
    String MAJOR = "major:";

    /**
     * 教师缓存：teacher:{id}
     */
    String TEACHER = "teacher:";

    // ==================== 宿舍模块 ====================

    /**
     * 宿舍楼缓存：dorm-building:{id}
     */
    String DORM_BUILDING = "dorm-building:";

    /**
     * 宿舍房间缓存：dorm-room:{id}
     */
    String DORM_ROOM = "dorm-room:";

    /**
     * 宿舍床位缓存：dorm-bed:{id}
     */
    String DORM_BED = "dorm-bed:";

    /**
     * 宿舍分配缓存：dorm-assignment:{studentId}
     */
    String DORM_ASSIGNMENT = "dorm-assignment:";

    // ==================== 通知模块 ====================

    /**
     * 消息缓存：message:{receiverId}
     */
    String MESSAGE = "message:";

    /**
     * 通知缓存：notice:{id}
     */
    String NOTICE = "notice:";

    /**
     * 邮件历史缓存：mail-history:{id}
     */
    String MAIL_HISTORY = "mail-history:";

    // ==================== 文件模块 ====================

    /**
     * 文件缓存：file:{id}
     */
    String FILE = "file:";

    // ==================== 学费模块 ====================

    /**
     * 学费账单缓存：fee:{studentId}
     */
    String FEE = "fee:";

    /**
     * 缴费记录缓存：payment:{id}
     */
    String PAYMENT = "payment:";

    // ==================== 考勤模块 ====================

    /**
     * 考勤记录缓存：attendance:{studentId}:{date}
     */
    String ATTENDANCE = "attendance:";

    /**
     * 签到码缓存：sign-code:{courseId}
     */
    String SIGN_CODE = "sign-code:";

    /**
     * 请假缓存：leave:{studentId}
     */
    String LEAVE = "leave:";

    // ==================== AI模块 ====================

    /**
     * AI聊天会话缓存：ai-session:{userId}
     */
    String AI_SESSION = "ai-session:";

    /**
     * AI聊天消息缓存：ai-message:{sessionId}
     */
    String AI_MESSAGE = "ai-message:";

    // ==================== 热点数据 ====================

    /**
     * 热点数据缓存：hot:{key}
     */
    String HOT_DATA = "hot:";

    /**
     * 统计数据缓存：stats:{key}
     */
    String STATS = "stats:";
}
