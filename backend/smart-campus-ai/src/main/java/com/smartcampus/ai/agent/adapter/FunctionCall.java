package com.smartcampus.ai.agent.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Function Call对象
 *
 * AI模型返回的Function Calling请求
 * BaSui说：这是AI告诉我们它想调用哪个工具！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FunctionCall {

    /**
     * 唯一标识ID
     */
    private String id;

    /**
     * 类型（固定为function）
     */
    private String type;

    /**
     * 函数名称
     */
    private String name;

    /**
     * 函数参数（JSON格式）
     * BaSui提醒：参数是JSON字符串，需要解析成JsonNode！
     */
    private String arguments;

    /**
     * 解析后的参数
     */
    private JsonNode parsedArguments;
}
