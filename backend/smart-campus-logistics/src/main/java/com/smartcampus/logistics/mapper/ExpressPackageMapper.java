package com.smartcampus.logistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.logistics.entity.ExpressPackage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ExpressPackageMapper extends BaseMapper<ExpressPackage> {
    
    /**
     * 根据快递单号查询
     */
    @Select("SELECT * FROM express_package WHERE tracking_no = #{trackingNo}")
    ExpressPackage selectByTrackingNo(@Param("trackingNo") String trackingNo);
    
    /**
     * 根据取件码查询
     */
    @Select("SELECT * FROM express_package WHERE pickup_code = #{pickupCode}")
    ExpressPackage selectByPickupCode(@Param("pickupCode") String pickupCode);
    
    /**
     * 查询逾期快递（到达超过3天未取）
     */
    @Select("SELECT * FROM express_package WHERE status = 'PENDING' AND arrival_time < NOW() - INTERVAL '3 days'")
    List<ExpressPackage> selectOverduePackages();
    
    /**
     * 按收件人统计快递数量
     */
    @Select("SELECT COUNT(*) FROM express_package WHERE recipient_id = #{recipientId}")
    Long countByRecipient(@Param("recipientId") Long recipientId);
}
