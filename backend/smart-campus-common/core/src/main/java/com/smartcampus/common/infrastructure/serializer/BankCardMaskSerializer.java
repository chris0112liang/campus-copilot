package com.smartcampus.common.infrastructure.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.smartcampus.common.util.security.SensitiveDataMasker;

import java.io.IOException;

/**
 * 银行卡号脱敏序列化器
 * 
 * <p>用于Jackson JSON序列化时自动脱敏银行卡号</p>
 * <p>示例：6222600012341234 → 6222 **** **** 1234</p>
 * 
 * <p>使用方式：</p>
 * <pre>
 * public class UserVO {
 *     {@literal @}JsonSerialize(using = BankCardMaskSerializer.class)
 *     private String bankCard;
 * }
 * </pre>
 *
 * @author BaSui
 * @date 2025-10-16
 */
public class BankCardMaskSerializer extends JsonSerializer<String> {

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) 
            throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }
        
        gen.writeString(SensitiveDataMasker.maskBankCard(value));
    }
}
