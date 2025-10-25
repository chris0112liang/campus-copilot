package com.smartcampus.dorm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.dorm.entity.DormRoom;
import com.smartcampus.dorm.dto.DormRoomDTO;
import com.smartcampus.dorm.vo.DormRoomVO;
import com.smartcampus.common.model.dto.response.PageResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * 宿舍房间业务逻辑接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍房间的增删改查、入住统计等业务功能
 */
public interface DormRoomService extends IService<DormRoom> {

    /**
     * 新增宿舍房间
     *
     * @param dto 宿舍房间信息
     * @return 房间ID
     */
    Long add(DormRoomDTO dto);

    /**
     * 修改宿舍房间
     *
     * @param dto 宿舍房间信息
     */
    void modify(DormRoomDTO dto);

    /**
     * 分页查询宿舍房间
     *
     * @param page 分页参数
     * @param buildingId 宿舍楼ID（可选）
     * @return 房间分页结果
     */
    PageResult<DormRoomVO> pageQuery(Page<DormRoom> page, Long buildingId);

    /**
     * 查询宿舍房间详情
     *
     * @param id 房间ID
     * @return 房间详情
     */
    DormRoomVO getVoById(Long id);

    /**
     * 查询可用房间（未满员）
     *
     * @param buildingId 宿舍楼ID
     * @return 可用房间列表
     */
    List<DormRoomVO> listAvailableRooms(Long buildingId);
}
