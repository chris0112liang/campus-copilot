package com.smartcampus.ai.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.context.annotation.Configuration;

/**
 * 测试环境MyBatis-Plus元数据自动填充处理器
 * 
 * 解决测试环境中ID无法自动生成的问题
 * 
 * @author BaSui
 * @date 2025-10-21
 */
@Configuration
public class TestMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        // 如果ID为空，使用雪花算法自动生成
        Object id = getFieldValByName("id", metaObject);
        if (id == null) {
            setFieldValByName("id", IdWorker.getId(), metaObject);
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        // 更新操作不需要处理ID
    }
}
