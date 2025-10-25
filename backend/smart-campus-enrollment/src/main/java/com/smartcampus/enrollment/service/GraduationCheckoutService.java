package com.smartcampus.enrollment.service;

import com.smartcampus.enrollment.vo.ClearanceVO;
import com.smartcampus.enrollment.vo.GraduationCertificateVO;
import com.smartcampus.enrollment.vo.GraduationCheckoutVO;

import java.util.List;

/**
 * 离校管理服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
public interface GraduationCheckoutService {

    /**
     * 申请离校
     *
     * @param studentId 学生ID
     * @return 离校申请ID
     */
    Long applyCheckout(Long studentId);

    /**
     * 获取待清退列表
     *
     * @param deptCode 部门代码（可选）
     * @param status 状态（可选）
     * @return 清退列表
     */
    List<ClearanceVO> getClearanceList(String deptCode, Integer status);

    /**
     * 部门确认清退
     *
     * @param checkoutId 离校申请ID
     * @param deptCode 部门代码
     * @param passed 是否通过
     * @param reason 原因/备注
     */
    void confirmClearance(Long checkoutId, String deptCode, Boolean passed, String reason);

    /**
     * 发放毕业证
     *
     * @param studentId 学生ID
     * @return 毕业证VO
     */
    GraduationCertificateVO issueCertificate(Long studentId);

    /**
     * 查询毕业证
     *
     * @param studentId 学生ID
     * @return 毕业证VO
     */
    GraduationCertificateVO getCertificate(Long studentId);

    /**
     * 查询离校申请详情
     *
     * @param checkoutId 离校申请ID
     * @return 离校申请VO
     */
    GraduationCheckoutVO getCheckoutDetail(Long checkoutId);
}
