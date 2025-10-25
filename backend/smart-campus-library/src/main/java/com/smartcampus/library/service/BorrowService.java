package com.smartcampus.library.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.library.dto.BorrowDTO;
import com.smartcampus.library.dto.BorrowQueryDTO;
import com.smartcampus.library.dto.ReturnDTO;
import com.smartcampus.library.vo.BorrowRecordVO;
import com.smartcampus.library.vo.BorrowStatisticsVO;

import java.util.List;
import java.util.Map;

/**
 * 借阅服务接口
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 图书借阅管理核心业务接口
 */
public interface BorrowService {

    /**
     * 借书
     *
     * @param borrowDTO 借书信息
     * @return 借阅记录ID
     */
    Long borrowBook(BorrowDTO borrowDTO);

    /**
     * 还书
     *
     * @param returnDTO 还书信息
     * @return 还书结果
     */
    Map<String, Object> returnBook(ReturnDTO returnDTO);

    /**
     * 续借
     *
     * @param borrowId 借阅记录ID
     * @param days 续借天数
     * @return 续借结果
     */
    Map<String, Object> renewBook(Long borrowId, Integer days);

    /**
     * 预约图书
     *
     * @param bookId 图书ID
     * @param userId 用户ID
     * @return 预约ID
     */
    Long reserveBook(Long bookId, Long userId);

    /**
     * 取消预约
     *
     * @param reservationId 预约ID
     */
    void cancelReservation(Long reservationId);

    /**
     * 获取借阅记录
     *
     * @param queryDTO 查询条件
     * @return 借阅记录分页
     */
    Page<BorrowRecordVO> getBorrowRecords(BorrowQueryDTO queryDTO);

    /**
     * 获取当前借阅
     *
     * @param userId 用户ID
     * @return 当前借阅列表
     */
    List<BorrowRecordVO> getCurrentBorrows(Long userId);

    /**
     * 获取借阅详情
     *
     * @param id 借阅记录ID
     * @return 借阅详情
     */
    BorrowRecordVO getBorrowDetail(Long id);

    /**
     * 获取预约队列
     *
     * @param bookId 图书ID
     * @return 预约队列
     */
    List<Map<String, Object>> getReservationQueue(Long bookId);

    /**
     * 获取借阅排行
     *
     * @param period 时间段
     * @param limit 限制数量
     * @return 借阅排行
     */
    List<Map<String, Object>> getBorrowRanking(String period, Integer limit);

    /**
     * 获取即将到期图书
     *
     * @param userId 用户ID
     * @param days 天数
     * @return 即将到期列表
     */
    List<BorrowRecordVO> getDueSoonBooks(Long userId, Integer days);

    /**
     * 获取借阅统计
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 借阅统计
     */
    BorrowStatisticsVO getBorrowStatistics(String startDate, String endDate);

    /**
     * 获取借阅证信息
     *
     * @param userId 用户ID
     * @return 借阅证信息
     */
    Map<String, Object> getBorrowCard(Long userId);

    /**
     * 获取借阅规则
     *
     * @return 借阅规则
     */
    Map<String, Object> getBorrowRules();

    /**
     * 批量借书
     *
     * @param borrowList 借书列表
     * @return 批量结果
     */
    Map<String, Object> batchBorrow(List<BorrowDTO> borrowList);

    /**
     * 处理逾期
     */
    void processOverdue();

    /**
     * 发送到期提醒
     */
    void sendDueReminders();
}