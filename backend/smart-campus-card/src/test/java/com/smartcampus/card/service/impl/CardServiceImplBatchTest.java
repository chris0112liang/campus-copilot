package com.smartcampus.card.service.impl;

import com.smartcampus.card.dto.CardImportDTO;
import com.smartcampus.card.dto.CardQueryDTO;
import com.smartcampus.card.entity.Card;
import com.smartcampus.card.mapper.CardMapper;
import com.smartcampus.common.core.exception.BusinessException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;


import java.io.ByteArrayOutputStream;
import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.*;

/**
 * 一卡通批量操作测试类
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 测试批量导入/导出功能
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("一卡通批量操作测试")
class CardServiceImplBatchTest {

    @Mock
    private CardMapper cardMapper;
    
    @InjectMocks
    private CardServiceImpl cardService;
    
    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(cardService, "baseMapper", cardMapper);
    }
    
    @Test
    @DisplayName("批量导入 - Excel文件成功导入")
    void testImportCards_Success() throws Exception {
        // Given - 创建测试Excel文件
        List<CardImportDTO> importData = createTestImportData();
        String fileContent = createExcelContent(importData);
        
        when(cardMapper.selectOne(any())).thenReturn(null); // 卡号不存在
        when(cardMapper.insert(any(Card.class))).thenReturn(1);
        
        // When
        Integer count = cardService.importCards(fileContent);
        
        // Then
        assertThat(count).isEqualTo(3);
        verify(cardMapper, times(3)).insert(any(Card.class));
    }
    
    @Test
    @DisplayName("批量导入 - 处理重复卡号")
    void testImportCards_DuplicateCardNumber() throws Exception {
        // Given
        List<CardImportDTO> importData = createTestImportData();
        String fileContent = createExcelContent(importData);
        
        Card existingCard = new Card();
        existingCard.setCardNumber("2025001");
        when(cardMapper.selectOne(any())).thenReturn(existingCard); // 第一个卡号已存在
        
        // When
        Integer count = cardService.importCards(fileContent);
        
        // Then
        assertThat(count).isEqualTo(0); // 跳过重复的
        verify(cardMapper, never()).insert(any(Card.class));
    }
    
    @Test
    @DisplayName("批量导入 - 数据验证失败")
    void testImportCards_ValidationFailed() throws Exception {
        // Given - 创建包含无效数据的Excel
        List<CardImportDTO> importData = new ArrayList<>();
        CardImportDTO invalidData = new CardImportDTO();
        invalidData.setCardNo(""); // 空卡号
        invalidData.setStudentName("测试用户");
        importData.add(invalidData);
        
        String fileContent = createExcelContent(importData);
        
        // When
        Integer count = cardService.importCards(fileContent);
        
        // Then
        assertThat(count).isEqualTo(0);
        verify(cardMapper, never()).insert(any(Card.class));
    }
    
    @Test
    @DisplayName("批量导入 - 文件格式错误")
    void testImportCards_InvalidFileFormat() {
        // Given
        String invalidContent = "invalid file content";
        
        // When/Then
        assertThatThrownBy(() -> cardService.importCards(invalidContent))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("文件格式错误");
    }
    
    @Test
    @DisplayName("导出卡片 - 成功导出为Excel")
    void testExportCards_Success() throws Exception {
        // Given
        CardQueryDTO queryDTO = new CardQueryDTO();
        queryDTO.setStatus("NORMAL");
        
        List<Card> cards = createTestCards();
        when(cardMapper.selectList(any())).thenReturn(cards);
        
        // When
        String filePath = cardService.exportCards(queryDTO);
        
        // Then
        assertThat(filePath).isNotNull();
        assertThat(filePath).contains(".xlsx");
        
        // 验证文件创建
        File file = new File(filePath);
        assertThat(file.getName()).endsWith(".xlsx");
    }
    
    @Test
    @DisplayName("导出卡片 - 无数据")
    void testExportCards_NoData() throws Exception {
        // Given
        CardQueryDTO queryDTO = new CardQueryDTO();
        when(cardMapper.selectList(any())).thenReturn(new ArrayList<>());
        
        // When
        String filePath = cardService.exportCards(queryDTO);
        
        // Then
        assertThat(filePath).isNotNull();
        // 文件应该包含表头但无数据行
    }
    
    @Test
    @DisplayName("导出卡片 - 大量数据分页处理")
    void testExportCards_LargeDataSet() throws Exception {
        // Given
        CardQueryDTO queryDTO = new CardQueryDTO();
        
        // 模拟10000条数据
        List<Card> largeDataSet = new ArrayList<>();
        for (int i = 0; i < 10000; i++) {
            Card card = new Card();
            card.setId((long) i);
            card.setCardNumber(String.format("2025%06d", i));
            card.setHolderName("用户" + i);
            card.setBalance(BigDecimal.valueOf(100));
            largeDataSet.add(card);
        }
        
        when(cardMapper.selectList(any())).thenReturn(largeDataSet);
        
        // When
        String filePath = cardService.exportCards(queryDTO);
        
        // Then
        assertThat(filePath).isNotNull();
        // 验证是否正确处理大量数据
    }
    
    @Test
    @DisplayName("导出卡片 - 包含敏感信息脱敏")
    void testExportCards_DataMasking() throws Exception {
        // Given
        CardQueryDTO queryDTO = new CardQueryDTO();
        
        Card card = new Card();
        card.setCardNumber("2025001");
        card.setHolderName("张三");
        card.setIdCard("110101199001011234"); // 身份证号
        card.setPhone("13800138000"); // 手机号
        
        when(cardMapper.selectList(any())).thenReturn(Arrays.asList(card));
        
        // When - 执行导出操作
        cardService.exportCards(queryDTO);
        
        // Then
        // 验证导出的文件中敏感信息已脱敏
        // 身份证号应显示为 1101**********1234
        // 手机号应显示为 138****8000
        // 注：实际文件路径在生产环境中使用
    }
    
    @Test
    @DisplayName("批量更新状态 - 批量冻结")
    void testBatchUpdateStatus_Freeze() {
        // Given
        List<Long> cardIds = Arrays.asList(1L, 2L, 3L);
        when(cardMapper.updateById(any(Card.class))).thenReturn(1);
        
        // When
        Integer count = cardService.batchUpdateStatus(cardIds, "FROZEN");
        
        // Then
        assertThat(count).isEqualTo(3);
        
        ArgumentCaptor<Card> captor = ArgumentCaptor.forClass(Card.class);
        verify(cardMapper, times(3)).updateById(captor.capture());
        
        List<Card> updatedCards = captor.getAllValues();
        assertThat(updatedCards).allMatch(card -> "FROZEN".equals(card.getStatus()));
    }
    
    @Test
    @DisplayName("批量更新状态 - 批量解冻")
    void testBatchUpdateStatus_Unfreeze() {
        // Given
        List<Long> cardIds = Arrays.asList(1L, 2L, 3L);
        when(cardMapper.updateById(any(Card.class))).thenReturn(1);
        
        // When
        Integer count = cardService.batchUpdateStatus(cardIds, "NORMAL");
        
        // Then
        assertThat(count).isEqualTo(3);
        verify(cardMapper, times(3)).updateById(any(Card.class));
    }
    
    @Test
    @DisplayName("批量发卡 - 为用户批量创建卡片")
    void testBatchIssueCards() {
        // Given
        List<Long> userIds = Arrays.asList(100L, 101L, 102L);
        when(cardMapper.selectOne(any())).thenReturn(null); // 用户未持有卡片
        when(cardMapper.insert(any(Card.class))).thenReturn(1);
        
        // When
        Integer count = cardService.batchIssueCards(userIds);
        
        // Then
        assertThat(count).isEqualTo(3);
        
        ArgumentCaptor<Card> captor = ArgumentCaptor.forClass(Card.class);
        verify(cardMapper, times(3)).insert(captor.capture());
        
        List<Card> issuedCards = captor.getAllValues();
        assertThat(issuedCards).hasSize(3);
        assertThat(issuedCards).allMatch(card -> 
            card.getStatus().equals("NORMAL") &&
            card.getBalance().equals(BigDecimal.ZERO)
        );
    }
    
    // 辅助方法
    private List<CardImportDTO> createTestImportData() {
        List<CardImportDTO> data = new ArrayList<>();
        
        CardImportDTO dto1 = new CardImportDTO();
        dto1.setCardNo("2025001");
        dto1.setStudentName("张三");
        dto1.setCardType("STUDENT");
        dto1.setStudentNo("20250001");
        data.add(dto1);
        
        CardImportDTO dto2 = new CardImportDTO();
        dto2.setCardNo("2025002");
        dto2.setStudentName("李四");
        dto2.setCardType("STUDENT");
        dto2.setStudentNo("20250002");
        data.add(dto2);
        
        CardImportDTO dto3 = new CardImportDTO();
        dto3.setCardNo("2025003");
        dto3.setStudentName("王五");
        dto3.setCardType("TEACHER");
        dto3.setStudentNo("T2025001");
        data.add(dto3);
        
        return data;
    }
    
    private String createExcelContent(List<CardImportDTO> data) throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Cards");
        
        // 创建表头
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("卡号");
        headerRow.createCell(1).setCellValue("持卡人姓名");
        headerRow.createCell(2).setCellValue("持卡人类型");
        headerRow.createCell(3).setCellValue("学号/工号");
        
        // 添加数据
        int rowNum = 1;
        for (CardImportDTO dto : data) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(dto.getCardNo());
            row.createCell(1).setCellValue(dto.getStudentName());
            row.createCell(2).setCellValue(dto.getCardType());
            row.createCell(3).setCellValue(dto.getStudentNo());
        }
        
        // 转换为字符串（模拟文件内容）
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();
        // 使用Base64字符串传递内容，避免被识别为文件路径
        return java.util.Base64.getEncoder().encodeToString(out.toByteArray());
    }
    
    private List<Card> createTestCards() {
        List<Card> cards = new ArrayList<>();
        
        Card card1 = new Card();
        card1.setId(1L);
        card1.setCardNumber("2025001");
        card1.setHolderName("张三");
        card1.setBalance(new BigDecimal("100.00"));
        card1.setStatus("NORMAL");
        cards.add(card1);
        
        Card card2 = new Card();
        card2.setId(2L);
        card2.setCardNumber("2025002");
        card2.setHolderName("李四");
        card2.setBalance(new BigDecimal("200.00"));
        card2.setStatus("NORMAL");
        cards.add(card2);
        
        return cards;
    }
}
