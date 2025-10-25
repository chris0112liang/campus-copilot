package com.smartcampus.library.service.impl;
import com.smartcampus.library.BaseTest;

import com.smartcampus.library.entity.Book;
import com.smartcampus.library.entity.BorrowRecord;
import com.smartcampus.library.mapper.BookMapper;
import com.smartcampus.library.mapper.BorrowRecordMapper;
import com.smartcampus.library.vo.BookVO;
import com.smartcampus.library.vo.ReadingReportVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 推荐服务测试类 - TDD驱动
 *
 * @author BaSui
 * @date 2025-01-03
 */
@DisplayName("推荐服务TDD测试套件")
class RecommendServiceImplTest extends BaseTest {

    @InjectMocks
    private RecommendServiceImpl recommendService;

    @Mock
    private BookMapper bookMapper;

    @Mock
    private BorrowRecordMapper borrowRecordMapper;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    private Book testBook;
    private BookVO testBookVO;
    private BorrowRecord testBorrowRecord;
    private List<Book> testBooks;
    private List<BorrowRecord> testBorrowRecords;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 初始化测试图书数据
        testBook = new Book();
        testBook.setId(1L);
        testBook.setTitle("Java编程思想");
        testBook.setAuthor("Bruce Eckel");
        testBook.setCategory("计算机");
        testBook.setPublisher("机械工业出版社");
        testBook.setPublishDate(LocalDate.of(2020, 1, 1));
        testBook.setTotalCount(5);
        testBook.setAvailableCount(3);
        testBook.setStatus("1");

        testBookVO = new BookVO();
        testBookVO.setId(1L);
        testBookVO.setTitle("Java编程思想");
        testBookVO.setAuthor("Bruce Eckel");
        testBookVO.setCategory("计算机");
        testBookVO.setPublisher("机械工业出版社");

        testBorrowRecord = new BorrowRecord();
        testBorrowRecord.setId(1L);
        testBorrowRecord.setUserId(100L);
        testBorrowRecord.setBookId(1L);
        testBorrowRecord.setBorrowDate(LocalDate.now().minusDays(10));
        testBorrowRecord.setDueDate(LocalDate.now().plusDays(20));

