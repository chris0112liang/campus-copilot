package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.edu.dto.ClassDTO;
import com.smartcampus.edu.entity.Class;
import com.smartcampus.edu.entity.Major;
import com.smartcampus.edu.mapper.ClassMapper;
import com.smartcampus.edu.mapper.MajorMapper;
import com.smartcampus.edu.service.ClassService;
import com.smartcampus.edu.vo.ClassVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 班级管理Service实现类
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 班级管理业务逻辑实现,包含完整的CRUD和查询功能
 */
@Service
@RequiredArgsConstructor
public class ClassServiceImpl implements ClassService {

    private final ClassMapper classMapper;
    private final MajorMapper majorMapper;

    @Override
    public Page<ClassVO> getClassPage(Integer page, Integer size, String className, Long majorId, Integer grade, Integer status) {
        // 构建分页查询条件
        Page<Class> classPage = new Page<>(page, size);
        LambdaQueryWrapper<Class> queryWrapper = new LambdaQueryWrapper<>();

        // 班级名称模糊查询
        if (StringUtils.hasText(className)) {
            queryWrapper.like(Class::getClassName, className);
        }

        // 专业ID精确查询
        if (majorId != null) {
            queryWrapper.eq(Class::getMajorId, majorId);
        }

        // 年级精确查询
        if (grade != null) {
            queryWrapper.eq(Class::getGrade, grade);
        }

        // 状态查询
        if (status != null) {
            queryWrapper.eq(Class::getStatus, status);
        }

        // 按年级降序、排序号升序排列
        queryWrapper.orderByDesc(Class::getGrade).orderByAsc(Class::getSortOrder);

        // 执行分页查询
        Page<Class> result = classMapper.selectPage(classPage, queryWrapper);

        // 转换为VO
        Page<ClassVO> voPage = new Page<>();
        BeanUtils.copyProperties(result, voPage, "records");
        voPage.setRecords(result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));

        return voPage;
    }

    @Override
    public List<ClassVO> getAllClasses(Integer status) {
        LambdaQueryWrapper<Class> queryWrapper = new LambdaQueryWrapper<>();

        // 状态查询
        if (status != null) {
            queryWrapper.eq(Class::getStatus, status);
        }

        // 按年级降序、排序号升序排列
        queryWrapper.orderByDesc(Class::getGrade).orderByAsc(Class::getSortOrder);

        List<Class> classes = classMapper.selectList(queryWrapper);
        return classes.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public ClassVO getClassById(Long id) {
        Class clazz = classMapper.selectById(id);
        if (clazz == null) {
            throw new BusinessException(ErrorCode.CLASS_NOT_FOUND);
        }
        return convertToVO(clazz);
    }

    @Override
    public Class getClassByCode(String classCode) {
        LambdaQueryWrapper<Class> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Class::getClassCode, classCode);
        return classMapper.selectOne(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createClass(ClassDTO classDTO) {
        // 检查班级编码是否已存在
        Class existingClass = getClassByCode(classDTO.getClassCode());
        if (existingClass != null) {
            throw new BusinessException("班级编码已存在：" + classDTO.getClassCode());
        }

        // 检查专业是否存在
        Major major = majorMapper.selectById(classDTO.getMajorId());
        if (major == null) {
            throw new BusinessException(ErrorCode.MAJOR_NOT_FOUND);
        }

        // 转换为实体
        Class clazz = new Class();
        BeanUtils.copyProperties(classDTO, clazz);

        // 设置默认值
        if (clazz.getStatus() == null) {
            clazz.setStatus(1); // 默认启用
        }
        if (clazz.getSortOrder() == null) {
            clazz.setSortOrder(0);
        }
        if (clazz.getStudentCount() == null) {
            clazz.setStudentCount(0); // 默认学生人数为0
        }
        if (clazz.getMaxCapacity() == null) {
            clazz.setMaxCapacity(50); // 默认容量50人
        }

        return classMapper.insert(clazz) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateClass(Long id, ClassDTO classDTO) {
        // 检查班级是否存在
        Class existingClass = classMapper.selectById(id);
        if (existingClass == null) {
            throw new BusinessException(ErrorCode.CLASS_NOT_FOUND);
        }

        // 检查班级编码是否与其他班级重复
        Class classByCode = getClassByCode(classDTO.getClassCode());
        if (classByCode != null && !classByCode.getId().equals(id)) {
            throw new BusinessException("班级编码已被使用：" + classDTO.getClassCode());
        }

        // 检查专业是否存在
        if (classDTO.getMajorId() != null) {
            Major major = majorMapper.selectById(classDTO.getMajorId());
            if (major == null) {
                throw new BusinessException(ErrorCode.MAJOR_NOT_FOUND);
            }
        }

        // 更新实体
        Class clazz = new Class();
        BeanUtils.copyProperties(classDTO, clazz);
        clazz.setId(id);

        return classMapper.updateById(clazz) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteClass(Long id) {
        // 检查班级是否存在
        Class existingClass = classMapper.selectById(id);
        if (existingClass == null) {
            throw new BusinessException(ErrorCode.CLASS_NOT_FOUND);
        }

        // 如果有学生关联该班级，应该禁止删除或提示

        return classMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteClasses(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "删除的班级ID列表不能为空");
        }

        return classMapper.delete(new LambdaQueryWrapper<Class>().in(Class::getId, ids)) > 0;
    }

    @Override
    public List<ClassVO> getClassesByMajorId(Long majorId) {
        // 检查专业是否存在
        Major major = majorMapper.selectById(majorId);
        if (major == null) {
            throw new BusinessException(ErrorCode.MAJOR_NOT_FOUND);
        }

        LambdaQueryWrapper<Class> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Class::getMajorId, majorId)
                .eq(Class::getStatus, 1) // 只查询启用的班级
                .orderByDesc(Class::getGrade)
                .orderByAsc(Class::getSortOrder);

        List<Class> classes = classMapper.selectList(queryWrapper);
        return classes.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 将Class实体转换为ClassVO
     *
     * @param clazz 班级实体
     * @return 班级VO
     */
    private ClassVO convertToVO(Class clazz) {
        ClassVO vo = new ClassVO();
        BeanUtils.copyProperties(clazz, vo);

        // 设置状态文本
        vo.setStatusText(clazz.getStatus() == 1 ? "启用" : "停用");

        // 查询专业名称
        if (clazz.getMajorId() != null) {
            Major major = majorMapper.selectById(clazz.getMajorId());
            if (major != null) {
                vo.setMajorName(major.getMajorName());
            }
        }

        // if (clazz.getAdvisorId() != null) {
        //     User advisor = userMapper.selectById(clazz.getAdvisorId());
        //     if (advisor != null) {
        //         vo.setAdvisorName(advisor.getRealName());
        //     }
        // }

        return vo;
    }
}
