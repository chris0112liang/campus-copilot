package com.smartcampus.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.dorm.dto.ApproveTransferDTO;
import com.smartcampus.dorm.dto.TransferRequestDTO;
import com.smartcampus.dorm.entity.DormTransferRequest;
import com.smartcampus.dorm.vo.DormTransferRequestVO;

/**
 * 宿舍调换申请Service接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍调换申请管理的业务逻辑,包括调换申请、审批流程、自动调换执行等
 */
public interface DormTransferRequestService extends IService<DormTransferRequest> {

    /**
     * 提交宿舍调换申请
     *
     * @param dto 调换申请DTO,包含申请学生、原房间、目标房间、调换原因等,不能为null
     * @return 新增调换申请的ID
     * @throws com.smartcampus.common.core.exception.BusinessException 当学生未入住原房间或目标房间已满员时抛出
     */
    Long submit(TransferRequestDTO dto);

    /**
     * 审批调换申请（通过/拒绝）
     *
     * @param dto 审批DTO,包含申请ID、审批结果（approve/reject）、审批人、审批意见等,不能为null
     * @throws com.smartcampus.common.core.exception.BusinessException 当申请不存在或状态不允许审批时抛出
     * @description 审批通过后自动执行宿舍调换:更新宿舍分配记录、更新房间占用数
     */
    void approve(ApproveTransferDTO dto);

    /**
     * 取消调换申请
     *
     * @param requestId 申请ID,不能为null
     * @throws com.smartcampus.common.core.exception.BusinessException 当申请不存在或已审批时抛出
     */
    void cancel(Long requestId);

    /**
     * 删除调换申请（逻辑删除）
     *
     * @param id 申请ID,不能为null
     */
    void delete(Long id);

    /**
     * 查询调换申请详情
     *
     * @param id 申请ID,不能为null
     * @return 调换申请VO对象,不存在时返回null
     */
    DormTransferRequestVO getDetail(Long id);

    /**
     * 分页查询调换申请
     *
     * @param current 当前页码,必须≥1
     * @param size 每页大小,必须≥1
     * @param studentId 申请学生ID（可选）
     * @param requestStatus 申请状态（可选,0-待审批,1-已通过,2-已拒绝,3-已取消）
     * @return 调换申请VO分页对象
     */
    Page<DormTransferRequestVO> page(Long current, Long size, Long studentId, Integer requestStatus);
}
