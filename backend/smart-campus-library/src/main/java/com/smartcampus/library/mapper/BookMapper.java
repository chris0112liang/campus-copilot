package com.smartcampus.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.library.entity.Book;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 图书表 Mapper
 *
 * @author BaSui
 * @date 2025-01-03
 */
@Mapper
public interface BookMapper extends BaseMapper<Book> {

    /**
     * 查询热门图书
     */
    List<Map<String, Object>> selectHotBooks(@Param("startDate") String startDate, 
                                             @Param("endDate") String endDate, 
                                             @Param("limit") Integer limit);

    /**
     * 基于历史推荐图书
     */
    List<Book> selectRecommendedByHistory(@Param("historyBookIds") List<Long> historyBookIds, 
                                          @Param("limit") Integer limit);

    /**
     * 查询相似图书
     */
    List<Book> selectSimilarBooks(@Param("category") String category,
                                  @Param("author") String author,
                                  @Param("excludeId") Long excludeId,
                                  @Param("limit") Integer limit);

    /**
     * 根据ID列表查询图书
     */
    @Select("<script>" +
            "SELECT * FROM lib_book WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach> AND deleted = 0" +
            "</script>")
    List<Book> selectByIds(@Param("ids") List<Long> ids);

    /**
     * 查询新书
     */
    List<Book> selectNewArrivals(@Param("categoryId") Long categoryId,
                                 @Param("cutoffDate") LocalDate cutoffDate,
                                 @Param("limit") Integer limit);

    /**
     * 查询热门分类
     */
    @Select("SELECT DISTINCT category FROM lib_book " +
            "WHERE deleted = 0 AND category IS NOT NULL " +
            "GROUP BY category " +
            "ORDER BY COUNT(*) DESC " +
            "LIMIT #{limit}")
    List<String> selectTopCategories(@Param("limit") Integer limit);

    /**
     * 按分类查询图书
     */
    @Select("SELECT * FROM lib_book " +
            "WHERE category = #{category} AND deleted = 0 " +
            "ORDER BY borrow_count DESC " +
            "LIMIT #{limit}")
    List<Book> selectByCategory(@Param("category") String category, 
                                @Param("limit") Integer limit);

    /**
     * 按作者列表查询图书
     */
    List<Book> selectByAuthors(@Param("authors") List<String> authors, 
                               @Param("limit") Integer limit);

    /**
     * 插入推荐反馈
     */
    @Insert("INSERT INTO lib_recommend_feedback (user_id, book_id, feedback_type, comment, create_time) " +
            "VALUES (#{userId}, #{bookId}, #{feedbackType}, #{comment}, NOW())")
    void insertRecommendFeedback(@Param("userId") Long userId,
                                @Param("bookId") Long bookId,
                                @Param("feedbackType") String feedbackType,
                                @Param("comment") String comment);
}
