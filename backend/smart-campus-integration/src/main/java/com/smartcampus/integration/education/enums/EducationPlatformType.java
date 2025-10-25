package com.smartcampus.integration.education.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 教育平台类型枚举
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Getter
@AllArgsConstructor
public enum EducationPlatformType {
    
    /**
     * 学信网（China Higher Education Student Information and Career Center）
     * 教育部学籍学历信息管理平台
     */
    CHSI("学信网", "https://api.chsi.com.cn"),
    
    /**
     * 省教育厅平台
     * 各省教育数据报送平台
     */
    EDU_BUREAU("省教育厅平台", "https://api.edu.gov.cn"),
    
    /**
     * 智慧教育平台
     * 国家中小学智慧教育平台/高等教育智慧教育平台
     */
    SMART_EDU("智慧教育平台", "https://api.smartedu.cn"),
    
    /**
     * 1+X证书平台
     * 职业技能等级证书信息管理服务平台
     */
    VOC_CERT("1+X证书平台", "https://api.voccert.cn");
    
    /**
     * 平台名称
     */
    private final String name;
    
    /**
     * 平台API地址
     */
    private final String apiUrl;
}
