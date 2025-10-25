package com.smartcampus.common.infrastructure.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.smartcampus.common.util.security.SensitiveDataMasker;

import java.io.IOException;

/**
 * 手机号脱敏序列化器
 * 
 * <p>用于Jackson JSON序列化时自动脱敏手机号</p>
 * <p>示例：13800138000 → 138****8000</p>
 * 
 * <p>使用方式：</p>
 * <pre>
 * public class UserVO {
 *     {@literal @}JsonSerialize(using = PhoneMaskSerializer.class)
 *     private String phone;
 * }
 * </pre>
 *
 * @author BaSui
 * @date 2025-10-16
 */
public class PhoneMaskSerializer extends JsonSerializer<String> {

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) 
            throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }
        
        gen.writeString(SensitiveDataMasker.maskPhone(value));
    }
}
