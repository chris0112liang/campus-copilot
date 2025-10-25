package com.smartcampus.enrollment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.enrollment.dto.FreshmanInfoDTO;
import com.smartcampus.enrollment.entity.FreshmanInfo;
import com.smartcampus.enrollment.enums.FreshmanStatus;
import com.smartcampus.enrollment.mapper.FreshmanInfoMapper;
import com.smartcampus.enrollment.vo.FreshmanInfoVO;
import com.smartcampus.edu.entity.Class;
import com.smartcampus.edu.entity.Major;
import com.smartcampus.edu.mapper.ClassMapper;
import com.smartcampus.edu.mapper.MajorMapper;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


/**
 * 新生信息服务测试类
 *
 * 测试覆盖:
 * 1. 创建新生信息（成功、身份证号重复）
 * 2. 更新新生信息（成功、不存在）
 * 3. 删除新生信息（成功）
 * 4. 获取新生详情（成功、不存在）
 * 5. 分页查询（成功、带条件查询）
 * 6. 审核新生信息（通过、拒绝）
 * 7. 标记已到校（成功）
 * 8. 标记已报到（成功、状态校验）
 * 9. 根据身份证号查询（成功）
 *
 * @author BaSui
 * @date 2025-10-17
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("新生信息服务测试")
class FreshmanInfoServiceImplTest {

    @Mock
    private FreshmanInfoMapper freshmanInfoMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private MajorMapper majorMapper;

    @Mock
    private ClassMapper classMapper;

    @InjectMocks
    private FreshmanInfoServiceImpl freshmanInfoService;

    private FreshmanInfoDTO testDTO;
    private FreshmanInfo testEntity;
    private User testUser;

    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(freshmanInfoService, "baseMapper", freshmanInfoMapper);

        // 准备测试数据
        testDTO = new FreshmanInfoDTO();
        testDTO.setName("张三");
        testDTO.setIdCard("110101200001011234");
        testDTO.setGender(1);
        testDTO.setBirthDate(LocalDate.of(2000, 1, 1));
        testDTO.setAdmissionTicketNo("2025001");
        testDTO.setAdmissionYear(2025);
        testDTO.setMajorId(1001L);
        testDTO.setClassId(2001L);
        testDTO.setStudentNo("2025001001");
        testDTO.setPhone("13800138000");
        testDTO.setEmail("zhangsan@example.com");
        testDTO.setHomeAddress("北京市朝阳区");
        testDTO.setParentName("张父");
        testDTO.setParentPhone("13900139000");
        testDTO.setParentRelation("父亲");
        testDTO.setNeedPickup(true);
        testDTO.setArrivalStation("北京站");
        testDTO.setArrivalDate(LocalDate.of(2025, 9, 1));
        testDTO.setArrivalTime(LocalTime.of(10, 30));
        testDTO.setRemark("备注信息");

        testEntity = new FreshmanInfo();
        ReflectionTestUtils.setField(testEntity, "id", 1L);
        testEntity.setName("张三");
        testEntity.setIdCard("110101200001011234");
        testEntity.setGender(1);
        testEntity.setBirthDate(LocalDate.of(2000, 1, 1));
        testEntity.setAdmissionYear(2025);
        testEntity.setMajorId(1001L);
        testEntity.setClassId(2001L);
        testEntity.setStudentNo("2025001001");
        testEntity.setPhone("13800138000");
        testEntity.setEmail("zhangsan@example.com");
        testEntity.setStatus(FreshmanStatus.PENDING);
        testEntity.setIsArrived(false);
        testEntity.setNeedPickup(true);
        ReflectionTestUtils.setField(testEntity, "createTime", LocalDateTime.now());
        ReflectionTestUtils.setField(testEntity, "updateTime", LocalDateTime.now());

        testUser = new User();
        ReflectionTestUtils.setField(testUser, "id", 1001L);
        testUser.setUsername("auditor");
        testUser.setRealName("审核员");
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("创建新生信息 - 成功")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testCreateFreshman_Success() {
        // Mock: 身份证号不存在
        when(freshmanInfoMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(freshmanInfoMapper.insert(any(FreshmanInfo.class))).thenAnswer(invocation -> {
            FreshmanInfo freshman = invocation.getArgument(0);
            ReflectionTestUtils.setField(freshman, "id", 1L);
            return 1;
        });

        // 执行测试
        Long id = freshmanInfoService.createFreshman(testDTO);

        // 验证结果
        assertNotNull(id);
        assertEquals(1L, id);

        // 验证调用
        verify(freshmanInfoMapper, times(1)).selectOne(any(LambdaQueryWrapper.class));
        ArgumentCaptor<FreshmanInfo> captor = ArgumentCaptor.forClass(FreshmanInfo.class);
        verify(freshmanInfoMapper, times(1)).insert(captor.capture());

        FreshmanInfo savedEntity = captor.getValue();
        assertEquals(testDTO.getName(), savedEntity.getName());
        assertEquals(testDTO.getIdCard(), savedEntity.getIdCard());
        assertEquals(testDTO.getPhone(), savedEntity.getPhone());
        assertEquals(FreshmanStatus.PENDING, savedEntity.getStatus());
        assertFalse(savedEntity.getIsArrived());
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("创建新生信息 - 身份证号重复")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testCreateFreshman_DuplicateIdCard() {
        // Mock: 身份证号已存在
        when(freshmanInfoMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testEntity);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            freshmanInfoService.createFreshman(testDTO);
        });

        assertTrue(exception.getMessage().contains("身份证号已存在"));
        verify(freshmanInfoMapper, times(1)).selectOne(any(LambdaQueryWrapper.class));
        verify(freshmanInfoMapper, never()).insert(any(FreshmanInfo.class));
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("更新新生信息 - 成功")
    void testUpdateFreshman_Success() {
        // Mock: 新生存在
        when(freshmanInfoMapper.selectById(1L)).thenReturn(testEntity);
        when(freshmanInfoMapper.updateById(any(FreshmanInfo.class))).thenReturn(1);

        // 修改DTO
        testDTO.setName("李四");
        testDTO.setPhone("13800138001");

        // 执行测试
        freshmanInfoService.updateFreshman(1L, testDTO);

        // 验证调用
        ArgumentCaptor<FreshmanInfo> captor = ArgumentCaptor.forClass(FreshmanInfo.class);
        verify(freshmanInfoMapper, times(1)).updateById(captor.capture());

        FreshmanInfo updatedEntity = captor.getValue();
        assertEquals("李四", updatedEntity.getName());
        assertEquals("13800138001", updatedEntity.getPhone());
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("更新新生信息 - 新生不存在")
    void testUpdateFreshman_NotFound() {
        // Mock: 新生不存在
        when(freshmanInfoMapper.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            freshmanInfoService.updateFreshman(1L, testDTO);
        });

        assertTrue(exception.getMessage().contains("新生信息不存在"));
        verify(freshmanInfoMapper, never()).updateById(any(FreshmanInfo.class));
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("删除新生信息 - 成功")
    void testDeleteFreshman_Success() {
        // Mock
        when(freshmanInfoMapper.selectById(1L)).thenReturn(testEntity);
        when(freshmanInfoMapper.deleteById(1L)).thenReturn(1);

        // 执行测试
        freshmanInfoService.deleteFreshman(1L);

        // 验证调用
        verify(freshmanInfoMapper, times(1)).selectById(1L);
        verify(freshmanInfoMapper, times(1)).deleteById(1L);
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("获取新生详情 - 成功")
    void testGetFreshmanInfo_Success() {
        // Mock 新生数据
        when(freshmanInfoMapper.selectById(1L)).thenReturn(testEntity);
        
        // Mock 专业数据
        Major major = new Major();
        major.setMajorName("计算机科学与技术");
        when(majorMapper.selectById(1001L)).thenReturn(major);
        
        // Mock 班级数据
        Class clazz = new Class();
        clazz.setClassName("计算机2025级1班");
        when(classMapper.selectById(2001L)).thenReturn(clazz);

        // 执行测试
        FreshmanInfoVO vo = freshmanInfoService.getFreshmanInfo(1L);

        // 验证结果
        assertNotNull(vo);
        assertEquals(ReflectionTestUtils.getField(testEntity, "id"), ReflectionTestUtils.getField(vo, "id"));
        assertEquals(testEntity.getName(), vo.getName());
        assertEquals(testEntity.getIdCard(), vo.getIdCard());
        assertEquals(testEntity.getStatus(), vo.getStatus());
        assertEquals("待审核", vo.getStatusText());
        assertEquals("男", vo.getGenderText());
        
        // 验证专业和班级名称（TDD新增）
        assertEquals("计算机科学与技术", vo.getMajorName());
        assertEquals("计算机2025级1班", vo.getClassName());
        
        // 验证Mapper被调用
        verify(majorMapper, times(1)).selectById(1001L);
        verify(classMapper, times(1)).selectById(2001L);
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("获取新生详情 - 不存在")
    void testGetFreshmanInfo_NotFound() {
        // Mock
        when(freshmanInfoMapper.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            freshmanInfoService.getFreshmanInfo(1L);
        });

        assertTrue(exception.getMessage().contains("新生信息不存在"));
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("获取新生详情 - 专业或班级不存在（TDD边界测试）")
    void testGetFreshmanInfo_MajorOrClassNotFound() {
        // Mock 新生数据
        when(freshmanInfoMapper.selectById(1L)).thenReturn(testEntity);
        
        // Mock 专业不存在
        when(majorMapper.selectById(1001L)).thenReturn(null);
        
        // Mock 班级不存在
        when(classMapper.selectById(2001L)).thenReturn(null);

        // 执行测试（不应抛异常，只是专业和班级名称为null）
        FreshmanInfoVO vo = freshmanInfoService.getFreshmanInfo(1L);

        // 验证结果：基本信息正常，专业和班级名称为null
        assertNotNull(vo);
        assertEquals(testEntity.getName(), vo.getName());
        assertNull(vo.getMajorName(), "专业不存在时应返回null");
        assertNull(vo.getClassName(), "班级不存在时应返回null");
        
        // 验证Mapper被调用
        verify(majorMapper, times(1)).selectById(1001L);
        verify(classMapper, times(1)).selectById(2001L);
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("分页查询新生信息 - 成功")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testPageFreshmen_Success() {
        // 准备分页数据
        Page<FreshmanInfo> page = new Page<>(1, 10);
        FreshmanInfo entity2 = new FreshmanInfo();
        ReflectionTestUtils.setField(entity2, "id", 2L);
        entity2.setName("李四");
        entity2.setStatus(FreshmanStatus.APPROVED);
        
        page.setRecords(Arrays.asList(testEntity, entity2));
        page.setTotal(2);

        // Mock
        when(freshmanInfoMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenAnswer(invocation -> page);

        // 执行测试
        PageResult<FreshmanInfoVO> result = freshmanInfoService.pageFreshmen(1, 10, 2025, null, null);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.getTotal());
        assertEquals(2, result.getRecords().size());
        
        FreshmanInfoVO vo1 = result.getRecords().get(0);
        assertEquals(testEntity.getName(), vo1.getName());
        assertEquals("待审核", vo1.getStatusText());
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("审核新生信息 - 通过")
    void testAuditFreshman_Approved() {
        // Mock
        when(freshmanInfoMapper.selectById(1L)).thenReturn(testEntity);
        when(freshmanInfoMapper.updateById(any(FreshmanInfo.class))).thenReturn(1);

        // 执行测试
        freshmanInfoService.auditFreshman(1L, 1001L, true, "审核通过");

        // 验证调用
        ArgumentCaptor<FreshmanInfo> captor = ArgumentCaptor.forClass(FreshmanInfo.class);
        verify(freshmanInfoMapper, times(1)).updateById(captor.capture());

        FreshmanInfo updatedEntity = captor.getValue();
        assertEquals(FreshmanStatus.APPROVED, updatedEntity.getStatus());
        assertEquals(1001L, updatedEntity.getAuditorId());
        assertNotNull(updatedEntity.getAuditTime());
        assertEquals("审核通过", updatedEntity.getAuditComment());
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("审核新生信息 - 拒绝")
    void testAuditFreshman_Rejected() {
        // Mock
        when(freshmanInfoMapper.selectById(1L)).thenReturn(testEntity);
        when(freshmanInfoMapper.updateById(any(FreshmanInfo.class))).thenReturn(1);

        // 执行测试
        freshmanInfoService.auditFreshman(1L, 1001L, false, "信息不完整");

        // 验证调用
        ArgumentCaptor<FreshmanInfo> captor = ArgumentCaptor.forClass(FreshmanInfo.class);
        verify(freshmanInfoMapper, times(1)).updateById(captor.capture());

        FreshmanInfo updatedEntity = captor.getValue();
        assertEquals(FreshmanStatus.PENDING, updatedEntity.getStatus());
        assertEquals(1001L, updatedEntity.getAuditorId());
        assertNotNull(updatedEntity.getAuditTime());
        assertEquals("信息不完整", updatedEntity.getAuditComment());
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("标记新生已到校 - 成功")
    void testMarkAsArrived_Success() {
        // Mock
        when(freshmanInfoMapper.selectById(1L)).thenReturn(testEntity);
        when(freshmanInfoMapper.updateById(any(FreshmanInfo.class))).thenReturn(1);

        // 执行测试
        freshmanInfoService.markAsArrived(1L);

        // 验证调用
        ArgumentCaptor<FreshmanInfo> captor = ArgumentCaptor.forClass(FreshmanInfo.class);
        verify(freshmanInfoMapper, times(1)).updateById(captor.capture());

        FreshmanInfo updatedEntity = captor.getValue();
        assertTrue(updatedEntity.getIsArrived());
        assertNotNull(updatedEntity.getActualArrivalTime());
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("标记新生已报到 - 成功")
    void testMarkAsRegistered_Success() {
        // 准备已审核的新生
        testEntity.setStatus(FreshmanStatus.APPROVED);
        
        // Mock
        when(freshmanInfoMapper.selectById(1L)).thenReturn(testEntity);
        when(freshmanInfoMapper.updateById(any(FreshmanInfo.class))).thenReturn(1);

        // 执行测试
        freshmanInfoService.markAsRegistered(1L);

        // 验证调用
        ArgumentCaptor<FreshmanInfo> captor = ArgumentCaptor.forClass(FreshmanInfo.class);
        verify(freshmanInfoMapper, times(1)).updateById(captor.capture());

        FreshmanInfo updatedEntity = captor.getValue();
        assertEquals(FreshmanStatus.REGISTERED, updatedEntity.getStatus());
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("标记新生已报到 - 状态校验失败")
    void testMarkAsRegistered_InvalidStatus() {
        // 准备待审核的新生（未通过审核）
        testEntity.setStatus(FreshmanStatus.PENDING);
        
        // Mock
        when(freshmanInfoMapper.selectById(1L)).thenReturn(testEntity);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            freshmanInfoService.markAsRegistered(1L);
        });

        assertTrue(exception.getMessage().contains("新生信息未审核通过"));
        verify(freshmanInfoMapper, never()).updateById(any(FreshmanInfo.class));
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("根据身份证号查询 - 成功")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testGetByIdCard_Success() {
        // Mock
        when(freshmanInfoMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testEntity);

        // 执行测试
        FreshmanInfo result = freshmanInfoService.getByIdCard("110101200001011234");

        // 验证结果
        assertNotNull(result);
        assertEquals(ReflectionTestUtils.getField(testEntity, "id"), ReflectionTestUtils.getField(result, "id"));
        assertEquals(testEntity.getIdCard(), result.getIdCard());
    }
}
