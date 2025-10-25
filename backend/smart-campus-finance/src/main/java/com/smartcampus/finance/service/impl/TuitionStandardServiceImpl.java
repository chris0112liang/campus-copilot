package com.smartcampus.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.finance.dto.TuitionStandardDTO;
import com.smartcampus.finance.entity.TuitionStandard;
import com.smartcampus.finance.mapper.TuitionStandardMapper;
import com.smartcampus.finance.service.TuitionStandardService;
import com.smartcampus.finance.vo.TuitionStandardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 学费标准服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Service
@RequiredArgsConstructor
public class TuitionStandardServiceImpl implements TuitionStandardService {

    private final TuitionStandardMapper tuitionStandardMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(TuitionStandardDTO dto) {
        // 检查是否已存在相同条件的学费标准
        LambdaQueryWrapper<TuitionStandard> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TuitionStandard::getMajorId, dto.getMajorId())
                .eq(TuitionStandard::getGrade, dto.getGrade())
                .eq(TuitionStandard::getAcademicYear, dto.getAcademicYear())
                .eq(TuitionStandard::getSemester, dto.getSemester());

        if (tuitionStandardMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException("该专业、年级、学年、学期的学费标准已存在");
        }

        TuitionStandard standard = new TuitionStandard();
        BeanUtils.copyProperties(dto, standard);

        // 计算总费用
        BigDecimal totalFee = calculateTotalFee(dto);
        standard.setTotalFee(totalFee);

        tuitionStandardMapper.insert(standard);
        return standard.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, TuitionStandardDTO dto) {
        TuitionStandard standard = tuitionStandardMapper.selectById(id);
        if (standard == null) {
            throw new BusinessException("学费标准不存在");
        }

        // 检查是否与其他记录冲突（排除当前记录）
        LambdaQueryWrapper<TuitionStandard> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TuitionStandard::getMajorId, dto.getMajorId())
                .eq(TuitionStandard::getGrade, dto.getGrade())
                .eq(TuitionStandard::getAcademicYear, dto.getAcademicYear())
                .eq(TuitionStandard::getSemester, dto.getSemester())
                .ne(TuitionStandard::getId, id);

        if (tuitionStandardMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException("该专业、年级、学年、学期的学费标准已存在");
        }

        BeanUtils.copyProperties(dto, standard);

        // 重新计算总费用
        BigDecimal totalFee = calculateTotalFee(dto);
        standard.setTotalFee(totalFee);

        tuitionStandardMapper.updateById(standard);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        TuitionStandard standard = tuitionStandardMapper.selectById(id);
        if (standard == null) {
            throw new BusinessException("学费标准不存在");
        }

        tuitionStandardMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("deprecation")
    public void deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("删除的ID列表不能为空");
        }

        tuitionStandardMapper.deleteBatchIds(ids);
    }

    @Override
    public TuitionStandardVO getById(Long id) {
        TuitionStandard standard = tuitionStandardMapper.selectById(id);
        if (standard == null) {
            throw new BusinessException("学费标准不存在");
        }

        return convertToVO(standard);
    }

    @Override
    public Page<TuitionStandardVO> page(Integer current, Integer size, String majorName,
                                        Integer grade, String academicYear, Integer status) {
        Page<TuitionStandard> page = new Page<>(current, size);

        LambdaQueryWrapper<TuitionStandard> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(majorName), TuitionStandard::getMajorName, majorName)
                .eq(grade != null, TuitionStandard::getGrade, grade)
                .eq(StringUtils.hasText(academicYear), TuitionStandard::getAcademicYear, academicYear)
                .eq(status != null, TuitionStandard::getStatus, status)
                .orderByDesc(TuitionStandard::getCreateTime);

        Page<TuitionStandard> resultPage = tuitionStandardMapper.selectPage(page, queryWrapper);

        // 转换为VO
        Page<TuitionStandardVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        List<TuitionStandardVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public List<TuitionStandardVO> listEnabled() {
        LambdaQueryWrapper<TuitionStandard> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TuitionStandard::getStatus, 1)
                .orderByDesc(TuitionStandard::getAcademicYear)
                .orderByAsc(TuitionStandard::getSemester);

        List<TuitionStandard> list = tuitionStandardMapper.selectList(queryWrapper);
        return list.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public TuitionStandardVO getByCondition(Long majorId, Integer grade, String academicYear, Integer semester) {
        LambdaQueryWrapper<TuitionStandard> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TuitionStandard::getMajorId, majorId)
                .eq(TuitionStandard::getGrade, grade)
                .eq(TuitionStandard::getAcademicYear, academicYear)
                .eq(TuitionStandard::getSemester, semester)
                .eq(TuitionStandard::getStatus, 1);

        TuitionStandard standard = tuitionStandardMapper.selectOne(queryWrapper);
        if (standard == null) {
            throw new BusinessException("未找到符合条件的学费标准");
        }

        return convertToVO(standard);
    }

    /**
     * 计算总费用
     *
     * @param dto 学费标准DTO
     * @return 总费用
     */
    private BigDecimal calculateTotalFee(TuitionStandardDTO dto) {
        BigDecimal totalFee = BigDecimal.ZERO;

        if (dto.getTuitionFee() != null) {
            totalFee = totalFee.add(dto.getTuitionFee());
        }
        if (dto.getAccommodationFee() != null) {
            totalFee = totalFee.add(dto.getAccommodationFee());
        }
        if (dto.getBookFee() != null) {
            totalFee = totalFee.add(dto.getBookFee());
        }
        if (dto.getInsuranceFee() != null) {
            totalFee = totalFee.add(dto.getInsuranceFee());
        }
        if (dto.getOtherFee() != null) {
            totalFee = totalFee.add(dto.getOtherFee());
        }

        return totalFee;
    }

    /**
     * 实体转换为VO
     *
     * @param standard 学费标准实体
     * @return 学费标准VO
     */
    private TuitionStandardVO convertToVO(TuitionStandard standard) {
        TuitionStandardVO vo = new TuitionStandardVO();
        BeanUtils.copyProperties(standard, vo);
        return vo;
    }
}
