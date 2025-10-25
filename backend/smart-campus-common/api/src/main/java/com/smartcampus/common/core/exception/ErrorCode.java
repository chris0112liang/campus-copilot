package com.smartcampus.common.core.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误码枚举
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 定义系统所有业务错误码，规范：1xxx-系统模块，2xxx-认证模块，3xxx-教务模块，8xxx-宿舍模块，9xxx-文件模块，10xxx-学费模块，11xxx-通知模块，12xxx-考勤模块
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    // ========== 系统级错误 (1000-1999) ==========
    SUCCESS(200, "操作成功"),
    SYSTEM_ERROR(500, "系统错误"),
    PARAM_ERROR(400, "参数错误"),
    NOT_FOUND(404, "资源不存在"),
    DATA_NOT_FOUND(404, "数据不存在"),
    BUSINESS_ERROR(1001, "业务异常"),
    DUPLICATE_REQUEST(1002, "重复请求，请稍后重试"),

    // ========== 认证授权错误 (2000-2999) ==========
    UNAUTHORIZED(401, "未认证"),
    FORBIDDEN(403, "无权限"),
    TOKEN_EXPIRED(2001, "Token已过期"),
    TOKEN_INVALID(2002, "Token无效"),
    USERNAME_OR_PASSWORD_ERROR(2003, "用户名或密码错误"),
    ACCOUNT_DISABLED(2004, "账号已被禁用"),
    ACCOUNT_LOCKED(2005, "账号已被锁定"),
    RATE_LIMIT_EXCEEDED(2006, "请求频率超限"),

    // ========== 用户管理错误 (3000-3999) ==========
    USER_NOT_FOUND(3001, "用户不存在"),
    USERNAME_ALREADY_EXISTS(3002, "用户名已存在"),
    EMAIL_ALREADY_EXISTS(3003, "邮箱已存在"),
    PHONE_ALREADY_EXISTS(3004, "手机号已存在"),
    OLD_PASSWORD_ERROR(3005, "原密码错误"),
    PASSWORD_POLICY_VIOLATION(3006, "密码不符合策略要求"),
    PASSWORD_IN_HISTORY(3007, "不能使用最近使用过的密码"),

    // ========== 角色管理错误 (4000-4999) ==========
    ROLE_NOT_FOUND(4001, "角色不存在"),
    ROLE_NAME_ALREADY_EXISTS(4002, "角色名称已存在"),
    ROLE_KEY_ALREADY_EXISTS(4003, "角色标识已存在"),
    ROLE_HAS_USERS(4004, "角色下存在用户，无法删除"),

    // ========== 菜单管理错误 (5000-5999) ==========
    MENU_NOT_FOUND(5001, "菜单不存在"),
    MENU_HAS_CHILDREN(5002, "菜单存在子菜单，无法删除"),
    PARENT_MENU_NOT_FOUND(5003, "父菜单不存在"),
    INVALID_PARENT_MENU(5004, "父菜单无效"),

    // ========== 教务管理错误 (6000-6999) ==========
    COURSE_NOT_FOUND(6001, "课程不存在"),
    COURSE_NAME_ALREADY_EXISTS(6002, "课程名称已存在"),
    COURSE_CODE_ALREADY_EXISTS(6003, "课程编码已存在"),
    COURSE_CAPACITY_FULL(6004, "课程已满员"),
    STUDENT_ALREADY_ENROLLED(6005, "学生已选该课程"),
    ENROLLMENT_NOT_FOUND(6006, "选课记录不存在"),
    SCORE_ALREADY_PUBLISHED(6007, "成绩已发布，无法修改"),
    EXAM_NOT_FOUND(6008, "考试不存在"),

    // ========== 选课时间控制错误 (6010-6019) ==========
    ENROLL_NOT_STARTED(6010, "选课尚未开始"),
    ENROLL_ENDED(6011, "选课已结束"),
    DROP_COURSE_TIMEOUT(6012, "已超过退课截止时间"),

    // ========== 专业/班级/学生管理错误 (6020-6029) ==========
    MAJOR_NOT_FOUND(6020, "专业不存在"),
    MAJOR_CODE_ALREADY_EXISTS(6021, "专业编码已存在"),
    CLASS_NOT_FOUND(6022, "班级不存在"),
    CLASS_NAME_ALREADY_EXISTS(6023, "班级名称已存在"),
    STUDENT_NOT_FOUND(6024, "学生不存在"),
    STUDENT_NO_ALREADY_EXISTS(6025, "学号已存在"),
    INVALID_PARAM(6026, "无效的参数"),

    // ========== 数据字典管理错误 (7000-7999) ==========
    DICT_NOT_FOUND(7001, "数据字典不存在"),
    DICT_TYPE_ALREADY_EXISTS(7002, "字典类型已存在"),
    DICT_ITEM_NOT_FOUND(7003, "字典项不存在"),
    DICT_ITEM_VALUE_ALREADY_EXISTS(7004, "字典项值已存在"),

    // ========== 宿舍管理错误 (8000-8999) ==========
    DORM_STUDENT_ALREADY_ASSIGNED(8001, "学生已有分配的宿舍"),
    DORM_ROOM_NOT_FOUND(8002, "宿舍房间不存在"),
    DORM_ROOM_FULL(8003, "宿舍房间已满员"),
    DORM_ASSIGNMENT_NOT_FOUND(8004, "分配记录不存在"),
    DORM_ASSIGNMENT_NOT_CHECKED_IN(8005, "该分配记录不是已入住状态"),
    DORM_BED_NUMBER_EXISTS(8006, "该房间床位号已存在"),
    DORM_BED_NOT_FOUND(8007, "床位不存在"),
    DORM_BED_OCCUPIED(8008, "床位已被占用"),
    DORM_BED_NOT_AVAILABLE(8009, "床位不可用"),
    DORM_BED_OCCUPY_FAILED(8010, "占用床位失败"),
    DORM_BED_NOT_OCCUPIED(8011, "床位未被占用"),
    DORM_BED_RELEASE_FAILED(8012, "释放床位失败"),
    DORM_BUILDING_CODE_EXISTS(8013, "楼栋编号已存在"),
    DORM_BUILDING_NOT_FOUND(8014, "宿舍楼不存在"),
    DORM_REPAIR_NOT_FOUND(8015, "报修记录不存在"),
    DORM_REPAIR_NOT_PENDING(8016, "该报修记录不是待处理状态"),
    DORM_REPAIR_NOT_PROCESSING(8017, "该报修记录不是处理中状态"),
    DORM_REPAIR_INVALID_OPERATION(8018, "无效的操作类型"),
    DORM_STUDENT_NOT_IN_ORIGINAL_ROOM(8019, "学生未入住原房间"),
    DORM_TARGET_ROOM_NOT_FOUND(8020, "目标房间不存在"),
    DORM_TARGET_ROOM_FULL(8021, "目标房间已满员"),
    DORM_TRANSFER_REQUEST_EXISTS(8022, "已有待审批的调换申请"),
    DORM_TRANSFER_REQUEST_NOT_FOUND(8023, "调换申请不存在"),
    DORM_TRANSFER_NOT_PENDING(8024, "只有待审批的申请才能审批"),
    DORM_TRANSFER_CANCEL_NOT_PENDING(8025, "只有待审批的申请才能取消"),
    DORM_VISITOR_IN_BLACKLIST(8026, "该访客已在黑名单中"),
    DORM_VISIT_NOT_FOUND(8027, "来访记录不存在"),
    DORM_VISIT_NOT_IN_PROGRESS(8028, "只有进行中的来访可以结束"),

    // ========== 文件管理错误 (9000-9999) ==========
    FILE_EMPTY(9001, "文件不能为空"),
    FILE_NOT_FOUND(9002, "文件不存在"),
    FILE_READ_ERROR(9003, "文件读取失败"),
    FILE_TYPE_NOT_SUPPORTED(9004, "不支持的文件类型"),
    FILE_SECURITY_CHECK_FAILED(9005, "文件安全校验失败"),
    FILE_SAVE_ERROR(9006, "文件保存失败"),
    FILE_EXCEL_NO_DATA(9007, "Excel文件没有数据"),
    FILE_EXCEL_READ_ERROR(9008, "Excel文件读取失败"),
    FILE_IMAGE_PATH_EMPTY(9009, "图片路径不能为空"),
    FILE_IMAGE_NOT_FOUND(9010, "图片文件不存在"),
    FILE_PDF_PATH_EMPTY(9011, "PDF路径不能为空"),
    FILE_PDF_NOT_FOUND(9012, "PDF文件不存在"),
    FILE_OFFICE_PATH_EMPTY(9013, "Office文件路径不能为空"),
    FILE_OFFICE_NOT_FOUND(9014, "Office文件不存在"),
    FILE_SCALE_INVALID(9015, "缩放比例必须在0-1之间"),
    FILE_QUALITY_INVALID(9016, "压缩质量必须在0-1之间"),
    FILE_MAX_SIZE_INVALID(9017, "最大文件大小必须大于0"),
    FILE_DELETE_PERMISSION_DENIED(9018, "无权限删除该文件"),

    // ========== 学费管理错误 (10000-10999) ==========
    FEE_BILL_NOT_FOUND(10001, "账单不存在"),
    FEE_BILL_ALREADY_PAID(10002, "该账单已缴清"),
    FEE_AMOUNT_INVALID(10003, "缴费金额必须大于0"),
    FEE_AMOUNT_EXCEEDS_DEBT(10004, "缴费金额不能大于欠费金额"),
    FEE_PAYMENT_RECORD_NOT_FOUND(10005, "缴费记录不存在"),
    FEE_RECEIPT_ONLY_FOR_SUCCESS(10006, "只有支付成功的记录才能生成收据"),
    FEE_STANDARD_NOT_FOUND(10007, "未找到符合条件的学费标准"),
    FEE_STANDARD_EXISTS(10008, "该专业、年级、学年、学期的学费标准已存在"),
    FEE_BILL_NO_NEED_REMIND(10009, "该账单已缴清，无需催缴"),
    FEE_REMIND_LIST_EMPTY(10010, "催缴账单ID列表不能为空"),
    FEE_DELETE_LIST_EMPTY(10011, "删除的ID列表不能为空"),

    // ========== 通知模块错误 (11000-11999) ==========
    NOTICE_TEMPLATE_NOT_FOUND(11001, "模板不存在"),
    NOTICE_TEMPLATE_CODE_NOT_FOUND(11002, "模板编码不存在"),
    NOTICE_TEMPLATE_CODE_EXISTS(11003, "模板编码已存在"),
    NOTICE_TEMPLATE_NOT_ENABLED(11004, "模板未启用"),
    NOTICE_MAIL_SEND_ERROR(11005, "邮件发送失败"),
    NOTICE_MAIL_BATCH_SEND_ERROR(11006, "批量邮件发送失败"),
    NOTICE_MAIL_HTML_SEND_ERROR(11007, "HTML邮件发送失败"),
    NOTICE_TARGET_USER_NOT_FOUND(11008, "未找到目标用户"),
    NOTICE_CUSTOM_TARGET_EMPTY(11009, "自定义推送目标不能为空"),
    NOTICE_ROLE_TARGET_EMPTY(11010, "推送角色不能为空"),
    NOTICE_MAJOR_TARGET_EMPTY(11011, "推送专业不能为空"),
    NOTICE_GRADE_TARGET_EMPTY(11012, "推送年级不能为空"),
    NOTICE_CLASS_TARGET_EMPTY(11013, "推送班级不能为空"),
    NOTICE_TARGET_TYPE_NOT_SUPPORTED(11014, "不支持的推送目标类型"),
    NOTICE_MESSAGE_NOT_FOUND(11015, "消息不存在"),
    NOTICE_MESSAGE_PERMISSION_DENIED(11016, "无权操作该消息"),
    NOTICE_MESSAGE_VIEW_PERMISSION_DENIED(11017, "无权查看该消息"),
    NOTICE_MESSAGE_DELETE_PERMISSION_DENIED(11018, "无权删除该消息"),
    NOTICE_NOT_FOUND(11019, "通知不存在"),
    NOTICE_ONLY_DRAFT_CAN_MODIFY(11020, "仅草稿状态的通知可以修改"),
    NOTICE_ALREADY_PUBLISHED(11021, "通知已发布，无需重复发布"),
    NOTICE_ONLY_PUBLISHED_CAN_RECALL(11022, "仅已发布的通知可以撤回"),
    NOTICE_PUSH_RULE_NOT_FOUND(11023, "推送规则不存在"),
    NOTICE_RULE_CODE_NOT_FOUND(11024, "规则编码不存在"),
    NOTICE_RULE_CODE_EXISTS(11025, "规则编码已存在"),

    // ========== 考勤模块错误 (12000-12999) ==========
    ATTENDANCE_COURSE_NOT_FOUND(12001, "课程不存在"),
    ATTENDANCE_TIME_INVALID(12002, "开始时间不能晚于结束时间"),
    ATTENDANCE_LEAVE_REQUEST_NOT_FOUND(12003, "请假申请不存在"),
    ATTENDANCE_LEAVE_ALREADY_APPROVED(12004, "该请假申请已审批"),
    ATTENDANCE_LEAVE_CANCEL_PERMISSION_DENIED(12005, "只能取消自己的请假申请"),
    ATTENDANCE_LEAVE_ALREADY_CANCELLED(12006, "该请假申请已取消"),
    ATTENDANCE_LEAVE_REJECTED_NO_CANCEL(12007, "已拒绝的申请无需取消"),
    ATTENDANCE_LEAVE_USED_NO_CANCEL(12008, "已使用的请假申请不能取消"),
    ATTENDANCE_SIGN_CODE_INVALID(12009, "签到码无效或已过期"),
    ATTENDANCE_ALREADY_SIGNED(12010, "今天这节课已经签到过了");

    /**
     * 错误码
     */
    private final Integer code;

    /**
     * 错误消息
     */
    private final String message;
}
