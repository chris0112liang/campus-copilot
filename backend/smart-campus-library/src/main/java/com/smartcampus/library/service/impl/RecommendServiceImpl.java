package com.smartcampus.library.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.library.entity.Book;
import com.smartcampus.library.entity.BorrowRecord;
import com.smartcampus.library.mapper.BookMapper;
import com.smartcampus.library.mapper.BorrowRecordMapper;
import com.smartcampus.library.service.RecommendService;
import com.smartcampus.library.vo.BookVO;
import com.smartcampus.library.vo.ReadingReportVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 推荐服务实现类
 *
 * @author BaSui
 * @date 2025-01-03
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendServiceImpl implements RecommendService {

    private final BookMapper bookMapper;
    private final BorrowRecordMapper borrowRecordMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    // 缓存配置
    private static final String CACHE_PREFIX_HOT = "recommend:hot:";
    private static final String CACHE_PREFIX_PERSONAL = "recommend:personal:";
    private static final String CACHE_PREFIX_SIMILAR = "recommend:similar:";
    private static final long CACHE_TTL_HOURS = 1;
    
    // 推荐算法配置
    private static final int DEFAULT_LIMIT = 10;
    private static final int SIMILAR_USER_COUNT = 10;
    private static final double MIN_SIMILARITY_SCORE = 0.5;

    @Override
    public List<BookVO> getHotBooks(String period, Integer limit) {
        // 使用默认限制
        if (limit == null || limit <= 0) {
            limit = DEFAULT_LIMIT;
        }
        log.info("获取热门图书推荐 - period: {}, limit: {}", period, limit);
        
        String cacheKey = CACHE_PREFIX_HOT + period + ":" + limit;
        
        // 尝试从缓存获取
        @SuppressWarnings("unchecked")
        List<BookVO> cached = (List<BookVO>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取热门图书");
            return cached;
        }
        
        // 计算时间范围
        LocalDate startDate = calculateStartDate(period);
        LocalDate endDate = LocalDate.now();
        
        // 查询热门图书统计
        List<Map<String, Object>> hotBookStats = bookMapper.selectHotBooks(
            startDate.toString(), endDate.toString(), limit
        );
        
        // 转换为BookVO
        List<BookVO> hotBooks = hotBookStats.stream()
            .map(this::mapToBookVO)
            .collect(Collectors.toList());
        
        // 写入缓存
        redisTemplate.opsForValue().set(cacheKey, hotBooks, CACHE_TTL_HOURS, TimeUnit.HOURS);
        
        log.info("热门图书推荐完成 - count: {}", hotBooks.size());
        
        return hotBooks;
    }

    @Override
    public List<BookVO> getPersonalRecommendations(Long userId, Integer limit) {
        // 使用默认限制
        if (limit == null || limit <= 0) {
            limit = DEFAULT_LIMIT;
        }
        log.info("获取个性化推荐 - userId: {}, limit: {}", userId, limit);
        
        String cacheKey = CACHE_PREFIX_PERSONAL + userId + ":" + limit;
        
        // 尝试从缓存获取
        @SuppressWarnings("unchecked")
        List<BookVO> cached = (List<BookVO>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取个性化推荐");
            return cached;
        }
        
        // 获取用户借阅历史
        List<BorrowRecord> history = borrowRecordMapper.selectByUserId(userId);
        
        List<BookVO> recommendations;
        
        if (history.isEmpty()) {
            // 冷启动处理：返回热门图书
            log.info("用户无借阅历史，使用热门图书推荐");
            recommendations = getHotBooks("MONTH", limit);
        } else {
            // 基于历史推荐
            List<Long> historyBookIds = history.stream()
                .map(BorrowRecord::getBookId)
                .distinct()
                .collect(Collectors.toList());
            
            List<Book> recommendedBooks = bookMapper.selectRecommendedByHistory(historyBookIds, limit);
            
            recommendations = recommendedBooks.stream()
                .map(this::convertToBookVO)
                .collect(Collectors.toList());
            
            // 如果推荐不足，补充协同过滤推荐
            if (recommendations.size() < limit) {
                List<BookVO> collaborative = getCollaborativeRecommendations(userId, limit - recommendations.size());
                recommendations.addAll(collaborative);
            }
        }
        
        // 写入缓存
        redisTemplate.opsForValue().set(cacheKey, recommendations, CACHE_TTL_HOURS, TimeUnit.HOURS);
        
        log.info("个性化推荐完成 - count: {}", recommendations.size());
        
        return recommendations;
    }

    /**
     * 协同过滤推荐
     */
    public List<BookVO> getCollaborativeRecommendations(Long userId, Integer limit) {
        log.info("执行协同过滤推荐 - userId: {}, limit: {}", userId, limit);
        
        // 找到相似用户（基于借阅相似度）
        List<Long> similarUsers = borrowRecordMapper.findSimilarUsers(userId, SIMILAR_USER_COUNT);
        
        if (similarUsers.isEmpty()) {
            log.info("未找到相似用户，返回空推荐");
            return new ArrayList<>();
        }
        
        // 获取相似用户的借阅记录
        List<BorrowRecord> similarUserRecords = borrowRecordMapper.selectByUserIds(similarUsers);
        
        // 获取当前用户已借阅的图书ID（用于过滤）
        List<BorrowRecord> userHistory = borrowRecordMapper.selectByUserId(userId);
        Set<Long> userBookIds = userHistory.stream()
            .map(BorrowRecord::getBookId)
            .collect(Collectors.toSet());
        
        // 统计图书被借阅次数（排除已借阅的）
        Map<Long, Long> bookFrequency = similarUserRecords.stream()
            .filter(record -> !userBookIds.contains(record.getBookId()))
            .collect(Collectors.groupingBy(BorrowRecord::getBookId, Collectors.counting()));
        
        // 计算推荐分数并过滤低分图书
        // 推荐分数 = 借阅次数 / 相似用户数
        double similarUserCountDouble = similarUsers.size();
        List<Long> recommendedBookIds = bookFrequency.entrySet().stream()
            .filter(entry -> (entry.getValue() / similarUserCountDouble) >= MIN_SIMILARITY_SCORE)
            .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
            .limit(limit)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
        
        if (recommendedBookIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 获取图书信息
        List<Book> books = bookMapper.selectByIds(recommendedBookIds);
        
        return books.stream()
            .map(this::convertToBookVO)
            .collect(Collectors.toList());
    }

    @Override
    public List<BookVO> getSimilarBooks(Long bookId, Integer limit) {
        log.info("获取相似图书推荐 - bookId: {}, limit: {}", bookId, limit);
        
        String cacheKey = CACHE_PREFIX_SIMILAR + bookId + ":" + limit;
        
        // 尝试从缓存获取
        @SuppressWarnings("unchecked")
        List<BookVO> cached = (List<BookVO>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }
        
        // 获取原图书信息
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "图书不存在");
        }
        
        // 查询相似图书
        List<Book> similarBooks = bookMapper.selectSimilarBooks(
            book.getCategory(), book.getAuthor(), bookId, limit
        );
        
        List<BookVO> result = similarBooks.stream()
            .map(this::convertToBookVO)
            .collect(Collectors.toList());
        
        // 写入缓存
        redisTemplate.opsForValue().set(cacheKey, result, CACHE_TTL_HOURS, TimeUnit.HOURS);
        
        return result;
    }

    @Override
    public ReadingReportVO generateReadingReport(Long userId, Integer year) {
        log.info("生成阅读报告 - userId: {}, year: {}", userId, year);
        
        // 获取年度借阅记录
        List<BorrowRecord> yearRecords = borrowRecordMapper.selectByUserIdAndYear(userId, year);
        
        // 获取统计数据
        Map<String, Object> stats = borrowRecordMapper.selectYearStatistics(userId, year);
        
        ReadingReportVO report = new ReadingReportVO();
        report.setUserId(userId);
        report.setYear(year);
        report.setTotalBooks(stats.get("totalBooks") != null ? (Integer) stats.get("totalBooks") : 0);
        report.setTotalDays(stats.get("totalDays") != null ? (Integer) stats.get("totalDays") : 0);
        report.setFavoriteCategory((String) stats.get("favoriteCategory"));
        report.setFavoriteAuthor((String) stats.get("favoriteAuthor"));
        report.setGenerateTime(LocalDateTime.now());
        
        // 计算月度趋势
        Map<Integer, Integer> monthlyTrend = new HashMap<>();
        for (BorrowRecord record : yearRecords) {
            int month = record.getBorrowDate().getMonthValue();
            monthlyTrend.merge(month, 1, Integer::sum);
        }
        report.setMonthlyTrend(monthlyTrend);
        
        // 设置推荐图书
        List<BookVO> recommendations = getPersonalRecommendations(userId, 5);
        report.setRecommendedBooks(recommendations);
        
        log.info("阅读报告生成完成");
        
        return report;
    }

    @Override
    public List<BookVO> guessYouLike(Long userId, Integer limit) {
        log.info("猜你喜欢推荐 - userId: {}, limit: {}", userId, limit);
        
        // 结合多种推荐策略
        List<BookVO> result = new ArrayList<>();
        
        // 30% 个性化推荐
        List<BookVO> personal = getPersonalRecommendations(userId, (int) (limit * 0.3));
        result.addAll(personal);
        
        // 30% 热门推荐
        List<BookVO> hot = getHotBooks("WEEK", (int) (limit * 0.3));
        result.addAll(hot);
        
        // 40% 新书推荐
        List<BookVO> newBooks = getNewArrivals(null, 30, (int) (limit * 0.4));
        result.addAll(newBooks);
        
        // 去重并限制数量
        return result.stream()
            .distinct()
            .limit(limit)
            .collect(Collectors.toList());
    }

    @Override
    public List<BookVO> getNewArrivals(Long categoryId, Integer days, Integer limit) {
        log.info("获取新书推荐 - categoryId: {}, days: {}, limit: {}", categoryId, days, limit);
        
        LocalDate cutoffDate = LocalDate.now().minusDays(days);
        
        List<Book> newBooks = bookMapper.selectNewArrivals(categoryId, cutoffDate, limit);
        
        return newBooks.stream()
            .map(this::convertToBookVO)
            .collect(Collectors.toList());
    }

    @Override
    public Map<String, List<BookVO>> getRecommendationsByCategory(Integer categoriesLimit, Integer booksPerCategory) {
        log.info("获取分类推荐 - categoriesLimit: {}, booksPerCategory: {}", 
                 categoriesLimit, booksPerCategory);
        
        // 获取热门类别
        List<String> topCategories = bookMapper.selectTopCategories(categoriesLimit);
        
        Map<String, List<BookVO>> result = new HashMap<>();
        
        for (String category : topCategories) {
            List<Book> categoryBooks = bookMapper.selectByCategory(category, booksPerCategory);
            List<BookVO> bookVOs = categoryBooks.stream()
                .map(this::convertToBookVO)
                .collect(Collectors.toList());
            result.put(category, bookVOs);
        }
        
        return result;
    }

    @Override
    public List<BookVO> getRecommendationsByAuthor(Long userId, Integer limit) {
        log.info("获取作者推荐 - userId: {}, limit: {}", userId, limit);
        
        // 获取用户喜爱的作者
        List<String> favoriteAuthors = borrowRecordMapper.selectFavoriteAuthors(userId, 5);
        
        if (favoriteAuthors.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 获取这些作者的其他作品
        List<Book> authorBooks = bookMapper.selectByAuthors(favoriteAuthors, limit);
        
        return authorBooks.stream()
            .map(this::convertToBookVO)
            .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getBorrowingTrends(String period) {
        log.info("获取借阅趋势 - period: {}", period);
        
        Map<String, Object> trends = new HashMap<>();
        
        LocalDate startDate = calculateStartDate(period);
        LocalDate endDate = LocalDate.now();
        
        // 获取趋势数据
        List<Map<String, Object>> trendData = borrowRecordMapper.selectTrends(
            startDate.toString(), endDate.toString()
        );
        
        trends.put("period", period);
        trends.put("startDate", startDate);
        trends.put("endDate", endDate);
        trends.put("data", trendData);
        
        return trends;
    }

    @Override
    public void submitFeedback(Long userId, Long bookId, String feedbackType, String comment) {
        log.info("提交推荐反馈 - userId: {}, bookId: {}, type: {}", userId, bookId, feedbackType);
        
        // 记录反馈
        bookMapper.insertRecommendFeedback(userId, bookId, feedbackType, comment);
        
        // 清除用户推荐缓存，以便更新推荐
        String cachePattern = CACHE_PREFIX_PERSONAL + userId + ":*";
        redisTemplate.delete(cachePattern);
        
        log.info("推荐反馈已记录，缓存已更新");
    }

    /**
     * 计算起始日期
     */
    private LocalDate calculateStartDate(String period) {
        LocalDate now = LocalDate.now();
        return switch (period.toUpperCase()) {
            case "DAY" -> now.minusDays(1);
            case "WEEK" -> now.minusWeeks(1);
            case "MONTH" -> now.minusMonths(1);
            case "QUARTER" -> now.minusMonths(3);
            case "YEAR" -> now.minusYears(1);
            default -> now.minusMonths(1);
        };
    }

    /**
     * 转换Map到BookVO
     */
    private BookVO mapToBookVO(Map<String, Object> map) {
        BookVO vo = new BookVO();
        vo.setId(((Number) map.get("bookId")).longValue());
        vo.setTitle((String) map.get("title"));
        vo.setAuthor((String) map.get("author"));
        vo.setCategory((String) map.get("category"));
        vo.setBorrowCount(map.get("borrowCount") != null ? ((Number) map.get("borrowCount")).intValue() : 0);
        return vo;
    }

    /**
     * 转换Book实体到BookVO
     */
    private BookVO convertToBookVO(Book book) {
        BookVO vo = new BookVO();
        BeanUtils.copyProperties(book, vo);
        return vo;
    }
}
