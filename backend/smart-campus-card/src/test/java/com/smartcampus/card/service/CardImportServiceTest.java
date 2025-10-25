package com.smartcampus.card.service;

import com.alibaba.excel.EasyExcel;
import com.smartcampus.card.dto.CardImportDTO;
import com.smartcampus.card.entity.Card;
import com.smartcampus.card.mapper.CardMapper;
import com.smartcampus.card.service.impl.CardServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 一卡通批量导入测试
 *
 * @author BaSui
 * @date 2025-10-15
 * @description TDD实现一卡通批量导入功能
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("一卡通批量导入功能测试")
class CardImportServiceTest {

    @Mock
    private CardMapper cardMapper;

    @InjectMocks
    private CardServiceImpl cardService;

    @TempDir
    Path tempDir;

    private String testExcelFile;

    @BeforeEach
    public void setUp() {
        // 创建测试Excel文件
        try {
            testExcelFile = createTestExcelFile();
        } catch (IOException e) {
            throw new RuntimeException("创建测试Excel文件失败", e);
        }
    }

    @Test
    @DisplayName("批量导入 - 成功导入所有数据")
    void testImportCards_Success() {
        // Mock: 所有用户都不存在卡片
        when(cardMapper.selectCount(any())).thenReturn(0L);
        when(cardMapper.insert(any(Card.class))).thenReturn(1);

        // 执行导入
        Integer count = cardService.importCards(testExcelFile);

        // 验证结果
        assertEquals(3, count, "应该成功导入3条记录");
        verify(cardMapper, times(3)).selectCount(any());
        verify(cardMapper, times(3)).insert(any(Card.class));
    }

    @Test
    @DisplayName("批量导入 - 部分用户已有卡片，跳过")
    void testImportCards_PartialSkip() {
        // Mock: 第一个用户已有卡片，其他没有
        when(cardMapper.selectCount(any())).thenReturn(1L, 0L, 0L);
        when(cardMapper.insert(any(Card.class))).thenReturn(1);

        // 执行导入
        Integer count = cardService.importCards(testExcelFile);

        // 验证结果：只导入了2条（第一条跳过）
        assertEquals(2, count, "应该成功导入2条记录（跳过1条）");
        verify(cardMapper, times(3)).selectCount(any());
        verify(cardMapper, times(2)).insert(any(Card.class));
    }

    @Test
    @DisplayName("批量导入 - 空内容")
    void testImportCards_FileNotFound() {
        // 执行并验证异常（传入空字符串）
        BusinessException exception = assertThrows(BusinessException.class,
                () -> cardService.importCards(""));

        assertTrue(exception.getMessage().contains("内容为空"));
    }

    @Test
    @DisplayName("批量导入 - Excel文件为空")
    void testImportCards_EmptyFile() throws IOException {
        // 创建空的Excel文件
        String emptyFile = createEmptyExcelFile();

        // 执行导入
        Integer count = cardService.importCards(emptyFile);

        // 验证结果：导入0条
        assertEquals(0, count, "空文件应该导入0条记录");
        verify(cardMapper, never()).insert(any(Card.class));
    }

    @Test
    @DisplayName("批量导入 - 数据验证失败")
    void testImportCards_ValidationFailed() throws IOException {
        // 创建包含无效数据的Excel文件
        String invalidFile = createInvalidExcelFile();

        // Mock数据库操作
        when(cardMapper.selectCount(any())).thenReturn(0L);
        when(cardMapper.insert(any(Card.class))).thenReturn(1);

        // 执行导入
        Integer count = cardService.importCards(invalidFile);

        // 验证：跳过无效记录，只导入有效记录
        assertTrue(count < 3, "应该跳过无效记录");
    }

    @Test
    @DisplayName("批量导入 - 数据库插入失败")
    void testImportCards_InsertFailed() {
        // Mock: 数据库插入失败
        when(cardMapper.selectCount(any())).thenReturn(0L);
        when(cardMapper.insert(any(Card.class))).thenThrow(new RuntimeException("数据库错误"));

        // 执行导入（应该捕获异常并继续）
        Integer count = cardService.importCards(testExcelFile);

        // 验证：即使有错误，也返回成功导入的数量（0）
        assertEquals(0, count);
    }

    /**
     * 创建测试Excel文件
     */
    private String createTestExcelFile() throws IOException {
        File file = tempDir.resolve("test_cards.xlsx").toFile();
        
        List<CardImportDTO> dataList = new ArrayList<>();
        
        CardImportDTO dto1 = new CardImportDTO();
        dto1.setStudentNo("2021001");
        dto1.setStudentName("张三");
        dto1.setCardNo("CARD001");
        dto1.setInitialBalance(new BigDecimal("100.00"));
        dto1.setCardType("STUDENT");
        dataList.add(dto1);
        
        CardImportDTO dto2 = new CardImportDTO();
        dto2.setStudentNo("2021002");
        dto2.setStudentName("李四");
        dto2.setCardNo("CARD002");
        dto2.setInitialBalance(new BigDecimal("200.00"));
        dto2.setCardType("STUDENT");
        dataList.add(dto2);
        
        CardImportDTO dto3 = new CardImportDTO();
        dto3.setStudentNo("2021003");
        dto3.setStudentName("王五");
        dto3.setCardNo("CARD003");
        dto3.setInitialBalance(new BigDecimal("150.00"));
        dto3.setCardType("TEACHER");
        dataList.add(dto3);
        
        EasyExcel.write(file, CardImportDTO.class)
                .sheet("一卡通数据")
                .doWrite(dataList);
        
        return file.getAbsolutePath();
    }

    /**
     * 创建空Excel文件
     */
    private String createEmptyExcelFile() throws IOException {
        File file = tempDir.resolve("empty_cards.xlsx").toFile();
        
        EasyExcel.write(file, CardImportDTO.class)
                .sheet("一卡通数据")
                .doWrite(new ArrayList<>());
        
        return file.getAbsolutePath();
    }

    /**
     * 创建包含无效数据的Excel文件
     */
    private String createInvalidExcelFile() throws IOException {
        File file = tempDir.resolve("invalid_cards.xlsx").toFile();
        
        List<CardImportDTO> dataList = new ArrayList<>();
        
        // 有效记录
        CardImportDTO dto1 = new CardImportDTO();
        dto1.setStudentNo("2021001");
        dto1.setStudentName("张三");
        dto1.setCardNo("CARD001");
        dto1.setInitialBalance(new BigDecimal("100.00"));
        dto1.setCardType("STUDENT");
        dataList.add(dto1);
        
        // 无效记录：缺少学号
        CardImportDTO dto2 = new CardImportDTO();
        dto2.setStudentName("李四");
        dto2.setCardNo("CARD002");
        dto2.setInitialBalance(new BigDecimal("200.00"));
        dataList.add(dto2);
        
        // 无效记录：余额为负数
        CardImportDTO dto3 = new CardImportDTO();
        dto3.setStudentNo("2021003");
        dto3.setStudentName("王五");
        dto3.setCardNo("CARD003");
        dto3.setInitialBalance(new BigDecimal("-50.00"));
        dto3.setCardType("STUDENT");
        dataList.add(dto3);
        
        EasyExcel.write(file, CardImportDTO.class)
                .sheet("一卡通数据")
                .doWrite(dataList);
        
        return file.getAbsolutePath();
    }
}
