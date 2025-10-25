package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.Classroom;
import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.mapper.ClassroomMapper;
import com.smartcampus.edu.mapper.CourseScheduleMapper;
import com.smartcampus.edu.service.ClassroomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * 教室服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 实现教室管理的核心业务逻辑
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ClassroomServiceImpl implements ClassroomService {

    private final ClassroomMapper classroomMapper;
    private final CourseScheduleMapper scheduleMapper;

    @Override
    public Page<Classroom> getClassroomPage(Page<Classroom> page, String name, String building, Integer type, Integer status) {
        log.info("分页查询教室列表，当前页：{}，每页大小：{}", page.getCurrent(), page.getSize());

        LambdaQueryWrapper<Classroom> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(name != null && !name.isEmpty(), Classroom::getName, name)
                .eq(building != null && !building.isEmpty(), Classroom::getBuilding, building)
                .eq(type != null, Classroom::getType, type)
                .eq(status != null, Classroom::getStatus, status)
                .orderByDesc(Classroom::getPriority)
                .orderByAsc(Classroom::getBuilding, Classroom::getFloor, Classroom::getName);

        return classroomMapper.selectPage(page, queryWrapper);
    }

    @Override
    public Classroom getClassroomById(Long id) {
        log.info("查询教室详情，ID：{}", id);

        Classroom classroom = classroomMapper.selectById(id);
        if (classroom == null) {
            throw new BusinessException("教室不存在");
        }
        return classroom;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createClassroom(Classroom classroom) {
        log.info("创建教室，名称：{}，楼栋：{}", classroom.getName(), classroom.getBuilding());

        // 校验教室名称唯一性
        LambdaQueryWrapper<Classroom> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Classroom::getName, classroom.getName())
                .eq(Classroom::getBuilding, classroom.getBuilding());
        Long count = classroomMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException("该楼栋已存在同名教室");
        }

        // 设置默认值
        if (classroom.getStatus() == null) {
            classroom.setStatus(1); // 默认启用
        }
        if (classroom.getPriority() == null) {
            classroom.setPriority(5); // 默认优先级
        }
        if (classroom.getUsageRate() == null) {
            classroom.setUsageRate(BigDecimal.ZERO);
        }

        int rows = classroomMapper.insert(classroom);
        log.info("创建教室成功，ID：{}", classroom.getId());
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateClassroom(Classroom classroom) {
        log.info("更新教室信息，ID：{}", classroom.getId());

        // 检查教室是否存在
        Classroom existing = classroomMapper.selectById(classroom.getId());
        if (existing == null) {
            throw new BusinessException("教室不存在");
        }

        // 校验名称唯一性（排除自己）
        LambdaQueryWrapper<Classroom> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Classroom::getName, classroom.getName())
                .eq(Classroom::getBuilding, classroom.getBuilding())
                .ne(Classroom::getId, classroom.getId());
        Long count = classroomMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException("该楼栋已存在同名教室");
        }

        int rows = classroomMapper.updateById(classroom);
        log.info("更新教室成功");
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteClassroom(Long id) {
        log.info("删除教室，ID：{}", id);

        // 检查教室是否存在
        Classroom existing = classroomMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("教室不存在");
        }

        // 检查教室是否被使用
        LambdaQueryWrapper<CourseSchedule> scheduleQuery = new LambdaQueryWrapper<>();
        scheduleQuery.eq(CourseSchedule::getClassroomId, id);
        Long scheduleCount = scheduleMapper.selectCount(scheduleQuery);
        if (scheduleCount > 0) {
            throw new BusinessException("该教室已被使用，无法删除");
        }

        // 逻辑删除
        int rows = classroomMapper.deleteById(id);
        log.info("删除教室成功");
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("deprecation")
    public boolean batchDeleteClassrooms(List<Long> ids) {
        log.info("批量删除教室，数量：{}", ids.size());

        // 检查每个教室是否被使用
        for (Long id : ids) {
            LambdaQueryWrapper<CourseSchedule> scheduleQuery = new LambdaQueryWrapper<>();
            scheduleQuery.eq(CourseSchedule::getClassroomId, id);
            Long scheduleCount = scheduleMapper.selectCount(scheduleQuery);
            if (scheduleCount > 0) {
                Classroom classroom = classroomMapper.selectById(id);
                throw new BusinessException("教室【" + classroom.getName() + "】已被使用，无法删除");
            }
        }

        int rows = classroomMapper.deleteBatchIds(ids);
        log.info("批量删除教室成功，删除数量：{}", rows);
        return rows > 0;
    }

    @Override
    public List<Classroom> getAvailableClassrooms(Integer minCapacity, Integer type, String building) {
        log.info("查询可用教室，最小容量：{}，类型：{}，楼栋：{}", minCapacity, type, building);
        return classroomMapper.selectAvailableClassrooms(minCapacity, type, building, 1);
    }

    @Override
    public List<Classroom> getFreeClassrooms(String semester, Integer weekDay, Integer startWeek, Integer endWeek,
                                              LocalTime startTime, LocalTime endTime, Integer minCapacity) {
        log.info("查询空闲教室，学期：{}，星期{}，周次：{}-{}，时间：{}-{}，最小容量：{}",
                semester, weekDay, startWeek, endWeek, startTime, endTime, minCapacity);

        return classroomMapper.selectFreeClassrooms(semester, weekDay, startWeek, endWeek,
                startTime, endTime, minCapacity);
    }

    @Override
    public List<Classroom> getClassroomsByPriority(Integer minCapacity, Integer type) {
        log.info("按优先级查询教室，最小容量：{}，类型：{}", minCapacity, type);
        return classroomMapper.selectByPriority(minCapacity, type);
    }

    @Override
    public List<Classroom> getClassroomUtilization(String semester) {
        log.info("统计教室利用率，学期：{}", semester);
        return classroomMapper.selectClassroomUtilization(semester);
    }

    @Override
    public List<Map<String, Object>> countClassroomsByBuilding() {
        log.info("按楼栋统计教室数量");
        return classroomMapper.countByBuilding();
    }

    @Override
    public List<Map<String, Object>> countClassroomsByType() {
        log.info("按类型统计教室数量");
        return classroomMapper.countByType();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateClassroomUsageRate(Long classroomId, String semester) {
        log.info("更新教室利用率，教室ID：{}，学期：{}", classroomId, semester);

        // 计算利用率（假设一周30个时间段：5天 * 6个时间段）
        LambdaQueryWrapper<CourseSchedule> scheduleQuery = new LambdaQueryWrapper<>();
        scheduleQuery.eq(CourseSchedule::getClassroomId, classroomId)
                .eq(CourseSchedule::getSemester, semester);
        Long usedSlots = scheduleMapper.selectCount(scheduleQuery);

        BigDecimal usageRate = BigDecimal.valueOf(usedSlots)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(30), 2, RoundingMode.HALF_UP);

        // 更新教室利用率
        Classroom classroom = new Classroom();
        classroom.setId(classroomId);
        classroom.setUsageRate(usageRate);

        int rows = classroomMapper.updateById(classroom);
        log.info("更新教室利用率成功，利用率：{}%", usageRate);
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchUpdateAllUsageRates(String semester) {
        log.info("批量更新所有教室利用率，学期：{}", semester);

        // 查询所有启用的教室
        LambdaQueryWrapper<Classroom> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Classroom::getStatus, 1);
        List<Classroom> classrooms = classroomMapper.selectList(queryWrapper);

        int updateCount = 0;
        for (Classroom classroom : classrooms) {
            if (updateClassroomUsageRate(classroom.getId(), semester)) {
                updateCount++;
            }
        }

        log.info("批量更新教室利用率完成，更新数量：{}", updateCount);
        return updateCount;
    }
}
