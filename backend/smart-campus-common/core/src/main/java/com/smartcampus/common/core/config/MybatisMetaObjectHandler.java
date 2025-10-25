package com.smartcampus.common.core.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 全局字段自动填充处理器
 *
 * - createTime/updateTime 在插入时自动填充为当前时间
 * - updateTime 在更新时自动填充为当前时间
 * - deleted 在插入时自动填充为 0，避免逻辑删除条件导致查询不到
 */
@Component
public class MybatisMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        if (getFieldValByName("createTime", metaObject) == null) {
            strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        }
        if (getFieldValByName("updateTime", metaObject) == null) {
            strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
        }
        if (getFieldValByName("deleted", metaObject) == null) {
            strictInsertFill(metaObject, "deleted", Integer.class, 0);
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}
