package com.smartcampus.enrollment.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.enrollment.dto.FreshmanInfoDTO;
import com.smartcampus.enrollment.enums.FreshmanStatus;
import com.smartcampus.enrollment.service.FreshmanInfoService;
import com.smartcampus.enrollment.vo.FreshmanInfoVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 新生信息Controller单元测试
 * 
 * 改为纯单元测试，不依赖Spring Boot上下文
 *
 * 测试覆盖:
 * 1. POST /api/enrollment/freshmen - 创建新生信息
 * 2. PUT /api/enrollment/freshmen/{id} - 更新新生信息
 * 3. DELETE /api/enrollment/freshmen/{id} - 删除新生信息
 * 4. GET /api/enrollment/freshmen/{id} - 获取新生详情
 * 5. GET /api/enrollment/freshmen/page - 分页查询新生
 * 6. POST /api/enrollment/freshmen/{id}/audit - 审核新生信息
 * 7. POST /api/enrollment/freshmen/{id}/arrival - 标记已到校
 * 8. POST /api/enrollment/freshmen/{id}/register - 标记已报到
 *
 * @author BaSui
 * @date 2025-10-17
 * @updated 2025-10-20
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("新生信息Controller测试")
class FreshmanControllerTest {

    @InjectMocks
    private FreshmanController freshmanController;

    @Mock
    private FreshmanInfoService freshmanInfoService;

    private FreshmanInfoDTO testDTO;
    private FreshmanInfoVO testVO;

    @BeforeEach
    public void setUp() {
        // 纯单元测试，不需要调用super.setUp()
        // 准备测试DTO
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

        // 准备测试VO
        testVO = new FreshmanInfoVO();
        testVO.setName("张三");
        testVO.setIdCard("110101200001011234");
        testVO.setGender(1);
        testVO.setGenderText("男");
        testVO.setBirthDate(LocalDate.of(2000, 1, 1));
        testVO.setAdmissionYear(2025);
        testVO.setMajorId(1001L);
        testVO.setStudentNo("2025001001");
        testVO.setPhone("13800138000");
        testVO.setEmail("zhangsan@example.com");
        testVO.setStatus(FreshmanStatus.PENDING);
        testVO.setStatusText("待审核");
        testVO.setIsArrived(false);
        testVO.setNeedPickup(true);
        testVO.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("创建新生信息 - 成功")
    void testCreateFreshman_Success() {
        // Mock Service
        when(freshmanInfoService.createFreshman(any(FreshmanInfoDTO.class))).thenReturn(1L);

        // 执行测试
        ApiResult<Long> result = freshmanController.createFreshman(testDTO);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1L, result.getData());

        // 验证调用
        verify(freshmanInfoService, times(1)).createFreshman(any(FreshmanInfoDTO.class));
    }

    @Test
    @DisplayName("更新新生信息 - 成功")
    void testUpdateFreshman_Success() {
        // Mock Service (无返回值)
        doNothing().when(freshmanInfoService).updateFreshman(eq(1L), any(FreshmanInfoDTO.class));

        // 执行测试
        ApiResult<Void> result = freshmanController.updateFreshman(1L, testDTO);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());

