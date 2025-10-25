package com.smartcampus.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.dorm.dto.ApproveVisitDTO;
import com.smartcampus.dorm.dto.VisitDTO;
import com.smartcampus.dorm.entity.DormVisit;
import com.smartcampus.dorm.vo.DormVisitVO;

/**
 * 宿舍来访登记Service接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍来访登记管理的业务逻辑,包括来访申请、审批管理、进出管理等
 */
public interface DormVisitService extends IService<DormVisit> {

    /**
     * 新增来访登记
     *
     * @param dto 来访登记DTO,包含访客信息、被访学生、来访事由等,不能为null
     * @return 新增来访记录的ID
     */
    Long add(VisitDTO dto);

    /**
     * 审批来访申请（批准/拒绝/结束访问）
     *
     * @param dto 审批DTO,包含来访记录ID、操作类型（approve/reject/end）、审批人等,不能为null
     * @throws com.smartcampus.common.core.exception.BusinessException 当来访记录不存在或状态不允许操作时抛出
     */
    void approve(ApproveVisitDTO dto);

    /**
     * 删除来访记录（逻辑删除）
     *
     * @param id 来访记录ID,不能为null
     */
    void delete(Long id);

    /**
     * 查询来访记录详情
     *
     * @param id 来访记录ID,不能为null
     * @return 来访记录VO对象,不存在时返回null
     */
    DormVisitVO getDetail(Long id);

    /**
     * 分页查询来访记录
     *
     * @param current 当前页码,必须≥1
     * @param size 每页大小,必须≥1
     * @param targetStudentId 被访学生ID（可选）
     * @param buildingId 楼栋ID（可选）
     * @param visitStatus 来访状态（可选,1-进行中,2-已结束,3-已取消）
     * @return 来访记录VO分页对象
     */
    Page<DormVisitVO> page(Long current, Long size, Long targetStudentId,
                           Long buildingId, Integer visitStatus);
}
