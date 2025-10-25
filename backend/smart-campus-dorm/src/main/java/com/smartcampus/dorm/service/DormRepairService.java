package com.smartcampus.dorm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.dorm.entity.DormRepair;
import com.smartcampus.dorm.dto.RepairDTO;
import com.smartcampus.dorm.dto.HandleRepairDTO;
import com.smartcampus.dorm.vo.DormRepairVO;
import com.smartcampus.common.model.dto.response.PageResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 宿舍报修业务逻辑接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍报修申请、处理、评价等业务功能
 */
public interface DormRepairService extends IService<DormRepair> {

    /**
     * 提交报修申请
     *
     * @param dto 报修信息
     * @return 报修记录ID
     */
    Long submit(RepairDTO dto);

    /**
     * 处理报修（接单、完成）
     *
     * @param dto 处理信息
     */
    void handle(HandleRepairDTO dto);

    /**
     * 分页查询报修记录
     *
     * @param page 分页参数
     * @param status 状态（可选）
     * @param studentId 学生ID（可选）
     * @return 报修记录分页结果
     */
    PageResult<DormRepairVO> pageQuery(Page<DormRepair> page, Integer status, Long studentId);

    /**
     * 查询报修详情
     *
     * @param id 报修ID
     * @return 报修详情
     */
    DormRepairVO getVoById(Long id);
}
