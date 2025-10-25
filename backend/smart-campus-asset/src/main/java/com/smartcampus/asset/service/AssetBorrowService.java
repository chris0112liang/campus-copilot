package com.smartcampus.asset.service;

import com.smartcampus.asset.dto.BorrowCreateDTO;
import com.smartcampus.asset.entity.AssetBorrow;

import java.time.LocalDate;
import java.util.List;

/**
 * 资产借用服务接口
 *
 * @author BaSui
 * @date 2025-10-19
 */
public interface AssetBorrowService {
    
    /**
     * 创建借用申请
     *
     * @param dto 借用信息
     * @return 借用ID
     */
    Long createBorrow(BorrowCreateDTO dto);
    
    /**
     * 审批借用申请
     *
     * @param id     借用ID
     * @param remark 审批备注
     */
    void approveBorrow(Long id, String remark);
    
    /**
     * 拒绝借用申请
     *
     * @param id     借用ID
     * @param reason 拒绝原因
     */
    void rejectBorrow(Long id, String reason);
    
    /**
     * 归还设备
     *
     * @param id 借用ID
     */
    void returnAsset(Long id);
    
    /**
     * 续借
     *
     * @param id             借用ID
     * @param newReturnDate  新的归还日期
     */
    void renewBorrow(Long id, LocalDate newReturnDate);
    
    /**
     * 查询借用详情
     *
     * @param id 借用ID
     * @return 借用信息
     */
    AssetBorrow getBorrowDetail(Long id);
    
    /**
     * 查询逾期借用记录
     *
     * @return 逾期借用列表
     */
    List<AssetBorrow> getOverdueRecords();
    
    /**
     * 发送逾期提醒
     *
     * @return 发送提醒的数量
     */
    int sendOverdueReminders();
    
    /**
     * 按借用人统计
     *
     * @param borrowerId 借用人ID
     * @return 借用次数
     */
    Long countByBorrower(Long borrowerId);
}
