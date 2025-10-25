package com.smartcampus.enrollment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.enrollment.entity.CheckinProcess;
import com.smartcampus.enrollment.entity.DeptSignRecord;
import com.smartcampus.enrollment.enums.CheckinDeptCode;
import com.smartcampus.enrollment.enums.CheckinStepStatus;
import com.smartcampus.enrollment.mapper.CheckinProcessMapper;
import com.smartcampus.enrollment.mapper.DeptSignRecordMapper;
import com.smartcampus.enrollment.service.CheckinProcessService;
import com.smartcampus.enrollment.vo.CheckinProcessVO;
import com.smartcampus.enrollment.vo.CheckinStatisticsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报到流程服务实现类
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CheckinProcessServiceImpl implements CheckinProcessService {

    private final CheckinProcessMapper checkinProcessMapper;
    private final DeptSignRecordMapper deptSignRecordMapper;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public CheckinProcessVO getCheckinProcess(Long studentId) {
        log.info("查询报到流程，studentId：{}", studentId);

        // 1. 查询报到流程（使用当前年份）
        Integer currentYear = LocalDateTime.now().getYear();
        CheckinProcess process = checkinProcessMapper.selectByStudentIdAndYear(studentId, currentYear);
        
        if (process == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "报到流程不存在");
        }

        // 2. 构建VO
        CheckinProcessVO vo = CheckinProcessVO.builder()
                .processId(process.getId())
                .studentId(process.getStudentId())
                .studentName(null) // 实际应查询学生表
                .studentNo(null) // 实际应查询学生表
                .checkinYear(process.getCheckinYear())
                .status(process.getStatus())
                .totalSteps(7)
                .completedSteps(process.getCompletedSteps())
                .progress(process.getProgress())
                .nextStep(determineNextStep(process))
                .steps(buildSteps(process))
                .build();

        log.info("报到流程查询成功，已完成：{}/7", vo.getCompletedSteps());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void signByDepartment(Long studentId, String deptCode, Long operatorId, String operatorName) {
        log.info("部门签到，studentId：{}，deptCode：{}，operator：{}", studentId, deptCode, operatorName);

        // 1. 验证部门代码
        CheckinDeptCode dept = CheckinDeptCode.fromCode(deptCode);

        // 2. 查询报到流程
        Integer currentYear = LocalDateTime.now().getYear();
        CheckinProcess process = checkinProcessMapper.selectByStudentIdAndYear(studentId, currentYear);
        
        if (process == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "报到流程不存在");
        }

        // 3. 检查是否已签到
        if (isStepCompleted(process, deptCode)) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "该步骤已经签到过");
        }

        // 4. 检查前置步骤是否完成
        if (!isPreviousStepsCompleted(process, dept)) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "请先完成前置步骤");
        }

        // 5. 更新报到流程
        LocalDateTime now = LocalDateTime.now();
        updateStepStatus(process, deptCode, CheckinStepStatus.COMPLETED, now);
        
        // 更新已完成步骤数和进度
        int completedSteps = calculateCompletedSteps(process);
        process.setCompletedSteps(completedSteps);
        process.setProgress(calculateProgress(completedSteps, 7));
        
        // 如果所有步骤完成，更新状态为已完成
        if (completedSteps == 7) {
            process.setStatus("COMPLETED");
        }
        
        checkinProcessMapper.updateById(process);

        // 6. 记录签到记录
        DeptSignRecord signRecord = new DeptSignRecord();
        signRecord.setProcessId(process.getId());
        signRecord.setStudentId(studentId);
        signRecord.setDeptCode(deptCode);
        signRecord.setDeptName(dept.getName());
        signRecord.setOperatorId(operatorId);
        signRecord.setOperatorName(operatorName);
        signRecord.setSignTime(now);
        deptSignRecordMapper.insert(signRecord);

        log.info("部门签到成功，已完成：{}/7", completedSteps);
    }

    @Override
    public CheckinStatisticsVO getStatistics(Integer year) {
        log.info("获取报到统计，year：{}", year);

        // 使用当前年份（如果未指定）
        if (year == null) {
            year = LocalDateTime.now().getYear();
        }

        // 查询数据库统计真实报到数据
        Map<String, CheckinStatisticsVO.DeptStatistics> deptStats = new HashMap<>();
        
        // 获取该年度总学生数
        Long totalStudents = checkinProcessMapper.selectCount(
            new LambdaQueryWrapper<CheckinProcess>()
                .eq(CheckinProcess::getCheckinYear, year)
                .eq(CheckinProcess::getDeleted, 0)
        );
        
        if (totalStudents == 0) {
            log.info("该年度{}暂无报到流程记录", year);
        }
        
        // 统计各部门的报到情况
        for (CheckinDeptCode dept : CheckinDeptCode.values()) {
            Long signedCount = countCompletedByDept(year, dept.getCode());
            
            BigDecimal completionRate = totalStudents > 0 
                ? BigDecimal.valueOf(signedCount)
                    .divide(BigDecimal.valueOf(totalStudents), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"))
                : BigDecimal.ZERO;
            
            deptStats.put(dept.getCode(), CheckinStatisticsVO.DeptStatistics.builder()
                    .deptCode(dept.getCode())
                    .deptName(dept.getName())
                    .signedCount(signedCount.intValue())
                    .totalCount(totalStudents.intValue())
                    .completionRate(completionRate)
                    .build());
        }

        // 统计完成报到的学生数（所有步骤完成）
        Long completedStudents = checkinProcessMapper.selectCount(
            new LambdaQueryWrapper<CheckinProcess>()
                .eq(CheckinProcess::getCheckinYear, year)
                .eq(CheckinProcess::getStatus, "COMPLETED")
                .eq(CheckinProcess::getDeleted, 0)
        );
        
        BigDecimal checkinRate = totalStudents > 0
            ? BigDecimal.valueOf(completedStudents)
                .divide(BigDecimal.valueOf(totalStudents), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
            : BigDecimal.ZERO;
        
        CheckinStatisticsVO statistics = CheckinStatisticsVO.builder()
                .year(year)
                .totalStudents(totalStudents.intValue())
                .checkedInStudents(completedStudents.intValue())
                .checkinRate(checkinRate)
                .deptStatistics(deptStats)
                .dailyTrend(buildDailyTrend(year))
                .build();

        log.info("报到统计查询成功，报到率：{}%", statistics.getCheckinRate());
        return statistics;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long initCheckinProcess(Long studentId, Integer checkinYear) {
        log.info("初始化报到流程，studentId：{}，year：{}", studentId, checkinYear);

        // 1. 检查是否已存在
        CheckinProcess existing = checkinProcessMapper.selectByStudentIdAndYear(studentId, checkinYear);
        if (existing != null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "报到流程已存在");
        }

        // 2. 创建报到流程
        CheckinProcess process = new CheckinProcess();
        process.setStudentId(studentId);
        process.setCheckinYear(checkinYear);
        process.setStatus("IN_PROGRESS");
        process.setTotalSteps(7);
        process.setCompletedSteps(0);
        process.setProgress(BigDecimal.ZERO);

        // 初始化所有步骤为PENDING
        process.setFinanceStatus(CheckinStepStatus.PENDING);
        process.setDormStatus(CheckinStepStatus.PENDING);
        process.setEducationStatus(CheckinStepStatus.PENDING);
        process.setLibraryStatus(CheckinStepStatus.PENDING);
        process.setCardStatus(CheckinStepStatus.PENDING);
        process.setPhotoStatus(CheckinStepStatus.PENDING);
        process.setCompletionStatus(CheckinStepStatus.PENDING);

        checkinProcessMapper.insert(process);

        log.info("报到流程初始化成功，processId：{}", process.getId());
        return process.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void skipStep(Long studentId, String deptCode, String reason) {
        log.info("跳过步骤，studentId：{}，deptCode：{}，reason：{}", studentId, deptCode, reason);

        // 1. 验证部门代码
        CheckinDeptCode.fromCode(deptCode);

        // 2. 查询报到流程
        Integer currentYear = LocalDateTime.now().getYear();
        CheckinProcess process = checkinProcessMapper.selectByStudentIdAndYear(studentId, currentYear);
        
        if (process == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "报到流程不存在");
        }

        // 3. 检查步骤状态
        if (isStepCompleted(process, deptCode)) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "已完成的步骤不能跳过");
        }

        // 4. 更新为SKIPPED状态
        updateStepStatus(process, deptCode, CheckinStepStatus.SKIPPED, LocalDateTime.now());
        
        // 更新已完成步骤数（跳过的步骤也算完成）
        int completedSteps = calculateCompletedSteps(process);
        process.setCompletedSteps(completedSteps);
        process.setProgress(calculateProgress(completedSteps, 7));
        
        checkinProcessMapper.updateById(process);

        log.info("步骤跳过成功");
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 检查步骤是否已完成
     */
    private boolean isStepCompleted(CheckinProcess process, String deptCode) {
        CheckinStepStatus status = getStepStatus(process, deptCode);
        return CheckinStepStatus.COMPLETED.equals(status);
    }

    /**
     * 检查前置步骤是否完成
     */
    private boolean isPreviousStepsCompleted(CheckinProcess process, CheckinDeptCode dept) {
        int order = dept.getOrder();
        if (order == 1) {
            return true; // 第一步没有前置步骤
        }

        // 检查所有前置步骤
        for (CheckinDeptCode prevDept : CheckinDeptCode.values()) {
            if (prevDept.getOrder() < order) {
                CheckinStepStatus status = getStepStatus(process, prevDept.getCode());
                if (!CheckinStepStatus.COMPLETED.equals(status) && !CheckinStepStatus.SKIPPED.equals(status)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * 获取步骤状态
     */
    private CheckinStepStatus getStepStatus(CheckinProcess process, String deptCode) {
        switch (deptCode) {
            case "FINANCE": return process.getFinanceStatus();
            case "DORM": return process.getDormStatus();
            case "EDUCATION": return process.getEducationStatus();
            case "LIBRARY": return process.getLibraryStatus();
            case "CARD": return process.getCardStatus();
            case "PHOTO": return process.getPhotoStatus();
            case "COMPLETION": return process.getCompletionStatus();
            default: throw new IllegalArgumentException("Invalid dept code: " + deptCode);
        }
    }

    /**
     * 更新步骤状态
     */
    private void updateStepStatus(CheckinProcess process, String deptCode, CheckinStepStatus status, LocalDateTime time) {
        switch (deptCode) {
            case "FINANCE":
                process.setFinanceStatus(status);
                process.setFinanceTime(time);
                break;
            case "DORM":
                process.setDormStatus(status);
                process.setDormTime(time);
                break;
            case "EDUCATION":
                process.setEducationStatus(status);
                process.setEducationTime(time);
                break;
            case "LIBRARY":
                process.setLibraryStatus(status);
                process.setLibraryTime(time);
                break;
            case "CARD":
                process.setCardStatus(status);
                process.setCardTime(time);
                break;
            case "PHOTO":
                process.setPhotoStatus(status);
                process.setPhotoTime(time);
                break;
            case "COMPLETION":
                process.setCompletionStatus(status);
                process.setCompletionTime(time);
                break;
            default:
                throw new IllegalArgumentException("Invalid dept code: " + deptCode);
        }
    }

    /**
     * 计算已完成步骤数
     */
    private int calculateCompletedSteps(CheckinProcess process) {
        int count = 0;
        if (isStepCompletedOrSkipped(process.getFinanceStatus())) count++;
        if (isStepCompletedOrSkipped(process.getDormStatus())) count++;
        if (isStepCompletedOrSkipped(process.getEducationStatus())) count++;
        if (isStepCompletedOrSkipped(process.getLibraryStatus())) count++;
        if (isStepCompletedOrSkipped(process.getCardStatus())) count++;
        if (isStepCompletedOrSkipped(process.getPhotoStatus())) count++;
        if (isStepCompletedOrSkipped(process.getCompletionStatus())) count++;
        return count;
    }

    /**
     * 判断步骤是否完成或跳过
     */
    private boolean isStepCompletedOrSkipped(CheckinStepStatus status) {
        return CheckinStepStatus.COMPLETED.equals(status) || CheckinStepStatus.SKIPPED.equals(status);
    }

    /**
     * 计算进度百分比
     */
    private BigDecimal calculateProgress(int completed, int total) {
        if (total == 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(completed)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }

    /**
     * 确定下一步
     */
    private String determineNextStep(CheckinProcess process) {
        if (!isStepCompletedOrSkipped(process.getFinanceStatus())) return "财务缴费";
        if (!isStepCompletedOrSkipped(process.getDormStatus())) return "宿舍分配";
        if (!isStepCompletedOrSkipped(process.getEducationStatus())) return "教务报到";
        if (!isStepCompletedOrSkipped(process.getLibraryStatus())) return "图书馆开通";
        if (!isStepCompletedOrSkipped(process.getCardStatus())) return "一卡通办理";
        if (!isStepCompletedOrSkipped(process.getPhotoStatus())) return "照片采集";
        if (!isStepCompletedOrSkipped(process.getCompletionStatus())) return "完成报到";
        return null;
    }

    /**
     * 构建步骤列表
     */
    private List<CheckinProcessVO.CheckinStepDetailVO> buildSteps(CheckinProcess process) {
        List<CheckinProcessVO.CheckinStepDetailVO> steps = new ArrayList<>();
        
        steps.add(buildStep("财务处", "FINANCE", 1, process.getFinanceStatus(), process.getFinanceTime()));
        steps.add(buildStep("宿管中心", "DORM", 2, process.getDormStatus(), process.getDormTime()));
        steps.add(buildStep("教务处", "EDUCATION", 3, process.getEducationStatus(), process.getEducationTime()));
        steps.add(buildStep("图书馆", "LIBRARY", 4, process.getLibraryStatus(), process.getLibraryTime()));
        steps.add(buildStep("一卡通中心", "CARD", 5, process.getCardStatus(), process.getCardTime()));
        steps.add(buildStep("照片采集点", "PHOTO", 6, process.getPhotoStatus(), process.getPhotoTime()));
        steps.add(buildStep("完成报到", "COMPLETION", 7, process.getCompletionStatus(), process.getCompletionTime()));

        return steps;
    }

    /**
     * 构建单个步骤
     */
    private CheckinProcessVO.CheckinStepDetailVO buildStep(String name, String code, Integer order, 
                                                            CheckinStepStatus status, LocalDateTime time) {
        return CheckinProcessVO.CheckinStepDetailVO.builder()
                .name(name)
                .code(code)
                .order(order)
                .status(status != null ? status.name() : CheckinStepStatus.PENDING.name())
                .time(time != null ? time.format(TIME_FORMATTER) : null)
                .operator(null) // 实际应查询签到记录
                .remark(null)
                .build();
    }

    /**
     * 构建每日报到趋势（查询真实数据）
     */
    private List<CheckinStatisticsVO.DailyCheckin> buildDailyTrend(Integer year) {
        List<CheckinStatisticsVO.DailyCheckin> trend = new ArrayList<>();
        
        // 获取该年度所有报到流程记录
        LambdaQueryWrapper<CheckinProcess> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckinProcess::getCheckinYear, year)
               .eq(CheckinProcess::getDeleted, 0)
               .orderByAsc(CheckinProcess::getCreateTime);
        List<CheckinProcess> processes = checkinProcessMapper.selectList(wrapper);
        
        if (processes.isEmpty()) {
            log.info("该年度{}暂无报到记录", year);
            return trend;
        }
        
        // 按日期分组统计
        Map<String, Long> dailyCount = processes.stream()
            .filter(p -> p.getCreateTime() != null)
            .collect(Collectors.groupingBy(
                p -> p.getCreateTime().toLocalDate().toString(),
                Collectors.counting()
            ));
        
        // 生成每日趋势数据（按日期排序）
        List<String> dates = new ArrayList<>(dailyCount.keySet());
        dates.sort(String::compareTo);
        
        int cumulativeCount = 0;
        for (String date : dates) {
            long count = dailyCount.getOrDefault(date, 0L);
            int countInt = Math.toIntExact(count);
            cumulativeCount = Math.addExact(cumulativeCount, countInt);

            trend.add(CheckinStatisticsVO.DailyCheckin.builder()
                    .date(date)
                    .count(countInt)
                    .cumulativeCount(cumulativeCount)
                    .build());
        }
        
        return trend;
    }
    
    /**
     * 统计某部门已完成签到的学生数
     */
    private Long countCompletedByDept(Integer year, String deptCode) {
        LambdaQueryWrapper<CheckinProcess> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckinProcess::getCheckinYear, year)
               .eq(CheckinProcess::getDeleted, 0);
        
        // 根据部门代码添加对应的状态条件
        switch (deptCode) {
            case "FINANCE":
                wrapper.in(CheckinProcess::getFinanceStatus, 
                    CheckinStepStatus.COMPLETED, CheckinStepStatus.SKIPPED);
                break;
            case "DORM":
                wrapper.in(CheckinProcess::getDormStatus, 
                    CheckinStepStatus.COMPLETED, CheckinStepStatus.SKIPPED);
                break;
            case "EDUCATION":
                wrapper.in(CheckinProcess::getEducationStatus, 
                    CheckinStepStatus.COMPLETED, CheckinStepStatus.SKIPPED);
                break;
            case "LIBRARY":
                wrapper.in(CheckinProcess::getLibraryStatus, 
                    CheckinStepStatus.COMPLETED, CheckinStepStatus.SKIPPED);
                break;
            case "CARD":
                wrapper.in(CheckinProcess::getCardStatus, 
                    CheckinStepStatus.COMPLETED, CheckinStepStatus.SKIPPED);
                break;
            case "PHOTO":
                wrapper.in(CheckinProcess::getPhotoStatus, 
                    CheckinStepStatus.COMPLETED, CheckinStepStatus.SKIPPED);
                break;
            case "COMPLETION":
                wrapper.in(CheckinProcess::getCompletionStatus, 
                    CheckinStepStatus.COMPLETED, CheckinStepStatus.SKIPPED);
                break;
            default:
                log.warn("未知的部门代码: {}", deptCode);
                return 0L;
        }
        
        return checkinProcessMapper.selectCount(wrapper);
    }
}
