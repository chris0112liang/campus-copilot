package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.dto.TrainingProgramDTO;
import com.smartcampus.edu.entity.TrainingProgram;
import com.smartcampus.edu.entity.TrainingProgramCourse;
import com.smartcampus.edu.mapper.TrainingProgramCourseMapper;
import com.smartcampus.edu.mapper.TrainingProgramMapper;
import com.smartcampus.edu.service.TrainingProgramService;
import com.smartcampus.edu.vo.TrainingProgramDetailVO;
import com.smartcampus.edu.vo.TrainingProgramVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.smartcampus.common.util.security.SecurityUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 培养方案服务实现
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 培养方案业务逻辑实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TrainingProgramServiceImpl implements TrainingProgramService {

    private final TrainingProgramMapper trainingProgramMapper;
    private final TrainingProgramCourseMapper trainingProgramCourseMapper;

    private static final Integer STATUS_DRAFT = 0;
    private static final Integer STATUS_REVIEWING = 1;
    private static final Integer STATUS_APPROVED = 2;
    private static final Integer STATUS_PUBLISHED = 3;
    private static final Integer STATUS_DISABLED = 4;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTrainingProgram(TrainingProgramDTO dto) {
        log.info("创建培养方案: {}", dto.getName());

        // 检查是否已存在相同的生效方案
        if (dto.getEffectiveYear() != null && dto.getMajorId() != null) {
            LambdaQueryWrapper<TrainingProgram> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TrainingProgram::getMajorId, dto.getMajorId())
                   .eq(TrainingProgram::getEffectiveYear, dto.getEffectiveYear())
                   .eq(TrainingProgram::getStatus, STATUS_PUBLISHED);
            TrainingProgram existing = trainingProgramMapper.selectOne(wrapper);
            if (existing != null) {
                throw new BusinessException("该专业在" + dto.getEffectiveYear() + "学年已存在生效的培养方案");
            }
        }

        TrainingProgram program = new TrainingProgram();
        BeanUtils.copyProperties(dto, program);
        program.setStatus(STATUS_DRAFT);
        program.setCreatorId(dto.getCreatorId());
        program.setSortOrder(0);

        trainingProgramMapper.insert(program);

        // 保存课程关联
        if (dto.getCourses() != null && !dto.getCourses().isEmpty()) {
            saveProgramCourses(program.getId(), dto.getCourses());
        }

        log.info("培养方案创建成功: ID={}, 名称={}", program.getId(), program.getName());
        return program.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTrainingProgram(Long id, TrainingProgramDTO dto) {
        log.info("更新培养方案: ID={}", id);

        TrainingProgram program = trainingProgramMapper.selectById(id);
        if (program == null) {
            throw new BusinessException("培养方案不存在");
        }

        if (program.getStatus() != STATUS_DRAFT) {
            throw new BusinessException("只有草稿状态的培养方案可以修改");
        }

        BeanUtils.copyProperties(dto, program);
        trainingProgramMapper.updateById(program);

        // 更新课程关联
        trainingProgramCourseMapper.deleteByProgramId(id);
        if (dto.getCourses() != null && !dto.getCourses().isEmpty()) {
            saveProgramCourses(id, dto.getCourses());
        }

        log.info("培养方案更新成功: ID={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTrainingProgram(Long id) {
        log.info("删除培养方案: ID={}", id);

        TrainingProgram program = trainingProgramMapper.selectById(id);
        if (program == null) {
            throw new BusinessException("培养方案不存在");
        }

        if (program.getStatus() != STATUS_DRAFT) {
            throw new BusinessException("只有草稿状态的培养方案可以删除");
        }

        trainingProgramMapper.deleteById(id);
        trainingProgramCourseMapper.deleteByProgramId(id);

        log.info("培养方案删除成功: ID={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteTrainingPrograms(List<Long> ids) {
        log.info("批量删除培养方案: {}", ids);

        // 检查所有方案是否都是草稿状态
        List<TrainingProgram> programs = trainingProgramMapper.selectBatchIds(ids);
        for (TrainingProgram program : programs) {
            if (program.getStatus() != STATUS_DRAFT) {
                throw new BusinessException("方案[" + program.getName() + "]不是草稿状态，无法删除");
            }
        }

        for (Long id : ids) {
            trainingProgramMapper.deleteById(id);
        }
        for (Long id : ids) {
            trainingProgramCourseMapper.deleteByProgramId(id);
        }

        log.info("批量删除培养方案成功: {}", ids);
    }

    @Override
    public TrainingProgramDetailVO getTrainingProgramDetail(Long id) {
        TrainingProgram program = trainingProgramMapper.selectById(id);
        if (program == null) {
            throw new BusinessException("培养方案不存在");
        }

        TrainingProgramDetailVO detail = new TrainingProgramDetailVO();
        BeanUtils.copyProperties(program, detail);

        // 获取课程列表
        List<TrainingProgramCourse> courses = trainingProgramCourseMapper.selectByProgramId(id);
        detail.setCourses(courses);

        return detail;
    }

    @Override
    public PageResult<TrainingProgramVO> getTrainingProgramPage(Integer current, Integer size,
                                                              String name, Long majorId,
                                                              String educationLevel, Integer status,
                                                              String effectiveYear) {
        LambdaQueryWrapper<TrainingProgram> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, TrainingProgram::getName, name)
               .eq(majorId != null, TrainingProgram::getMajorId, majorId)
               .eq(educationLevel != null, TrainingProgram::getEducationLevel, educationLevel)
               .eq(status != null, TrainingProgram::getStatus, status)
               .eq(effectiveYear != null, TrainingProgram::getEffectiveYear, effectiveYear)
               .orderByDesc(TrainingProgram::getCreateTime);

        IPage<TrainingProgram> page = trainingProgramMapper.selectPage(new Page<>(current, size), wrapper);

        List<TrainingProgramVO> voList = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.<TrainingProgramVO>builder()
                .records(voList)
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitForReview(Long id) {
        TrainingProgram program = trainingProgramMapper.selectById(id);
        if (program == null) {
            throw new BusinessException("培养方案不存在");
        }

        if (program.getStatus() != STATUS_DRAFT) {
            throw new BusinessException("只有草稿状态的培养方案可以提交审核");
        }

        program.setStatus(STATUS_REVIEWING);
        trainingProgramMapper.updateById(program);

        log.info("培养方案提交审核: ID={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewTrainingProgram(Long id, Boolean approved, String comment) {
        TrainingProgram program = trainingProgramMapper.selectById(id);
        if (program == null) {
            throw new BusinessException("培养方案不存在");
        }

        if (program.getStatus() != STATUS_REVIEWING) {
            throw new BusinessException("只有审核中的培养方案可以审核");
        }

        if (approved) {
            program.setStatus(STATUS_APPROVED);
        } else {
            program.setStatus(STATUS_DRAFT);
        }

        program.setReviewerId(getCurrentUserId());
        program.setReviewTime(LocalDateTime.now());
        program.setReviewComment(comment);

        trainingProgramMapper.updateById(program);

        log.info("培养方案审核完成: ID={}, 审核结果={}", id, approved ? "通过" : "驳回");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishTrainingProgram(Long id) {
        TrainingProgram program = trainingProgramMapper.selectById(id);
        if (program == null) {
            throw new BusinessException("培养方案不存在");
        }

        if (program.getStatus() != STATUS_APPROVED) {
            throw new BusinessException("只有审核通过的培养方案可以发布");
        }

        // 停用该专业其他生效方案
        LambdaQueryWrapper<TrainingProgram> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainingProgram::getMajorId, program.getMajorId())
               .eq(TrainingProgram::getStatus, STATUS_PUBLISHED);
        List<TrainingProgram> activePrograms = trainingProgramMapper.selectList(wrapper);
        for (TrainingProgram active : activePrograms) {
            active.setStatus(STATUS_DISABLED);
            trainingProgramMapper.updateById(active);
        }

        program.setStatus(STATUS_PUBLISHED);
        trainingProgramMapper.updateById(program);

        log.info("培养方案发布成功: ID={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableTrainingProgram(Long id) {
        TrainingProgram program = trainingProgramMapper.selectById(id);
        if (program == null) {
            throw new BusinessException("培养方案不存在");
        }

        if (program.getStatus() != STATUS_PUBLISHED) {
            throw new BusinessException("只有已发布的培养方案可以停用");
        }

        program.setStatus(STATUS_DISABLED);
        trainingProgramMapper.updateById(program);

        log.info("培养方案停用成功: ID={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long copyTrainingProgram(Long id, String newName, String newEffectiveYear) {
        TrainingProgram original = trainingProgramMapper.selectById(id);
        if (original == null) {
            throw new BusinessException("原培养方案不存在");
        }

        TrainingProgram copy = new TrainingProgram();
        BeanUtils.copyProperties(original, copy);
        copy.setName(newName);
        copy.setEffectiveYear(newEffectiveYear);
        copy.setStatus(STATUS_DRAFT);
        copy.setCreatorId(getCurrentUserId());
        copy.setReviewerId(null);
        copy.setReviewTime(null);
        copy.setReviewComment(null);

        trainingProgramMapper.insert(copy);

        // 复制课程关联
        List<TrainingProgramCourse> originalCourses = trainingProgramCourseMapper.selectByProgramId(id);
        if (!originalCourses.isEmpty()) {
            List<TrainingProgramCourse> copyCourses = originalCourses.stream()
                    .map(course -> {
                        TrainingProgramCourse copyCourse = new TrainingProgramCourse();
                        BeanUtils.copyProperties(course, copyCourse);
                        copyCourse.setProgramId(copy.getId());
                        return copyCourse;
                    })
                    .collect(Collectors.toList());

            for (TrainingProgramCourse course : copyCourses) {
                trainingProgramCourseMapper.insert(course);
            }
        }

        log.info("培养方案复制成功: 原ID={}, 新ID={}", id, copy.getId());
        return copy.getId();
    }

    @Override
    public TrainingProgramVO getEffectiveProgram(Long majorId) {
        LambdaQueryWrapper<TrainingProgram> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainingProgram::getMajorId, majorId)
               .eq(TrainingProgram::getStatus, STATUS_PUBLISHED)
               .orderByDesc(TrainingProgram::getEffectiveYear)
               .last("LIMIT 1");

        TrainingProgram program = trainingProgramMapper.selectOne(wrapper);
        return program != null ? convertToVO(program) : null;
    }

    @Override
    public Object getProgramStatistics() {
        Map<String, Object> statistics = new HashMap<>();

        // 统计各状态数量
        Map<Integer, Long> statusCount = new HashMap<>();
        statusCount.put(STATUS_DRAFT, trainingProgramMapper.selectCount(
                new LambdaQueryWrapper<TrainingProgram>().eq(TrainingProgram::getStatus, STATUS_DRAFT)));
        statusCount.put(STATUS_REVIEWING, trainingProgramMapper.selectCount(
                new LambdaQueryWrapper<TrainingProgram>().eq(TrainingProgram::getStatus, STATUS_REVIEWING)));
        statusCount.put(STATUS_APPROVED, trainingProgramMapper.selectCount(
                new LambdaQueryWrapper<TrainingProgram>().eq(TrainingProgram::getStatus, STATUS_APPROVED)));
        statusCount.put(STATUS_PUBLISHED, trainingProgramMapper.selectCount(
                new LambdaQueryWrapper<TrainingProgram>().eq(TrainingProgram::getStatus, STATUS_PUBLISHED)));

        statistics.put("statusCount", statusCount);
        statistics.put("totalCount", trainingProgramMapper.selectCount(null));

        return statistics;
    }

    /**
     * 保存培养方案课程关联
     */
    private void saveProgramCourses(Long programId, List<TrainingProgramCourse> courses) {
        for (TrainingProgramCourse course : courses) {
            course.setProgramId(programId);
            trainingProgramCourseMapper.insert(course);
        }
    }

    /**
     * 转换为VO
     */
    private TrainingProgramVO convertToVO(TrainingProgram program) {
        TrainingProgramVO vo = new TrainingProgramVO();
        BeanUtils.copyProperties(program, vo);
        return vo;
    }
    
    /**
     * 获取当前用户ID
     * @return 当前用户ID，如果未登录返回默认值1L
     */
    public Long getCurrentUserId() {
        try {
            return SecurityUtils.getCurrentUserId();
        } catch (BusinessException e) {
            // 用户未登录，返回默认值
            return 1L;
        }
    }
}