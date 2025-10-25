package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.dorm.dto.AssignmentDTO;
import com.smartcampus.dorm.dto.CheckOutDTO;
import com.smartcampus.dorm.entity.DormAssignment;
import com.smartcampus.dorm.entity.DormBuilding;
import com.smartcampus.dorm.entity.DormRoom;
import com.smartcampus.dorm.mapper.DormAssignmentMapper;
import com.smartcampus.dorm.mapper.DormBuildingMapper;
import com.smartcampus.dorm.mapper.DormRoomMapper;
import com.smartcampus.dorm.service.DormAssignmentService;
import com.smartcampus.dorm.vo.DormAssignmentVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 宿舍分配业务逻辑实现
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Service
@RequiredArgsConstructor
public class DormAssignmentServiceImpl extends ServiceImpl<DormAssignmentMapper, DormAssignment> implements DormAssignmentService {

    private final DormRoomMapper roomMapper;
    private final DormBuildingMapper buildingMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long assign(AssignmentDTO dto) {
        // 检查学生是否已有宿舍
        DormAssignment existing = baseMapper.selectOne(
            new LambdaQueryWrapper<DormAssignment>()
                .eq(DormAssignment::getStudentId, dto.getStudentId())
                .eq(DormAssignment::getStatus, 1)
        );
        if (existing != null) {
            throw new BusinessException("学生已有分配的宿舍");
        }

        // 检查房间是否满员
        DormRoom room = roomMapper.selectById(dto.getRoomId());
        if (room == null) {
            throw new BusinessException("宿舍房间不存在");
        }
        if (room.getOccupied() >= room.getCapacity()) {
            throw new BusinessException("宿舍房间已满员");
        }

        DormAssignment assignment = new DormAssignment();
        BeanUtils.copyProperties(dto, assignment);
        assignment.setStatus(1); // 已入住
        if (assignment.getCheckInDate() == null) {
            assignment.setCheckInDate(LocalDate.now());
        }
        baseMapper.insert(assignment);

        // 增加房间已入住人数
        roomMapper.incrementOccupied(dto.getRoomId());

        return assignment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkOut(CheckOutDTO dto) {
        DormAssignment assignment = baseMapper.selectById(dto.getAssignmentId());
        if (assignment == null) {
            throw new BusinessException("分配记录不存在");
        }
        if (assignment.getStatus() != 1) {
            throw new BusinessException("该分配记录不是已入住状态");
        }

        assignment.setStatus(0); // 已退住
        assignment.setCheckOutDate(dto.getCheckOutDate() != null ? dto.getCheckOutDate() : LocalDate.now());
        assignment.setRemark(dto.getRemark());
        baseMapper.updateById(assignment);

        // 减少房间已入住人数
        roomMapper.decrementOccupied(assignment.getRoomId());
    }

    @Override
    public PageResult<DormAssignmentVO> pageQuery(Page<DormAssignment> page, Long roomId, Long studentId) {
        LambdaQueryWrapper<DormAssignment> wrapper = new LambdaQueryWrapper<>();
        if (roomId != null) {
            wrapper.eq(DormAssignment::getRoomId, roomId);
        }
        if (studentId != null) {
            wrapper.eq(DormAssignment::getStudentId, studentId);
        }
        Page<DormAssignment> assignmentPage = baseMapper.selectPage(page, wrapper);
        List<DormAssignmentVO> voList = assignmentPage.getRecords().stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
        return PageResult.of(voList, assignmentPage.getTotal());
    }

    @Override
    public DormAssignmentVO getStudentCurrentDorm(Long studentId) {
        DormAssignment assignment = baseMapper.selectOne(
            new LambdaQueryWrapper<DormAssignment>()
                .eq(DormAssignment::getStudentId, studentId)
                .eq(DormAssignment::getStatus, 1)
        );
        return assignment != null ? convertToVO(assignment) : null;
    }

    private DormAssignmentVO convertToVO(DormAssignment assignment) {
        DormAssignmentVO vo = new DormAssignmentVO();
        BeanUtils.copyProperties(assignment, vo);

        // 关联查询房间和楼栋信息
        if (assignment.getRoomId() != null) {
            DormRoom room = roomMapper.selectById(assignment.getRoomId());
            if (room != null) {
                vo.setRoomNumber(room.getRoomNumber());
                DormBuilding building = buildingMapper.selectById(room.getBuildingId());
                if (building != null) {
                    vo.setBuildingName(building.getBuildingName());
                }
            }
        }

        // 关联查询学生姓名
        if (assignment.getStudentId() != null) {
            User student = userMapper.selectById(assignment.getStudentId());
            if (student != null) {
                vo.setStudentName(student.getRealName());
            }
        }

        return vo;
    }
}
