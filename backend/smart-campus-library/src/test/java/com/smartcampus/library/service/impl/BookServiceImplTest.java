package com.smartcampus.library.service.impl;
import com.smartcampus.library.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.library.dto.BookCreateDTO;
import com.smartcampus.library.dto.BookUpdateDTO;
import com.smartcampus.library.entity.Book;
import com.smartcampus.library.mapper.BookMapper;
import com.smartcampus.library.vo.BookStatisticsVO;
import com.smartcampus.library.vo.BookVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

/**
 * BookServiceImpl 单元测试
 *
 * 主要验证：
 * 1. 新增图书时字段初始化是否正确
 * 2. ISBN 导入的增量逻辑是否奏效
 * 3. 统计信息聚合是否准确
 */
class BookServiceImplTest extends BaseTest {

    @Mock
    private BookMapper bookMapper;

    @InjectMocks
    private BookServiceImpl bookService;

    private Book sampleBook;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        sampleBook = new Book();
        sampleBook.setId(1L);
        sampleBook.setIsbn("978-1-2345-6789-0");
        sampleBook.setTitle("Java in Action");
        sampleBook.setAuthor("Geek");
        sampleBook.setTotalCount(3);
        sampleBook.setAvailableCount(2);
        sampleBook.setBorrowedCount(1);
        sampleBook.setReservedCount(0);
        sampleBook.setRating(BigDecimal.valueOf(4.5));
        sampleBook.setCreateTime(LocalDateTime.now());
        sampleBook.setUpdateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("新增图书应初始化库存相关字段")
    void addBook_shouldInitCounts() {
        BookCreateDTO dto = new BookCreateDTO();
        dto.setTitle("Spring Boot 实战");
        dto.setIsbn("978-7-111-11111-1");
        dto.setTotalCount(5);

        bookService.addBook(dto);

        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(bookMapper).insert(captor.capture());
        Book persisted = captor.getValue();

        assertThat(persisted.getTitle()).isEqualTo(dto.getTitle());
        assertThat(persisted.getTotalCount()).isEqualTo(5);
        assertThat(persisted.getAvailableCount()).isEqualTo(5);
        assertThat(persisted.getBorrowedCount()).isZero();
        assertThat(persisted.getReservedCount()).isZero();
        assertThat(persisted.getViewCount()).isZero();
        assertThat(persisted.getBorrowCount()).isZero();
        assertThat(persisted.getRating()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("ISBN 导入 - 已存在图书应叠加库存")
    void addBookByIsbn_shouldIncreaseStockWhenBookExists() {
        Book existing = new Book();
        existing.setId(66L);
        existing.setIsbn(sampleBook.getIsbn());
        existing.setTotalCount(1);
        existing.setAvailableCount(1);

        doReturn(existing).when(bookMapper).selectOne(any());

        Long bookId = bookService.addBookByISBN(sampleBook.getIsbn(), 2);

        assertThat(bookId).isEqualTo(existing.getId());
        ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
        verify(bookMapper).updateById(bookCaptor.capture());
        Book updated = bookCaptor.getValue();

        assertThat(updated.getTotalCount()).isEqualTo(3);
        assertThat(updated.getAvailableCount()).isEqualTo(3);
    }

    @Test
    @DisplayName("ISBN 导入 - 新书填充默认信息")
    void addBookByIsbn_shouldCreateBookWhenMissing() {
        doReturn(null).when(bookMapper).selectOne(any());

        bookService.addBookByISBN("978-0-1111-2222-3", 1);

        ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
        verify(bookMapper).insert(bookCaptor.capture());
        Book inserted = bookCaptor.getValue();

        assertThat(inserted.getTitle()).startsWith("ISBN-");
        assertThat(inserted.getTotalCount()).isEqualTo(1);
        assertThat(inserted.getAvailableCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("新增图书时 ISBN 不能为空")
    void addBookByIsbn_shouldValidateIsbn() {
        assertThatThrownBy(() -> bookService.addBookByISBN(" ", 1))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("ISBN 不能为空");
    }

    @Test
    @DisplayName("统计信息应正确聚合多个图书数据")
    void getStatistics_shouldAggregateFields() {
        Book another = new Book();
        another.setTotalCount(2);
        another.setAvailableCount(1);
        another.setBorrowedCount(1);
        another.setReservedCount(1);
        another.setViewCount(5);
        another.setBorrowCount(6);
        another.setRating(BigDecimal.valueOf(3.5));

        doReturn(List.of(sampleBook, another)).when(bookMapper).selectList(null);

        BookStatisticsVO statistics = bookService.getStatistics();

        assertThat(statistics.getTotalBooks()).isEqualTo(2);
        assertThat(statistics.getTotalCopies()).isEqualTo(5);
        assertThat(statistics.getAvailableCopies()).isEqualTo(3);
        assertThat(statistics.getBorrowedCopies()).isEqualTo(2);
        assertThat(statistics.getReservedCopies()).isEqualTo(1);
        assertThat(statistics.getTotalBorrowCount()).isEqualTo(6);
        assertThat(statistics.getAverageRating()).isEqualByComparingTo(BigDecimal.valueOf(4.00));
    }

    @Test
    @DisplayName("详情查询应正确转换为 VO")
    void getBookById_shouldReturnVo() {
        doReturn(sampleBook).when(bookMapper).selectById(1L);

        BookVO vo = bookService.getBookById(1L);

        assertThat(vo.getId()).isEqualTo(sampleBook.getId());
        assertThat(vo.getTitle()).isEqualTo(sampleBook.getTitle());
        assertThat(vo.getCanBorrow()).isTrue();
    }

    @Test
    @DisplayName("更新图书仅覆盖非空字段")
    void updateBook_shouldCopyOnlyNonNullFields() {
        BookUpdateDTO dto = new BookUpdateDTO();
        dto.setTitle("新标题");
        dto.setPublishDate(LocalDate.of(2024, 10, 1));

        Book entity = new Book();
        entity.setId(3L);
        entity.setTitle("旧标题");
        entity.setPublishDate(LocalDate.of(2020, 1, 1));

        doReturn(entity).when(bookMapper).selectById(3L);

        bookService.updateBook(3L, dto);

        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(bookMapper).updateById(captor.capture());
        Book updated = captor.getValue();

        assertThat(updated.getTitle()).isEqualTo("新标题");
        assertThat(updated.getPublishDate()).isEqualTo(LocalDate.of(2024, 10, 1));
    }
}
