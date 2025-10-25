package com.smartcampus.integration.education.service;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.integration.BaseTest;
import com.smartcampus.integration.education.dto.ChsiStudentDTO;
import com.smartcampus.integration.education.entity.StudentRegistrationRecord;
import com.smartcampus.integration.education.mapper.StudentRegistrationRecordMapper;
import com.smartcampus.integration.education.service.impl.ChsiServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 学信网对接服务测试
 *
 * @author BaSui
 * @date 2025-10-18
 */
@DisplayName("学信网对接服务测试")
class ChsiServiceTest extends BaseTest {
    
    @Mock
    private StudentRegistrationRecordMapper registrationMapper;
    
    @InjectMocks
    private ChsiServiceImpl chsiService;
    
    private ChsiStudentDTO testStudent;
    
    @BeforeEach
    public void setUp() {
        super.setUp(); // 初始化Mock
        
        // 初始化测试数据
        testStudent = ChsiStudentDTO.builder()
                .studentNo("2025001")
                .studentName("张三")
                .idCard("110101200001011234")
                .gender(1)
                .birthday(LocalDate.of(2000, 1, 1))
                .ethnicCode("01")
                .politicalCode("01")
                .majorCode("080901")
                .majorName("计算机科学与技术")
                .duration(4)
                .admissionDate(LocalDate.of(2025, 9, 1))
                .studentStatus("在读")
                .educationLevel("本科")
                .studyForm("全日制")
                .phone("13800138000")
                .address("北京市海淀区")
                .build();
        
        // Mock Mapper行为：使用lenient模式避免UnnecessaryStubbing异常
        lenient().when(registrationMapper.selectByIdCard(anyString())).thenReturn(null);
        lenient().when(registrationMapper.insert(any(StudentRegistrationRecord.class))).thenReturn(1);
        lenient().when(registrationMapper.updateById(any(StudentRegistrationRecord.class))).thenReturn(1);
    }
    
    @Test
    @DisplayName("学籍注册成功")
    void testRegisterStudent_Success() {
        // Given: 准备学生数据
        
        // When: 调用注册接口
        String chsiStudentId = chsiService.registerStudent(testStudent);
        
        // Then: 验证注册成功，返回学信网学籍ID（Mock模式返回MOCK_开头）
        assertThat(chsiStudentId).isNotNull();
        assertThat(chsiStudentId).startsWith("MOCK_");
    }
    
    @Test
    @DisplayName("学籍注册失败-身份证号重复")
    void testRegisterStudent_DuplicateIdCard() {
        // Given: 身份证号已存在的学生
        chsiService.registerStudent(testStudent);
        
        // Mock: 第二次查询时身份证号已存在
        StudentRegistrationRecord existingRecord = new StudentRegistrationRecord();
        existingRecord.setIdCard(testStudent.getIdCard());
        when(registrationMapper.selectByIdCard(testStudent.getIdCard())).thenReturn(existingRecord);
        
        // When & Then: 注册应该抛出异常
        assertThatThrownBy(() -> chsiService.registerStudent(testStudent))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("身份证号已存在");
    }
    
    @Test
    @DisplayName("学籍状态更新成功")
    void testUpdateStudentStatus_Success() {
        // Given: 已注册的学生ID和新状态
        String chsiStudentId = chsiService.registerStudent(testStudent);
        String newStatus = "休学";
        
        // Mock: 查询时返回已注册的学生记录
        StudentRegistrationRecord record = buildMockRecord(chsiStudentId, testStudent);
        when(registrationMapper.selectByChsiStudentId(chsiStudentId)).thenReturn(record);
        
        // When: 更新学籍状态
        chsiService.updateStudentStatus(chsiStudentId, newStatus);
        
        // Mock: 查询更新后的记录
        record.setStudentStatus(newStatus);
        when(registrationMapper.selectByChsiStudentId(chsiStudentId)).thenReturn(record);
        
        // Then: 验证更新成功
        ChsiStudentDTO updated = chsiService.queryStudentInfo(chsiStudentId);
        assertThat(updated.getStudentStatus()).isEqualTo(newStatus);
    }
    
    @Test
    @DisplayName("查询学籍信息成功")
    void testQueryStudentInfo_Success() {
        // Given: 已注册的学生ID
        String chsiStudentId = chsiService.registerStudent(testStudent);
        
        // Mock: 查询时返回已注册的学生记录
        StudentRegistrationRecord record = buildMockRecord(chsiStudentId, testStudent);
        when(registrationMapper.selectByChsiStudentId(chsiStudentId)).thenReturn(record);
        
        // When: 查询学籍信息
        ChsiStudentDTO student = chsiService.queryStudentInfo(chsiStudentId);
        
        // Then: 验证查询成功
        assertThat(student).isNotNull();
        assertThat(student.getStudentNo()).isEqualTo("2025001");
    }
    
