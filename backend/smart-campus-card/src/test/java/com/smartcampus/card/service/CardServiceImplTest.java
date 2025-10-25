package com.smartcampus.card.service;

import com.smartcampus.card.dto.CardCreateDTO;
import com.smartcampus.card.dto.CardRechargeDTO;
import com.smartcampus.card.entity.Card;
import com.smartcampus.card.mapper.CardMapper;
import com.smartcampus.card.service.impl.CardServiceImpl;
import com.smartcampus.card.vo.CardStatisticsVO;
import com.smartcampus.common.core.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 一卡通服务单元测试
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 测试一卡通核心功能：发卡、充值、挂失、补卡等
 */
@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock
    private CardMapper cardMapper;

    @InjectMocks
    private CardServiceImpl cardService;

    private Card testCard;
    private CardCreateDTO createDTO;
    private CardRechargeDTO rechargeDTO;

    @BeforeEach
    public void setUp() {
        // 初始化测试数据
        testCard = new Card();
        testCard.setId(1L);
        testCard.setUserId(1001L);
        testCard.setCardNumber("20251012");
        testCard.setStatus("NORMAL");
        testCard.setBalance(new BigDecimal("100.00"));
        testCard.setPassword("123456");
        testCard.setDailyLimit(new BigDecimal("500.00"));
        testCard.setSingleLimit(new BigDecimal("200.00"));
        testCard.setCreateTime(LocalDateTime.now());
        testCard.setUpdateTime(LocalDateTime.now());

        createDTO = new CardCreateDTO();
        createDTO.setStudentId(1002L);
        createDTO.setDeposit(new BigDecimal("20.00"));

        rechargeDTO = new CardRechargeDTO();
        rechargeDTO.setAmount(new BigDecimal("50.00"));
        rechargeDTO.setRechargeType("CASH");
    }

    @Test
    void testIssueCard_Success() {
        // Mock数据
        when(cardMapper.selectCount(any())).thenReturn(0L);
        when(cardMapper.insert(any(Card.class))).thenReturn(1);

        // 执行测试
        Long cardId = cardService.issueCard(createDTO);

        // 验证结果
        assertNotNull(cardId);
        verify(cardMapper, times(1)).selectCount(any());
        verify(cardMapper, times(1)).insert(any(Card.class));
    }

    @Test
    void testIssueCard_UserAlreadyHasCard() {
        // Mock数据
        when(cardMapper.selectCount(any())).thenReturn(1L);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
                () -> cardService.issueCard(createDTO));

        assertEquals("该用户已有卡片", exception.getMessage());
        verify(cardMapper, times(1)).selectCount(any());
        verify(cardMapper, never()).insert(any(Card.class));
    }

    @Test
    void testRecharge_Success() {
        // Mock数据
        when(cardMapper.selectById(1L)).thenReturn(testCard);
        when(cardMapper.updateById(any(Card.class))).thenReturn(1);

        // 执行测试
        String orderNo = cardService.recharge(1L, rechargeDTO);

        // 验证结果
        assertNotNull(orderNo);
        assertTrue(orderNo.startsWith("RCG"));
        assertEquals(new BigDecimal("150.00"), testCard.getBalance());
        verify(cardMapper, times(1)).selectById(1L);
        verify(cardMapper, times(1)).updateById(any(Card.class));
    }

    @Test
    void testRecharge_CardNotFound() {
        // Mock数据
        when(cardMapper.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
                () -> cardService.recharge(1L, rechargeDTO));

        assertEquals("卡片不存在", exception.getMessage());
        verify(cardMapper, times(1)).selectById(1L);
        verify(cardMapper, never()).updateById(any(Card.class));
    }

    @Test
    void testRecharge_CardStatusAbnormal() {
        // 设置卡片状态为挂失
        testCard.setStatus("LOST");
        when(cardMapper.selectById(1L)).thenReturn(testCard);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
                () -> cardService.recharge(1L, rechargeDTO));

        assertEquals("卡片状态异常,无法充值", exception.getMessage());
        verify(cardMapper, times(1)).selectById(1L);
        verify(cardMapper, never()).updateById(any(Card.class));
    }

    @Test
    void testReportLoss_Success() {
        // Mock数据
        when(cardMapper.selectById(1L)).thenReturn(testCard);
        when(cardMapper.updateById(any(Card.class))).thenReturn(1);

        // 执行测试
        assertDoesNotThrow(() -> cardService.reportLoss(1L, "卡片丢失"));

        // 验证结果
        assertEquals("LOST", testCard.getStatus());
        verify(cardMapper, times(1)).selectById(1L);
        verify(cardMapper, times(1)).updateById(any(Card.class));
    }

    @Test
    void testReportLoss_AlreadyLost() {
        // 设置卡片已挂失
        testCard.setStatus("LOST");
        when(cardMapper.selectById(1L)).thenReturn(testCard);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
                () -> cardService.reportLoss(1L, "卡片丢失"));

        assertEquals("卡片已挂失", exception.getMessage());
        verify(cardMapper, times(1)).selectById(1L);
        verify(cardMapper, never()).updateById(any(Card.class));
    }

    @Test
    void testCancelLoss_Success() {
        // 设置卡片为挂失状态
        testCard.setStatus("LOST");
        when(cardMapper.selectById(1L)).thenReturn(testCard);
        when(cardMapper.updateById(any(Card.class))).thenReturn(1);

        // 执行测试
        assertDoesNotThrow(() -> cardService.cancelLoss(1L));

        // 验证结果
        assertEquals("NORMAL", testCard.getStatus());
        verify(cardMapper, times(1)).selectById(1L);
        verify(cardMapper, times(1)).updateById(any(Card.class));
    }

    @Test
    void testReplaceCard_Success() {
        // Mock数据
        when(cardMapper.selectById(1L)).thenReturn(testCard);
        when(cardMapper.updateById(any(Card.class))).thenReturn(1);
        when(cardMapper.insert(any(Card.class))).thenAnswer(invocation -> {
            Card card = invocation.getArgument(0);
            card.setId(2L); // 设置新卡ID
            return 1;
        });

        // 执行测试
        Long newCardId = cardService.replaceCard(1L, "20251013");

        // 验证结果
        assertNotNull(newCardId);
        assertEquals(2L, newCardId);
        assertEquals("CANCELLED", testCard.getStatus()); // 旧卡被注销
        verify(cardMapper, times(1)).selectById(1L);
        verify(cardMapper, times(1)).updateById(any(Card.class));
        verify(cardMapper, times(1)).insert(any(Card.class));
    }

    @Test
    void testGetBalance_Success() {
        // Mock数据
        when(cardMapper.selectById(1L)).thenReturn(testCard);

        // 执行测试
        BigDecimal balance = cardService.getBalance(1L);

        // 验证结果
        assertNotNull(balance);
        assertEquals(new BigDecimal("100.00"), balance);
        verify(cardMapper, times(1)).selectById(1L);
    }

    @Test
    void testGetBalance_CardNotFound() {
        // Mock数据
        when(cardMapper.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
                () -> cardService.getBalance(1L));

        assertEquals("卡片不存在", exception.getMessage());
        verify(cardMapper, times(1)).selectById(1L);
    }

    @Test
    void testChangePassword_Success() {
        // Mock数据
        when(cardMapper.selectById(1L)).thenReturn(testCard);
        when(cardMapper.updateById(any(Card.class))).thenReturn(1);

        // 执行测试
        assertDoesNotThrow(() -> cardService.changePassword(1L, "123456", "654321"));

        // 验证结果
        assertEquals("654321", testCard.getPassword());
        verify(cardMapper, times(1)).selectById(1L);
        verify(cardMapper, times(1)).updateById(any(Card.class));
    }

    @Test
    void testChangePassword_OldPasswordWrong() {
        // Mock数据
        when(cardMapper.selectById(1L)).thenReturn(testCard);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class,
                () -> cardService.changePassword(1L, "wrongpassword", "654321"));

        assertEquals("原密码错误", exception.getMessage());
        verify(cardMapper, times(1)).selectById(1L);
        verify(cardMapper, never()).updateById(any(Card.class));
    }

    @Test
    void testSetLimit_Success() {
        // Mock数据
        when(cardMapper.selectById(1L)).thenReturn(testCard);
        when(cardMapper.updateById(any(Card.class))).thenReturn(1);

        BigDecimal dailyLimit = new BigDecimal("1000.00");
        BigDecimal singleLimit = new BigDecimal("300.00");

        // 执行测试
        assertDoesNotThrow(() -> cardService.setLimit(1L, dailyLimit, singleLimit));

        // 验证结果
        assertEquals(dailyLimit, testCard.getDailyLimit());
        assertEquals(singleLimit, testCard.getSingleLimit());
        verify(cardMapper, times(1)).selectById(1L);
        verify(cardMapper, times(1)).updateById(any(Card.class));
    }

    @Test
    void testGetStatistics() {
        // Mock数据
        when(cardMapper.selectCount(null)).thenReturn(100L);
        when(cardMapper.selectCount(any())).thenReturn(80L, 5L, 10L);

        // 执行测试
        CardStatisticsVO statistics = cardService.getStatistics();

        // 验证结果
        assertNotNull(statistics);
        assertEquals(80, statistics.getTotalCards());
        assertEquals(80, statistics.getActiveCards());
        assertEquals(5, statistics.getFrozenCards());
        assertEquals(10, statistics.getLostCards());
    }

    @Test
    void testVerifyPassword_Success() {
        // Mock数据
        when(cardMapper.selectOne(any())).thenReturn(testCard);

        // 执行测试
        boolean result = cardService.verifyPassword("20251012", "123456");

        // 验证结果
        assertTrue(result);
        verify(cardMapper, times(1)).selectOne(any());
    }

    @Test
    void testVerifyPassword_WrongPassword() {
        // Mock数据
        when(cardMapper.selectOne(any())).thenReturn(testCard);

        // 执行测试
        boolean result = cardService.verifyPassword("20251012", "wrongpassword");

        // 验证结果
        assertFalse(result);
        verify(cardMapper, times(1)).selectOne(any());
    }

    @Test
    void testVerifyPassword_CardNotFound() {
        // Mock数据
        when(cardMapper.selectOne(any())).thenReturn(null);

        // 执行测试
        boolean result = cardService.verifyPassword("20251012", "123456");

        // 验证结果
        assertFalse(result);
        verify(cardMapper, times(1)).selectOne(any());
    }

    @Test
    void testUpdateBalance_Success() {
        // Mock数据
        when(cardMapper.selectById(1L)).thenReturn(testCard);
        when(cardMapper.updateById(any(Card.class))).thenReturn(1);

        // 执行测试 - 充值
        assertDoesNotThrow(() -> cardService.updateBalance(1L, new BigDecimal("50.00"), "RECHARGE"));

        // 验证结果
        assertEquals(new BigDecimal("150.00"), testCard.getBalance());
        verify(cardMapper, times(1)).selectById(1L);
        verify(cardMapper, times(1)).updateById(any(Card.class));
    }

    @Test
    void testUpdateBalance_InsufficientBalance() {
        // Mock数据
        when(cardMapper.selectById(1L)).thenReturn(testCard);

        // 执行测试 - 尝试扣除超过余额的金额
        BusinessException exception = assertThrows(BusinessException.class,
                () -> cardService.updateBalance(1L, new BigDecimal("-200.00"), "CONSUME"));

        assertEquals("余额不足", exception.getMessage());
        verify(cardMapper, times(1)).selectById(1L);
        verify(cardMapper, never()).updateById(any(Card.class));
    }
}