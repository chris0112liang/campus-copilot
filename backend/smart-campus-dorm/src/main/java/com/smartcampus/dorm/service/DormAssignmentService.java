package com.smartcampus.dorm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.dorm.entity.DormAssignment;
import com.smartcampus.dorm.dto.AssignmentDTO;
import com.smartcampus.dorm.dto.CheckOutDTO;
import com.smartcampus.dorm.vo.DormAssignmentVO;
import com.smartcampus.common.model.dto.response.PageResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 宿舍分配业务逻辑接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供学生宿舍分配、退宿、调换等业务功能
 */
public interface DormAssignmentService extends IService<DormAssignment> {

    /**
     * 分配宿舍
     *
     * @param dto 分配信息
     * @return 分配记录ID
     */
    Long assign(AssignmentDTO dto);

    /**
     * 学生退宿
     *
     * @param dto 退宿信息
     */
    void checkOut(CheckOutDTO dto);

    /**
     * 分页查询分配记录
     *
     * @param page 分页参数
     * @param roomId 房间ID（可选）
     * @param studentId 学生ID（可选）
     * @return 分配记录分页结果
     */
    PageResult<DormAssignmentVO> pageQuery(Page<DormAssignment> page, Long roomId, Long studentId);

    /**
     * 查询学生当前宿舍
     *
     * @param studentId 学生ID
     * @return 分配记录
     */
    DormAssignmentVO getStudentCurrentDorm(Long studentId);
}
