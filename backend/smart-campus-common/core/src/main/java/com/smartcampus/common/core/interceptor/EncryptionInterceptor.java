package com.smartcampus.common.core.interceptor;

import com.smartcampus.common.core.annotation.EncryptField;
import com.smartcampus.common.util.security.AesEncryptor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.parameter.ParameterHandler;
import org.apache.ibatis.executor.resultset.ResultSetHandler;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Properties;

/**
 * MyBatis加密拦截器
 * 
 * 自动加密/解密标记了@EncryptField注解的字段
 * 
 * 拦截点：
 * 1. 写入数据库前：自动加密敏感字段
 * 2. 从数据库读取后：自动解密敏感字段
 * 
 * @author BaSui
 * @date 2025-10-25
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Intercepts({
    // 拦截参数设置（加密）
    @Signature(
        type = ParameterHandler.class,
        method = "setParameters",
        args = {PreparedStatement.class}
    ),
    // 拦截结果集处理（解密）
    @Signature(
        type = ResultSetHandler.class,
        method = "handleResultSets",
        args = {java.sql.Statement.class}
    )
})
public class EncryptionInterceptor implements Interceptor {

    private final AesEncryptor aesEncryptor;

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Object target = invocation.getTarget();

        // 参数加密
        if (target instanceof ParameterHandler) {
            return handleParameterEncryption(invocation);
        }

        // 结果解密
        if (target instanceof ResultSetHandler) {
            return handleResultDecryption(invocation);
        }

        return invocation.proceed();
    }

    /**
     * 处理参数加密（写入数据库前）
     */
    private Object handleParameterEncryption(Invocation invocation) throws Throwable {
        ParameterHandler parameterHandler = (ParameterHandler) invocation.getTarget();
        Object parameterObject = parameterHandler.getParameterObject();

        if (parameterObject != null) {
            encryptFields(parameterObject);
        }

        return invocation.proceed();
    }

    /**
     * 处理结果解密（从数据库读取后）
     */
    private Object handleResultDecryption(Invocation invocation) throws Throwable {
        Object result = invocation.proceed();

        if (result == null) {
            return null;
        }

        // 处理单个对象
        if (!(result instanceof List)) {
            decryptFields(result);
            return result;
        }

        // 处理列表
        List<?> resultList = (List<?>) result;
        for (Object item : resultList) {
            if (item != null) {
                decryptFields(item);
            }
        }

        return result;
    }

    /**
     * 加密字段
     */
    private void encryptFields(Object obj) {
        if (obj == null) {
            return;
        }

        Class<?> clazz = obj.getClass();
        Field[] fields = clazz.getDeclaredFields();

        for (Field field : fields) {
            EncryptField annotation = field.getAnnotation(EncryptField.class);
            if (annotation == null) {
                continue;
            }

            try {
                field.setAccessible(true);
                Object value = field.get(obj);

                if (value == null || !(value instanceof String)) {
                    continue;
                }

                String plainText = (String) value;
                if (!StringUtils.hasText(plainText)) {
                    continue;
                }

                // 加密
                String encrypted = aesEncryptor.encrypt(plainText);
                field.set(obj, encrypted);

                log.debug("字段加密成功: class={}, field={}", clazz.getSimpleName(), field.getName());

            } catch (Exception e) {
                log.error("字段加密失败: class={}, field={}", clazz.getSimpleName(), field.getName(), e);
                // 不抛出异常，避免影响业务流程
            }
        }
    }

    /**
     * 解密字段
     */
    private void decryptFields(Object obj) {
        if (obj == null) {
            return;
        }

        Class<?> clazz = obj.getClass();

        // 跳过Java基本类型和String
        if (clazz.isPrimitive() || clazz == String.class) {
            return;
        }

        Field[] fields = clazz.getDeclaredFields();

        for (Field field : fields) {
            EncryptField annotation = field.getAnnotation(EncryptField.class);
            if (annotation == null) {
                continue;
            }

            try {
                field.setAccessible(true);
                Object value = field.get(obj);

                if (value == null || !(value instanceof String)) {
                    continue;
                }

                String encryptedText = (String) value;
                if (!StringUtils.hasText(encryptedText)) {
                    continue;
                }

                // 解密
                String decrypted = aesEncryptor.decrypt(encryptedText);
                field.set(obj, decrypted);

                log.debug("字段解密成功: class={}, field={}", clazz.getSimpleName(), field.getName());

            } catch (Exception e) {
                log.error("字段解密失败: class={}, field={}", clazz.getSimpleName(), field.getName(), e);
                // 不抛出异常，避免影响业务流程
            }
        }
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        // 可以从配置文件读取属性
    }
}
