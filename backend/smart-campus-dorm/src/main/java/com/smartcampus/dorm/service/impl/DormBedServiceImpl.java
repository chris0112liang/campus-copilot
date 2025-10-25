package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.dorm.dto.DormBedDTO;
import com.smartcampus.dorm.dto.OccupyBedDTO;
import com.smartcampus.dorm.entity.DormBed;
import com.smartcampus.dorm.entity.DormBuilding;
import com.smartcampus.dorm.entity.DormRoom;
import com.smartcampus.dorm.mapper.DormBedMapper;
import com.smartcampus.dorm.mapper.DormBuildingMapper;
import com.smartcampus.dorm.mapper.DormRoomMapper;
import com.smartcampus.dorm.service.DormBedService;
import com.smartcampus.dorm.vo.DormBedVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 宿舍床位业务逻辑实现
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 实现宿舍床位管理的完整业务逻辑,包括床位CRUD、占用释放、状态管理等
 */
@Service
@RequiredArgsConstructor
public class DormBedServiceImpl extends ServiceImpl<DormBedMapper, DormBed> implements DormBedService {

    private final DormRoomMapper roomMapper;
    private final DormBuildingMapper buildingMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(DormBedDTO dto) {
        // 检查房间是否存在
        DormRoom room = roomMapper.selectById(dto.getRoomId());
        if (room == null) {
            throw new BusinessException("房间不存在");
        }

        // 检查床位号是否重复
        DormBed existing = baseMapper.selectOne(
            new LambdaQueryWrapper<DormBed>()
                .eq(DormBed::getRoomId, dto.getRoomId())
                .eq(DormBed::getBedNumber, dto.getBedNumber())
        );
        if (existing != null) {
            throw new BusinessException("该房间床位号已存在");
        }

        DormBed bed = new DormBed();
        BeanUtils.copyProperties(dto, bed);
        bed.setBuildingId(room.getBuildingId());
        bed.setBedStatus(dto.getBedStatus() != null ? dto.getBedStatus() : 1); // 默认可用
        baseMapper.insert(bed);
        return bed.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        DormBed bed = baseMapper.selectById(id);
        if (bed == null) {
            throw new BusinessException("床位不存在");
        }
        if (bed.getBedStatus() == 2) {
            throw new BusinessException("床位已被占用,无法删除");
        }
        baseMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(DormBedDTO dto) {
        DormBed bed = baseMapper.selectById(dto.getId());
        if (bed == null) {
            throw new BusinessException("床位不存在");
        }
        BeanUtils.copyProperties(dto, bed);
        baseMapper.updateById(bed);
    }

    @Override
    public DormBedVO getDetail(Long id) {
        DormBed bed = baseMapper.selectById(id);
        if (bed == null) {
            return null;
        }
        return convertToVO(bed);
    }

    @Override
    public Page<DormBedVO> page(Long current, Long size, Long roomId, Integer bedStatus) {
        Page<DormBed> page = new Page<>(current, size);
        LambdaQueryWrapper<DormBed> wrapper = new LambdaQueryWrapper<>();

        if (roomId != null) {
            wrapper.eq(DormBed::getRoomId, roomId);
        }
        if (bedStatus != null) {
            wrapper.eq(DormBed::getBedStatus, bedStatus);
        }

        wrapper.orderByAsc(DormBed::getRoomId, DormBed::getBedNumber);
        baseMapper.selectPage(page, wrapper);

        Page<DormBedVO> voPage = new Page<>(current, size, page.getTotal());
        List<DormBedVO> voList = page.getRecords().stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public List<DormBedVO> getAvailableBeds(Long roomId) {
        List<DormBed> beds = baseMapper.selectList(
            new LambdaQueryWrapper<DormBed>()
                .eq(DormBed::getRoomId, roomId)
                .eq(DormBed::getBedStatus, 1) // 可用状态
                .orderByAsc(DormBed::getBedNumber)
        );
        return beds.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void occupyBed(OccupyBedDTO dto) {
        DormBed bed = baseMapper.selectById(dto.getBedId());
        if (bed == null) {
            throw new BusinessException("床位不存在");
        }
        if (bed.getBedStatus() != 1) {
            throw new BusinessException("床位不可用");
        }

        int rows = baseMapper.occupyBed(
            dto.getBedId(),
            dto.getStudentId(),
            dto.getStudentName(),
            dto.getStudentNo()
        );
        if (rows == 0) {
            throw new BusinessException("占用床位失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseBed(Long bedId) {
        DormBed bed = baseMapper.selectById(bedId);
        if (bed == null) {
            throw new BusinessException("床位不存在");
        }
        if (bed.getBedStatus() != 2) {
            throw new BusinessException("床位未被占用");
        }

        int rows = baseMapper.releaseBed(bedId);
        if (rows == 0) {
            throw new BusinessException("释放床位失败");
        }
    }

    /**
     * 将床位实体转换为VO对象（包含关联信息）
     */
    private DormBedVO convertToVO(DormBed bed) {
        DormBedVO vo = new DormBedVO();
        BeanUtils.copyProperties(bed, vo);

        // 关联查询房间和楼栋信息
        if (bed.getRoomId() != null) {
            DormRoom room = roomMapper.selectById(bed.getRoomId());
            if (room != null) {
                vo.setRoomNumber(room.getRoomNumber());
                if (room.getBuildingId() != null) {
                    DormBuilding building = buildingMapper.selectById(room.getBuildingId());
                    if (building != null) {
                        vo.setBuildingName(building.getBuildingName());
                    }
                }
            }
        }

        return vo;
    }
}
