package com.smartcampus.logistics.service;

import com.smartcampus.logistics.dto.ExpressCreateDTO;
import com.smartcampus.logistics.dto.ExpressDTO;
import com.smartcampus.logistics.entity.ExpressPackage;
import com.smartcampus.logistics.enums.ExpressStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 快递管理服务接口
 *
 * @author BaSui
 * @date 2025-10-19
 */
public interface ExpressService {
    
    /**
     * 快递入库
     */
    ExpressPackage receiveExpress(ExpressDTO expressDTO);
    
    /**
     * 创建快递
     */
    Long createExpress(ExpressCreateDTO createDTO);
    
    /**
     * 快递取件（根据取件码）
     */
    void pickupExpress(String pickupCode);
    
    /**
     * 快递取件
     */
    ExpressPackage pickupExpress(Long id, String pickupCode);
    
    /**
     * 根据ID查询快递
     */
    ExpressPackage getExpressById(Long id);
    
    /**
     * 查询我的快递
     */
    List<ExpressPackage> listMyExpress(Long userId, ExpressStatus status);
    
    /**
     * 查询逾期未取快递
     */
    List<ExpressPackage> listOverdueExpress(Integer days);
    
    /**
     * 查询逾期快递（无参数）
     */
    List<ExpressPackage> getOverduePackages();
    
    /**
     * 批量通知取件
     */
    int batchNotifyPickup(List<Long> expressIds);
    
    /**
     * 发送逾期提醒
     */
    int sendOverdueReminders();
    
    /**
     * 生成取件码
     */
    String generatePickupCode();
    
    /**
     * 更新快递状态
     */
    ExpressPackage updateExpressStatus(Long id, ExpressStatus status);
    
    /**
     * 统计快递数据
     */
    Map<String, Long> calculateStatistics(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 按收件人统计快递数量
     */
    Long countByRecipient(Long recipientId);
}
