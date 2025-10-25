package com.smartcampus.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.library.entity.BorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 借阅记录 Mapper
 *
 * @author BaSui
 * @date 2025-01-03
 */
@Mapper
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    /**
     * 根据用户ID查询借阅记录
     */
    @Select("SELECT * FROM lib_borrow_record WHERE user_id = #{userId} AND deleted = 0")
    List<BorrowRecord> selectByUserId(@Param("userId") Long userId);

    /**
     * 查找相似用户
     */
    List<Long> findSimilarUsers(@Param("userId") Long userId, @Param("limit") int limit);

    /**
     * 根据用户ID列表查询借阅记录
     */
    @Select("<script>" +
            "SELECT * FROM lib_borrow_record WHERE user_id IN " +
            "<foreach collection='userIds' item='userId' open='(' separator=',' close=')'>" +
            "#{userId}" +
            "</foreach> AND deleted = 0" +
            "</script>")
    List<BorrowRecord> selectByUserIds(@Param("userIds") List<Long> userIds);

    /**
     * 根据用户ID和年份查询借阅记录
     */
    @Select("SELECT * FROM lib_borrow_record " +
            "WHERE user_id = #{userId} " +
            "AND YEAR(borrow_date) = #{year} " +
            "AND deleted = 0")
    List<BorrowRecord> selectByUserIdAndYear(@Param("userId") Long userId, 
                                             @Param("year") Integer year);

    /**
     * 查询年度统计
     */
    Map<String, Object> selectYearStatistics(@Param("userId") Long userId, 
                                             @Param("year") Integer year);

    /**
     * 查询用户喜爱的作者
     */
    List<String> selectFavoriteAuthors(@Param("userId") Long userId, 
                                       @Param("limit") int limit);

    /**
     * 查询借阅趋势
     */
    List<Map<String, Object>> selectTrends(@Param("startDate") String startDate,
                                           @Param("endDate") String endDate);
}
