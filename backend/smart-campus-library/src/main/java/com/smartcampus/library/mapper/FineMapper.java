package com.smartcampus.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.library.entity.Fine;
import com.smartcampus.library.vo.FineStatisticsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 罚款映射器
 *
 * @author BaSui
 * @date 2025-01-03
 */
@Mapper
public interface FineMapper extends BaseMapper<Fine> {

    /**
     * 根据借阅ID查询罚款
     */
    @Select("SELECT * FROM lib_fine WHERE borrow_id = #{borrowId} AND deleted = 0 LIMIT 1")
    Fine selectByBorrowId(@Param("borrowId") Long borrowId);

    /**
     * 查询用户未缴罚款
     */
    @Select("SELECT * FROM lib_fine WHERE user_id = #{userId} AND status = 0 AND deleted = 0")
    List<Fine> selectUnpaidByUserId(@Param("userId") Long userId);

    /**
     * 统计罚款数据
     */
    FineStatisticsVO selectStatistics(@Param("startDate") String startDate,
                                      @Param("endDate") String endDate,
                                      @Param("userId") Long userId);
}
