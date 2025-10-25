package com.smartcampus.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.finance.dto.GenerateBillDTO;
import com.smartcampus.finance.entity.StudentFee;
import com.smartcampus.finance.entity.TuitionStandard;
import com.smartcampus.finance.mapper.StudentFeeMapper;
import com.smartcampus.finance.mapper.TuitionStandardMapper;
import com.smartcampus.finance.service.StudentFeeService;
import com.smartcampus.finance.service.RemindNotificationService;
import com.smartcampus.finance.vo.StudentFeeVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 学生缴费账单服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Service
@RequiredArgsConstructor
public class StudentFeeServiceImpl implements StudentFeeService {

    private final StudentFeeMapper studentFeeMapper;
    private final TuitionStandardMapper tuitionStandardMapper;
    private final RemindNotificationService remindNotificationService;
    private final UserService userService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer generateBills(GenerateBillDTO dto) {
        // 查询符合条件的学费标准
        LambdaQueryWrapper<TuitionStandard> standardQuery = new LambdaQueryWrapper<>();
        standardQuery.eq(TuitionStandard::getAcademicYear, dto.getAcademicYear())
                .eq(TuitionStandard::getSemester, dto.getSemester())
                .eq(TuitionStandard::getStatus, 1);

        if (dto.getGradeList() != null && !dto.getGradeList().isEmpty()) {
            standardQuery.in(TuitionStandard::getGrade, dto.getGradeList());
        }

        if (dto.getMajorIdList() != null && !dto.getMajorIdList().isEmpty()) {
            standardQuery.in(TuitionStandard::getMajorId, dto.getMajorIdList());
        }

        List<TuitionStandard> standards = tuitionStandardMapper.selectList(standardQuery);
        if (standards.isEmpty()) {
            throw new BusinessException("未找到符合条件的学费标准");
        }

        int generatedCount = 0;
        for (TuitionStandard standard : standards) {
            List<User> students = userService.getUsersByMajorAndGrade(standard.getMajorId(), standard.getGrade());
            for (User student : students) {
                // 检查是否已为该学生生成账单
                LambdaQueryWrapper<StudentFee> feeQuery = new LambdaQueryWrapper<>();
                feeQuery.eq(StudentFee::getStudentId, student.getId())
                        .eq(StudentFee::getAcademicYear, dto.getAcademicYear())
                        .eq(StudentFee::getSemester, dto.getSemester());
                if (studentFeeMapper.selectCount(feeQuery) > 0) {
                    continue;
                }

                StudentFee fee = new StudentFee();
                fee.setBillNo(generateBillNo());
                fee.setStudentId(student.getId());
                fee.setStudentNo(student.getStudentNo());
                fee.setStudentName(student.getRealName());
                fee.setMajorName(standard.getMajorName());
                fee.setGrade(standard.getGrade());
                fee.setAcademicYear(dto.getAcademicYear());
                fee.setSemester(dto.getSemester());
                fee.setStandardId(standard.getId());
                fee.setTuitionFee(standard.getTuitionFee());
                fee.setAccommodationFee(standard.getAccommodationFee());
                fee.setBookFee(standard.getBookFee());
                fee.setInsuranceFee(standard.getInsuranceFee());
                fee.setOtherFee(standard.getOtherFee());
                fee.setScholarshipDeduction(BigDecimal.ZERO);
                fee.setGrantDeduction(BigDecimal.ZERO);
                fee.setTotalAmount(standard.getTotalFee());
                fee.setPaidAmount(BigDecimal.ZERO);
                fee.setUnpaidAmount(standard.getTotalFee());
                fee.setPaymentStatus(0); // 未缴费
                fee.setDueDate(dto.getDueDate());
                fee.setRemindCount(0);

                studentFeeMapper.insert(fee);
                generatedCount++;
            }
        }

        return generatedCount;
    }

    @Override
    public StudentFeeVO getById(Long id) {
        StudentFee fee = studentFeeMapper.selectById(id);
        if (fee == null) {
            throw new BusinessException("账单不存在");
        }

        return convertToVO(fee);
    }

    @Override
    public Page<StudentFeeVO> page(Integer current, Integer size, String studentName, String studentNo,
                                   Integer grade, String academicYear, Integer semester, Integer paymentStatus) {
        Page<StudentFee> page = new Page<>(current, size);

        LambdaQueryWrapper<StudentFee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(studentName), StudentFee::getStudentName, studentName)
                .eq(StringUtils.hasText(studentNo), StudentFee::getStudentNo, studentNo)
                .eq(grade != null, StudentFee::getGrade, grade)
                .eq(StringUtils.hasText(academicYear), StudentFee::getAcademicYear, academicYear)
                .eq(semester != null, StudentFee::getSemester, semester)
                .eq(paymentStatus != null, StudentFee::getPaymentStatus, paymentStatus)
                .orderByDesc(StudentFee::getCreateTime);

        Page<StudentFee> resultPage = studentFeeMapper.selectPage(page, queryWrapper);

        // 转换为VO
        Page<StudentFeeVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        List<StudentFeeVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public List<StudentFeeVO> listByStudentId(Long studentId) {
        LambdaQueryWrapper<StudentFee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StudentFee::getStudentId, studentId)
                .orderByDesc(StudentFee::getAcademicYear)
                .orderByDesc(StudentFee::getSemester);

