package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.edu.dto.TeacherDTO;
import com.smartcampus.edu.dto.TeacherQueryDTO;
import com.smartcampus.edu.entity.Teacher;
import com.smartcampus.edu.mapper.TeacherMapper;
import com.smartcampus.edu.service.TeacherService;
import com.smartcampus.edu.vo.TeacherVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 教师信息服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final TeacherMapper teacherMapper;

    private static final Map<Integer, String> TITLE_MAP = new HashMap<>();
    private static final Map<Integer, String> QUALIFICATION_MAP = new HashMap<>();
    private static final Map<Integer, String> STATUS_MAP = new HashMap<>();

    static {
        TITLE_MAP.put(1, "助教");
        TITLE_MAP.put(2, "讲师");
        TITLE_MAP.put(3, "副教授");
        TITLE_MAP.put(4, "教授");

        QUALIFICATION_MAP.put(1, "本科");
        QUALIFICATION_MAP.put(2, "硕士");
        QUALIFICATION_MAP.put(3, "博士");

        STATUS_MAP.put(1, "在职");
        STATUS_MAP.put(2, "休假");
        STATUS_MAP.put(3, "离职");
    }

    @Override
    public Page<TeacherVO> getTeachers(Page<TeacherVO> page, TeacherQueryDTO queryDTO) {
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();

        if (queryDTO != null) {
            wrapper.like(StringUtils.hasText(queryDTO.getTeacherNo()), Teacher::getTeacherNo, queryDTO.getTeacherNo())
                   .eq(StringUtils.hasText(queryDTO.getDepartment()), Teacher::getDepartment, queryDTO.getDepartment())
                   .eq(queryDTO.getTitle() != null, Teacher::getTitle, queryDTO.getTitle())
                   .eq(queryDTO.getStatus() != null, Teacher::getStatus, queryDTO.getStatus())
                   .and(StringUtils.hasText(queryDTO.getKeyword()), w -> w
                       .like(Teacher::getTeacherNo, queryDTO.getKeyword())
                       .or()
                       .like(Teacher::getEmail, queryDTO.getKeyword())
                   );
        }

        wrapper.orderByDesc(Teacher::getCreateTime);

        Page<Teacher> teacherPage = teacherMapper.selectPage(new Page<>(page.getCurrent(), page.getSize()), wrapper);

        Page<TeacherVO> voPage = new Page<>(teacherPage.getCurrent(), teacherPage.getSize(), teacherPage.getTotal());
        List<TeacherVO> voList = teacherPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public TeacherVO getTeacherById(Long id) {
        Teacher teacher = teacherMapper.selectById(id);
        if (teacher == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "教师不存在");
        }
        return convertToVO(teacher);
    }

    @Override
    public TeacherVO getTeacherByNo(String teacherNo) {
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Teacher::getTeacherNo, teacherNo);
        Teacher teacher = teacherMapper.selectOne(wrapper);
        if (teacher == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "教师不存在");
        }
        return convertToVO(teacher);
    }

    @Override
    public TeacherVO getTeacherByUserId(Long userId) {
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Teacher::getUserId, userId);
        Teacher teacher = teacherMapper.selectOne(wrapper);
        if (teacher == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "该用户不是教师");
        }
        return convertToVO(teacher);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createTeacher(TeacherDTO teacherDTO) {
        // 检查用户ID是否已存在
        LambdaQueryWrapper<Teacher> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(Teacher::getUserId, teacherDTO.getUserId());
        if (teacherMapper.selectCount(userWrapper) > 0) {
            throw new BusinessException("该用户已关联教师信息");
        }

        // 检查工号是否重复
        LambdaQueryWrapper<Teacher> noWrapper = new LambdaQueryWrapper<>();
        noWrapper.eq(Teacher::getTeacherNo, teacherDTO.getTeacherNo());
        if (teacherMapper.selectCount(noWrapper) > 0) {
            throw new BusinessException("教师工号已存在");
        }

        Teacher teacher = new Teacher();
        BeanUtils.copyProperties(teacherDTO, teacher);

        int result = teacherMapper.insert(teacher);
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTeacher(Long id, TeacherDTO teacherDTO) {
        Teacher existingTeacher = teacherMapper.selectById(id);
        if (existingTeacher == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "教师不存在");
        }

        // 检查工号是否重复（排除自己）
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Teacher::getTeacherNo, teacherDTO.getTeacherNo())
               .ne(Teacher::getId, id);
        if (teacherMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("教师工号已存在");
        }

        Teacher teacher = new Teacher();
        BeanUtils.copyProperties(teacherDTO, teacher);
        teacher.setId(id);

        int result = teacherMapper.updateById(teacher);
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteTeacher(Long id) {
        Teacher teacher = teacherMapper.selectById(id);
        if (teacher == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "教师不存在");
        }

        int result = teacherMapper.deleteById(id);
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("deprecation")
    public boolean deleteTeachers(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "删除ID列表不能为空");
        }

        int result = teacherMapper.deleteBatchIds(ids);
        return result > 0;
    }

    @Override
    public String generateTeacherNo(String department) {
        // 生成规则: 院系缩写(2位) + 年份(4位) + 流水号(4位)
        // 例如: CS20250001 (计算机科学系, 2025年, 第1个)

        String deptCode = department.length() >= 2 ? department.substring(0, 2).toUpperCase() : "XX";
        String year = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy"));

        // 查询当年该院系的教师数量
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Teacher::getDepartment, department)
               .likeRight(Teacher::getTeacherNo, deptCode + year);
        long count = teacherMapper.selectCount(wrapper);

        String sequence = String.format("%04d", count + 1);
        return deptCode + year + sequence;
    }

    @Override
    public List<TeacherVO> getAllTeachers() {
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Teacher::getStatus, 1) // 只查询在职教师
               .orderByDesc(Teacher::getCreateTime);

        List<Teacher> teachers = teacherMapper.selectList(wrapper);
        return teachers.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<Object> countTeachersByDepartment() {
        // 按院系统计教师数量
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Teacher::getDepartment)
               .groupBy(Teacher::getDepartment);

        List<Teacher> teachers = teacherMapper.selectList(wrapper);

        return teachers.stream()
                .collect(Collectors.groupingBy(Teacher::getDepartment, Collectors.counting()))
                .entrySet()
                .stream()
                .map(entry -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("department", entry.getKey());
                    result.put("count", entry.getValue());
                    return result;
                })
                .collect(Collectors.toList());
    }

    /**
     * 将Teacher实体转换为TeacherVO
     */
    private TeacherVO convertToVO(Teacher teacher) {
        TeacherVO vo = new TeacherVO();
        BeanUtils.copyProperties(teacher, vo);

        // 设置名称映射
        vo.setTitleName(TITLE_MAP.get(teacher.getTitle()));
        vo.setQualificationName(QUALIFICATION_MAP.get(teacher.getQualification()));
        vo.setStatusName(STATUS_MAP.get(teacher.getStatus()));

        return vo;
    }
}
