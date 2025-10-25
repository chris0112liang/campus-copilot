package com.smartcampus.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.library.dto.BookCreateDTO;
import com.smartcampus.library.dto.BookQueryDTO;
import com.smartcampus.library.dto.BookUpdateDTO;
import com.smartcampus.library.entity.Book;
import com.smartcampus.library.mapper.BookMapper;
import com.smartcampus.library.service.BookService;
import com.smartcampus.library.vo.BookStatisticsVO;
import com.smartcampus.library.vo.BookVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.math.RoundingMode;

/**
 * 图书服务实现（精简版业务，保证接口可用）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookMapper bookMapper;

    /**
     * 新书入库
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addBook(BookCreateDTO createDTO) {
        Book book = new Book();
        BeanUtils.copyProperties(createDTO, book);
        initBookCounters(book);
        bookMapper.insert(book);
        return book.getId();
    }

    /**
     * ISBN 导入
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addBookByISBN(String isbn, Integer count) {
        if (!StringUtils.hasText(isbn)) {
            throw new BusinessException("ISBN 不能为空");
        }
        int importCount = count != null && count > 0 ? count : 1;
        Book exist = bookMapper.selectOne(new LambdaQueryWrapper<Book>().eq(Book::getIsbn, isbn));
        if (exist != null) {
            exist.setTotalCount(nullSafe(exist.getTotalCount()) + importCount);
            exist.setAvailableCount(nullSafe(exist.getAvailableCount()) + importCount);
            bookMapper.updateById(exist);
            return exist.getId();
        }

        Book book = new Book();
        book.setIsbn(isbn);
        book.setTitle("ISBN-" + isbn);
        book.setTotalCount(importCount);
        book.setAvailableCount(importCount);
        book.setBorrowedCount(0);
        book.setReservedCount(0);
        bookMapper.insert(book);
        return book.getId();
    }

    /**
     * 批量导入占位实现
     */
    @Override
    public Map<String, Object> batchImport(org.springframework.web.multipart.MultipartFile file) {
        Map<String, Object> result = new HashMap<>(4);
        result.put("success", false);
        result.put("message", "批量导入功能暂未实现，稍后再试~");
        return result;
    }

    /**
     * 更新图书
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBook(Long id, BookUpdateDTO updateDTO) {
        Book exist = requireBook(id);
        copyNonNullProperties(updateDTO, exist);
        bookMapper.updateById(exist);
    }

    /**
     * 下架图书
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBook(Long id) {
        requireBook(id);
        bookMapper.deleteById(id);
    }

    /**
     * 查看详情
     */
    @Override
    public BookVO getBookById(Long id) {
        Book book = requireBook(id);
        return toVO(book);
    }

    /**
     * 关键词搜索（走数据库模糊查询）
     */
    @Override
    public Page<BookVO> searchBooks(String keyword, Integer pageNum, Integer pageSize) {
        Page<Book> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Book::getTitle, keyword)
                   .or().like(Book::getAuthor, keyword)
                   .or().like(Book::getIsbn, keyword);
        }
        wrapper.orderByDesc(Book::getCreateTime);
        Page<Book> bookPage = bookMapper.selectPage(page, wrapper);
        return convertPage(bookPage);
    }

    /**
     * 分类浏览
     */
    @Override
    public Map<String, List<BookVO>> browseByCategory(Long categoryId, Integer limit) {
        int size = limit != null && limit > 0 ? limit : 10;
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            wrapper.eq(Book::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(Book::getUpdateTime).last("limit " + size);
        List<Book> books = bookMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(books)) {
            return Collections.emptyMap();
        }
        String key = categoryId == null ? "全部" : books.get(0).getCategoryName();
        if (!StringUtils.hasText(key)) {
            key = "未分类";
        }
        return Map.of(key, books.stream().map(this::toVO).collect(Collectors.toList()));
    }

    /**
     * 库存概览
     */
    @Override
    public Map<String, Object> getStock(Long id) {
        Book book = requireBook(id);
        Map<String, Object> stock = new HashMap<>(4);
        stock.put("total", nullSafe(book.getTotalCount()));
        stock.put("available", nullSafe(book.getAvailableCount()));
        stock.put("borrowed", nullSafe(book.getBorrowedCount()));
        stock.put("reserved", nullSafe(book.getReservedCount()));
        return stock;
    }

    /**
     * 书架位置
     */
    @Override
    public String getLocation(Long id) {
        Book book = requireBook(id);
        return book.getLocation();
    }

    /**
     * 新书推荐
     */
    @Override
    public List<BookVO> getNewBooks(Integer days, Integer limit) {
        int size = limit != null && limit > 0 ? limit : 10;
        LocalDateTime start = LocalDateTime.now().minusDays(days != null && days > 0 ? days : 30);
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(Book::getCreateTime, start).orderByDesc(Book::getCreateTime).last("limit " + size);
        return bookMapper.selectList(wrapper).stream().map(this::toVO).collect(Collectors.toList());
    }

    /**
     * 统计数据
     */
    @Override
    public BookStatisticsVO getStatistics() {
        List<Book> books = bookMapper.selectList(null);
        BookStatisticsVO vo = new BookStatisticsVO();
        vo.setTotalBooks(books.size());
        vo.setTotalCopies(books.stream().mapToInt(book -> nullSafe(book.getTotalCount())).sum());
        vo.setAvailableCopies(books.stream().mapToInt(book -> nullSafe(book.getAvailableCount())).sum());
        vo.setBorrowedCopies(books.stream().mapToInt(book -> nullSafe(book.getBorrowedCount())).sum());
        vo.setReservedCopies(books.stream().mapToInt(book -> nullSafe(book.getReservedCount())).sum());
        vo.setTotalViewCount(books.stream().mapToLong(book -> (long) nullSafe(book.getViewCount())).sum());
        vo.setTotalBorrowCount(books.stream().mapToLong(book -> (long) nullSafe(book.getBorrowCount())).sum());

        List<BigDecimal> ratings = books.stream()
            .map(Book::getRating)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        if (ratings.isEmpty()) {
            vo.setAverageRating(BigDecimal.ZERO);
        } else {
            BigDecimal totalRating = ratings.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            vo.setAverageRating(totalRating.divide(BigDecimal.valueOf(ratings.size()), 2, RoundingMode.HALF_UP));
        }
        return vo;
    }

    /**
     * 分页查询
     */
    @Override
    public Page<BookVO> pageBooks(BookQueryDTO queryDTO) {
        Page<Book> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Book> wrapper = buildQueryWrapper(queryDTO);
        return convertPage(bookMapper.selectPage(page, wrapper));
    }

    /**
     * 借阅次数 +1
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementBorrowCount(Long bookId) {
        Book book = requireBook(bookId);
        book.setBorrowCount(nullSafe(book.getBorrowCount()) + 1);
        bookMapper.updateById(book);
    }

    /**
     * 浏览次数 +1
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementViewCount(Long bookId) {
        Book book = requireBook(bookId);
        book.setViewCount(nullSafe(book.getViewCount()) + 1);
        bookMapper.updateById(book);
    }

    /**
     * 可借状态检查
     */
    @Override
    public boolean checkAvailable(Long bookId) {
        Book book = bookMapper.selectById(bookId);
        return book != null && nullSafe(book.getAvailableCount()) > 0;
    }

    // ---------- 内部辅助方法 ----------

    private void initBookCounters(Book book) {
        if (book.getTotalCount() == null) {
            book.setTotalCount(0);
        }
        if (book.getAvailableCount() == null) {
            book.setAvailableCount(book.getTotalCount());
        }
        if (book.getBorrowedCount() == null) {
            book.setBorrowedCount(0);
        }
        if (book.getReservedCount() == null) {
            book.setReservedCount(0);
        }
        if (book.getViewCount() == null) {
            book.setViewCount(0);
        }
        if (book.getBorrowCount() == null) {
            book.setBorrowCount(0);
        }
        if (book.getRating() == null) {
            book.setRating(BigDecimal.ZERO);
        }
    }

    private Book requireBook(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException("图书不存在，ID=" + id);
        }
        return book;
    }

    private BookVO toVO(Book book) {
        BookVO vo = new BookVO();
        BeanUtils.copyProperties(book, vo);
        vo.setCanBorrow(nullSafe(book.getAvailableCount()) > 0);
        return vo;
    }

    private Page<BookVO> convertPage(Page<Book> bookPage) {
        Page<BookVO> result = new Page<>(bookPage.getCurrent(), bookPage.getSize(), bookPage.getTotal());
        result.setRecords(bookPage.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        return result;
    }

    private LambdaQueryWrapper<Book> buildQueryWrapper(BookQueryDTO queryDTO) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.and(w -> w.like(Book::getTitle, queryDTO.getKeyword())
                              .or().like(Book::getAuthor, queryDTO.getKeyword())
                              .or().like(Book::getIsbn, queryDTO.getKeyword()));
        }
        if (StringUtils.hasText(queryDTO.getIsbn())) {
            wrapper.eq(Book::getIsbn, queryDTO.getIsbn());
        }
        if (StringUtils.hasText(queryDTO.getTitle())) {
            wrapper.like(Book::getTitle, queryDTO.getTitle());
        }
        if (StringUtils.hasText(queryDTO.getAuthor())) {
            wrapper.like(Book::getAuthor, queryDTO.getAuthor());
        }
        if (StringUtils.hasText(queryDTO.getPublisher())) {
            wrapper.like(Book::getPublisher, queryDTO.getPublisher());
        }
        if (queryDTO.getCategoryId() != null) {
            wrapper.eq(Book::getCategoryId, queryDTO.getCategoryId());
        }
        if (StringUtils.hasText(queryDTO.getStatus())) {
            wrapper.eq(Book::getStatus, queryDTO.getStatus());
        }
        if (StringUtils.hasText(queryDTO.getLocation())) {
            wrapper.like(Book::getLocation, queryDTO.getLocation());
        }
        if (queryDTO.getPublishDateStart() != null) {
            wrapper.ge(Book::getPublishDate, queryDTO.getPublishDateStart());
        }
        if (queryDTO.getPublishDateEnd() != null) {
            wrapper.le(Book::getPublishDate, queryDTO.getPublishDateEnd());
        }
        wrapper.orderByDesc(Book::getUpdateTime);
        return wrapper;
    }

    private void copyNonNullProperties(BookUpdateDTO source, Book target) {
        if (StringUtils.hasText(source.getTitle())) {
            target.setTitle(source.getTitle());
        }
        if (StringUtils.hasText(source.getAuthor())) {
            target.setAuthor(source.getAuthor());
        }
        if (StringUtils.hasText(source.getPublisher())) {
            target.setPublisher(source.getPublisher());
        }
        if (source.getPublishDate() != null) {
            target.setPublishDate(source.getPublishDate());
        }
        if (source.getCategoryId() != null) {
            target.setCategoryId(source.getCategoryId());
        }
        if (StringUtils.hasText(source.getCategoryName())) {
            target.setCategoryName(source.getCategoryName());
        }
        if (StringUtils.hasText(source.getLocation())) {
            target.setLocation(source.getLocation());
        }
        if (source.getTotalCount() != null) {
            target.setTotalCount(source.getTotalCount());
        }
        if (source.getPrice() != null) {
            target.setPrice(source.getPrice());
        }
        if (source.getPages() != null) {
            target.setPages(source.getPages());
        }
        if (StringUtils.hasText(source.getLanguage())) {
            target.setLanguage(source.getLanguage());
        }
        if (StringUtils.hasText(source.getCoverUrl())) {
            target.setCoverUrl(source.getCoverUrl());
        }
        if (StringUtils.hasText(source.getDescription())) {
            target.setDescription(source.getDescription());
        }
        if (StringUtils.hasText(source.getKeywords())) {
            target.setKeywords(source.getKeywords());
        }
        if (StringUtils.hasText(source.getStatus())) {
            target.setStatus(source.getStatus());
        }
    }

    private int nullSafe(Integer value) {
        return value == null ? 0 : value;
    }
}