        // 初始化测试列表
        testBooks = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            Book book = new Book();
            book.setId((long) i);
            book.setTitle("测试图书" + i);
            book.setAuthor("作者" + i);
            book.setCategory(i % 2 == 0 ? "计算机" : "文学");
            book.setPublishDate(LocalDate.now().minusDays(i * 10));
            testBooks.add(book);
        }

        testBorrowRecords = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            BorrowRecord record = new BorrowRecord();
            record.setId((long) i);
            record.setUserId(100L);
            record.setBookId((long) i);
            record.setBorrowDate(LocalDate.now().minusDays(i));
            testBorrowRecords.add(record);
        }

        // 设置Redis mock (使用lenient模式，因为不是所有测试都使用Redis)
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    @DisplayName("1. 热门图书推荐测试 - 基于借阅次数排序")
    void should_GetHotBooks_When_QueryByPeriod_Then_ReturnSortedList() {
        // Given
        String period = "WEEK";
        Integer limit = 5;
        String cacheKey = "recommend:hot:WEEK:5";
        
        List<Map<String, Object>> hotBookStats = Arrays.asList(
            createBookStat(1L, "Java编程思想", 100),
            createBookStat(2L, "深入理解JVM", 85),
            createBookStat(3L, "算法导论", 70),
            createBookStat(4L, "设计模式", 65),
            createBookStat(5L, "Spring实战", 60)
        );
        
        when(valueOperations.get(cacheKey)).thenReturn(null);
        when(bookMapper.selectHotBooks(anyString(), anyString(), anyInt())).thenReturn(hotBookStats);

        // When
        List<BookVO> hotBooks = recommendService.getHotBooks(period, limit);

        // Then
        assertNotNull(hotBooks);
        assertEquals(5, hotBooks.size());
        assertEquals("Java编程思想", hotBooks.get(0).getTitle());
        
        // 验证缓存写入
        verify(valueOperations).set(eq(cacheKey), any(), eq(1L), eq(TimeUnit.HOURS));
    }

    @Test
    @DisplayName("2. 个性化推荐测试 - 基于用户借阅历史")
    void should_GetPersonalRecommendations_When_UserHasHistory_Then_ReturnRelevantBooks() {
        // Given
        Long userId = 100L;
        Integer limit = 10;
        
        // 模拟用户借阅历史
        when(borrowRecordMapper.selectByUserId(userId)).thenReturn(testBorrowRecords);
        
        // 模拟基于历史推荐的图书
        List<Book> recommendedBooks = testBooks.subList(0, 5);
        when(bookMapper.selectRecommendedByHistory(anyList(), anyInt())).thenReturn(recommendedBooks);

        // When
        List<BookVO> recommendations = recommendService.getPersonalRecommendations(userId, limit);

        // Then
        assertNotNull(recommendations);
        assertFalse(recommendations.isEmpty());
        assertTrue(recommendations.size() <= limit);
        
        verify(borrowRecordMapper).selectByUserId(userId);
    }

    @Test
    @DisplayName("3. 协同过滤推荐测试 - 基于相似用户")
    void should_ApplyCollaborativeFiltering_When_FindSimilarUsers_Then_RecommendBooks() {
        // Given
        Long userId = 100L;
        Integer limit = 5;
        
        // 模拟当前用户的借阅历史（用于过滤）
        when(borrowRecordMapper.selectByUserId(userId)).thenReturn(testBorrowRecords);
        
        // 模拟相似用户
        List<Long> similarUsers = Arrays.asList(101L, 102L, 103L);
        when(borrowRecordMapper.findSimilarUsers(userId, 10)).thenReturn(similarUsers);
        
        // 模拟相似用户的借阅记录
        List<BorrowRecord> similarUserRecords = new ArrayList<>();
        for (Long similarUser : similarUsers) {
            BorrowRecord record = new BorrowRecord();
            record.setUserId(similarUser);
            record.setBookId(10L + similarUser % 10);
            similarUserRecords.add(record);
        }
        lenient().when(borrowRecordMapper.selectByUserIds(anyList())).thenReturn(similarUserRecords);
        
        // 模拟推荐结果
        lenient().when(bookMapper.selectByIds(anyList())).thenReturn(testBooks.subList(0, limit));

        // When
        List<BookVO> collaborativeRecommendations = recommendService.getCollaborativeRecommendations(userId, limit);

        // Then
        assertNotNull(collaborativeRecommendations);
        assertTrue(collaborativeRecommendations.size() <= limit);
        verify(borrowRecordMapper).findSimilarUsers(userId, 10);
        verify(borrowRecordMapper).selectByUserId(userId);
        verify(borrowRecordMapper).selectByUserIds(similarUsers);
    }

    @Test
    @DisplayName("4. 推荐结果缓存测试 - Redis缓存机制")
    void should_UseCache_When_RequestSameRecommendation_Then_ReturnFromCache() {
        // Given
        Long userId = 100L;
        Integer limit = 10;
        String cacheKey = "recommend:personal:" + userId + ":" + limit;
        
        List<BookVO> cachedRecommendations = Arrays.asList(testBookVO);
        when(valueOperations.get(cacheKey)).thenReturn(cachedRecommendations);

        // When
        List<BookVO> recommendations = recommendService.getPersonalRecommendations(userId, limit);

        // Then
        assertNotNull(recommendations);
        assertEquals(cachedRecommendations, recommendations);
        
        // 验证没有查询数据库
        verify(borrowRecordMapper, never()).selectByUserId(anyLong());
        verify(bookMapper, never()).selectRecommendedByHistory(anyList(), anyInt());
    }

    @Test
    @DisplayName("5. 相似图书推荐测试 - 基于内容相似度")
    void should_GetSimilarBooks_When_GivenBookId_Then_ReturnSimilarOnes() {
        // Given
        Long bookId = 1L;
        Integer limit = 5;
        
        when(bookMapper.selectById(bookId)).thenReturn(testBook);
        
        // 模拟相似图书
        List<Book> similarBooks = testBooks.stream()
            .filter(b -> "计算机".equals(b.getCategory()))
            .limit(limit)
            .toList();
        
        when(bookMapper.selectSimilarBooks(testBook.getCategory(), testBook.getAuthor(), bookId, limit))
            .thenReturn(similarBooks);

        // When
        List<BookVO> similar = recommendService.getSimilarBooks(bookId, limit);

        // Then
        assertNotNull(similar);
        assertTrue(similar.size() <= limit);
        // 验证相似图书都是同一类别
        assertTrue(similar.stream().allMatch(b -> "计算机".equals(b.getCategory())));
    }

    @Test
    @DisplayName("6. 阅读报告生成测试")
    void should_GenerateReadingReport_When_YearProvided_Then_ReturnStatistics() {
        // Given
        Long userId = 100L;
        Integer year = 2025;
        
        // 模拟用户年度借阅记录
        List<BorrowRecord> yearRecords = testBorrowRecords;
        when(borrowRecordMapper.selectByUserIdAndYear(userId, year)).thenReturn(yearRecords);
        
        // 模拟统计数据
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalBooks", 50);
        stats.put("totalDays", 365);
        stats.put("favoriteCategory", "计算机");
        stats.put("favoriteAuthor", "Bruce Eckel");
        
        when(borrowRecordMapper.selectYearStatistics(userId, year)).thenReturn(stats);

        // When
        ReadingReportVO report = recommendService.generateReadingReport(userId, year);

        // Then
        assertNotNull(report);
        assertEquals(userId, report.getUserId());
        assertEquals(year, report.getYear());
        assertNotNull(report.getTotalBooks());
        assertNotNull(report.getFavoriteCategory());
    }

    @Test
    @DisplayName("7. 新书推荐测试 - 按发布时间筛选")
    void should_GetNewArrivals_When_QueryByDays_Then_ReturnRecentBooks() {
        // Given
        Long categoryId = null; // 不限类别
        Integer days = 30;
        Integer limit = 10;
        
        LocalDate cutoffDate = LocalDate.now().minusDays(days);
        
        List<Book> newBooks = testBooks.stream()
            .filter(b -> b.getPublishDate() != null && b.getPublishDate().isAfter(cutoffDate))
            .limit(limit)
            .toList();
        
        when(bookMapper.selectNewArrivals(isNull(), any(LocalDate.class), eq(limit)))
            .thenReturn(newBooks);

        // When
        List<BookVO> newArrivals = recommendService.getNewArrivals(categoryId, days, limit);

        // Then
        assertNotNull(newArrivals);
        assertTrue(newArrivals.size() <= limit);
        // 验证都是近期图书
        verify(bookMapper).selectNewArrivals(isNull(), any(LocalDate.class), eq(limit));
    }

    @Test
    @DisplayName("8. 推荐算法性能测试 - 响应时间验证")
    void should_CompleteQuickly_When_LargeDataSet_Then_ResponseWithinTimeout() {
        // Given
        Long userId = 100L;
        Integer limit = 100;
        
        // 模拟大量数据
        List<BorrowRecord> largeHistory = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            BorrowRecord record = new BorrowRecord();
            record.setUserId(userId);
            record.setBookId((long) i);
            largeHistory.add(record);
        }
        
        when(borrowRecordMapper.selectByUserId(userId)).thenReturn(largeHistory);
        when(bookMapper.selectRecommendedByHistory(anyList(), anyInt())).thenReturn(testBooks);

        // When
        long startTime = System.currentTimeMillis();
        List<BookVO> recommendations = recommendService.getPersonalRecommendations(userId, limit);
        long endTime = System.currentTimeMillis();
        long responseTime = endTime - startTime;

        // Then
        assertNotNull(recommendations);
        assertTrue(responseTime < 1000, "推荐算法响应时间应小于1秒");
    }

    @Test
    @DisplayName("9. 冷启动问题处理 - 新用户推荐")
    void should_HandleColdStart_When_NewUserNoHistory_Then_ReturnPopularBooks() {
        // Given
        Long newUserId = 999L;
        Integer limit = 10;
        
        // 模拟新用户无借阅历史
        when(borrowRecordMapper.selectByUserId(newUserId)).thenReturn(new ArrayList<>());
        
        // 返回热门图书作为默认推荐
        when(bookMapper.selectHotBooks(anyString(), anyString(), anyInt()))
            .thenReturn(createHotBooksList(limit));

        // When
        List<BookVO> recommendations = recommendService.getPersonalRecommendations(newUserId, limit);

        // Then
        assertNotNull(recommendations);
        assertFalse(recommendations.isEmpty());
        // 验证调用了热门图书查询
        verify(bookMapper).selectHotBooks(anyString(), anyString(), anyInt());
    }

    @Test
    @DisplayName("10. 推荐反馈处理测试")
    void should_RecordFeedback_When_UserSubmitsFeedback_Then_ImproveRecommendation() {
        // Given
        Long userId = 100L;
        Long bookId = 1L;
        String feedbackType = "LIKE";
        String comment = "很好的推荐";

        // When
        recommendService.submitFeedback(userId, bookId, feedbackType, comment);

        // Then
        // 验证反馈被记录
        verify(bookMapper).insertRecommendFeedback(userId, bookId, feedbackType, comment);
        
        // 验证缓存被清除以更新推荐
        // String cachePattern = "recommend:personal:" + userId + ":*"; // 预留用于模式匹配删除
        verify(redisTemplate).delete(anyString());
    }

    // 辅助方法
    private Map<String, Object> createBookStat(Long bookId, String title, Integer borrowCount) {
        Map<String, Object> stat = new HashMap<>();
        stat.put("bookId", bookId);
        stat.put("title", title);
        stat.put("borrowCount", borrowCount);
        return stat;
    }

    private List<Map<String, Object>> createHotBooksList(int count) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            list.add(createBookStat((long) i, "热门图书" + i, 100 - i * 5));
        }
        return list;
    }
}
