package com.smartcampus.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.entity.DormHygieneInspection;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 宿舍卫生检查Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface DormHygieneInspectionMapper extends BaseMapper<DormHygieneInspection> {

    /**
     * 查询房间的卫生检查记录
     *
     * @param roomId 房间ID
     * @return 检查记录列表
     */
    @Select("SELECT * FROM dorm_hygiene_inspection WHERE room_id = #{roomId} AND deleted = 0 ORDER BY inspection_date DESC")
    List<DormHygieneInspection> selectByRoomId(@Param("roomId") Long roomId);

    /**
     * 查询待整改记录
     *
     * @param page 分页对象
     * @return 分页结果
     */
    @Select("SELECT * FROM dorm_hygiene_inspection WHERE rectification_required = 1 AND rectification_status = 0 AND deleted = 0 ORDER BY rectification_deadline ASC")
    Page<DormHygieneInspection> selectPendingRectifications(Page<DormHygieneInspection> page);

    /**
     * 查询日期范围内的检查记录
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 检查记录列表
     */
    @Select("SELECT * FROM dorm_hygiene_inspection WHERE inspection_date BETWEEN #{startDate} AND #{endDate} AND deleted = 0 ORDER BY inspection_date DESC")
    List<DormHygieneInspection> selectByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * 计算房间平均分数
     *
     * @param roomId 房间ID
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 平均分数
     */
    @Select("<script>" +
            "SELECT AVG(score) FROM dorm_hygiene_inspection " +
            "WHERE room_id = #{roomId} AND deleted = 0 " +
            "<if test='startDate != null'>AND inspection_date >= #{startDate}</if> " +
            "<if test='endDate != null'>AND inspection_date &lt;= #{endDate}</if>" +
            "</script>")
    Double selectAverageScoreByRoomId(@Param("roomId") Long roomId, 
                                      @Param("startDate") LocalDate startDate, 
                                      @Param("endDate") LocalDate endDate);

    /**
     * 查询卫生排名
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param limit 返回数量
     * @return 排名列表（房间ID、房间号、平均分）
     */
    @Select("SELECT dhi.room_id, dr.room_number, AVG(dhi.score) as avg_score " +
            "FROM dorm_hygiene_inspection dhi " +
            "JOIN dorm_room dr ON dhi.room_id = dr.id " +
            "WHERE dhi.inspection_date BETWEEN #{startDate} AND #{endDate} AND dhi.deleted = 0 " +
            "GROUP BY dhi.room_id, dr.room_number " +
            "ORDER BY avg_score DESC " +
            "LIMIT #{limit}")
    List<Object> selectHygieneRanking(@Param("startDate") LocalDate startDate, 
                                     @Param("endDate") LocalDate endDate, 
                                     @Param("limit") Integer limit);
}
