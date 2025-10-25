package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.Classroom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalTime;
import java.util.List;

/**
 * 教室Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供教室基础CRUD及自定义查询方法
 */
@Mapper
public interface ClassroomMapper extends BaseMapper<Classroom> {

    /**
     * 查询可用教室列表（按条件筛选）
     *
     * @param minCapacity 最小容量
     * @param type        教室类型（可为空）
     * @param building    楼栋（可为空）
     * @param status      状态（1-启用，0-停用）
     * @return 教室列表
     */
    List<Classroom> selectAvailableClassrooms(
            @Param("minCapacity") Integer minCapacity,
            @Param("type") Integer type,
            @Param("building") String building,
            @Param("status") Integer status
    );

    /**
     * 查询指定时间段空闲的教室
     *
     * @param semester   学期
     * @param weekDay    星期几（1-7）
     * @param startWeek  开始周次
     * @param endWeek    结束周次
     * @param startTime  开始时间
     * @param endTime    结束时间
     * @param minCapacity 最小容量
     * @return 空闲教室列表
     */
    List<Classroom> selectFreeClassrooms(
            @Param("semester") String semester,
            @Param("weekDay") Integer weekDay,
            @Param("startWeek") Integer startWeek,
            @Param("endWeek") Integer endWeek,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("minCapacity") Integer minCapacity
    );

    /**
     * 按优先级排序查询教室
     *
     * @param minCapacity 最小容量
     * @param type        教室类型
     * @return 教室列表（按优先级降序）
     */
    List<Classroom> selectByPriority(
            @Param("minCapacity") Integer minCapacity,
            @Param("type") Integer type
    );

    /**
     * 统计教室利用率
     *
     * @param semester 学期
     * @return 教室利用率列表
     */
    List<Classroom> selectClassroomUtilization(@Param("semester") String semester);

    /**
     * 按楼栋统计教室数量
     *
     * @return 楼栋统计列表
     */
    List<java.util.Map<String, Object>> countByBuilding();

    /**
     * 按类型统计教室数量
     *
     * @return 类型统计列表
     */
    List<java.util.Map<String, Object>> countByType();
}
