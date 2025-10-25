package com.smartcampus.enrollment.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.enrollment.dto.GreenChannelApplicationDTO;
import com.smartcampus.enrollment.entity.GreenChannelApplication;
import com.smartcampus.enrollment.vo.GreenChannelApplicationVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 绿色通道服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface GreenChannelService extends IService<GreenChannelApplication> {

    /**
     * 创建绿色通道申请
     *
     * @param dto 申请信息DTO
     * @return 申请ID
     */
    Long createApplication(GreenChannelApplicationDTO dto);

    /**
     * 审批绿色通道申请
     *
     * @param id 申请ID
     * @param approverId 审批人ID
     * @param approverName 审批人姓名
     * @param passed 是否通过
     * @param comment 审批意见
     */
    void approveApplication(Long id, Long approverId, String approverName, Boolean passed, String comment);

    /**
     * 标记申请已缴清
     *
     * @param id 申请ID
     * @param amount 缴费金额
     * @param payTime 缴费时间
     */
    void markAsPaid(Long id, BigDecimal amount, LocalDateTime payTime);

    /**
     * 获取申请详情
     *
     * @param id 申请ID
     * @return 申请详情VO
     */
    GreenChannelApplicationVO getApplicationDetail(Long id);

    /**
     * 分页查询绿色通道申请
     *
     * @param page 页码
     * @param size 每页数量
     * @param academicYear 学年
     * @param status 状态
     * @param studentId 学生ID
     * @return 分页结果
     */
    PageResult<GreenChannelApplicationVO> pageApplications(Integer page, Integer size,
                                                             String academicYear,
                                                             Integer status,
                                                             Long studentId);
}
