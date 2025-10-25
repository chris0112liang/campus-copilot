package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.dorm.dto.DormRoomDTO;
import com.smartcampus.dorm.entity.DormBuilding;
import com.smartcampus.dorm.entity.DormRoom;
import com.smartcampus.dorm.mapper.DormBuildingMapper;
import com.smartcampus.dorm.mapper.DormRoomMapper;
import com.smartcampus.dorm.service.DormRoomService;
import com.smartcampus.dorm.vo.DormRoomVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 宿舍房间业务逻辑实现
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Service
@RequiredArgsConstructor
public class DormRoomServiceImpl extends ServiceImpl<DormRoomMapper, DormRoom> implements DormRoomService {

    private final DormBuildingMapper buildingMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(DormRoomDTO dto) {
        // 检查同一楼栋是否已存在该房间号
        LambdaQueryWrapper<DormRoom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DormRoom::getBuildingId, dto.getBuildingId())
               .eq(DormRoom::getRoomNumber, dto.getRoomNumber());
        long count = baseMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("该宿舍楼已存在该房间号");
        }

        DormRoom room = new DormRoom();
        BeanUtils.copyProperties(dto, room);
        baseMapper.insert(room);
        return room.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modify(DormRoomDTO dto) {
        DormRoom room = baseMapper.selectById(dto.getId());
        if (room == null) {
            throw new BusinessException("宿舍房间不存在");
        }
        BeanUtils.copyProperties(dto, room);
        baseMapper.updateById(room);
    }

    @Override
    public PageResult<DormRoomVO> pageQuery(Page<DormRoom> page, Long buildingId) {
        LambdaQueryWrapper<DormRoom> wrapper = new LambdaQueryWrapper<>();
        if (buildingId != null) {
            wrapper.eq(DormRoom::getBuildingId, buildingId);
        }
        Page<DormRoom> roomPage = baseMapper.selectPage(page, wrapper);
        List<DormRoomVO> voList = roomPage.getRecords().stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
        return PageResult.of(voList, roomPage.getTotal());
    }

    @Override
    public DormRoomVO getVoById(Long id) {
        DormRoom room = baseMapper.selectById(id);
        if (room == null) {
            throw new BusinessException("宿舍房间不存在");
        }
        return convertToVO(room);
    }

    @Override
    public List<DormRoomVO> listAvailableRooms(Long buildingId) {
        LambdaQueryWrapper<DormRoom> wrapper = new LambdaQueryWrapper<DormRoom>()
            .eq(DormRoom::getBuildingId, buildingId)
            .eq(DormRoom::getStatus, 1)
            .apply("occupied < capacity");
        return baseMapper.selectList(wrapper).stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    private DormRoomVO convertToVO(DormRoom room) {
        DormRoomVO vo = new DormRoomVO();
        BeanUtils.copyProperties(room, vo);
        // 关联查询宿舍楼名称
        if (room.getBuildingId() != null) {
            DormBuilding building = buildingMapper.selectById(room.getBuildingId());
            if (building != null) {
                vo.setBuildingName(building.getBuildingName());
            }
        }
        return vo;
    }
}
