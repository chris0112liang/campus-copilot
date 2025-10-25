package com.smartcampus.library.service.impl;
import com.smartcampus.library.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.library.dto.BorrowDTO;
import com.smartcampus.library.dto.ReturnDTO;
import com.smartcampus.library.entity.Book;
import com.smartcampus.library.entity.BorrowRecord;
import com.smartcampus.library.mapper.BookMapper;
import com.smartcampus.library.mapper.BorrowRecordMapper;
import com.smartcampus.library.vo.BorrowRecordVO;
import com.smartcampus.library.vo.BorrowStatisticsVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

/**
 * BorrowServiceImpl 单元测试，覆盖借还书与统计关键路径
 */
class BorrowServiceImplTest extends BaseTest {

    @Mock
    private BorrowRecordMapper borrowRecordMapper;

    @Mock
    private BookMapper bookMapper;

    @InjectMocks
    private BorrowServiceImpl borrowService;

    private Book stockRichBook;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        stockRichBook = new Book();
        stockRichBook.setId(8L);
        stockRichBook.setTitle("大数据之路");
        stockRichBook.setIsbn("978-7-302-12345-6");
        stockRichBook.setTotalCount(5);
        stockRichBook.setAvailableCount(3);
        stockRichBook.setBorrowedCount(2);
    }

    @Test
    @DisplayName("成功借书后应减少库存并生成借阅记录")
    void borrowBook_shouldDecreaseAvailableStock() {
        BorrowDTO dto = new BorrowDTO();
        dto.setUserId(1001L);
        dto.setBookId(stockRichBook.getId());
        dto.setBorrowDays(15);
        dto.setBorrowDate(LocalDate.of(2025, 1, 1));

        doReturn(stockRichBook).when(bookMapper).selectById(stockRichBook.getId());
        doReturn(1).when(borrowRecordMapper).insert(any(BorrowRecord.class));
        doReturn(1).when(bookMapper).updateById(any(Book.class));

        borrowService.borrowBook(dto);

        ArgumentCaptor<BorrowRecord> recordCaptor = ArgumentCaptor.forClass(BorrowRecord.class);
        verify(borrowRecordMapper).insert(recordCaptor.capture());
        BorrowRecord record = recordCaptor.getValue();
        assertThat(record.getUserId()).isEqualTo(1001L);
        assertThat(record.getBorrowDate()).isEqualTo(LocalDate.of(2025, 1, 1));
        assertThat(record.getDueDate()).isEqualTo(LocalDate.of(2025, 1, 16));
        assertThat(record.getStatus()).isEqualTo("BORROWED");

        ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
        verify(bookMapper).updateById(bookCaptor.capture());
        Book updated = bookCaptor.getValue();
        assertThat(updated.getAvailableCount()).isEqualTo(2);
        assertThat(updated.getBorrowedCount()).isEqualTo(3);
    }

    @Test
    @DisplayName("无库存时借书应报错")
    void borrowBook_shouldThrowWhenOutOfStock() {
        stockRichBook.setAvailableCount(0);
        doReturn(stockRichBook).when(bookMapper).selectById(stockRichBook.getId());

        BorrowDTO dto = new BorrowDTO();
        dto.setUserId(1001L);
        dto.setBookId(stockRichBook.getId());

        assertThatThrownBy(() -> borrowService.borrowBook(dto))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("库存不足");
    }

    @Test
    @DisplayName("归还图书应释放库存并更新状态")
    void returnBook_shouldFreeStock() {
        BorrowRecord record = new BorrowRecord();
        record.setId(9001L);
        record.setBookId(stockRichBook.getId());
        record.setStatus("BORROWED");

        doReturn(record).when(borrowRecordMapper).selectById(record.getId());
        doReturn(stockRichBook).when(bookMapper).selectById(stockRichBook.getId());

        ReturnDTO dto = new ReturnDTO();
        dto.setBorrowId(record.getId());
        dto.setReturnStatus("NORMAL");

        borrowService.returnBook(dto);

        ArgumentCaptor<BorrowRecord> recordCaptor = ArgumentCaptor.forClass(BorrowRecord.class);
        verify(borrowRecordMapper).updateById(recordCaptor.capture());
        BorrowRecord updatedRecord = recordCaptor.getValue();
        assertThat(updatedRecord.getStatus()).isEqualTo("RETURNED");
        assertThat(updatedRecord.getReturnDate()).isEqualTo(LocalDate.now());

        ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
        verify(bookMapper).updateById(bookCaptor.capture());
        Book updatedBook = bookCaptor.getValue();
        assertThat(updatedBook.getAvailableCount()).isEqualTo(4);
    }

    @Test
    @DisplayName("续借应延长应还日期")
    void renewBook_shouldExtendDueDate() {
        BorrowRecord record = new BorrowRecord();
        record.setId(1L);
        record.setStatus("BORROWED");
        record.setDueDate(LocalDate.of(2025, 3, 1));
        record.setRenewCount(0);

        doReturn(record).when(borrowRecordMapper).selectById(record.getId());

        borrowService.renewBook(1L, 7);

        ArgumentCaptor<BorrowRecord> recordCaptor = ArgumentCaptor.forClass(BorrowRecord.class);
        verify(borrowRecordMapper).updateById(recordCaptor.capture());
        BorrowRecord updated = recordCaptor.getValue();
        assertThat(updated.getDueDate()).isEqualTo(LocalDate.of(2025, 3, 8));
        assertThat(updated.getRenewCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("借阅统计应计算借阅率与逾期率")
    void getBorrowStatistics_shouldCalculateRatios() {
        BorrowRecord borrowed = new BorrowRecord();
        borrowed.setStatus("BORROWED");
        borrowed.setBorrowDate(LocalDate.of(2025, 1, 1));
        borrowed.setDueDate(LocalDate.of(2025, 1, 31));

        BorrowRecord returned = new BorrowRecord();
        returned.setStatus("RETURNED");
        returned.setBorrowDate(LocalDate.of(2025, 1, 1));
        returned.setDueDate(LocalDate.of(2025, 1, 10));
        returned.setRenewCount(1);

        BorrowRecord overdue = new BorrowRecord();
        overdue.setStatus("OVERDUE");
        overdue.setBorrowDate(LocalDate.of(2025, 1, 1));
        overdue.setDueDate(LocalDate.of(2025, 1, 5));

        doReturn(List.of(borrowed, returned, overdue)).when(borrowRecordMapper).selectList(null);

        BorrowStatisticsVO stats = borrowService.getBorrowStatistics(null, null);

        assertThat(stats.getTotalBorrowCount()).isEqualTo(3);
        assertThat(stats.getCurrentBorrowCount()).isEqualTo(1);
        assertThat(stats.getTotalReturnCount()).isEqualTo(1);
        assertThat(stats.getOverdueCount()).isEqualTo(1);
        assertThat(stats.getRenewalCount()).isEqualTo(1);
        assertThat(stats.getBorrowRate()).isEqualTo(1D / 3D);
        assertThat(stats.getReturnRate()).isEqualTo(1D / 3D);
        assertThat(stats.getOverdueRate()).isEqualTo(1D / 3D);
    }

    @Test
    @DisplayName("✅ 借阅详情转换VO")
    void getBorrowDetail_shouldTransformToVo() {
        BorrowRecord record = new BorrowRecord();
        record.setId(100L);
        record.setBookId(stockRichBook.getId());
        record.setBookTitle(stockRichBook.getTitle());
        record.setBookIsbn(stockRichBook.getIsbn());
        record.setUserId(200L);
        record.setUserName("测试同学");
        record.setBorrowDate(LocalDate.now());
        record.setDueDate(LocalDate.now().plusDays(10));
        record.setStatus("BORROWED");
        record.setFineAmount(BigDecimal.ZERO);

        doReturn(record).when(borrowRecordMapper).selectById(100L);

        BorrowRecordVO vo = borrowService.getBorrowDetail(100L);

        assertThat(vo.getId()).isEqualTo(100L);
        assertThat(vo.getBookTitle()).isEqualTo(stockRichBook.getTitle());
        assertThat(vo.getStatus()).isEqualTo("BORROWED");
        assertThat(vo.getBorrowDate()).isNotNull();
        assertThat(vo.getDueDate()).isNotNull();
    }
}
