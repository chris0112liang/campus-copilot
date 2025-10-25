package com.smartcampus.card.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.card.entity.AccessRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 门禁记录Mapper接口
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 门禁记录数据访问层
 */
@Mapper
public interface AccessRecordMapper extends BaseMapper<AccessRecord> {
}