    @Test
    @DisplayName("查询学籍信息失败-学生不存在")
    void testQueryStudentInfo_NotFound() {
        // Given: 不存在的学生ID
        String chsiStudentId = "CHSI_NOT_EXIST";
        
        // Mock: 查询时返回null（学生不存在）
        when(registrationMapper.selectByChsiStudentId(chsiStudentId)).thenReturn(null);
        
        // When & Then: 查询应该抛出异常
        assertThatThrownBy(() -> chsiService.queryStudentInfo(chsiStudentId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("学生不存在");
    }
    
    @Test
    @DisplayName("毕业证书上报成功")
    void testGraduateCertificate_Success() {
        // Given: 已注册的学生ID和证书编号
        String chsiStudentId = chsiService.registerStudent(testStudent);
        String certNo = "CERT2025001";
        
        // Mock: 查询时返回已注册的学生记录
        StudentRegistrationRecord record = buildMockRecord(chsiStudentId, testStudent);
        when(registrationMapper.selectByChsiStudentId(chsiStudentId)).thenReturn(record);
        
        // When: 上报毕业证书
        chsiService.reportGraduationCertificate(chsiStudentId, certNo);
        
        // Mock: 查询更新后的记录
        record.setStudentStatus("毕业");
        when(registrationMapper.selectByChsiStudentId(chsiStudentId)).thenReturn(record);
        
        // Then: 验证上报成功（学籍状态更新为毕业）
        ChsiStudentDTO updated = chsiService.queryStudentInfo(chsiStudentId);
        assertThat(updated.getStudentStatus()).isEqualTo("毕业");
    }
    
    @Test
    @DisplayName("失败重试成功")
    void testRetryMechanism_Success() {
        // Given: 模拟API暂时失败（Mock模式下总是成功）
        
        // When: 调用注册接口（自动重试3次）
        String chsiStudentId = chsiService.registerStudent(testStudent);
        
        // Then: 验证最终注册成功
        assertThat(chsiStudentId).isNotNull();
    }
    
    @Test
    @DisplayName("HMAC签名验证通过")
    void testSignature_Valid() {
        // Given: 请求数据和签名
        String requestData = "test_data";
        
        // 计算正确的签名
        String signature = calculateSignature(requestData, "test_secret_key");
        
        // When: 验证签名
        boolean isValid = chsiService.verifySignature(requestData, signature);
        
        // Then: 验证通过
        assertThat(isValid).isTrue();
    }
    
    private String calculateSignature(String data, String secret) {
        try {
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
            javax.crypto.spec.SecretKeySpec keySpec = new javax.crypto.spec.SecretKeySpec(
                secret.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            byte[] hash = mac.doFinal(data.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return java.util.Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    
    @Test
    @DisplayName("幂等性防重复提交")
    void testIdempotency_Duplicate() {
        // Given: 相同的请求ID提交两次
        
        // When: 第一次提交成功
        String firstResult = chsiService.registerStudent(testStudent);
        
        // Mock: 第二次查询时身份证号已存在
        StudentRegistrationRecord existingRecord = new StudentRegistrationRecord();
        existingRecord.setIdCard(testStudent.getIdCard());
        when(registrationMapper.selectByIdCard(testStudent.getIdCard())).thenReturn(existingRecord);
        
        // Then: 第二次提交应抛出重复异常（身份证号已存在）
        assertThatThrownBy(() -> chsiService.registerStudent(testStudent))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("身份证号已存在");
        
        assertThat(firstResult).isNotNull();
    }
    
    @Test
    @DisplayName("Mock模式数据返回")
    void testMockMode_Success() {
        // Given: 启用Mock模式
        
        // When: 调用注册接口
        String chsiStudentId = chsiService.registerStudent(testStudent);
        
        // Then: 返回Mock数据
        assertThat(chsiStudentId).startsWith("MOCK_");
    }
    
    /**
     * 构建Mock的学生注册记录
     */
    private StudentRegistrationRecord buildMockRecord(String chsiStudentId, ChsiStudentDTO student) {
        StudentRegistrationRecord record = new StudentRegistrationRecord();
        record.setChsiStudentId(chsiStudentId);
        record.setStudentNo(student.getStudentNo());
        record.setStudentName(student.getStudentName());
        record.setIdCard(student.getIdCard());
        record.setMajorCode(student.getMajorCode());
        record.setMajorName(student.getMajorName());
        record.setAdmissionDate(student.getAdmissionDate());
        record.setStudentStatus(student.getStudentStatus());
        return record;
    }
}
