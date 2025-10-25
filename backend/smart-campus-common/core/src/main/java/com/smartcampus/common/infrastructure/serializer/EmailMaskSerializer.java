package com.smartcampus.common.infrastructure.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.smartcampus.common.util.security.SensitiveDataMasker;

import java.io.IOException;

/**
 * 邮箱脱敏序列化器
 * 
 * <p>用于Jackson JSON序列化时自动脱敏邮箱地址</p>
 * <p>示例：zhangsan@example.com → zha***@example.com</p>
 * 
 * <p>使用方式：</p>
 * <pre>
 * public class UserVO {
 *     {@literal @}JsonSerialize(using = EmailMaskSerializer.class)
 *     private String email;
 * }
 * </pre>
 *
 * @author BaSui
 * @date 2025-10-16
 */
public class EmailMaskSerializer extends JsonSerializer<String> {

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) 
            throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }
        
        gen.writeString(SensitiveDataMasker.maskEmail(value));
    }
}