        // 验证调用
        verify(freshmanInfoService, times(1)).updateFreshman(eq(1L), any(FreshmanInfoDTO.class));
    }

    @Test
    @DisplayName("删除新生信息 - 成功")
    void testDeleteFreshman_Success() {
        // Mock Service
        doNothing().when(freshmanInfoService).deleteFreshman(1L);

        // 执行测试
        ApiResult<Void> result = freshmanController.deleteFreshman(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());

        // 验证调用
        verify(freshmanInfoService, times(1)).deleteFreshman(1L);
    }

    @Test
    @DisplayName("获取新生详情 - 成功")
    void testGetFreshmanInfo_Success() {
        // Mock Service
        when(freshmanInfoService.getFreshmanInfo(1L)).thenReturn(testVO);

        // 执行测试
        ApiResult<FreshmanInfoVO> result = freshmanController.getFreshmanInfo(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
        assertEquals("张三", result.getData().getName());
        assertEquals("110101200001011234", result.getData().getIdCard());
        assertEquals("待审核", result.getData().getStatusText());
        assertEquals("男", result.getData().getGenderText());

        // 验证调用
        verify(freshmanInfoService, times(1)).getFreshmanInfo(1L);
    }

    @Test
    @DisplayName("分页查询新生信息 - 成功")
    void testPageFreshmen_Success() {
        // 准备分页数据
        PageResult<FreshmanInfoVO> pageResult = new PageResult<>();
        pageResult.setRecords(Arrays.asList(testVO));
        pageResult.setTotal(1L);
        pageResult.setCurrent(1L);
        pageResult.setSize(10L);

        // Mock Service
        when(freshmanInfoService.pageFreshmen(anyInt(), anyInt(), anyInt(), any(), any()))
                .thenReturn(pageResult);

        // 执行测试
        ApiResult<PageResult<FreshmanInfoVO>> result = 
                freshmanController.pageFreshmen(1, 10, 2025, null, null);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
        assertEquals(1L, result.getData().getTotal());
        assertEquals(1, result.getData().getRecords().size());
        assertEquals("张三", result.getData().getRecords().get(0).getName());

        // 验证调用
        verify(freshmanInfoService, times(1))
                .pageFreshmen(eq(1), eq(10), eq(2025), isNull(), isNull());
    }

    @Test
    @DisplayName("分页查询新生信息 - 带关键词搜索")
    void testPageFreshmen_WithKeyword() {
        // 准备分页数据
        PageResult<FreshmanInfoVO> pageResult = new PageResult<>();
        pageResult.setRecords(Arrays.asList(testVO));
        pageResult.setTotal(1L);
        pageResult.setCurrent(1L);
        pageResult.setSize(10L);

        // Mock Service
        when(freshmanInfoService.pageFreshmen(anyInt(), anyInt(), any(), any(), anyString()))
                .thenReturn(pageResult);

        // 执行测试
        ApiResult<PageResult<FreshmanInfoVO>> result = 
                freshmanController.pageFreshmen(1, 10, null, null, "张三");

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1L, result.getData().getTotal());

        // 验证调用
        verify(freshmanInfoService, times(1))
                .pageFreshmen(eq(1), eq(10), isNull(), isNull(), eq("张三"));
    }

    @Test
    @DisplayName("审核新生信息 - 通过")
    void testAuditFreshman_Approved() {
        // Mock Service
        doNothing().when(freshmanInfoService).auditFreshman(eq(1L), eq(1001L), eq(true), anyString());

        // 执行测试
        ApiResult<Void> result = freshmanController.auditFreshman(1L, 1001L, true, "审核通过");

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());

        // 验证调用
        verify(freshmanInfoService, times(1))
                .auditFreshman(1L, 1001L, true, "审核通过");
    }

    @Test
    @DisplayName("审核新生信息 - 拒绝")
    void testAuditFreshman_Rejected() {
        // Mock Service
        doNothing().when(freshmanInfoService).auditFreshman(eq(1L), eq(1001L), eq(false), anyString());

        // 执行测试
        ApiResult<Void> result = freshmanController.auditFreshman(1L, 1001L, false, "信息不完整");

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());

        // 验证调用
        verify(freshmanInfoService, times(1))
                .auditFreshman(1L, 1001L, false, "信息不完整");
    }

    @Test
    @DisplayName("标记新生已到校 - 成功")
    void testMarkAsArrived_Success() {
        // Mock Service
        doNothing().when(freshmanInfoService).markAsArrived(1L);

        // 执行测试
        ApiResult<Void> result = freshmanController.markAsArrived(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());

        // 验证调用
        verify(freshmanInfoService, times(1)).markAsArrived(1L);
    }

    @Test
    @DisplayName("标记新生已报到 - 成功")
    void testMarkAsRegistered_Success() {
        // Mock Service
        doNothing().when(freshmanInfoService).markAsRegistered(1L);

        // 执行测试
        ApiResult<Void> result = freshmanController.markAsRegistered(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());

        // 验证调用
        verify(freshmanInfoService, times(1)).markAsRegistered(1L);
    }
}
