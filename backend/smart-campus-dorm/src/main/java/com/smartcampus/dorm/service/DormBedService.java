package com.smartcampus.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.dorm.dto.DormBedDTO;
import com.smartcampus.dorm.dto.OccupyBedDTO;
import com.smartcampus.dorm.entity.DormBed;
import com.smartcampus.dorm.vo.DormBedVO;

/**
 * 宿舍床位Service接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍床位管理的业务逻辑，包括床位CRUD、占用释放、状态管理等
 */
public interface DormBedService extends IService<DormBed> {

    /**
     * 新增床位
     *
     * @param dto 床位DTO，包含床位号、房间ID、床位状态等信息，不能为null
     * @return 新增床位的ID
     * @throws com.smartcampus.common.core.exception.BusinessException 当房间ID无效或床位号重复时抛出
     */
    Long add(DormBedDTO dto);

    /**
     * 删除床位（逻辑删除）
     *
     * @param id 床位ID，不能为null
     * @throws com.smartcampus.common.core.exception.BusinessException 当床位已被占用时抛出
     */
    void delete(Long id);

    /**
     * 更新床位信息
     *
     * @param dto 床位DTO，包含床位ID和需要更新的字段，不能为null
     * @throws com.smartcampus.common.core.exception.BusinessException 当床位ID无效时抛出
     */
    void update(DormBedDTO dto);

    /**
     * 查询床位详情（含关联信息）
     *
     * @param id 床位ID，不能为null
     * @return 床位VO对象，包含房间号、楼栋名称等关联信息，不存在时返回null
     */
    DormBedVO getDetail(Long id);

    /**
     * 分页查询床位列表
     *
     * @param current 当前页码，必须≥1
     * @param size 每页大小，必须≥1
     * @param roomId 房间ID（可选），为null时查询所有床位
     * @param bedStatus 床位状态（可选），为null时查询所有状态
     * @return 床位VO分页对象
     */
    Page<DormBedVO> page(Long current, Long size, Long roomId, Integer bedStatus);

    /**
     * 查询房间的可用床位列表
     *
     * @param roomId 房间ID，不能为null
     * @return 可用床位VO列表（床位状态为1-可用），房间不存在时返回空列表
     */
    java.util.List<DormBedVO> getAvailableBeds(Long roomId);

    /**
     * 占用床位（分配给学生）
     *
     * @param dto 占用床位DTO，包含床位ID、学生ID、学生姓名、学号，不能为null
     * @throws com.smartcampus.common.core.exception.BusinessException 当床位不可用或学生ID无效时抛出
     */
    void occupyBed(OccupyBedDTO dto);

    /**
     * 释放床位（学生退宿）
     *
     * @param bedId 床位ID，不能为null
     * @throws com.smartcampus.common.core.exception.BusinessException 当床位未被占用时抛出
     */
    void releaseBed(Long bedId);
}
