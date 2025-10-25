package com.smartcampus.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 作业批改请求DTO
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 用于传递作业批改的请求数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HomeworkGradingRequest {

    /**
     * 作业内容
     */
    private String homeworkContent;

    /**
     * 参考答案
     */
    private String answerKey;

    /**
     * 作业类型（选择题、填空题、问答题等）
     */
    private String homeworkType;

    /**
     * 学科（数学、语文、英语等）
     */
    private String subject;
}