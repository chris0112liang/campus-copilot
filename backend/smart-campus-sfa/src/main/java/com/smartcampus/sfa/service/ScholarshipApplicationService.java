package com.smartcampus.sfa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.smartcampus.sfa.dto.ScholarshipApplicationCreateDTO;
import com.smartcampus.sfa.dto.ScholarshipApplicationQueryDTO;
import com.smartcampus.sfa.entity.ScholarshipApplication;
import com.smartcampus.sfa.vo.ScholarshipStatisticsVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 奖学金申请服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface ScholarshipApplicationService {

    /**
     * 学生提交申请
     *
     * @param createDTO 申请DTO
     * @return 申请ID
     */
    Long submitApplication(ScholarshipApplicationCreateDTO createDTO);

    /**
     * 查询我的申请记录
     *
     * @param studentId    学生ID
     * @param academicYear 学年
     * @param semester     学期
     * @return 申请记录列表
     */
    List<ScholarshipApplication> getMyApplications(Long studentId, String academicYear, String semester);

    /**
     * 分页查询申请记录
     *
     * @param queryDTO 查询条件
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    IPage<ScholarshipApplication> pageApplications(ScholarshipApplicationQueryDTO queryDTO, int pageNum, int pageSize);

    /**
     * 根据ID查询申请详情
     *
     * @param id 申请ID
     * @return 申请详情
     */
    ScholarshipApplication getApplicationById(Long id);

    /**
     * 取消申请
     *
     * @param id        申请ID
     * @param studentId 学生ID（权限验证）
     */
    void cancelApplication(Long id, Long studentId);

    /**
     * 初审
     *
     * @param applicationId 申请ID
     * @param approved      是否通过
     * @param reviewerId    审核人ID
     * @param reviewerName  审核人姓名
     * @param comment       审核意见
     */
    void firstReview(Long applicationId, Boolean approved, Long reviewerId, String reviewerName, String comment);

    /**
     * 复审
     *
     * @param applicationId 申请ID
     * @param approved      是否通过
     * @param reviewerId    审核人ID
     * @param reviewerName  审核人姓名
     * @param comment       审核意见
     */
    void secondReview(Long applicationId, Boolean approved, Long reviewerId, String reviewerName, String comment);

    /**
     * 批量开始公示
     *
     * @param applicationIds 申请ID列表
     * @param startTime      公示开始时间
     * @param endTime        公示结束时间
     */
    void startPublicize(List<Long> applicationIds, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 批准申请（公示结束后）
     *
     * @param applicationId 申请ID
     */
    void approveApplication(Long applicationId);

    /**
     * 批量发放奖学金
     *
     * @param applicationIds 申请ID列表
     * @param payAmount      发放金额（为null则使用奖学金设置的金额）
     */
    void payScholarships(List<Long> applicationIds, BigDecimal payAmount);

    /**
     * 查询发放记录
     *
     * @param scholarshipId 奖学金ID（可选）
     * @param academicYear  学年（可选）
     * @param semester      学期（可选）
     * @return 发放记录列表
     */
    List<ScholarshipApplication> listPaidApplications(Long scholarshipId, String academicYear, String semester);

    /**
     * 统计奖学金发放情况
     *
     * @param scholarshipId 奖学金ID（可选）
     * @param academicYear  学年（可选）
     * @param semester      学期（可选）
     * @return 统计结果
     */
    ScholarshipStatisticsVO getStatistics(Long scholarshipId, String academicYear, String semester);
}
