package com.smartcampus.library.service;

import com.smartcampus.library.vo.BookVO;
import com.smartcampus.library.vo.ReadingReportVO;

import java.util.List;
import java.util.Map;

/**
 * 推荐服务接口
 *
 * @author BaSui
 * @date 2025-10-12
 */
public interface RecommendService {

    /**
     * 获取热门图书
     */
    List<BookVO> getHotBooks(String period, Integer limit);

    /**
     * 个性化推荐
     */
    List<BookVO> getPersonalRecommendations(Long userId, Integer limit);

    /**
     * 相似图书推荐
     */
    List<BookVO> getSimilarBooks(Long bookId, Integer limit);

    /**
     * 生成阅读报告
     */
    ReadingReportVO generateReadingReport(Long userId, Integer year);

    /**
     * 猜你喜欢
     */
    List<BookVO> guessYouLike(Long userId, Integer limit);

    /**
     * 新书推荐
     */
    List<BookVO> getNewArrivals(Long categoryId, Integer days, Integer limit);

    /**
     * 分类推荐
     */
    Map<String, List<BookVO>> getRecommendationsByCategory(Integer categoriesLimit, Integer booksPerCategory);

    /**
     * 作者推荐
     */
    List<BookVO> getRecommendationsByAuthor(Long userId, Integer limit);

    /**
     * 借阅趋势
     */
    Map<String, Object> getBorrowingTrends(String period);

    /**
     * 推荐反馈
     */
    void submitFeedback(Long userId, Long bookId, String feedbackType, String comment);
}
