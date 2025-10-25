package com.smartcampus.library.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.library.service.RecommendService;
import com.smartcampus.library.vo.BookVO;
import com.smartcampus.library.vo.ReadingReportVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

/**
 * 推荐系统控制器
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 提供热门图书、个性化推荐、阅读报告等API接口
 */
@RestController
@RequestMapping("/api/recommend")
@Tag(name = "推荐系统", description = "热门图书、个性化推荐、阅读报告等接口")
@RequiredArgsConstructor
public class RecommendController {

    private final RecommendService recommendService;

    /**
     * 热门图书
     */
    @GetMapping("/hot")
    @Operation(summary = "热门排行", description = "获取热门图书排行榜")
    public ApiResult<List<BookVO>> getHotBooks(
            @RequestParam(defaultValue = "MONTH") String period,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<BookVO> hotBooks = recommendService.getHotBooks(period, limit);
        return ApiResult.success(hotBooks);
    }

    /**
     * 个性化推荐
     */
    @GetMapping("/personal")
    @Operation(summary = "个性化推荐", description = "基于用户借阅历史的个性化图书推荐")
    @PreAuthorize("hasAuthority('library:recommend:personal')")
    public ApiResult<List<BookVO>> getPersonalRecommendations(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<BookVO> recommendations = recommendService.getPersonalRecommendations(userId, limit);
        return ApiResult.success(recommendations);
    }

    /**
     * 相似图书推荐
     */
    @GetMapping("/similar/{bookId}")
    @Operation(summary = "相似推荐", description = "推荐与指定图书相似的其他图书")
    public ApiResult<List<BookVO>> getSimilarBooks(
            @PathVariable Long bookId,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<BookVO> similarBooks = recommendService.getSimilarBooks(bookId, limit);
        return ApiResult.success(similarBooks);
    }

    /**
     * 阅读报告
     */
    @GetMapping("/report")
    @Operation(summary = "年度报告", description = "生成用户的年度阅读报告")
    @PreAuthorize("hasAuthority('library:recommend:report')")
    public ApiResult<ReadingReportVO> getReadingReport(
            @RequestParam Long userId,
            @RequestParam(required = false) Integer year) {
        ReadingReportVO report = recommendService.generateReadingReport(userId, year);
        return ApiResult.success(report);
    }

    /**
     * 猜你喜欢
     */
    @GetMapping("/guess")
    @Operation(summary = "智能推荐", description = "基于AI的智能图书推荐")
    @PreAuthorize("hasAuthority('library:recommend:guess')")
    public ApiResult<List<BookVO>> guessYouLike(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<BookVO> recommendations = recommendService.guessYouLike(userId, limit);
        return ApiResult.success(recommendations);
    }

    /**
     * 新书推荐
     */
    @GetMapping("/new-arrivals")
    @Operation(summary = "新书推荐", description = "推荐最新入库的图书")
    public ApiResult<List<BookVO>> getNewArrivals(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "30") Integer days,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<BookVO> newBooks = recommendService.getNewArrivals(categoryId, days, limit);
        return ApiResult.success(newBooks);
    }

    /**
     * 分类推荐
     */
    @GetMapping("/by-category")
    @Operation(summary = "分类推荐", description = "按类别推荐图书")
    public ApiResult<Map<String, List<BookVO>>> getRecommendationsByCategory(
            @RequestParam(defaultValue = "5") Integer categoriesLimit,
            @RequestParam(defaultValue = "5") Integer booksPerCategory) {
        Map<String, List<BookVO>> categoryRecommendations =
            recommendService.getRecommendationsByCategory(categoriesLimit, booksPerCategory);
        return ApiResult.success(categoryRecommendations);
    }

    /**
     * 作者推荐
     */
    @GetMapping("/by-author")
    @Operation(summary = "作者推荐", description = "基于喜欢的作者推荐图书")
    @PreAuthorize("hasAuthority('library:recommend:author')")
    public ApiResult<List<BookVO>> getRecommendationsByAuthor(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<BookVO> authorRecommendations = recommendService.getRecommendationsByAuthor(userId, limit);
        return ApiResult.success(authorRecommendations);
    }

    /**
     * 趋势分析
     */
    @GetMapping("/trends")
    @Operation(summary = "借阅趋势", description = "分析图书借阅趋势")
    @PreAuthorize("hasAuthority('library:recommend:trends')")
    public ApiResult<Map<String, Object>> getBorrowingTrends(
            @RequestParam(defaultValue = "MONTH") String period) {
        Map<String, Object> trends = recommendService.getBorrowingTrends(period);
        return ApiResult.success(trends);
    }

    /**
     * 推荐反馈
     */
    @PostMapping("/feedback")
    @Operation(summary = "推荐反馈", description = "用户对推荐结果的反馈")
    @PreAuthorize("hasAuthority('library:recommend:feedback')")
    public ApiResult<Void> submitFeedback(
            @RequestParam Long userId,
            @RequestParam Long bookId,
            @RequestParam String feedbackType,
            @RequestParam(required = false) String comment) {
        recommendService.submitFeedback(userId, bookId, feedbackType, comment);
        return ApiResult.success();
    }
}