package com.smartcampus.integration.education.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 课程资源类型枚举
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Getter
@AllArgsConstructor
public enum ResourceType {
    
    /**
     * 视频资源
     */
    VIDEO("视频", ".mp4,.avi,.mov,.wmv"),
    
    /**
     * 文档资源
     */
    DOCUMENT("文档", ".pdf,.doc,.docx,.ppt,.pptx,.xls,.xlsx"),
    
    /**
     * 图片资源
     */
    IMAGE("图片", ".jpg,.jpeg,.png,.gif,.bmp"),
    
    /**
     * 音频资源
     */
    AUDIO("音频", ".mp3,.wav,.wma,.aac"),
    
    /**
     * 课程包（包含多种资源）
     */
    PACKAGE("课程包", ".zip,.rar,.7z"),
    
    /**
     * 其他资源
     */
    OTHER("其他", "*");
    
    /**
     * 类型名称
     */
    private final String name;
    
    /**
     * 支持的文件扩展名
     */
    private final String extensions;
}
