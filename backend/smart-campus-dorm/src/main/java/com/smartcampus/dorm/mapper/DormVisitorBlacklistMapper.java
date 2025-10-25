package com.smartcampus.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.dorm.entity.DormVisitorBlacklist;
import org.apache.ibatis.annotations.Mapper;

/**
 * 访客黑名单Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 访客黑名单数据访问层，提供数据库操作接口
 */
@Mapper
public interface DormVisitorBlacklistMapper extends BaseMapper<DormVisitorBlacklist> {
    // 这个憨批Mapper继承MyBatis-Plus的BaseMapper就够了，CRUD方法都有了
}
