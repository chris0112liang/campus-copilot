package com.smartcampus.library.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.library.dto.FinePayDTO;
import com.smartcampus.library.dto.FineQueryDTO;
import com.smartcampus.library.vo.CreditScoreVO;
import com.smartcampus.library.vo.FineStatisticsVO;
import com.smartcampus.library.vo.FineVO;

import java.util.List;
import java.util.Map;

/**
 * 罚款服务接口
 *
 * @author BaSui
 * @date 2025-10-12
 */
public interface FineService {

    /**
     * 分页查询罚款
     */
    Page<FineVO> pageFines(FineQueryDTO queryDTO);

    /**
     * 获取罚款详情
     */
    FineVO getFineById(Long id);

    /**
     * 缴纳罚款
     */
    Map<String, Object> payFine(Long id, FinePayDTO payDTO);

    /**
     * 获取统计
     */
    FineStatisticsVO getStatistics(String startDate, String endDate, Long userId);

    /**
     * 获取未缴罚款
     */
    List<FineVO> getOutstandingFines(Long userId);

    /**
     * 获取信用积分
     */
    CreditScoreVO getCreditScore(Long userId);

    /**
     * 批量创建罚款
     */
    Map<String, Object> batchCreateFines(List<FineVO> fineList);

    /**
     * 减免罚款
     */
    void reduceFine(Long id, Double reduceAmount, String reason);

    /**
     * 发送提醒
     */
    int sendReminders(Long userId, Integer overdueDays);

    /**
     * 导出罚款记录
     */
    String exportFines(FineQueryDTO queryDTO);
}
