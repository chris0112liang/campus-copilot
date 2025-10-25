package com.smartcampus.attendance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.attendance.dto.LeaveRequestCreateDTO;
import com.smartcampus.attendance.entity.LeaveRequest;
import com.smartcampus.attendance.vo.LeaveRequestVO;
import com.smartcampus.common.model.dto.request.PageQuery;
import com.smartcampus.common.model.dto.response.PageResult;

/**
 * 请假服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
public interface LeaveRequestService extends IService<LeaveRequest> {

    /**
     * 提交请假申请
     *
     * @param dto 请假信息
     * @return 请假申请ID
     */
    Long createLeaveRequest(LeaveRequestCreateDTO dto);

    /**
     * 审批请假申请
     *
     * @param id 请假ID
     * @param approved 是否通过
     * @param comment 审批意见
     */
    void approveLeaveRequest(Long id, Boolean approved, String comment);

    /**
     * 取消请假申请
     *
     * @param id 请假ID
     */
    void cancelLeaveRequest(Long id);

    /**
     * 分页查询请假记录
     *
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<LeaveRequestVO> pageQuery(PageQuery pageQuery);

    /**
     * 查询我的请假记录
     *
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<LeaveRequestVO> myLeaveRequests(PageQuery pageQuery);

    /**
     * 根据ID查询请假详情（返回VO）
     *
     * @param id 请假ID
     * @return 请假详情VO
     */
    LeaveRequestVO getVOById(Long id);
}
