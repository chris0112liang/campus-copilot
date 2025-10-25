package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.dorm.dto.ApproveTransferDTO;
import com.smartcampus.dorm.dto.TransferRequestDTO;
import com.smartcampus.dorm.entity.*;
import com.smartcampus.dorm.mapper.*;
import com.smartcampus.dorm.service.DormTransferRequestService;
import com.smartcampus.dorm.vo.DormTransferRequestVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 宿舍调换申请业务逻辑实现
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 实现宿舍调换申请管理的完整业务逻辑,包括调换申请、审批流程、自动调换执行等
 */
@Service
@RequiredArgsConstructor
public class DormTransferRequestServiceImpl extends ServiceImpl<DormTransferRequestMapper, DormTransferRequest> implements DormTransferRequestService {

    private final DormRoomMapper roomMapper;
    private final DormBuildingMapper buildingMapper;
    private final DormAssignmentMapper assignmentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submit(TransferRequestDTO dto) {
        // 检查学生是否在原房间
        DormAssignment currentAssignment = assignmentMapper.selectOne(
            new LambdaQueryWrapper<DormAssignment>()
                .eq(DormAssignment::getStudentId, dto.getStudentId())
                .eq(DormAssignment::getRoomId, dto.getFromRoomId())
                .eq(DormAssignment::getStatus, 1) // 已入住
        );
        if (currentAssignment == null) {
            throw new BusinessException("学生未入住原房间");
        }

        // 检查目标房间是否存在和是否满员
        DormRoom toRoom = roomMapper.selectById(dto.getToRoomId());
        if (toRoom == null) {
            throw new BusinessException("目标房间不存在");
        }
        if (toRoom.getOccupied() >= toRoom.getCapacity()) {
            throw new BusinessException("目标房间已满员");
        }

        // 检查是否有待审批的调换申请
        DormTransferRequest existing = baseMapper.selectOne(
            new LambdaQueryWrapper<DormTransferRequest>()
                .eq(DormTransferRequest::getStudentId, dto.getStudentId())
                .eq(DormTransferRequest::getRequestStatus, 0) // 待审批
        );
        if (existing != null) {
            throw new BusinessException("已有待审批的调换申请");
        }

        // 创建调换申请
        DormTransferRequest request = new DormTransferRequest();
        BeanUtils.copyProperties(dto, request);

        // 生成申请单号
        request.setRequestNo("TRANSFER_" + System.currentTimeMillis());
        request.setRequestStatus(0); // 待审批

        // 填充原房间和目标房间信息
        DormRoom fromRoom = roomMapper.selectById(dto.getFromRoomId());
        if (fromRoom != null) {
            request.setFromRoomNumber(fromRoom.getRoomNumber());
            DormBuilding fromBuilding = buildingMapper.selectById(fromRoom.getBuildingId());
            if (fromBuilding != null) {
                request.setFromBuildingName(fromBuilding.getBuildingName());
            }
        }

        request.setToRoomNumber(toRoom.getRoomNumber());
        DormBuilding toBuilding = buildingMapper.selectById(toRoom.getBuildingId());
        if (toBuilding != null) {
            request.setToBuildingName(toBuilding.getBuildingName());
        }

        baseMapper.insert(request);
        return request.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(ApproveTransferDTO dto) {
        DormTransferRequest request = baseMapper.selectById(dto.getRequestId());
        if (request == null) {
            throw new BusinessException("调换申请不存在");
        }
        if (request.getRequestStatus() != 0) {
            throw new BusinessException("只有待审批的申请才能审批");
        }

        if ("approve".equals(dto.getAction())) {
            // 审批通过 - 执行宿舍调换
            executeTransfer(request);

            request.setRequestStatus(1); // 已通过
            request.setExecuteTime(LocalDateTime.now());
        } else if ("reject".equals(dto.getAction())) {
            // 审批拒绝
            request.setRequestStatus(2); // 已拒绝
        }

        request.setApproverId(dto.getApproverId());
        request.setApproverName(dto.getApproverName());
        request.setApproveTime(LocalDateTime.now());
        request.setApproveComment(dto.getApproveComment());

        baseMapper.updateById(request);
    }

    /**
     * 执行宿舍调换（更新宿舍分配记录和房间占用数）
     */
    private void executeTransfer(DormTransferRequest request) {
        // 1. 更新原分配记录状态为已调换
        DormAssignment oldAssignment = assignmentMapper.selectOne(
            new LambdaQueryWrapper<DormAssignment>()
                .eq(DormAssignment::getStudentId, request.getStudentId())
                .eq(DormAssignment::getRoomId, request.getFromRoomId())
                .eq(DormAssignment::getStatus, 1)
        );
        if (oldAssignment != null) {
            oldAssignment.setStatus(2); // 已调换
            assignmentMapper.updateById(oldAssignment);

            // 减少原房间占用数
            roomMapper.decrementOccupied(request.getFromRoomId());
        }

        // 2. 创建新的分配记录
        DormAssignment newAssignment = new DormAssignment();
        newAssignment.setStudentId(request.getStudentId());
        newAssignment.setRoomId(request.getToRoomId());
        newAssignment.setBedNumber(oldAssignment != null ? oldAssignment.getBedNumber() : "待分配");
        newAssignment.setCheckInDate(java.time.LocalDate.now());
        newAssignment.setStatus(1); // 已入住
        assignmentMapper.insert(newAssignment);

        // 增加目标房间占用数
        roomMapper.incrementOccupied(request.getToRoomId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long requestId) {
        DormTransferRequest request = baseMapper.selectById(requestId);
        if (request == null) {
            throw new BusinessException("调换申请不存在");
        }
        if (request.getRequestStatus() != 0) {
            throw new BusinessException("只有待审批的申请才能取消");
        }

        request.setRequestStatus(3); // 已取消
        baseMapper.updateById(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public DormTransferRequestVO getDetail(Long id) {
        DormTransferRequest request = baseMapper.selectById(id);
        if (request == null) {
            return null;
        }
        return convertToVO(request);
    }

    @Override
    public Page<DormTransferRequestVO> page(Long current, Long size, Long studentId, Integer requestStatus) {
        Page<DormTransferRequest> page = new Page<>(current, size);
        LambdaQueryWrapper<DormTransferRequest> wrapper = new LambdaQueryWrapper<>();

        if (studentId != null) {
            wrapper.eq(DormTransferRequest::getStudentId, studentId);
        }
        if (requestStatus != null) {
            wrapper.eq(DormTransferRequest::getRequestStatus, requestStatus);
        }

        wrapper.orderByDesc(DormTransferRequest::getCreateTime);
        baseMapper.selectPage(page, wrapper);

        Page<DormTransferRequestVO> voPage = new Page<>(current, size, page.getTotal());
        List<DormTransferRequestVO> voList = page.getRecords().stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    /**
     * 将调换申请实体转换为VO对象
     */
    private DormTransferRequestVO convertToVO(DormTransferRequest request) {
        DormTransferRequestVO vo = new DormTransferRequestVO();
        BeanUtils.copyProperties(request, vo);
        return vo;
    }
}
