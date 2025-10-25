package com.smartcampus.attendance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.attendance.dto.AttendanceQueryDTO;
import com.smartcampus.attendance.dto.CheckInDTO;
import com.smartcampus.attendance.entity.Attendance;
import com.smartcampus.attendance.vo.AttendanceStatisticsVO;
import com.smartcampus.attendance.vo.AttendanceVO;
import com.smartcampus.common.model.dto.response.PageResult;

import java.time.LocalDate;

/**
 * 考勤服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
public interface AttendanceService extends IService<Attendance> {

    /**
     * 学生签到
     *
     * @param dto 签到信息
     */
    void checkIn(CheckInDTO dto);

    /**
     * 分页查询考勤记录
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<AttendanceVO> pageQuery(AttendanceQueryDTO queryDTO);

    /**
     * 查询我的考勤记录（学生端）
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<AttendanceVO> myAttendance(AttendanceQueryDTO queryDTO);

    /**
     * 教师手动录入考勤
     *
     * @param courseId 课程ID
     * @param studentId 学生ID
     * @param attendanceDate 考勤日期
     * @param status 考勤状态
     * @param remark 备注
     */
    void manualRecord(Long courseId, Long studentId, LocalDate attendanceDate, String status, String remark);

    /**
     * 更新考勤记录状态
     *
     * @param id 考勤记录ID
     * @param status 考勤状态
     * @param remark 备注
     */
    void updateAttendanceStatus(Long id, String status, String remark);

    /**
     * 查询考勤统计
     *
     * @param studentId 学生ID（可选）
     * @param courseId 课程ID（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 统计结果
     */
    AttendanceStatisticsVO getStatistics(Long studentId, Long courseId, LocalDate startDate, LocalDate endDate);
}
