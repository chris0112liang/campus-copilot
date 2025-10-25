package com.smartcampus.common.util.security;

import com.smartcampus.common.core.annotation.EncryptField.MaskRule;
import org.springframework.util.StringUtils;

/**
 * 敏感数据脱敏工具类
 * 
 * 用于前端展示时脱敏显示敏感信息
 * 
 * @author BaSui
 * @date 2025-10-25
 */
public class SensitiveDataMasker {

    /**
     * 脱敏手机号
     * 
     * @param phone 手机号（11位）
     * @return 脱敏后的手机号：138****5678
     */
    public static String maskPhone(String phone) {
        if (!StringUtils.hasText(phone) || phone.length() != 11) {
            return phone;
        }

        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    /**
     * 脱敏身份证号
     * 
     * @param idCard 身份证号（18位）
     * @return 脱敏后的身份证号：110***********1234
     */
    public static String maskIdCard(String idCard) {
        if (!StringUtils.hasText(idCard) || idCard.length() != 18) {
            return idCard;
        }

        return idCard.substring(0, 3) + "***********" + idCard.substring(14);
    }

    /**
     * 脱敏邮箱
     * 
     * @param email 邮箱地址
     * @return 脱敏后的邮箱：abc***@example.com
     */
    public static String maskEmail(String email) {
        if (!StringUtils.hasText(email) || !email.contains("@")) {
            return email;
        }

        String[] parts = email.split("@");
        if (parts.length != 2) {
            return email;
        }

        String username = parts[0];
        String domain = parts[1];

        if (username.length() <= 3) {
            return username.substring(0, 1) + "***@" + domain;
        }

        return username.substring(0, 3) + "***@" + domain;
    }

    /**
     * 脱敏姓名
     * 
     * @param name 姓名
     * @return 脱敏后的姓名：张*
     */
    public static String maskName(String name) {
        if (!StringUtils.hasText(name)) {
            return name;
        }

        if (name.length() == 1) {
            return "*";
        }

        if (name.length() == 2) {
            return name.substring(0, 1) + "*";
        }

        // 3个字及以上：保留首尾，中间用*代替
        return name.substring(0, 1) + "*".repeat(name.length() - 2) + name.substring(name.length() - 1);
    }

    /**
     * 脱敏银行卡号
     * 
     * @param bankCard 银行卡号（16-19位）
     * @return 脱敏后的银行卡号：6222 **** **** 1234
     */
    public static String maskBankCard(String bankCard) {
        if (!StringUtils.hasText(bankCard) || bankCard.length() < 16) {
            return bankCard;
        }

        // 保留前4位和后4位
        String prefix = bankCard.substring(0, 4);
        String suffix = bankCard.substring(bankCard.length() - 4);

        return prefix + " **** **** " + suffix;
    }

    /**
     * 自定义脱敏（保留前2位和后2位）
     * 
     * @param data 原始数据
     * @return 脱敏后的数据：ab***cd
     */
    public static String maskCustom(String data) {
        if (!StringUtils.hasText(data)) {
            return "";
        }
        if (data.length() <= 4) {
            return "***";
        }

        return data.substring(0, 2) + "***" + data.substring(data.length() - 2);
    }

    /**
     * 根据规则脱敏
     * 
     * @param data 原始数据
     * @param rule 脱敏规则
     * @return 脱敏后的数据
     */
    public static String mask(String data, MaskRule rule) {
        if (!StringUtils.hasText(data)) {
            return data;
        }

        switch (rule) {
            case PHONE:
                return maskPhone(data);
            case ID_CARD:
                return maskIdCard(data);
            case EMAIL:
                return maskEmail(data);
            case NAME:
                return maskName(data);
            case BANK_CARD:
                return maskBankCard(data);
            case CUSTOM:
            default:
                return maskCustom(data);
        }
    }

    /**
     * 判断字符串是否已脱敏
     * 
     * @param data 数据
     * @return true-已脱敏, false-未脱敏
     */
    public static boolean isMasked(String data) {
        if (!StringUtils.hasText(data)) {
            return false;
        }

        return data.contains("*") || data.contains("***");
    }
}
