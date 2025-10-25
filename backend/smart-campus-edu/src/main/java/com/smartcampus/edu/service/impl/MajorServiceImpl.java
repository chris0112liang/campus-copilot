package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.edu.dto.MajorDTO;
import com.smartcampus.edu.entity.Major;
import com.smartcampus.edu.mapper.MajorMapper;
import com.smartcampus.edu.service.MajorService;
import com.smartcampus.edu.vo.MajorVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 专业管理Service实现类
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 专业管理业务逻辑实现，包含完整的CRUD和查询功能
 */
@Service
@RequiredArgsConstructor
public class MajorServiceImpl implements MajorService {

    private final MajorMapper majorMapper;

    @Override
    public Page<MajorVO> getMajorPage(Integer page, Integer size, String majorName, String faculty, Integer status) {
        // 构建分页查询条件
        Page<Major> majorPage = new Page<>(page, size);
        LambdaQueryWrapper<Major> queryWrapper = new LambdaQueryWrapper<>();

        // 专业名称模糊查询
        if (StringUtils.hasText(majorName)) {
            queryWrapper.like(Major::getMajorName, majorName);
        }

        // 院系精确查询
        if (StringUtils.hasText(faculty)) {
            queryWrapper.eq(Major::getFaculty, faculty);
        }

        // 状态查询
        if (status != null) {
            queryWrapper.eq(Major::getStatus, status);
        }

        // 按排序号和创建时间排序
        queryWrapper.orderByAsc(Major::getSortOrder).orderByDesc(Major::getCreateTime);

        // 执行分页查询
        Page<Major> result = majorMapper.selectPage(majorPage, queryWrapper);

        // 转换为VO
        Page<MajorVO> voPage = new Page<>();
        BeanUtils.copyProperties(result, voPage, "records");
        voPage.setRecords(result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));

        return voPage;
    }

    @Override
    public List<MajorVO> getAllMajors(Integer status) {
        LambdaQueryWrapper<Major> queryWrapper = new LambdaQueryWrapper<>();

        // 状态查询
        if (status != null) {
            queryWrapper.eq(Major::getStatus, status);
        }

        // 按排序号排序
        queryWrapper.orderByAsc(Major::getSortOrder);

        List<Major> majors = majorMapper.selectList(queryWrapper);
        return majors.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public MajorVO getMajorById(Long id) {
        Major major = majorMapper.selectById(id);
        if (major == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "专业不存在");
        }
        return convertToVO(major);
    }

    @Override
    public Major getMajorByCode(String majorCode) {
        LambdaQueryWrapper<Major> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Major::getMajorCode, majorCode);
        return majorMapper.selectOne(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createMajor(MajorDTO majorDTO) {
        // 检查专业编码是否已存在
        Major existingMajor = getMajorByCode(majorDTO.getMajorCode());
        if (existingMajor != null) {
            throw new BusinessException("专业编码已存在：" + majorDTO.getMajorCode());
        }

        // 转换为实体
        Major major = new Major();
        BeanUtils.copyProperties(majorDTO, major);

        // 设置默认值
        if (major.getStatus() == null) {
            major.setStatus(1); // 默认启用
        }
        if (major.getSortOrder() == null) {
            major.setSortOrder(0);
        }

        return majorMapper.insert(major) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateMajor(Long id, MajorDTO majorDTO) {
        // 检查专业是否存在
        Major existingMajor = majorMapper.selectById(id);
        if (existingMajor == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "专业不存在");
        }

        // 检查专业编码是否与其他专业重复
        Major majorByCode = getMajorByCode(majorDTO.getMajorCode());
        if (majorByCode != null && !majorByCode.getId().equals(id)) {
            throw new BusinessException("专业编码已被使用：" + majorDTO.getMajorCode());
        }

        // 更新实体
        Major major = new Major();
        BeanUtils.copyProperties(majorDTO, major);
        major.setId(id);

        return majorMapper.updateById(major) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteMajor(Long id) {
        // 检查专业是否存在
        Major existingMajor = majorMapper.selectById(id);
        if (existingMajor == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "专业不存在");
        }

        // 如果有学生关联该专业，应该禁止删除或提示

        return majorMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("deprecation")
    public boolean batchDeleteMajors(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "删除的专业ID列表不能为空");
        }


        return majorMapper.deleteBatchIds(ids) > 0;
    }

    /**
     * 将Major实体转换为MajorVO
     *
     * @param major 专业实体
     * @return 专业VO
     */
    private MajorVO convertToVO(Major major) {
        MajorVO vo = new MajorVO();
        BeanUtils.copyProperties(major, vo);

        // 设置状态文本
        vo.setStatusText(major.getStatus() == 1 ? "启用" : "停用");

        return vo;
    }
}
