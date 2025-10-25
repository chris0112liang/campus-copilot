package com.smartcampus.enrollment.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.enrollment.entity.GraduationCertificate;
import com.smartcampus.enrollment.entity.GraduationCheckout;
import com.smartcampus.enrollment.enums.CheckoutStatus;
import com.smartcampus.enrollment.enums.ClearanceStatus;
import com.smartcampus.enrollment.enums.DegreeType;
import com.smartcampus.enrollment.mapper.GraduationCertificateMapper;
import com.smartcampus.enrollment.mapper.GraduationCheckoutMapper;
import com.smartcampus.enrollment.service.GraduationCheckoutService;
import com.smartcampus.enrollment.integration.EducationSystemAdapter;
import com.smartcampus.enrollment.integration.FinanceSystemAdapter;
import com.smartcampus.enrollment.integration.LibrarySystemAdapter;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.entity.Major;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import com.smartcampus.edu.mapper.MajorMapper;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import com.smartcampus.enrollment.vo.ClearanceVO;
import com.smartcampus.enrollment.vo.GraduationCertificateVO;
import com.smartcampus.enrollment.vo.GraduationCheckoutVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 离校管理服务实现类
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GraduationCheckoutServiceImpl implements GraduationCheckoutService {

    private final GraduationCheckoutMapper graduationCheckoutMapper;
    private final GraduationCertificateMapper graduationCertificateMapper;
    
    // TDD新增：系统集成适配器（适配器模式）
    private final EducationSystemAdapter educationSystemAdapter;
    private final FinanceSystemAdapter financeSystemAdapter;
    private final LibrarySystemAdapter librarySystemAdapter;
    
    // 学生信息查询
    private final StudentProfileMapper studentProfileMapper;
    private final UserMapper userMapper;
    private final MajorMapper majorMapper;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyCheckout(Long studentId) {
        log.info("申请离校，studentId：{}", studentId);

        // 1. 检查是否已申请
        Integer currentYear = LocalDateTime.now().getYear();
        GraduationCheckout existing = graduationCheckoutMapper.selectByStudentIdAndYear(studentId, currentYear);
        if (existing != null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "已经申请过离校");
        }

        // 2. 检查毕业条件（通过教务系统适配器）
        EducationSystemAdapter.GraduationQualificationResult qualificationResult = 
                educationSystemAdapter.checkGraduationQualification(studentId);
        if (!qualificationResult.isQualified()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, 
                    "不满足毕业条件: " + qualificationResult.getReason());
        }

        // 3. 检查是否有欠费（通过财务系统适配器）
        FinanceSystemAdapter.DebtCheckResult debtResult = financeSystemAdapter.checkDebt(studentId);
        if (debtResult.isHasDebt()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, 
                    String.format("存在欠费%.2f元，请先缴清费用: %s", 
                            debtResult.getTotalDebt(), debtResult.getDebtDetails()));
        }

        // 4. 检查是否有欠书（通过图书馆系统适配器）
        LibrarySystemAdapter.BookDebtCheckResult bookDebtResult = librarySystemAdapter.checkBookDebt(studentId);
        if (bookDebtResult.isHasBookDebt()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, 
                    String.format("存在未归还图书%d本，请先归还: %s", 
                            bookDebtResult.getUnreturnedBooksCount(), bookDebtResult.getDetails()));
        }

        // 5. 查询真实学生信息（从数据库获取）
        StudentProfile studentProfile = studentProfileMapper.selectOne(
            new LambdaQueryWrapper<StudentProfile>()
                .eq(StudentProfile::getStudentId, studentId)
                .eq(StudentProfile::getDeleted, 0)
        );
        
        if (studentProfile == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "学生档案不存在");
        }
        
        // 查询用户基础信息
        User user = userMapper.selectById(studentId);
        String studentName = user != null ? user.getRealName() : "未知";
        
        // 6. 创建离校申请
        GraduationCheckout checkout = new GraduationCheckout();
        checkout.setStudentId(studentId);
        checkout.setStudentNo(studentProfile.getStudentNo());
        checkout.setStudentName(studentName);
        checkout.setMajorId(studentProfile.getMajorId());
        checkout.setGraduationYear(currentYear);
        checkout.setStatus(CheckoutStatus.IN_PROGRESS);
        checkout.setApplyTime(LocalDateTime.now());
        
        // 初始化5个部门清退状态
        checkout.setLibraryClearance(ClearanceStatus.PENDING);
        checkout.setFinanceClearance(ClearanceStatus.PENDING);
        checkout.setDormClearance(ClearanceStatus.PENDING);
        checkout.setEducationClearance(ClearanceStatus.PENDING);
        checkout.setStudentAffairsClearance(ClearanceStatus.PENDING);
        
        checkout.setCertificateIssued(false);
        checkout.setClearedDepts(0);
        checkout.setTotalDepts(5);
        checkout.setProgress(BigDecimal.ZERO);

        graduationCheckoutMapper.insert(checkout);

        log.info("离校申请创建成功，checkoutId：{}", checkout.getId());
        return checkout.getId();
    }

    @Override
    public List<ClearanceVO> getClearanceList(String deptCode, Integer status) {
        log.info("获取清退列表，deptCode：{}，status：{}", deptCode, status);

        // 1. 查询所有离校申请
        List<GraduationCheckout> checkoutList = graduationCheckoutMapper.selectList(null);
        
        // 2. 转换为清退VO列表
        List<ClearanceVO> list = new ArrayList<>();
        
        for (GraduationCheckout checkout : checkoutList) {
            // 根据部门代码和状态筛选
            if (deptCode != null) {
                ClearanceVO vo = buildClearanceVO(checkout, deptCode);
                if (vo != null) {
                    // 状态筛选
                    if (status == null || vo.getStatus().equals(getClearanceStatusName(status))) {
                        list.add(vo);
                    }
                }
            } else {
                // 如果不指定部门，返回所有部门的清退记录
                list.addAll(buildAllDeptClearances(checkout, status));
            }
        }

        log.info("查询到{}条清退记录", list.size());
        return list;
    }
    
    /**
     * 构建指定部门的清退VO
     */
    private ClearanceVO buildClearanceVO(GraduationCheckout checkout, String deptCode) {
        ClearanceStatus clearanceStatus = null;
        LocalDateTime clearanceTime = null;
        String reason = null;
        
        // 根据部门代码获取对应的清退状态
        switch (deptCode.toUpperCase()) {
            case "LIBRARY":
                clearanceStatus = checkout.getLibraryClearance();
                clearanceTime = checkout.getLibraryTime();
                reason = checkout.getLibraryReason();
                break;
            case "FINANCE":
                clearanceStatus = checkout.getFinanceClearance();
                clearanceTime = checkout.getFinanceTime();
                reason = checkout.getFinanceReason();
                break;
            case "DORM":
                clearanceStatus = checkout.getDormClearance();
                clearanceTime = checkout.getDormTime();
                reason = checkout.getDormReason();
                break;
            case "EDUCATION":
                clearanceStatus = checkout.getEducationClearance();
                clearanceTime = checkout.getEducationTime();
                reason = checkout.getEducationReason();
                break;
            case "STUDENT_AFFAIRS":
                clearanceStatus = checkout.getStudentAffairsClearance();
                clearanceTime = checkout.getStudentAffairsTime();
                reason = checkout.getStudentAffairsReason();
                break;
            default:
                return null;
        }
        
        return ClearanceVO.builder()
                .checkoutId(checkout.getId())
                .studentId(checkout.getStudentId())
                .studentNo(checkout.getStudentNo())
                .studentName(checkout.getStudentName())
                .majorName(null) // 需要关联专业表查询
                .graduationYear(checkout.getGraduationYear())
                .deptCode(deptCode)
                .deptName(getDeptName(deptCode))
                .status(clearanceStatus != null ? clearanceStatus.name() : "PENDING")
                .time(clearanceTime != null ? TIME_FORMATTER.format(clearanceTime) : null)
                .reason(reason)
                .build();
    }
    
    /**
     * 构建所有部门的清退记录
     */
    private List<ClearanceVO> buildAllDeptClearances(GraduationCheckout checkout, Integer statusFilter) {
        List<ClearanceVO> list = new ArrayList<>();
        String[] deptCodes = {"LIBRARY", "FINANCE", "DORM", "EDUCATION", "STUDENT_AFFAIRS"};
        
        for (String deptCode : deptCodes) {
            ClearanceVO vo = buildClearanceVO(checkout, deptCode);
            if (vo != null) {
                // 状态筛选
                if (statusFilter == null || vo.getStatus().equals(getClearanceStatusName(statusFilter))) {
                    list.add(vo);
                }
            }
        }
        
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmClearance(Long checkoutId, String deptCode, Boolean passed, String reason) {
        log.info("部门确认清退，checkoutId：{}，deptCode：{}，passed：{}", checkoutId, deptCode, passed);

        // 1. 查询离校申请
        GraduationCheckout checkout = graduationCheckoutMapper.selectById(checkoutId);
        if (checkout == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "离校申请不存在");
        }

        // 2. 检查是否已清退
        if (isDeptCleared(checkout, deptCode)) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "该部门已经清退过");
        }

        // 3. 更新清退状态
        LocalDateTime now = LocalDateTime.now();
        ClearanceStatus clearanceStatus = passed ? ClearanceStatus.CLEARED : ClearanceStatus.REJECTED;
        updateDeptClearance(checkout, deptCode, clearanceStatus, now, reason);

        // 4. 更新已清退部门数和进度
        int clearedDepts = calculateClearedDepts(checkout);
        checkout.setClearedDepts(clearedDepts);
        checkout.setProgress(calculateProgress(clearedDepts, 5));

        // 5. 检查是否所有部门都已清退
        if (clearedDepts == 5 && allDeptsPassed(checkout)) {
            checkout.setStatus(CheckoutStatus.COMPLETED);
            checkout.setCertificateIssued(true);
            checkout.setCertificateTime(now);
            
            // 自动发放毕业证
            issueGraduationCertificate(checkout);
            
            log.info("所有部门清退完成，自动发放毕业证");
        }

        graduationCheckoutMapper.updateById(checkout);

        log.info("部门清退确认成功，已清退：{}/5", clearedDepts);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GraduationCertificateVO issueCertificate(Long studentId) {
        log.info("发放毕业证，studentId：{}", studentId);

        // 1. 查询离校申请
        Integer currentYear = LocalDateTime.now().getYear();
        GraduationCheckout checkout = graduationCheckoutMapper.selectByStudentIdAndYear(studentId, currentYear);
        
        if (checkout == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "离校申请不存在");
        }

        // 2. 检查是否已发放
        if (Boolean.TRUE.equals(checkout.getCertificateIssued())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "已经发放过毕业证");
        }

        // 3. 检查是否所有部门都已清退
        if (checkout.getClearedDepts() < 5 || !allDeptsPassed(checkout)) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "所有部门清退通过后才能发放毕业证");
        }

        // 4. 发放毕业证
        GraduationCertificate certificate = issueGraduationCertificate(checkout);

        // 5. 更新离校申请状态
        checkout.setCertificateIssued(true);
        checkout.setCertificateTime(LocalDateTime.now());
        checkout.setStatus(CheckoutStatus.COMPLETED);
        graduationCheckoutMapper.updateById(checkout);

        // 6. 转换为VO返回
        GraduationCertificateVO vo = new GraduationCertificateVO();
        BeanUtils.copyProperties(certificate, vo);
        vo.setCertificateId(certificate.getId());

        log.info("毕业证发放成功，certificateNo：{}", certificate.getCertificateNo());
        return vo;
    }

    @Override
    public GraduationCertificateVO getCertificate(Long studentId) {
        log.info("查询毕业证，studentId：{}", studentId);

        // 查询毕业证
        GraduationCertificate certificate = graduationCertificateMapper.selectByStudentId(studentId);
        
        if (certificate == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "毕业证尚未发放");
        }

        // 转换为VO
        GraduationCertificateVO vo = new GraduationCertificateVO();
        BeanUtils.copyProperties(certificate, vo);
        vo.setCertificateId(certificate.getId());

        log.info("毕业证查询成功，certificateNo：{}", certificate.getCertificateNo());
        return vo;
    }

    @Override
    public GraduationCheckoutVO getCheckoutDetail(Long checkoutId) {
        log.info("查询离校申请详情，checkoutId：{}", checkoutId);

        // 1. 查询离校申请
        GraduationCheckout checkout = graduationCheckoutMapper.selectById(checkoutId);
        
        if (checkout == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "离校申请不存在");
        }

        // 2. 查询专业名称（从Major表）
        String majorName = "未知专业"; // 默认值
        if (checkout.getMajorId() != null) {
            Major major = majorMapper.selectById(checkout.getMajorId());
            if (major != null) {
                majorName = major.getMajorName();
            }
        }

        // 3. 构建VO
        GraduationCheckoutVO vo = GraduationCheckoutVO.builder()
                .checkoutId(checkout.getId())
                .studentId(checkout.getStudentId())
                .studentNo(checkout.getStudentNo())
                .studentName(checkout.getStudentName())
                .majorName(majorName) // 真实查询
                .graduationYear(checkout.getGraduationYear())
                .status(checkout.getStatus().name())
                .applyTime(checkout.getApplyTime())
                .totalDepts(5)
                .clearedDepts(checkout.getClearedDepts())
                .progress(checkout.getProgress())
                .certificateIssued(checkout.getCertificateIssued())
                .deptClearances(buildDeptClearances(checkout))
                .build();

        log.info("离校申请查询成功，已清退：{}/5", checkout.getClearedDepts());
        return vo;
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 检查部门是否已清退
     */
    private boolean isDeptCleared(GraduationCheckout checkout, String deptCode) {
        ClearanceStatus status = getDeptClearanceStatus(checkout, deptCode);
        return ClearanceStatus.CLEARED.equals(status) || ClearanceStatus.REJECTED.equals(status);
    }

    /**
     * 获取部门清退状态
     */
    private ClearanceStatus getDeptClearanceStatus(GraduationCheckout checkout, String deptCode) {
        switch (deptCode) {
            case "LIBRARY": return checkout.getLibraryClearance();
            case "FINANCE": return checkout.getFinanceClearance();
            case "DORM": return checkout.getDormClearance();
            case "EDUCATION": return checkout.getEducationClearance();
            case "STUDENT_AFFAIRS": return checkout.getStudentAffairsClearance();
            default: throw new IllegalArgumentException("Invalid dept code: " + deptCode);
        }
    }

    /**
     * 更新部门清退状态
     */
    private void updateDeptClearance(GraduationCheckout checkout, String deptCode, 
                                      ClearanceStatus status, LocalDateTime time, String reason) {
        switch (deptCode) {
            case "LIBRARY":
                checkout.setLibraryClearance(status);
                checkout.setLibraryTime(time);
                checkout.setLibraryReason(reason);
                break;
            case "FINANCE":
                checkout.setFinanceClearance(status);
                checkout.setFinanceTime(time);
                checkout.setFinanceReason(reason);
                break;
            case "DORM":
                checkout.setDormClearance(status);
                checkout.setDormTime(time);
                checkout.setDormReason(reason);
                break;
            case "EDUCATION":
                checkout.setEducationClearance(status);
                checkout.setEducationTime(time);
                checkout.setEducationReason(reason);
                break;
            case "STUDENT_AFFAIRS":
                checkout.setStudentAffairsClearance(status);
                checkout.setStudentAffairsTime(time);
                checkout.setStudentAffairsReason(reason);
                break;
            default:
                throw new IllegalArgumentException("Invalid dept code: " + deptCode);
        }
    }

    /**
     * 计算已清退部门数
     */
    private int calculateClearedDepts(GraduationCheckout checkout) {
        int count = 0;
        if (isClearedOrRejected(checkout.getLibraryClearance())) count++;
        if (isClearedOrRejected(checkout.getFinanceClearance())) count++;
        if (isClearedOrRejected(checkout.getDormClearance())) count++;
        if (isClearedOrRejected(checkout.getEducationClearance())) count++;
        if (isClearedOrRejected(checkout.getStudentAffairsClearance())) count++;
        return count;
    }

    /**
     * 判断是否已清退或拒绝
     */
    private boolean isClearedOrRejected(ClearanceStatus status) {
        return ClearanceStatus.CLEARED.equals(status) || ClearanceStatus.REJECTED.equals(status);
    }

    /**
     * 检查所有部门是否都通过
     */
    private boolean allDeptsPassed(GraduationCheckout checkout) {
        return ClearanceStatus.CLEARED.equals(checkout.getLibraryClearance()) &&
               ClearanceStatus.CLEARED.equals(checkout.getFinanceClearance()) &&
               ClearanceStatus.CLEARED.equals(checkout.getDormClearance()) &&
               ClearanceStatus.CLEARED.equals(checkout.getEducationClearance()) &&
               ClearanceStatus.CLEARED.equals(checkout.getStudentAffairsClearance());
    }

    /**
     * 发放毕业证
     */
    private GraduationCertificate issueGraduationCertificate(GraduationCheckout checkout) {
        GraduationCertificate certificate = new GraduationCertificate();
        certificate.setCheckoutId(checkout.getId());
        certificate.setStudentId(checkout.getStudentId());
        certificate.setStudentNo(checkout.getStudentNo());
        certificate.setStudentName(checkout.getStudentName());
        
        // 生成毕业证编号
        String certificateNo = generateCertificateNo(checkout.getGraduationYear(), checkout.getStudentId());
        certificate.setCertificateNo(certificateNo);
        
        // 查询专业名称（真实查询）
        String majorName = "未知专业"; // 默认值
        if (checkout.getMajorId() != null) {
            Major major = majorMapper.selectById(checkout.getMajorId());
            if (major != null) {
                majorName = major.getMajorName();
            }
        }
        
        certificate.setDegreeType(DegreeType.BACHELOR);
        certificate.setMajorName(majorName); // 真实查询
        certificate.setGraduationYear(checkout.getGraduationYear());
        certificate.setIssueDate(LocalDate.now());
        
        // 生成电子证书
        certificate.setCertificateUrl("/certificate/" + certificateNo + ".pdf");
        certificate.setQrCodeUrl("/qrcode/" + certificateNo + ".png");
        certificate.setVerificationCode(generateVerificationCode(certificateNo));

        graduationCertificateMapper.insert(certificate);
        
        return certificate;
    }

    /**
     * 生成毕业证编号
     * <p>
     * 格式：学校代码(4位) + 毕业年份(4位) + 学生ID(8位)
     * 示例：10001202410000001
     * </p>
     */
    private String generateCertificateNo(Integer year, Long studentId) {
        // 学校代码（可从配置文件读取，这里使用默认值10001）
        String schoolCode = "10001";
        
        // 格式化：学校代码(4位) + 年份(4位) + 学生ID(8位，不足补0)
        return String.format("%s%04d%08d", schoolCode, year, studentId);
    }

    /**
     * 生成验证码
     * <p>
     * 使用证书编号的MD5哈希值的前6位作为验证码
     * </p>
     */
    private String generateVerificationCode(String certificateNo) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(certificateNo.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            
            // 转换为16进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            // 取前6位，转大写
            return hexString.substring(0, 6).toUpperCase();
        } catch (Exception e) {
            log.error("生成验证码失败", e);
            // 降级方案：取证书编号后6位
            return certificateNo.substring(Math.max(0, certificateNo.length() - 6));
        }
    }

    /**
     * 计算进度百分比
     */
    private BigDecimal calculateProgress(int cleared, int total) {
        if (total == 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(cleared)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }

    /**
     * 构建部门清退列表
     */
    private List<GraduationCheckoutVO.DeptClearanceVO> buildDeptClearances(GraduationCheckout checkout) {
        List<GraduationCheckoutVO.DeptClearanceVO> list = new ArrayList<>();
        
        list.add(buildDeptClearance("LIBRARY", "图书馆", checkout.getLibraryClearance(), 
                checkout.getLibraryTime(), checkout.getLibraryReason()));
        list.add(buildDeptClearance("FINANCE", "财务处", checkout.getFinanceClearance(), 
                checkout.getFinanceTime(), checkout.getFinanceReason()));
        list.add(buildDeptClearance("DORM", "宿管中心", checkout.getDormClearance(), 
                checkout.getDormTime(), checkout.getDormReason()));
        list.add(buildDeptClearance("EDUCATION", "教务处", checkout.getEducationClearance(), 
                checkout.getEducationTime(), checkout.getEducationReason()));
        list.add(buildDeptClearance("STUDENT_AFFAIRS", "学生处", checkout.getStudentAffairsClearance(), 
                checkout.getStudentAffairsTime(), checkout.getStudentAffairsReason()));

        return list;
    }

    /**
     * 构建单个部门清退
     */
    private GraduationCheckoutVO.DeptClearanceVO buildDeptClearance(String deptCode, String deptName, 
                                                                     ClearanceStatus status, 
                                                                     LocalDateTime time, String reason) {
        return GraduationCheckoutVO.DeptClearanceVO.builder()
                .deptCode(deptCode)
                .deptName(deptName)
                .status(status != null ? status.name() : ClearanceStatus.PENDING.name())
                .time(time != null ? time.format(TIME_FORMATTER) : null)
                .reason(reason)
                .build();
    }

    /**
     * 获取部门名称
     */
    private String getDeptName(String deptCode) {
        switch (deptCode) {
            case "LIBRARY": return "图书馆";
            case "FINANCE": return "财务处";
            case "DORM": return "宿管中心";
            case "EDUCATION": return "教务处";
            case "STUDENT_AFFAIRS": return "学生处";
            default: return deptCode;
        }
    }

    /**
     * 获取清退状态名称
     */
    private String getClearanceStatusName(Integer status) {
        if (status == 0) return "PENDING";
        if (status == 1) return "CLEARED";
        if (status == 2) return "REJECTED";
        return "UNKNOWN";
    }
}
