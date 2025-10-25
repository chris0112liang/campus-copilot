package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.dorm.dto.HandleRepairDTO;
import com.smartcampus.dorm.dto.RepairDTO;
import com.smartcampus.dorm.entity.DormBuilding;
import com.smartcampus.dorm.entity.DormRepair;
import com.smartcampus.dorm.entity.DormRoom;
import com.smartcampus.dorm.mapper.DormBuildingMapper;
import com.smartcampus.dorm.mapper.DormRepairMapper;
import com.smartcampus.dorm.mapper.DormRoomMapper;
import com.smartcampus.dorm.service.DormRepairService;
import com.smartcampus.dorm.vo.DormRepairVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 宿舍报修业务逻辑实现
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Service
@RequiredArgsConstructor
public class DormRepairServiceImpl extends ServiceImpl<DormRepairMapper, DormRepair> implements DormRepairService {

    private final DormRoomMapper roomMapper;
    private final DormBuildingMapper buildingMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submit(RepairDTO dto) {
        DormRepair repair = new DormRepair();
        BeanUtils.copyProperties(dto, repair);
        repair.setStatus(0); // 待处理
        if (repair.getPriority() == null) {
            repair.setPriority(2); // 默认中优先级
        }
        baseMapper.insert(repair);
        return repair.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(HandleRepairDTO dto) {
        DormRepair repair = baseMapper.selectById(dto.getRepairId());
        if (repair == null) {
            throw new BusinessException("报修记录不存在");
        }

        if ("start".equals(dto.getAction())) {
            // 开始处理
            if (repair.getStatus() != 0) {
                throw new BusinessException("该报修记录不是待处理状态");
            }
            repair.setStatus(1); // 处理中
            repair.setHandleTime(LocalDateTime.now());
        } else if ("complete".equals(dto.getAction())) {
            // 完成处理
            if (repair.getStatus() != 1) {
                throw new BusinessException("该报修记录不是处理中状态");
            }
            repair.setStatus(2); // 已完成
            repair.setCompleteTime(LocalDateTime.now());
            repair.setFeedback(dto.getFeedback());
            if (dto.getRating() != null) {
                repair.setRating(dto.getRating());
            }
        } else {
            throw new BusinessException("无效的操作类型");
        }

        baseMapper.updateById(repair);
    }

    @Override
    public PageResult<DormRepairVO> pageQuery(Page<DormRepair> page, Integer status, Long studentId) {
        LambdaQueryWrapper<DormRepair> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(DormRepair::getStatus, status);
        }
        if (studentId != null) {
            wrapper.eq(DormRepair::getStudentId, studentId);
        }
        wrapper.orderByDesc(DormRepair::getCreateTime);

        Page<DormRepair> repairPage = baseMapper.selectPage(page, wrapper);
        List<DormRepairVO> voList = repairPage.getRecords().stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
        return PageResult.of(voList, repairPage.getTotal());
    }

    @Override
    public DormRepairVO getVoById(Long id) {
        DormRepair repair = baseMapper.selectById(id);
        if (repair == null) {
            return null;
        }
        return convertToVO(repair);
    }

    private DormRepairVO convertToVO(DormRepair repair) {
        DormRepairVO vo = new DormRepairVO();
        BeanUtils.copyProperties(repair, vo);

        // 关联查询房间和楼栋信息
        if (repair.getRoomId() != null) {
            DormRoom room = roomMapper.selectById(repair.getRoomId());
            if (room != null) {
                vo.setRoomNumber(room.getRoomNumber());
                DormBuilding building = buildingMapper.selectById(room.getBuildingId());
                if (building != null) {
                    vo.setBuildingName(building.getBuildingName());
                }
            }
        }

        // 关联查询学生姓名
        if (repair.getStudentId() != null) {
            User student = userMapper.selectById(repair.getStudentId());
            if (student != null) {
                vo.setStudentName(student.getRealName());
            }
        }

        // 关联查询处理人姓名
        if (repair.getHandlerId() != null) {
            User handler = userMapper.selectById(repair.getHandlerId());
            if (handler != null) {
                vo.setHandlerName(handler.getRealName());
            }
        }

        return vo;
    }
}
