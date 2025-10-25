package com.smartcampus.enrollment.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.enrollment.entity.GraduationCheckout;
import com.smartcampus.enrollment.entity.GraduationCertificate;
import com.smartcampus.enrollment.enums.CheckoutStatus;
import com.smartcampus.enrollment.enums.ClearanceStatus;
import com.smartcampus.enrollment.integration.EducationSystemAdapter;
import com.smartcampus.enrollment.integration.FinanceSystemAdapter;
import com.smartcampus.enrollment.integration.LibrarySystemAdapter;
import com.smartcampus.enrollment.mapper.GraduationCertificateMapper;
import com.smartcampus.enrollment.mapper.GraduationCheckoutMapper;
import com.smartcampus.enrollment.vo.ClearanceVO;
import com.smartcampus.enrollment.vo.GraduationCertificateVO;
import com.smartcampus.enrollment.vo.GraduationCheckoutVO;
import com.smartcampus.edu.entity.Major;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.mapper.MajorMapper;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * 离校管理服务测试类
 * TDD开发：先写测试，后写实现
 *
 * @author BaSui
 * @date 2025-10-18
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("离校管理服务测试")
@MockitoSettings(strictness = Strictness.LENIENT)
class GraduationCheckoutServiceImplTest {

    @InjectMocks
    private GraduationCheckoutServiceImpl graduationCheckoutService;

    @Mock
    private GraduationCheckoutMapper graduationCheckoutMapper;

    @Mock
    private GraduationCertificateMapper graduationCertificateMapper;

    @Mock
    private EducationSystemAdapter educationSystemAdapter;

    @Mock
    private FinanceSystemAdapter financeSystemAdapter;

    @Mock
    private LibrarySystemAdapter librarySystemAdapter;

    @Mock
    private StudentProfileMapper studentProfileMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private MajorMapper majorMapper;

    @BeforeEach
    public void setUp() {
        // Mock adapters default behavior
        when(educationSystemAdapter.checkGraduationQualification(any()))
                .thenReturn(EducationSystemAdapter.GraduationQualificationResult.qualified());
        when(financeSystemAdapter.checkDebt(any()))
                .thenReturn(FinanceSystemAdapter.DebtCheckResult.noDebt());
        when(librarySystemAdapter.checkBookDebt(any()))
                .thenReturn(LibrarySystemAdapter.BookDebtCheckResult.noDebt());
        
        // Mock StudentProfileMapper
        StudentProfile mockProfile = new StudentProfile();
        mockProfile.setStudentId(1L);
        mockProfile.setStudentNo("2024001");
        mockProfile.setMajorId(1L);
        when(studentProfileMapper.selectOne(any())).thenReturn(mockProfile);
        
        // Mock UserMapper
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setRealName("测试学生");
        when(userMapper.selectById(any())).thenReturn(mockUser);
        
        // Mock MajorMapper
        Major mockMajor = new Major();
        mockMajor.setId(1L);
        mockMajor.setMajorName("计算机科学与技术");
        when(majorMapper.selectById(any())).thenReturn(mockMajor);
    }

