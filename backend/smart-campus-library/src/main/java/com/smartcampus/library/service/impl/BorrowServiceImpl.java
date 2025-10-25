package com.smartcampus.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.library.dto.BorrowDTO;
import com.smartcampus.library.dto.BorrowQueryDTO;
import com.smartcampus.library.dto.ReturnDTO;
import com.smartcampus.library.entity.Book;
import com.smartcampus.library.entity.BorrowRecord;
import com.smartcampus.library.mapper.BookMapper;
import com.smartcampus.library.mapper.BorrowRecordMapper;
import com.smartcampus.library.service.BorrowService;
import com.smartcampus.library.vo.BorrowRecordVO;
import com.smartcampus.library.vo.BorrowStatisticsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 借阅服务实现（精简可运行版）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BorrowServiceImpl implements BorrowService {

    private static final int DEFAULT_BORROW_DAYS = 30;

    private final BorrowRecordMapper borrowRecordMapper;
    private final BookMapper bookMapper;

    /**
     * 借书
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long borrowBook(BorrowDTO borrowDTO) {
        Book book = loadBook(borrowDTO.getBookId());
        if (nullSafe(book.getAvailableCount()) <= 0) {
            throw new BusinessException("图书库存不足，暂时无法借阅");
        }

        BorrowRecord record = new BorrowRecord();
        BeanUtils.copyProperties(borrowDTO, record);
        record.setBookTitle(book.getTitle());
        record.setBookIsbn(book.getIsbn());
        record.setBorrowDate(borrowDTO.getBorrowDate() != null ? borrowDTO.getBorrowDate() : LocalDate.now());
        int borrowDays = borrowDTO.getBorrowDays() != null && borrowDTO.getBorrowDays() > 0
            ? borrowDTO.getBorrowDays() : DEFAULT_BORROW_DAYS;
        record.setDueDate(record.getBorrowDate().plusDays(borrowDays));
        record.setStatus("BORROWED");
        record.setFineAmount(BigDecimal.ZERO);
        record.setFinePaid(Boolean.FALSE);
        record.setRenewCount(0);
        record.setMaxRenewCount(borrowDTO.getMaxRenewCount());

        borrowRecordMapper.insert(record);

        book.setAvailableCount(nullSafe(book.getAvailableCount()) - 1);
        book.setBorrowedCount(nullSafe(book.getBorrowedCount()) + 1);
        bookMapper.updateById(book);

        return record.getId();
    }

    /**
     * 还书
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> returnBook(ReturnDTO returnDTO) {
        BorrowRecord record = loadRecord(returnDTO.getBorrowId());
        if (!"BORROWED".equals(record.getStatus()) && !"OVERDUE".equals(record.getStatus())) {
            throw new BusinessException("当前状态无法归还");
        }

        record.setReturnDate(LocalDate.now());
        record.setStatus("RETURNED");
        borrowRecordMapper.updateById(record);

        Book book = loadBook(record.getBookId());
        book.setAvailableCount(nullSafe(book.getAvailableCount()) + 1);
        bookMapper.updateById(book);

        Map<String, Object> result = new HashMap<>(4);
        result.put("success", true);
        result.put("status", returnDTO.getReturnStatus());
        if (StringUtils.hasText(returnDTO.getRemark())) {
            record.setRemark(returnDTO.getRemark());
            borrowRecordMapper.updateById(record);
        }
        return result;
    }

    /**
     * 续借
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> renewBook(Long borrowId, Integer days) {
        BorrowRecord record = loadRecord(borrowId);
        if (!"BORROWED".equals(record.getStatus())) {
            throw new BusinessException("当前借阅记录无法续借");
        }
        int extendDays = days != null && days > 0 ? days : DEFAULT_BORROW_DAYS / 2;
        record.setDueDate(record.getDueDate().plusDays(extendDays));
        record.setRenewCount(record.getRenewCount() + 1);
        borrowRecordMapper.updateById(record);

        Map<String, Object> result = new HashMap<>(4);
        result.put("success", true);
        result.put("newDueDate", record.getDueDate());
        return result;
    }

    /**
     * 简易预约实现：创建一条状态为 RESERVED 的记录
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long reserveBook(Long bookId, Long userId) {
        Book book = loadBook(bookId);
        BorrowRecord record = new BorrowRecord();
        record.setBookId(bookId);
        record.setBookTitle(book.getTitle());
        record.setBookIsbn(book.getIsbn());
        record.setUserId(userId);
        record.setBorrowDate(LocalDate.now());
        record.setDueDate(LocalDate.now());
        record.setStatus("RESERVED");
        borrowRecordMapper.insert(record);
        return record.getId();
    }

    /**
     * 取消预约
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelReservation(Long reservationId) {
        BorrowRecord record = loadRecord(reservationId);
        if (!"RESERVED".equals(record.getStatus())) {
            return;
        }
        record.setStatus("CANCELLED");
        borrowRecordMapper.updateById(record);
    }

    /**
     * 借阅记录分页
     */
    @Override
    public Page<BorrowRecordVO> getBorrowRecords(BorrowQueryDTO queryDTO) {
        Page<BorrowRecord> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        Page<BorrowRecord> recordPage = borrowRecordMapper.selectPage(page, buildQueryWrapper(queryDTO));
        return convertPage(recordPage);
    }

    /**
     * 当前借阅列表
     */
    @Override
    public List<BorrowRecordVO> getCurrentBorrows(Long userId) {
        List<BorrowRecord> records = borrowRecordMapper.selectList(
            new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getUserId, userId)
                .eq(BorrowRecord::getStatus, "BORROWED"));
        return records.stream().map(this::toVO).collect(Collectors.toList());
    }

    /**
     * 借阅详情
     */
    @Override
    public BorrowRecordVO getBorrowDetail(Long id) {
        return toVO(loadRecord(id));
    }

    /**
     * 预约排队（暂不实现业务队列，返回空列表）
     */
    @Override
    public List<Map<String, Object>> getReservationQueue(Long bookId) {
        return Collections.emptyList();
    }

    /**
     * 借阅排行（返回热门借阅数量前 5，本实现仅按借阅次数排序）
     */
    @Override
    public List<Map<String, Object>> getBorrowRanking(String period, Integer limit) {
        int size = limit != null && limit > 0 ? limit : 5;
        List<Book> books = bookMapper.selectList(null);
        return books.stream()
            .sorted((a, b) -> Integer.compare(nullSafe(b.getBorrowCount()), nullSafe(a.getBorrowCount())))
            .limit(size)
            .map(book -> {
                Map<String, Object> item = new HashMap<>(4);
                item.put("bookId", book.getId());
                item.put("title", book.getTitle());
                item.put("borrowCount", nullSafe(book.getBorrowCount()));
                return item;
            })
            .collect(Collectors.toList());
    }

    /**
     * 即将到期
     */
    @Override
    public List<BorrowRecordVO> getDueSoonBooks(Long userId, Integer days) {
        int remainDays = days != null && days > 0 ? days : 3;
        LocalDate deadline = LocalDate.now().plusDays(remainDays);
        List<BorrowRecord> records = borrowRecordMapper.selectList(
            new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getUserId, userId)
                .eq(BorrowRecord::getStatus, "BORROWED")
                .le(BorrowRecord::getDueDate, deadline));
        return records.stream().map(this::toVO).collect(Collectors.toList());
    }

    /**
     * 借阅统计
     */
    @Override
    public BorrowStatisticsVO getBorrowStatistics(String startDate, String endDate) {
        List<BorrowRecord> records = borrowRecordMapper.selectList(null);
        BorrowStatisticsVO vo = new BorrowStatisticsVO();
        int total = records.size();
        int returned = (int) records.stream().filter(r -> "RETURNED".equals(r.getStatus())).count();
        int overdue = (int) records.stream().filter(r -> "OVERDUE".equals(r.getStatus())).count();
        int borrowing = (int) records.stream().filter(r -> "BORROWED".equals(r.getStatus())).count();

        vo.setTotalBorrowCount(total);
        vo.setTotalReturnCount(returned);
        vo.setOverdueCount(overdue);
        vo.setCurrentBorrowCount(borrowing);
        vo.setRenewalCount(records.stream().mapToInt(r -> r.getRenewCount() == null ? 0 : r.getRenewCount()).sum());

        vo.setAverageBorrowDays(records.isEmpty() ? 0D : records.stream()
            .filter(r -> r.getBorrowDate() != null && r.getDueDate() != null)
            .mapToLong(r -> r.getBorrowDate().until(r.getDueDate()).getDays())
            .average()
            .orElse(0D));
        vo.setBorrowRate(total == 0 ? 0D : (double) borrowing / total);
        vo.setReturnRate(total == 0 ? 0D : (double) returned / total);
        vo.setOverdueRate(total == 0 ? 0D : (double) overdue / total);
        return vo;
    }

    /**
     * 借阅证信息（简单统计）
     */
    @Override
    public Map<String, Object> getBorrowCard(Long userId) {
        List<BorrowRecord> records = borrowRecordMapper.selectList(
            new LambdaQueryWrapper<BorrowRecord>().eq(BorrowRecord::getUserId, userId));
        Map<String, Object> card = new HashMap<>(8);
        card.put("userId", userId);
        card.put("totalBorrowed", records.size());
        card.put("borrowing", records.stream().filter(r -> "BORROWED".equals(r.getStatus())).count());
        card.put("overdue", records.stream().filter(r -> "OVERDUE".equals(r.getStatus())).count());
        return card;
    }

    /**
     * 借阅规则（静态配置）
     */
    @Override
    public Map<String, Object> getBorrowRules() {
        Map<String, Object> rules = new HashMap<>(4);
        rules.put("maxBorrowCount", 10);
        rules.put("defaultDays", DEFAULT_BORROW_DAYS);
        rules.put("maxRenewTimes", 2);
        rules.put("overdueFinePerDay", 0.5);
        return rules;
    }

    /**
     * 批量借书
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> batchBorrow(List<BorrowDTO> borrowList) {
        if (CollectionUtils.isEmpty(borrowList)) {
            return Map.of("success", false, "message", "借阅列表不能为空");
        }
        List<Long> success = new ArrayList<>();
        for (BorrowDTO dto : borrowList) {
            try {
                success.add(borrowBook(dto));
            } catch (Exception ex) {
                log.warn("批量借阅失败：userId={}, bookId={}, msg={}", dto.getUserId(), dto.getBookId(), ex.getMessage());
            }
        }
        Map<String, Object> result = new HashMap<>(4);
        result.put("successIds", success);
        result.put("failCount", borrowList.size() - success.size());
        return result;
    }

    /**
     * 逾期处理：将过期未还的记录标记为 OVERDUE
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processOverdue() {
        List<BorrowRecord> records = borrowRecordMapper.selectList(
            new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getStatus, "BORROWED")
                .lt(BorrowRecord::getDueDate, LocalDate.now()));
        records.forEach(record -> {
            record.setStatus("OVERDUE");
            borrowRecordMapper.updateById(record);
        });
    }

    /**
     * 到期提醒（仅返回处理数量）
     */
    @Override
    public void sendDueReminders() {
        List<BorrowRecord> records = borrowRecordMapper.selectList(
            new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getStatus, "BORROWED")
                .le(BorrowRecord::getDueDate, LocalDate.now().plusDays(1)));
        log.info("触发到期提醒数量：{}", records.size());
    }

    // ---------- 私有助手 ----------

    private Book loadBook(Long bookId) {
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BusinessException("图书不存在，ID=" + bookId);
        }
        return book;
    }

    private BorrowRecord loadRecord(Long id) {
        BorrowRecord record = borrowRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("借阅记录不存在，ID=" + id);
        }
        return record;
    }

    private LambdaQueryWrapper<BorrowRecord> buildQueryWrapper(BorrowQueryDTO queryDTO) {
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        if (queryDTO.getUserId() != null) {
            wrapper.eq(BorrowRecord::getUserId, queryDTO.getUserId());
        }
        if (queryDTO.getBookId() != null) {
            wrapper.eq(BorrowRecord::getBookId, queryDTO.getBookId());
        }
        if (StringUtils.hasText(queryDTO.getStatus())) {
            wrapper.eq(BorrowRecord::getStatus, queryDTO.getStatus());
        }
        if (Boolean.TRUE.equals(queryDTO.getOverdue())) {
            wrapper.lt(BorrowRecord::getDueDate, LocalDate.now())
                   .eq(BorrowRecord::getStatus, "BORROWED");
        }
        if (StringUtils.hasText(queryDTO.getStartDate())) {
            wrapper.ge(BorrowRecord::getBorrowDate, LocalDate.parse(queryDTO.getStartDate()));
        }
        if (StringUtils.hasText(queryDTO.getEndDate())) {
            wrapper.le(BorrowRecord::getBorrowDate, LocalDate.parse(queryDTO.getEndDate()));
        }
        wrapper.orderByDesc(BorrowRecord::getBorrowDate);
        return wrapper;
    }

    private Page<BorrowRecordVO> convertPage(Page<BorrowRecord> recordPage) {
        Page<BorrowRecordVO> result = new Page<>(recordPage.getCurrent(), recordPage.getSize(), recordPage.getTotal());
        result.setRecords(recordPage.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        return result;
    }

    private BorrowRecordVO toVO(BorrowRecord record) {
        BorrowRecordVO vo = new BorrowRecordVO();
        vo.setId(record.getId());
        vo.setBookId(record.getBookId());
        vo.setBookTitle(record.getBookTitle());
        vo.setIsbn(record.getBookIsbn());
        vo.setUserId(record.getUserId());
        vo.setUserName(record.getUserName());
        if (record.getBorrowDate() != null) {
            vo.setBorrowDate(record.getBorrowDate().atStartOfDay());
        }
        if (record.getDueDate() != null) {
            vo.setDueDate(record.getDueDate().atStartOfDay());
        }
        if (record.getReturnDate() != null) {
            vo.setReturnDate(record.getReturnDate().atStartOfDay());
        }
        vo.setRenewalCount(record.getRenewCount());
        vo.setMaxRenewalCount(record.getMaxRenewCount());
        vo.setStatus(record.getStatus());
        vo.setStatusName(resolveStatusName(record.getStatus()));
        vo.setRemark(record.getRemark());
        vo.setCreateTime(record.getCreateTime());
        if (record.getFineAmount() != null) {
            vo.setFineAmount(record.getFineAmount().doubleValue());
        }
        boolean overdue = record.getDueDate() != null &&
            record.getDueDate().isBefore(LocalDate.now()) &&
            !"RETURNED".equals(record.getStatus());
        vo.setIsOverdue(overdue);
        if (overdue) {
            vo.setOverdueDays(record.getDueDate().until(LocalDate.now()).getDays());
        }
        return vo;
    }

    private String resolveStatusName(String status) {
        if (!StringUtils.hasText(status)) {
            return "未知状态";
        }
        return switch (status) {
            case "BORROWED" -> "在借";
            case "RETURNED" -> "已归还";
            case "OVERDUE" -> "已逾期";
            case "RESERVED" -> "已预约";
            case "CANCELLED" -> "已取消";
            default -> status;
        };
    }

    private int nullSafe(Integer value) {
        return value == null ? 0 : value;
    }
}
