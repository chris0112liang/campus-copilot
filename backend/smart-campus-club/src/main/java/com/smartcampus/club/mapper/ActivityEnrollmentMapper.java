package com.smartcampus.club.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.entity.ActivityEnrollment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 活动报名Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动报名数据访问层
 */
@Mapper
public interface ActivityEnrollmentMapper extends BaseMapper<ActivityEnrollment> {

    /**
     * 根据活动ID和学生ID查询报名记录
     *
     * @param activityId 活动ID
     * @param studentId  学生ID
     * @return 报名记录
     */
    ActivityEnrollment selectByActivityIdAndStudentId(@Param("activityId") Long activityId, @Param("studentId") Long studentId);

    /**
     * 根据学生ID查询报名记录列表
     *
     * @param studentId 学生ID
     * @return 报名记录列表
     */
    List<ActivityEnrollment> selectByStudentId(@Param("studentId") Long studentId);

    /**
     * 分页查询活动报名名单
     *
     * @param page       分页参数
     * @param activityId 活动ID
     * @return 分页结果
     */
    Page<ActivityEnrollment> selectByActivityId(Page<ActivityEnrollment> page, @Param("activityId") Long activityId);

    /**
     * 分页查询待审核报名
     *
     * @param page 分页参数
     * @return 分页结果
     */
    Page<ActivityEnrollment> selectPending(Page<ActivityEnrollment> page);

    /**
     * 统计活动报名人数
     *
     * @param activityId 活动ID
     * @return 报名人数
     */
    Integer countByActivityId(@Param("activityId") Long activityId);
}
