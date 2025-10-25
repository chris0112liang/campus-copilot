package com.smartcampus.enrollment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.enrollment.entity.FreshmanInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 新生信息Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface FreshmanInfoMapper extends BaseMapper<FreshmanInfo> {

    /**
     * 根据身份证号查询新生信息
     *
     * @param idCard 身份证号
     * @return 新生信息
     */
    FreshmanInfo selectByIdCard(@Param("idCard") String idCard);
}
