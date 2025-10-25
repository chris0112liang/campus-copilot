package com.smartcampus.common.infrastructure.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.smartcampus.common.util.security.SensitiveDataMasker;

import java.io.IOException;

/**
 * 身份证号脱敏序列化器
 * 
 * <p>用于Jackson JSON序列化时自动脱敏身份证号</p>
 * <p>示例：110101199001011234 → 110***********1234</p>
 * 
 * <p>使用方式：</p>
 * <pre>
 * public class UserVO {
 *     {@literal @}JsonSerialize(using = IdCardMaskSerializer.class)
 *     private String idCard;
 * }
 * </pre>
 *
 * @author BaSui
 * @date 2025-10-16
 */
public class IdCardMaskSerializer extends JsonSerializer<String> {

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) 
            throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }
        
        gen.writeString(SensitiveDataMasker.maskIdCard(value));
    }
}
