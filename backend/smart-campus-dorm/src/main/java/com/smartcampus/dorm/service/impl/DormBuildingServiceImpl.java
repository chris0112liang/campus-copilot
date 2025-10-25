package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.dorm.dto.DormBuildingDTO;
import com.smartcampus.dorm.entity.DormBuilding;
import com.smartcampus.dorm.mapper.DormBuildingMapper;
import com.smartcampus.dorm.service.DormBuildingService;
import com.smartcampus.dorm.vo.DormBuildingVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 宿舍楼业务逻辑实现
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 实现宿舍楼的增删改查、状态管理等业务逻辑
 */
@Service
public class DormBuildingServiceImpl extends ServiceImpl<DormBuildingMapper, DormBuilding> implements DormBuildingService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(DormBuildingDTO dto) {
        // 检查楼栋编号是否已存在
        DormBuilding existing = baseMapper.selectOne(
            new LambdaQueryWrapper<DormBuilding>()
                .eq(DormBuilding::getBuildingCode, dto.getBuildingCode())
        );
        if (existing != null) {
            throw new BusinessException("楼栋编号已存在");
        }

        DormBuilding building = new DormBuilding();
        BeanUtils.copyProperties(dto, building);
        baseMapper.insert(building);
        return building.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modify(DormBuildingDTO dto) {
        DormBuilding building = baseMapper.selectById(dto.getId());
        if (building == null) {
            throw new BusinessException("宿舍楼不存在");
        }

        // 检查楼栋编号是否重复
        DormBuilding existing = baseMapper.selectOne(
            new LambdaQueryWrapper<DormBuilding>()
                .eq(DormBuilding::getBuildingCode, dto.getBuildingCode())
                .ne(DormBuilding::getId, dto.getId())
        );
        if (existing != null) {
            throw new BusinessException("楼栋编号已存在");
        }

        BeanUtils.copyProperties(dto, building);
        baseMapper.updateById(building);
    }

    @Override
    public PageResult<DormBuildingVO> pageQuery(Page<DormBuilding> page) {
        Page<DormBuilding> buildingPage = baseMapper.selectPage(page, null);
        List<DormBuildingVO> voList = buildingPage.getRecords().stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());

        return PageResult.of(voList, buildingPage.getTotal());
    }

    @Override
    public DormBuildingVO getVoById(Long id) {
        DormBuilding building = baseMapper.selectById(id);
        if (building == null) {
            return null;
        }
        return convertToVO(building);
    }

    /**
     * Entity转VO
     */
    private DormBuildingVO convertToVO(DormBuilding building) {
        DormBuildingVO vo = new DormBuildingVO();
        BeanUtils.copyProperties(building, vo);
        return vo;
    }
}
