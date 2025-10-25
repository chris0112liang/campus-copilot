package com.smartcampus.enrollment.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.enrollment.dto.GreenChannelApplicationDTO;
import com.smartcampus.enrollment.entity.GreenChannelApplication;
import com.smartcampus.enrollment.enums.GreenChannelStatus;
import com.smartcampus.enrollment.mapper.GreenChannelApplicationMapper;
import com.smartcampus.enrollment.service.GreenChannelService;
import com.smartcampus.enrollment.vo.GreenChannelApplicationVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 绿色通道服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GreenChannelServiceImpl extends ServiceImpl<GreenChannelApplicationMapper, GreenChannelApplication>
        implements GreenChannelService {

    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createApplication(GreenChannelApplicationDTO dto) {
        // 1. 校验该学生该学年学期是否已有待审批的申请
        LambdaQueryWrapper<GreenChannelApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GreenChannelApplication::getStudentId, dto.getStudentId())
               .eq(GreenChannelApplication::getAcademicYear, dto.getAcademicYear())
               .eq(GreenChannelApplication::getSemester, dto.getSemester())
               .eq(GreenChannelApplication::getStatus, GreenChannelStatus.PENDING);
        
        GreenChannelApplication existingApp = baseMapper.selectOne(wrapper);
        if (existingApp != null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, 
                    "该学生在" + dto.getAcademicYear() + "学年第" + dto.getSemester() + "学期已有待审批的申请");
        }

        // 2. 转换DTO为实体
        GreenChannelApplication application = BeanUtil.copyProperties(dto, GreenChannelApplication.class);
        application.setStatus(GreenChannelStatus.PENDING);
        application.setIsPaid(false);

        // 3. 保存到数据库
        baseMapper.insert(application);

        log.info("创建绿色通道申请成功, ID: {}, 学生ID: {}, 学年: {}, 学期: {}, 缓缴金额: {}", 
                 application.getId(), dto.getStudentId(), dto.getAcademicYear(), 
                 dto.getSemester(), dto.getDeferAmount());

        return application.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveApplication(Long id, Long approverId, String approverName, Boolean passed, String comment) {
        // 1. 校验申请是否存在
        GreenChannelApplication application = baseMapper.selectById(id);
        if (application == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "申请不存在");
        }

        // 2. 校验状态：只能审批待审批状态的申请
        if (application.getStatus() != GreenChannelStatus.PENDING) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "只能审批待审批状态的申请");
        }

        // 3. 更新审批信息
        application.setApproverId(approverId);
        application.setApproverName(approverName);
        application.setApproveTime(LocalDateTime.now());
        application.setApproveComment(comment);

        if (passed) {
            application.setStatus(GreenChannelStatus.APPROVED);
            log.info("绿色通道申请审批通过, ID: {}, 审批人: {}, 审批意见: {}", id, approverName, comment);
        } else {
            application.setStatus(GreenChannelStatus.REJECTED);
            log.info("绿色通道申请审批拒绝, ID: {}, 审批人: {}, 拒绝原因: {}", id, approverName, comment);
        }

        // 4. 保存
        baseMapper.updateById(application);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsPaid(Long id, BigDecimal amount, LocalDateTime payTime) {
        // 1. 校验申请是否存在
        GreenChannelApplication application = baseMapper.selectById(id);
        if (application == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "申请不存在");
        }

        // 2. 校验状态：只能标记已通过的申请为已缴清
        if (application.getStatus() != GreenChannelStatus.APPROVED) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "只能标记已通过的申请为已缴清");
        }

        // 3. 更新缴费信息
        application.setActualPayAmount(amount);
        application.setActualPayTime(payTime);
        application.setIsPaid(true);
        application.setStatus(GreenChannelStatus.PAID);

        // 4. 保存
        baseMapper.updateById(application);

        log.info("标记绿色通道申请已缴清, ID: {}, 缴费金额: {}, 缴费时间: {}", id, amount, payTime);
    }

    @Override
    public GreenChannelApplicationVO getApplicationDetail(Long id) {
        // 1. 查询申请信息
        GreenChannelApplication application = baseMapper.selectById(id);
        if (application == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "申请不存在");
        }

        // 2. 转换为VO
        return convertToVO(application);
    }

    @Override
    public PageResult<GreenChannelApplicationVO> pageApplications(Integer page, Integer size,
                                                                    String academicYear,
                                                                    Integer status,
                                                                    Long studentId) {
        // 1. 构建查询条件
        LambdaQueryWrapper<GreenChannelApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(academicYear != null, GreenChannelApplication::getAcademicYear, academicYear)
               .eq(status != null, GreenChannelApplication::getStatus, status)
               .eq(studentId != null, GreenChannelApplication::getStudentId, studentId)
               .orderByDesc(GreenChannelApplication::getCreateTime);

        // 2. 分页查询
        Page<GreenChannelApplication> queryPage = new Page<>(page, size);
        Page<GreenChannelApplication> resultPage = baseMapper.selectPage(queryPage, wrapper);

        // 3. 转换为VO
        List<GreenChannelApplicationVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.<GreenChannelApplicationVO>builder()
                .records(voList)
                .total(resultPage.getTotal())
                .current((long) page)
                .size((long) size)
                .build();
    }

    /**
     * 转换实体为VO
     */
    private GreenChannelApplicationVO convertToVO(GreenChannelApplication application) {
        GreenChannelApplicationVO vo = BeanUtil.copyProperties(application, GreenChannelApplicationVO.class);

        // 设置状态文本
        if (application.getStatus() != null) {
            vo.setStatusText(application.getStatus().getDesc());
        }

        // 设置学期文本
        if (application.getSemester() != null) {
            vo.setSemesterText("第" + application.getSemester() + "学期");
        }

        // 查询学生信息
        if (application.getStudentId() != null) {
            User student = userMapper.selectById(application.getStudentId());
            if (student != null) {
                vo.setStudentName(student.getRealName());
                vo.setStudentNo(student.getUsername()); // 假设username就是学号
            }
        }

        return vo;
    }
}