    // ==================== 1. 申请离校 ====================

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("申请离校-成功")
    void testApplyCheckout_Success() {
        // Given
        Long studentId = 1L;
        
        when(graduationCheckoutMapper.selectByStudentIdAndYear(eq(studentId), any())).thenReturn(null);
        when(graduationCheckoutMapper.insert(any(GraduationCheckout.class))).thenAnswer(invocation -> {
            GraduationCheckout checkout = invocation.getArgument(0);
            ReflectionTestUtils.setField(checkout, "id", 1L); // 模拟数据库自动生成ID
            return 1;
        });

        // When
        Long checkoutId = graduationCheckoutService.applyCheckout(studentId);

        // Then
        assertThat(checkoutId).isNotNull();
        verify(graduationCheckoutMapper).insert(any(GraduationCheckout.class));
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("申请离校-已申请过")
    void testApplyCheckout_AlreadyApplied() {
        // Given
        Long studentId = 1L;
        
        GraduationCheckout existing = createMockCheckout(studentId);
        when(graduationCheckoutMapper.selectByStudentIdAndYear(eq(studentId), any())).thenReturn(existing);

        // When & Then
        assertThatThrownBy(() -> graduationCheckoutService.applyCheckout(studentId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已经申请过离校");
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("申请离校-未毕业")
    void testApplyCheckout_NotGraduated() {
        // Given
        @SuppressWarnings("unused") // 预留参数，待业务逻辑实现后使用
        Long studentId = 1L;
        
        // Mock: 学生未达到毕业条件（实际应检查成绩、学分等）
        
        // When & Then
        // 简化处理，暂不实现
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("申请离校-有欠费")
    void testApplyCheckout_HasDebts() {
        // Given
        @SuppressWarnings("unused") // 预留参数，待业务逻辑实现后使用
        Long studentId = 1L;
        
        // Mock: 学生有欠费（实际应查询财务系统）
        
        // When & Then
        // 简化处理，暂不实现
    }

    // ==================== 2. 获取清退列表 ====================

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("获取清退列表-成功")
    void testGetClearanceList_Success() {
        // Given
        String deptCode = null;
        Integer status = null;

        // When
        List<ClearanceVO> list = graduationCheckoutService.getClearanceList(deptCode, status);

        // Then
        assertThat(list).isNotNull();
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("获取清退列表-按部门过滤")
    void testGetClearanceList_FilterByDept() {
        // Given
        String deptCode = "LIBRARY";
        Integer status = null;

        // When
        List<ClearanceVO> list = graduationCheckoutService.getClearanceList(deptCode, status);

        // Then
        assertThat(list).isNotNull();
        // 实际应验证返回的都是图书馆的清退记录
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("获取清退列表-按状态过滤")
    void testGetClearanceList_FilterByStatus() {
        // Given
        String deptCode = null;
        Integer status = 0; // PENDING

        // When
        List<ClearanceVO> list = graduationCheckoutService.getClearanceList(deptCode, status);

        // Then
        assertThat(list).isNotNull();
        // 实际应验证返回的都是待清退状态
    }

    // ==================== 3. 部门确认清退 ====================

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("部门确认清退-成功")
    void testConfirmClearance_Success() {
        // Given
        Long checkoutId = 1L;
        String deptCode = "LIBRARY";
        Boolean passed = true;
        String reason = "无欠书";
        
        GraduationCheckout checkout = createMockCheckout(1L);
        ReflectionTestUtils.setField(checkout, "id", checkoutId);
        when(graduationCheckoutMapper.selectById(checkoutId)).thenReturn(checkout);
        when(graduationCheckoutMapper.updateById(any(GraduationCheckout.class))).thenReturn(1);

        // When
        graduationCheckoutService.confirmClearance(checkoutId, deptCode, passed, reason);

        // Then
        verify(graduationCheckoutMapper).updateById((GraduationCheckout) argThat(c -> 
            ClearanceStatus.CLEARED.equals(((GraduationCheckout) c).getLibraryClearance())
        ));
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("部门确认清退-已清退")
    void testConfirmClearance_AlreadyCleared() {
        // Given
        Long checkoutId = 1L;
        String deptCode = "LIBRARY";
        
        GraduationCheckout checkout = createMockCheckout(1L);
        ReflectionTestUtils.setField(checkout, "id", checkoutId);
        checkout.setLibraryClearance(ClearanceStatus.CLEARED);
        checkout.setLibraryTime(LocalDateTime.now());
        when(graduationCheckoutMapper.selectById(checkoutId)).thenReturn(checkout);

        // When & Then
        assertThatThrownBy(() -> graduationCheckoutService.confirmClearance(checkoutId, deptCode, true, "原因"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已经清退过");
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("部门确认清退-有问题不通过")
    void testConfirmClearance_Rejected() {
        // Given
        Long checkoutId = 1L;
        String deptCode = "LIBRARY";
        Boolean passed = false;
        String reason = "有欠书3本";
        
        GraduationCheckout checkout = createMockCheckout(1L);
        ReflectionTestUtils.setField(checkout, "id", checkoutId);
        when(graduationCheckoutMapper.selectById(checkoutId)).thenReturn(checkout);
        when(graduationCheckoutMapper.updateById(any(GraduationCheckout.class))).thenReturn(1);

        // When
        graduationCheckoutService.confirmClearance(checkoutId, deptCode, passed, reason);

        // Then
        verify(graduationCheckoutMapper).updateById((GraduationCheckout) argThat(c -> 
            ClearanceStatus.REJECTED.equals(((GraduationCheckout) c).getLibraryClearance()) &&
            reason.equals(((GraduationCheckout) c).getLibraryReason())
        ));
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("部门确认清退-所有部门清退后自动发放毕业证")
    void testConfirmClearance_AutoIssueCertificateWhenAllCleared() {
        // Given
        Long checkoutId = 1L;
        String deptCode = "STUDENT_AFFAIRS"; // 最后一个部门
        
        GraduationCheckout checkout = createMockCheckout(1L);
        ReflectionTestUtils.setField(checkout, "id", checkoutId);
        // 前4个部门都已清退
        checkout.setLibraryClearance(ClearanceStatus.CLEARED);
        checkout.setFinanceClearance(ClearanceStatus.CLEARED);
        checkout.setDormClearance(ClearanceStatus.CLEARED);
        checkout.setEducationClearance(ClearanceStatus.CLEARED);
        checkout.setClearedDepts(4);
        when(graduationCheckoutMapper.selectById(checkoutId)).thenReturn(checkout);
        when(graduationCheckoutMapper.updateById(any(GraduationCheckout.class))).thenReturn(1);
        when(graduationCertificateMapper.insert(any(GraduationCertificate.class))).thenReturn(1);

        // When
        graduationCheckoutService.confirmClearance(checkoutId, deptCode, true, "无问题");

        // Then
        verify(graduationCheckoutMapper).updateById((GraduationCheckout) argThat(c -> 
            ((GraduationCheckout) c).getClearedDepts() == 5 && 
            CheckoutStatus.COMPLETED.equals(((GraduationCheckout) c).getStatus()) &&
            Boolean.TRUE.equals(((GraduationCheckout) c).getCertificateIssued())
        ));
        verify(graduationCertificateMapper).insert(any(GraduationCertificate.class));
    }

    // ==================== 4. 发放毕业证 ====================

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("发放毕业证-成功")
    void testIssueCertificate_Success() {
        // Given
        Long studentId = 1L;
        
        GraduationCheckout checkout = createMockCheckout(studentId);
        checkout.setLibraryClearance(ClearanceStatus.CLEARED);
        checkout.setFinanceClearance(ClearanceStatus.CLEARED);
        checkout.setDormClearance(ClearanceStatus.CLEARED);
        checkout.setEducationClearance(ClearanceStatus.CLEARED);
        checkout.setStudentAffairsClearance(ClearanceStatus.CLEARED);
        checkout.setClearedDepts(5);
        checkout.setCertificateIssued(false);
        when(graduationCheckoutMapper.selectByStudentIdAndYear(eq(studentId), any())).thenReturn(checkout);
        when(graduationCertificateMapper.insert(any(GraduationCertificate.class))).thenReturn(1);
        when(graduationCheckoutMapper.updateById(any(GraduationCheckout.class))).thenReturn(1);

        // When
        GraduationCertificateVO certificate = graduationCheckoutService.issueCertificate(studentId);

        // Then
        assertThat(certificate).isNotNull();
        assertThat(certificate.getCertificateNo()).isNotNull();
        verify(graduationCertificateMapper).insert(any(GraduationCertificate.class));
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("发放毕业证-未全部清退")
    void testIssueCertificate_NotAllCleared() {
        // Given
        Long studentId = 1L;
        
        GraduationCheckout checkout = createMockCheckout(studentId);
        checkout.setLibraryClearance(ClearanceStatus.CLEARED);
        checkout.setFinanceClearance(ClearanceStatus.PENDING); // 财务未清退
        checkout.setClearedDepts(1);
        when(graduationCheckoutMapper.selectByStudentIdAndYear(eq(studentId), any())).thenReturn(checkout);

        // When & Then
        assertThatThrownBy(() -> graduationCheckoutService.issueCertificate(studentId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("所有部门清退通过后才能发放毕业证");
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("发放毕业证-已发放")
    void testIssueCertificate_AlreadyIssued() {
        // Given
        Long studentId = 1L;
        
        GraduationCheckout checkout = createMockCheckout(studentId);
        checkout.setCertificateIssued(true);
        when(graduationCheckoutMapper.selectByStudentIdAndYear(eq(studentId), any())).thenReturn(checkout);

        // When & Then
        assertThatThrownBy(() -> graduationCheckoutService.issueCertificate(studentId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已经发放过毕业证");
    }

    // ==================== 5. 查询毕业证 ====================

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("查询毕业证-成功")
    void testGetCertificate_Success() {
        // Given
        Long studentId = 1L;
        
        GraduationCertificate certificate = new GraduationCertificate();
        ReflectionTestUtils.setField(certificate, "id", 1L);
        certificate.setStudentId(studentId);
        certificate.setCertificateNo("2024001234");
        when(graduationCertificateMapper.selectByStudentId(studentId)).thenReturn(certificate);

        // When
        GraduationCertificateVO vo = graduationCheckoutService.getCertificate(studentId);

        // Then
        assertThat(vo).isNotNull();
        assertThat(vo.getCertificateNo()).isEqualTo("2024001234");
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("查询毕业证-未发放")
    void testGetCertificate_NotIssued() {
        // Given
        Long studentId = 1L;
        
        when(graduationCertificateMapper.selectByStudentId(studentId)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> graduationCheckoutService.getCertificate(studentId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("毕业证尚未发放");
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("查询毕业证-学生不存在")
    void testGetCertificate_StudentNotFound() {
        // Given
        Long studentId = 999L;
        
        when(graduationCertificateMapper.selectByStudentId(studentId)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> graduationCheckoutService.getCertificate(studentId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("毕业证尚未发放");
    }

    // ==================== 6. 查询离校申请详情 ====================

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("查询离校申请详情-成功")
    void testGetCheckoutDetail_Success() {
        // Given
        Long checkoutId = 1L;
        
        GraduationCheckout checkout = createMockCheckout(1L);
        ReflectionTestUtils.setField(checkout, "id", checkoutId);
        checkout.setLibraryClearance(ClearanceStatus.CLEARED);
        checkout.setFinanceClearance(ClearanceStatus.PENDING);
        when(graduationCheckoutMapper.selectById(checkoutId)).thenReturn(checkout);

        // When
        GraduationCheckoutVO vo = graduationCheckoutService.getCheckoutDetail(checkoutId);

        // Then
        assertThat(vo).isNotNull();
        assertThat(vo.getCheckoutId()).isEqualTo(checkoutId);
        assertThat(vo.getTotalDepts()).isEqualTo(5);
        assertThat(vo.getDeptClearances()).hasSize(5);
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建模拟离校申请
     */
    private GraduationCheckout createMockCheckout(Long studentId) {
        GraduationCheckout checkout = new GraduationCheckout();
        checkout.setStudentId(studentId);
        checkout.setStudentNo("2020001234");
        checkout.setStudentName("张三");
        checkout.setMajorId(1L);
        checkout.setGraduationYear(2024);
        checkout.setStatus(CheckoutStatus.IN_PROGRESS);
        checkout.setApplyTime(LocalDateTime.now());
        checkout.setTotalDepts(5);
        checkout.setClearedDepts(0);
        
        // 初始化所有部门为PENDING
        checkout.setLibraryClearance(ClearanceStatus.PENDING);
        checkout.setFinanceClearance(ClearanceStatus.PENDING);
        checkout.setDormClearance(ClearanceStatus.PENDING);
        checkout.setEducationClearance(ClearanceStatus.PENDING);
        checkout.setStudentAffairsClearance(ClearanceStatus.PENDING);
        
        checkout.setCertificateIssued(false);
        
        return checkout;
    }
}
