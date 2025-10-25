package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.ScoreModificationRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 成绩修改申请Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 成绩修改申请数据访问层
 */
@Mapper
public interface ScoreModificationRequestMapper extends BaseMapper<ScoreModificationRequest> {

    /**
     * 根据申请人ID查询申请记录
     *
     * @param applicantId 申请人ID
     * @return 申请记录列表
     */
    @Select("SELECT * FROM edu_score_modification_request " +
            "WHERE applicant_id = #{applicantId} AND deleted = 0 " +
            "ORDER BY create_time DESC")
    List<ScoreModificationRequest> selectByApplicantId(@Param("applicantId") Long applicantId);

    /**
     * 查询待指定级别审批的申请
     *
     * @param approvalLevel 审批级别（1-系主任/2-教务处）
     * @return 待审批申请列表
     */
    @Select("SELECT * FROM edu_score_modification_request " +
            "WHERE status = 0 AND approval_level = #{approvalLevel} AND deleted = 0 " +
            "ORDER BY request_time ASC")
    List<ScoreModificationRequest> selectPendingByLevel(@Param("approvalLevel") Integer approvalLevel);

    /**
     * 根据成绩ID查询是否有待审批的修改申请
     *
     * @param scoreId 成绩ID
     * @return 待审批数量
     */
    @Select("SELECT COUNT(*) FROM edu_score_modification_request " +
            "WHERE score_id = #{scoreId} AND status = 0 AND deleted = 0")
    int countPendingByScoreId(@Param("scoreId") Long scoreId);
}
