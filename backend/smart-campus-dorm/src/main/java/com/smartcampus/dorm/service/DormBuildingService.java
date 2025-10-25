package com.smartcampus.dorm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.dorm.entity.DormBuilding;
import com.smartcampus.dorm.dto.DormBuildingDTO;
import com.smartcampus.dorm.vo.DormBuildingVO;
import com.smartcampus.common.model.dto.response.PageResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 宿舍楼业务逻辑接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍楼的增删改查、状态管理等业务功能
 */
public interface DormBuildingService extends IService<DormBuilding> {

    /**
     * 新增宿舍楼
     *
     * @param dto 宿舍楼信息
     * @return 宿舍楼ID
     */
    Long add(DormBuildingDTO dto);

    /**
     * 修改宿舍楼
     *
     * @param dto 宿舍楼信息
     */
    void modify(DormBuildingDTO dto);

    /**
     * 分页查询宿舍楼
     *
     * @param page 分页参数
     * @return 宿舍楼分页结果
     */
    PageResult<DormBuildingVO> pageQuery(Page<DormBuilding> page);

    /**
     * 查询宿舍楼详情
     *
     * @param id 宿舍楼ID
     * @return 宿舍楼详情
     */
    DormBuildingVO getVoById(Long id);
}
