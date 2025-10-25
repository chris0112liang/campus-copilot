package com.smartcampus.asset.service.impl;
import com.smartcampus.asset.BaseTest;

import com.smartcampus.asset.dto.BorrowCreateDTO;
import com.smartcampus.asset.entity.Asset;
import com.smartcampus.asset.entity.AssetBorrow;
import com.smartcampus.asset.enums.AssetStatus;
import com.smartcampus.asset.enums.BorrowStatus;
import com.smartcampus.asset.mapper.AssetBorrowMapper;
import com.smartcampus.asset.mapper.AssetMapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.notice.entity.Message;
import com.smartcampus.notice.mapper.MessageMapper;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 设备借用管理服务测试
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("设备借用管理服务测试")
class AssetBorrowServiceImplTest extends BaseTest {

    @Mock
    private AssetBorrowMapper borrowMapper;

    @Mock
    private AssetMapper assetMapper;

    @Mock
    private MessageMapper messageMapper;

    @Mock
    private UserService userService;

    @InjectMocks
    private AssetBorrowServiceImpl borrowService;

    private BorrowCreateDTO createDTO;
    private Asset mockAsset;
    private AssetBorrow mockBorrow;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        createDTO = new BorrowCreateDTO();
        createDTO.setAssetId(1L);
        createDTO.setBorrowerId(2001L);
        createDTO.setExpectedReturnDate(LocalDate.now().plusDays(7));
        createDTO.setPurpose("课程实验使用");

        mockAsset = new Asset();
        mockAsset.setId(1L);
        mockAsset.setAssetName("投影仪");
        mockAsset.setStatus(AssetStatus.IDLE);

