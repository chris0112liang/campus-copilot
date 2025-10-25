package com.smartcampus.enrollment.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.enrollment.dto.FreshmanInfoDTO;
import com.smartcampus.enrollment.entity.FreshmanInfo;
import com.smartcampus.enrollment.enums.FreshmanStatus;
import com.smartcampus.enrollment.mapper.FreshmanInfoMapper;
import com.smartcampus.enrollment.service.FreshmanInfoService;
import com.smartcampus.enrollment.vo.FreshmanInfoVO;
import com.smartcampus.edu.entity.Class;
import com.smartcampus.edu.entity.Major;
import com.smartcampus.edu.mapper.ClassMapper;
import com.smartcampus.edu.mapper.MajorMapper;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 新生信息服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FreshmanInfoServiceImpl extends ServiceImpl<FreshmanInfoMapper, FreshmanInfo>
        implements FreshmanInfoService {

    private final UserMapper userMapper;
    private final MajorMapper majorMapper;
    private final ClassMapper classMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFreshman(FreshmanInfoDTO dto) {
        // 1. 校验身份证号是否已存在
        FreshmanInfo existing = getByIdCard(dto.getIdCard());
        if (existing != null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "身份证号已存在");
        }

        // 2. 转换DTO为实体
        FreshmanInfo freshman = BeanUtil.copyProperties(dto, FreshmanInfo.class);
        freshman.setStatus(FreshmanStatus.PENDING);
        freshman.setIsArrived(false);

        // 3. 保存到数据库
        baseMapper.insert(freshman);
        
        log.info("创建新生信息成功, ID: {}, 姓名: {}, 身份证号: {}", 
                 freshman.getId(), freshman.getName(), freshman.getIdCard());

        return freshman.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFreshman(Long id, FreshmanInfoDTO dto) {
        // 1. 校验新生是否存在
        FreshmanInfo freshman = baseMapper.selectById(id);
        if (freshman == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "新生信息不存在");
        }

        // 2. 更新字段
        BeanUtil.copyProperties(dto, freshman, "id", "status", "isArrived", 
                                "actualArrivalTime", "auditorId", "auditTime", "auditComment");

        // 3. 保存到数据库
        baseMapper.updateById(freshman);

        log.info("更新新生信息成功, ID: {}, 姓名: {}", id, dto.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFreshman(Long id) {
        // 1. 校验新生是否存在
        FreshmanInfo freshman = baseMapper.selectById(id);
        if (freshman == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "新生信息不存在");
        }

        // 2. 删除
        baseMapper.deleteById(id);

        log.info("删除新生信息成功, ID: {}, 姓名: {}", id, freshman.getName());
    }

    @Override
    public FreshmanInfoVO getFreshmanInfo(Long id) {
        // 1. 查询新生信息
        FreshmanInfo freshman = baseMapper.selectById(id);
        if (freshman == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "新生信息不存在");
        }

        // 2. 转换为VO
        return convertToVO(freshman);
    }

    @Override
    public PageResult<FreshmanInfoVO> pageFreshmen(Integer page, Integer size, 
                                                     Integer admissionYear, 
                                                     Integer status, 
                                                     String keyword) {
        // 1. 构建查询条件
        LambdaQueryWrapper<FreshmanInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(admissionYear != null, FreshmanInfo::getAdmissionYear, admissionYear)
               .eq(status != null, FreshmanInfo::getStatus, status)
               .and(StringUtils.hasText(keyword), w -> w
                       .like(FreshmanInfo::getName, keyword)
                       .or().like(FreshmanInfo::getIdCard, keyword)
                       .or().like(FreshmanInfo::getStudentNo, keyword))
               .orderByDesc(FreshmanInfo::getCreateTime);

        // 2. 分页查询
        Page<FreshmanInfo> queryPage = new Page<>(page, size);
        Page<FreshmanInfo> resultPage = baseMapper.selectPage(queryPage, wrapper);

        // 3. 转换为VO
        List<FreshmanInfoVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.<FreshmanInfoVO>builder()
                .records(voList)
                .total(resultPage.getTotal())
                .current((long) page)
                .size((long) size)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditFreshman(Long id, Long auditorId, Boolean passed, String comment) {
        // 1. 查询新生信息
        FreshmanInfo freshman = baseMapper.selectById(id);
        if (freshman == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "新生信息不存在");
        }

        // 2. 更新审核信息
        freshman.setAuditorId(auditorId);
        freshman.setAuditTime(LocalDateTime.now());
        freshman.setAuditComment(comment);
        
        if (passed) {
            freshman.setStatus(FreshmanStatus.APPROVED);
            log.info("审核新生信息通过, ID: {}, 姓名: {}, 审核人ID: {}", 
                     id, freshman.getName(), auditorId);
        } else {
            freshman.setStatus(FreshmanStatus.PENDING);
            log.info("审核新生信息拒绝, ID: {}, 姓名: {}, 审核人ID: {}, 原因: {}", 
                     id, freshman.getName(), auditorId, comment);
        }

        // 3. 保存
        baseMapper.updateById(freshman);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsArrived(Long id) {
        // 1. 查询新生信息
        FreshmanInfo freshman = baseMapper.selectById(id);
        if (freshman == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "新生信息不存在");
        }

        // 2. 标记已到校
        freshman.setIsArrived(true);
        freshman.setActualArrivalTime(LocalDateTime.now());

        // 3. 保存
        baseMapper.updateById(freshman);

        log.info("标记新生已到校, ID: {}, 姓名: {}", id, freshman.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRegistered(Long id) {
        // 1. 查询新生信息
        FreshmanInfo freshman = baseMapper.selectById(id);
        if (freshman == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "新生信息不存在");
        }

        // 2. 校验状态：必须已审核通过
        if (freshman.getStatus() != FreshmanStatus.APPROVED) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "新生信息未审核通过，无法报到");
        }

        // 3. 标记已报到
        freshman.setStatus(FreshmanStatus.REGISTERED);

        // 4. 保存
        baseMapper.updateById(freshman);

        log.info("标记新生已报到, ID: {}, 姓名: {}", id, freshman.getName());
    }

    @Override
    public FreshmanInfo getByIdCard(String idCard) {
        LambdaQueryWrapper<FreshmanInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FreshmanInfo::getIdCard, idCard);
        return baseMapper.selectOne(wrapper);
    }

    /**
     * 转换实体为VO
     */
    private FreshmanInfoVO convertToVO(FreshmanInfo freshman) {
        FreshmanInfoVO vo = BeanUtil.copyProperties(freshman, FreshmanInfoVO.class);

        // 设置状态文本
        if (freshman.getStatus() != null) {
            vo.setStatusText(freshman.getStatus().getDesc());
        }

        // 设置性别文本
        if (freshman.getGender() != null) {
            vo.setGenderText(freshman.getGender() == 1 ? "男" : "女");
        }

        // 查询审核人姓名
        if (freshman.getAuditorId() != null) {
            User auditor = userMapper.selectById(freshman.getAuditorId());
            if (auditor != null) {
                vo.setAuditorName(auditor.getRealName());
            }
        }

        // 查询专业名称
        if (freshman.getMajorId() != null) {
            Major major = majorMapper.selectById(freshman.getMajorId());
            if (major != null) {
                vo.setMajorName(major.getMajorName());
                log.debug("查询专业名称成功: majorId={}, majorName={}", freshman.getMajorId(), major.getMajorName());
            } else {
                log.warn("专业不存在: majorId={}", freshman.getMajorId());
            }
        }

        // 查询班级名称
        if (freshman.getClassId() != null) {
            Class clazz = classMapper.selectById(freshman.getClassId());
            if (clazz != null) {
                vo.setClassName(clazz.getClassName());
                log.debug("查询班级名称成功: classId={}, className={}", freshman.getClassId(), clazz.getClassName());
            } else {
                log.warn("班级不存在: classId={}", freshman.getClassId());
            }
        }

        return vo;
    }
}
