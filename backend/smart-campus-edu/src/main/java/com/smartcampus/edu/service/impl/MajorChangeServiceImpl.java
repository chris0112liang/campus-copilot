package com.smartcampus.edu.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.MajorChangeRecord;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.mapper.MajorChangeRecordMapper;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import com.smartcampus.edu.service.MajorChangeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 转专业服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description TDD实现 - 转专业核心逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MajorChangeServiceImpl implements MajorChangeService {

    private final MajorChangeRecordMapper changeRecordMapper;
    private final StudentProfileMapper profileMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MajorChangeRecord requestMajorChange(MajorChangeRecord record) {
        log.info("申请转专业，学生ID: {}, 目标专业ID: {}", record.getStudentId(), record.getNewMajorId());

        // 1. 参数校验
        validateRequest(record);

        // 2. 查询学生档案
        StudentProfile profile = profileMapper.selectByStudentId(record.getStudentId());
        if (profile == null) {
            throw new BusinessException("学生档案不存在");
        }

        // 3. 检查学生状态（只有在读状态可以申请转专业）
        if (!profile.getStatus().equals(1)) {
            throw new BusinessException("只有在读状态的学生可以申请转专业");
        }

        // 4. 检查是否转到相同专业
        if (profile.getMajorId().equals(record.getNewMajorId())) {
            throw new BusinessException("不能转到相同专业");
        }

        // 5. 检查是否有待审批记录（防止重复提交）
        int pendingCount = changeRecordMapper.countPendingByStudentId(record.getStudentId());
        if (pendingCount > 0) {
            throw new BusinessException("已有待审批的记录，请勿重复提交");
        }

        // 6. 填充记录信息
        record.setOldMajorId(profile.getMajorId());
        record.setOldMajorName(profile.getMajorName());
        record.setStudentNo(profile.getStudentNo());
        record.setApplyTime(LocalDateTime.now());
        record.setApprovalStatus(0);  // 待审批

        // 7. 保存转专业记录
        changeRecordMapper.insert(record);

        log.info("转专业申请成功，记录ID: {}, 原专业: {} -> 新专业: {}", 
                record.getId(), record.getOldMajorName(), record.getNewMajorName());
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveMajorChange(Long recordId, Integer approvalStatus, String approvalComment) {
        log.info("审批转专业记录，记录ID: {}, 审批状态: {}", recordId, approvalStatus);

        // 1. 参数校验
        validateApprovalRequest(approvalStatus, approvalComment);

        // 2. 查询记录
        MajorChangeRecord record = changeRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("转专业记录不存在");
        }

        // 3. 检查是否已审批（幂等性）
        if (record.getApprovalStatus() != 0) {
            throw new BusinessException("该记录已审批，不能重复审批");
        }

        // 4. 更新审批信息
        record.setApprovalStatus(approvalStatus);
        record.setApprovalComment(approvalComment);
        record.setApprovalTime(LocalDateTime.now());

        // 5. 如果审批通过，更新学生专业
        if (approvalStatus == 1) {
            // 设置生效时间
            record.setEffectiveTime(LocalDateTime.now());

            // 更新学生档案专业信息
            StudentProfile profile = profileMapper.selectByStudentId(record.getStudentId());
            if (profile != null) {
                profile.setMajorId(record.getNewMajorId());
                profile.setMajorName(record.getNewMajorName());
                profileMapper.updateById(profile);
                log.info("学生专业已变更，学生ID: {}, 原专业: {} -> 新专业: {}",
                        record.getStudentId(), record.getOldMajorName(), record.getNewMajorName());
            }
        }

        // 6. 保存审批记录
        changeRecordMapper.updateById(record);

        log.info("审批完成，记录ID: {}, 审批结果: {}",
                recordId, approvalStatus == 1 ? "通过" : "拒绝");
    }

    @Override
    public List<MajorChangeRecord> getRecordsByStudentId(Long studentId) {
        return changeRecordMapper.findByStudentId(studentId);
    }

    @Override
    public List<MajorChangeRecord> getPendingApprovals() {
        return changeRecordMapper.findPendingApprovals();
    }

    /**
     * 验证申请请求参数
     */
    private void validateRequest(MajorChangeRecord record) {
        if (record.getStudentId() == null) {
            throw new IllegalArgumentException("学生ID不能为空");
        }
        if (record.getNewMajorId() == null) {
            throw new IllegalArgumentException("目标专业ID不能为空");
        }
        if (!StringUtils.hasText(record.getReason())) {
            throw new IllegalArgumentException("转专业原因不能为空");
        }
    }

    /**
     * 验证审批请求参数
     */
    private void validateApprovalRequest(Integer approvalStatus, String approvalComment) {
        // 审批状态只能是1（通过）或2（拒绝）
        if (approvalStatus == null || (approvalStatus != 1 && approvalStatus != 2)) {
            throw new IllegalArgumentException("审批状态值非法，只能是1（通过）或2（拒绝）");
        }

        // 拒绝时必须填写审批意见
        if (approvalStatus == 2 && !StringUtils.hasText(approvalComment)) {
            throw new IllegalArgumentException("拒绝时必须填写审批意见");
        }
    }
}
