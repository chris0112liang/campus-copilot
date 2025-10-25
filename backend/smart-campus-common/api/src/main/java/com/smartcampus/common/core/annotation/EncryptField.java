package com.smartcampus.common.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 加密字段注解
 * 
 * 标记需要加密的字段（手机号、身份证号、邮箱等敏感信息）
 * 
 * 使用示例：
 * <pre>
 * public class User {
 *     private Long id;
 *     
 *     @EncryptField
 *     private String phone;
 *     
 *     @EncryptField
 *     private String idCard;
 * }
 * </pre>
 * 
 * @author BaSui
 * @date 2025-10-25
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface EncryptField {

    /**
     * 是否允许为空
     * 
     * @return true-允许为空, false-不允许为空
     */
    boolean nullable() default true;

    /**
     * 加密算法类型
     * 
     * @return 算法类型（默认AES）
     */
    EncryptAlgorithm algorithm() default EncryptAlgorithm.AES_GCM;

    /**
     * 是否脱敏显示（前端展示时）
     * 
     * @return true-脱敏显示, false-完整显示
     */
    boolean maskDisplay() default true;

    /**
     * 脱敏规则
     * 
     * @return 脱敏规则
     */
    MaskRule maskRule() default MaskRule.PHONE;

    /**
     * 加密算法枚举
     */
    enum EncryptAlgorithm {
        /**
         * AES-256-GCM（默认）
         */
        AES_GCM,

        /**
         * AES-256-CBC
         */
        AES_CBC,

        /**
         * RSA（公钥加密，私钥解密）
         */
        RSA
    }

    /**
     * 脱敏规则枚举
     */
    enum MaskRule {
        /**
         * 手机号脱敏：138****5678
         */
        PHONE,

        /**
         * 身份证号脱敏：110***********1234
         */
        ID_CARD,

        /**
         * 邮箱脱敏：abc***@example.com
         */
        EMAIL,

        /**
         * 姓名脱敏：张*
         */
        NAME,

        /**
         * 银行卡号脱敏：6222 **** **** 1234
         */
        BANK_CARD,

        /**
         * 自定义脱敏（保留前2位和后2位）
         */
        CUSTOM
    }
}