        mockBorrow = new AssetBorrow();
        mockBorrow.setId(1L);
        mockBorrow.setAssetId(1L);
        mockBorrow.setStatus(BorrowStatus.BORROWED);
    }

    @Test
    @DisplayName("创建借用申请 - 成功")
    void testCreateBorrow_Success() {
        // Given
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);
        when(borrowMapper.insert(any(AssetBorrow.class))).thenAnswer(invocation -> {
            AssetBorrow borrow = invocation.getArgument(0);
            borrow.setId(1001L); // 模拟MyBatis-Plus自动回填ID
            return 1;
        });
        when(assetMapper.updateById(any(Asset.class))).thenReturn(1);

        // When
        Long borrowId = borrowService.createBorrow(createDTO);

        // Then
        assertThat(borrowId).isNotNull();
        assertThat(borrowId).isEqualTo(1001L);
        verify(assetMapper).selectById(1L);
        verify(borrowMapper).insert(any(AssetBorrow.class));
        verify(assetMapper).updateById(any(Asset.class));
    }

    @Test
    @DisplayName("创建借用申请 - 资产不存在")
    void testCreateBorrow_AssetNotFound() {
        // Given
        when(assetMapper.selectById(999L)).thenReturn(null);
        createDTO.setAssetId(999L);

        // When & Then
        assertThatThrownBy(() -> borrowService.createBorrow(createDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("资产不存在");
    }

    @Test
    @DisplayName("创建借用申请 - 资产不是空闲状态")
    void testCreateBorrow_AssetNotIdle() {
        // Given
        mockAsset.setStatus(AssetStatus.IN_USE);
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);

        // When & Then
        assertThatThrownBy(() -> borrowService.createBorrow(createDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("资产不是空闲状态");
    }

    @Test
    @DisplayName("归还设备 - 成功")
    void testReturnAsset_Success() {
        // Given
        when(borrowMapper.selectById(1L)).thenReturn(mockBorrow);
        when(borrowMapper.updateById(any(AssetBorrow.class))).thenReturn(1);
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);
        when(assetMapper.updateById(any(Asset.class))).thenReturn(1);

        // When
        borrowService.returnAsset(1L);

        // Then
        verify(borrowMapper).selectById(1L);
        verify(borrowMapper).updateById(any(AssetBorrow.class));
        verify(assetMapper).updateById(any(Asset.class));
    }

    @Test
    @DisplayName("归还设备 - 借用记录不存在")
    void testReturnAsset_NotFound() {
        // Given
        when(borrowMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> borrowService.returnAsset(999L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("借用记录不存在");
    }

    @Test
    @DisplayName("归还设备 - 已归还")
    void testReturnAsset_AlreadyReturned() {
        // Given
        mockBorrow.setStatus(BorrowStatus.RETURNED);
        when(borrowMapper.selectById(1L)).thenReturn(mockBorrow);

        // When & Then
        assertThatThrownBy(() -> borrowService.returnAsset(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("设备已归还");
    }

    @Test
    @DisplayName("续借申请 - 成功")
    void testRenewBorrow_Success() {
        // Given
        LocalDate newReturnDate = LocalDate.now().plusDays(14);
        when(borrowMapper.selectById(1L)).thenReturn(mockBorrow);
        when(borrowMapper.updateById(any(AssetBorrow.class))).thenReturn(1);

        // When
        borrowService.renewBorrow(1L, newReturnDate);

        // Then
        verify(borrowMapper).selectById(1L);
        verify(borrowMapper).updateById(any(AssetBorrow.class));
    }

    @Test
    @DisplayName("查询逾期记录")
    void testGetOverdueRecords() {
        // Given
        AssetBorrow overdue1 = new AssetBorrow();
        overdue1.setStatus(BorrowStatus.OVERDUE);
        
        AssetBorrow overdue2 = new AssetBorrow();
        overdue2.setStatus(BorrowStatus.OVERDUE);

        when(borrowMapper.selectOverdueRecords()).thenReturn(Arrays.asList(overdue1, overdue2));

        // When
        List<AssetBorrow> overdueRecords = borrowService.getOverdueRecords();

        // Then
        assertThat(overdueRecords).hasSize(2);
        verify(borrowMapper).selectOverdueRecords();
    }

    @Test
    @DisplayName("逾期提醒 - 成功发送（包含真实姓名）")
    void testSendOverdueReminder() {
        // Given
        AssetBorrow overdue = new AssetBorrow();
        overdue.setId(100L);
        overdue.setAssetId(1L);
        overdue.setBorrowerId(2001L);
        overdue.setExpectedReturnDate(LocalDate.now().minusDays(1));

        User user = new User();
        user.setId(2001L);
        user.setRealName("张三");

        when(borrowMapper.selectOverdueRecords()).thenReturn(Arrays.asList(overdue));
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);
        when(userService.getUserById(2001L)).thenReturn(user);
        when(messageMapper.insert(any(Message.class))).thenReturn(1);

        // When
        int count = borrowService.sendOverdueReminders();

        // Then
        assertThat(count).isEqualTo(1);
        verify(borrowMapper).selectOverdueRecords();
        verify(userService).getUserById(2001L);
        verify(messageMapper).insert(argThat((Message message) -> 
            message.getReceiverId().equals(2001L) && 
            message.getReceiverName().equals("张三")
        ));
    }

    @Test
    @DisplayName("逾期提醒 - 用户不存在使用降级显示")
    void testSendOverdueReminder_UserNotFound() {
        // Given
        AssetBorrow overdue = new AssetBorrow();
        overdue.setId(100L);
        overdue.setAssetId(1L);
        overdue.setBorrowerId(2001L);
        overdue.setExpectedReturnDate(LocalDate.now().minusDays(1));

        when(borrowMapper.selectOverdueRecords()).thenReturn(Arrays.asList(overdue));
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);
        when(userService.getUserById(2001L)).thenReturn(null);
        when(messageMapper.insert(any(Message.class))).thenReturn(1);

        // When
        int count = borrowService.sendOverdueReminders();

        // Then
        assertThat(count).isEqualTo(1);
        verify(messageMapper).insert(argThat((Message message) -> 
            message.getReceiverId().equals(2001L) && 
            message.getReceiverName().equals("User-2001")
        ));
    }

    @Test
    @DisplayName("借用统计 - 按借用人统计")
    void testBorrowStatistics() {
        // Given
        when(borrowMapper.countByBorrower(2001L)).thenReturn(5L);

        // When
        Long count = borrowService.countByBorrower(2001L);

        // Then
        assertThat(count).isEqualTo(5L);
        verify(borrowMapper).countByBorrower(2001L);
    }
}
