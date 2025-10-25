package com.smartcampus.edu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.edu.entity.Classroom;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * 教室服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供教室管理的核心业务逻辑
 */
public interface ClassroomService {

    /**
     * 分页查询教室列表
     *
     * @param page     分页对象
     * @param name     教室名称（模糊查询，可为空）
     * @param building 楼栋（可为空）
     * @param type     教室类型（可为空）
     * @param status   状态（可为空）
     * @return 分页结果
     */
    Page<Classroom> getClassroomPage(Page<Classroom> page, String name, String building, Integer type, Integer status);

    /**
     * 根据ID查询教室详情
     *
     * @param id 教室ID
     * @return 教室信息
     */
    Classroom getClassroomById(Long id);

    /**
     * 创建教室
     *
     * @param classroom 教室信息
     * @return 是否成功
     */
    boolean createClassroom(Classroom classroom);

    /**
     * 更新教室信息
     *
     * @param classroom 教室信息
     * @return 是否成功
     */
    boolean updateClassroom(Classroom classroom);

    /**
     * 删除教室（逻辑删除）
     *
     * @param id 教室ID
     * @return 是否成功
     */
    boolean deleteClassroom(Long id);

    /**
     * 批量删除教室（逻辑删除）
     *
     * @param ids 教室ID列表
     * @return 是否成功
     */
    boolean batchDeleteClassrooms(List<Long> ids);

    /**
     * 查询可用教室列表（按条件筛选）
     *
     * @param minCapacity 最小容量
     * @param type        教室类型（可为空）
     * @param building    楼栋（可为空）
     * @return 教室列表
     */
    List<Classroom> getAvailableClassrooms(Integer minCapacity, Integer type, String building);

    /**
     * 查询指定时间段空闲的教室
     *
     * @param semester    学期
     * @param weekDay     星期几（1-7）
     * @param startWeek   开始周次
     * @param endWeek     结束周次
     * @param startTime   开始时间
     * @param endTime     结束时间
     * @param minCapacity 最小容量
     * @return 空闲教室列表
     */
    List<Classroom> getFreeClassrooms(String semester, Integer weekDay, Integer startWeek, Integer endWeek,
                                       LocalTime startTime, LocalTime endTime, Integer minCapacity);

    /**
     * 按优先级排序查询教室
     *
     * @param minCapacity 最小容量
     * @param type        教室类型
     * @return 教室列表（按优先级降序）
     */
    List<Classroom> getClassroomsByPriority(Integer minCapacity, Integer type);

    /**
     * 统计教室利用率
     *
     * @param semester 学期
     * @return 教室利用率列表
     */
    List<Classroom> getClassroomUtilization(String semester);

    /**
     * 按楼栋统计教室数量
     *
     * @return 楼栋统计列表
     */
    List<Map<String, Object>> countClassroomsByBuilding();

    /**
     * 按类型统计教室数量
     *
     * @return 类型统计列表
     */
    List<Map<String, Object>> countClassroomsByType();

    /**
     * 更新教室利用率
     *
     * @param classroomId 教室ID
     * @param semester    学期
     * @return 是否成功
     */
    boolean updateClassroomUsageRate(Long classroomId, String semester);

    /**
     * 批量更新所有教室利用率
     *
     * @param semester 学期
     * @return 更新数量
     */
    int batchUpdateAllUsageRates(String semester);
}