        List<StudentFee> list = studentFeeMapper.selectList(queryWrapper);
        return list.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    @Override
    public List<StudentFeeVO> listByConditions(Long studentId, String academicYear, Integer paymentStatus) {
        LambdaQueryWrapper<StudentFee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StudentFee::getStudentId, studentId);

        if (academicYear != null && !academicYear.trim().isEmpty()) {
            queryWrapper.eq(StudentFee::getAcademicYear, academicYear);
        }

        if (paymentStatus != null) {
            queryWrapper.eq(StudentFee::getPaymentStatus, paymentStatus);
        }

        queryWrapper.orderByDesc(StudentFee::getAcademicYear)
                .orderByDesc(StudentFee::getSemester);

        List<StudentFee> list = studentFeeMapper.selectList(queryWrapper);
        return list.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }


    @Override
    public Page<StudentFeeVO> pageUnpaid(Integer current, Integer size) {
        Page<StudentFee> page = new Page<>(current, size);

        LambdaQueryWrapper<StudentFee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(StudentFee::getPaymentStatus, Arrays.asList(0, 1)) // 未缴费或部分缴费
                .orderByAsc(StudentFee::getDueDate)
                .orderByDesc(StudentFee::getUnpaidAmount);

        Page<StudentFee> resultPage = studentFeeMapper.selectPage(page, queryWrapper);

        // 转换为VO
        Page<StudentFeeVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        List<StudentFeeVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remind(Long feeId) {
        StudentFee fee = studentFeeMapper.selectById(feeId);
        if (fee == null) {
            throw new BusinessException("账单不存在");
        }

        if (fee.getPaymentStatus() == 2) {
            throw new BusinessException("该账单已缴清，无需催缴");
        }

        // 更新催缴信息
        LocalDateTime now = LocalDateTime.now();
        if (fee.getFirstRemindTime() == null) {
            fee.setFirstRemindTime(now);
        }
        fee.setLastRemindTime(now);
        fee.setRemindCount(fee.getRemindCount() + 1);

        studentFeeMapper.updateById(fee);

        // 发送催缴通知（站内信）
        remindNotificationService.sendRemindNotification(fee);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remindBatch(List<Long> feeIds) {
        if (feeIds == null || feeIds.isEmpty()) {
            throw new BusinessException("催缴账单ID列表不能为空");
        }

        for (Long feeId : feeIds) {
            remind(feeId);
        }
    }

    @Override
    public Map<String, Object> statistics(String academicYear, Integer semester) {
        LambdaQueryWrapper<StudentFee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StringUtils.hasText(academicYear), StudentFee::getAcademicYear, academicYear)
                .eq(semester != null, StudentFee::getSemester, semester);

        List<StudentFee> fees = studentFeeMapper.selectList(queryWrapper);

        Map<String, Object> result = new HashMap<>();

        // 总账单数
        result.put("totalCount", fees.size());

        // 已缴清数量
        long paidCount = fees.stream()
                .filter(fee -> fee.getPaymentStatus() == 2)
                .count();
        result.put("paidCount", paidCount);

        // 部分缴费数量
        long partialPaidCount = fees.stream()
                .filter(fee -> fee.getPaymentStatus() == 1)
                .count();
        result.put("partialPaidCount", partialPaidCount);

        // 未缴费数量
        long unpaidCount = fees.stream()
                .filter(fee -> fee.getPaymentStatus() == 0)
                .count();
        result.put("unpaidCount", unpaidCount);

        // 应收总额
        BigDecimal totalAmount = fees.stream()
                .map(StudentFee::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("totalAmount", totalAmount);

        // 已收总额
        BigDecimal paidAmount = fees.stream()
                .map(StudentFee::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("paidAmount", paidAmount);

        // 欠费总额
        BigDecimal unpaidAmount = fees.stream()
                .map(StudentFee::getUnpaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("unpaidAmount", unpaidAmount);

        // 缴费率
        double paymentRate = fees.isEmpty() ? 0.0 : (double) paidCount / fees.size() * 100;
        result.put("paymentRate", String.format("%.2f%%", paymentRate));

        return result;
    }

    /**
     * 生成账单编号
     * 格式: BILL + 年月日 + 6位序号
     *
     * @return 账单编号
     */
    private String generateBillNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "BILL" + dateStr;

        // 查询当天已生成的账单数量
        LambdaQueryWrapper<StudentFee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.likeRight(StudentFee::getBillNo, prefix);
        long count = studentFeeMapper.selectCount(queryWrapper);

        // 生成序号（6位）
        String sequence = String.format("%06d", count + 1);

        return prefix + sequence;
    }

    /**
     * 实体转换为VO
     *
     * @param fee 账单实体
     * @return 账单VO
     */
    private StudentFeeVO convertToVO(StudentFee fee) {
        StudentFeeVO vo = new StudentFeeVO();
        BeanUtils.copyProperties(fee, vo);

        // 设置状态名称
        vo.setPaymentStatusName(getPaymentStatusName(fee.getPaymentStatus()));

        return vo;
    }

    /**
     * 获取缴费状态名称
     *
     * @param status 状态码
     * @return 状态名称
     */
    private String getPaymentStatusName(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case 0 -> "未缴费";
            case 1 -> "部分缴费";
            case 2 -> "已缴清";
            default -> "未知";
        };
    }
}
