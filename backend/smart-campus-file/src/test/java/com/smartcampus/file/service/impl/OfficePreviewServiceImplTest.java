package com.smartcampus.file.service.impl;
import com.smartcampus.common.test.BaseUnitTest;

import com.smartcampus.common.core.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Office文档预览服务测试类
 *
 * @author BaSui
 * @date 2025-10-10
 */
class OfficePreviewServiceImplTest extends BaseUnitTest {

    @InjectMocks
    private OfficePreviewServiceImpl officePreviewService;

    @BeforeEach
    public void setUp() {
        super.setUp();
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试是否为Word文档
     */
    @Test
    void testIsWord_DOC() {
        assertTrue(officePreviewService.isWord("application/msword"));
    }

    /**
     * 测试是否为Word文档 - DOCX
     */
    @Test
    void testIsWord_DOCX() {
        assertTrue(officePreviewService.isWord("application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
    }

    /**
     * 测试是否为Word文档 - 非Word类型
     */
    @Test
    void testIsWord_NotWord() {
        assertFalse(officePreviewService.isWord("application/pdf"));
    }

    /**
     * 测试是否为Excel文档
     */
    @Test
    void testIsExcel_XLS() {
        assertTrue(officePreviewService.isExcel("application/vnd.ms-excel"));
    }

    /**
     * 测试是否为Excel文档 - XLSX
     */
    @Test
    void testIsExcel_XLSX() {
        assertTrue(officePreviewService.isExcel("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }

    /**
     * 测试是否为PowerPoint文档
     */
    @Test
    void testIsPowerPoint_PPT() {
        assertTrue(officePreviewService.isPowerPoint("application/vnd.ms-powerpoint"));
    }

    /**
     * 测试是否为PowerPoint文档 - PPTX
     */
    @Test
    void testIsPowerPoint_PPTX() {
        assertTrue(officePreviewService.isPowerPoint("application/vnd.openxmlformats-officedocument.presentationml.presentation"));
    }

    /**
     * 测试是否为Office文档
     */
    @Test
    void testIsOfficeDocument_Word() {
        assertTrue(officePreviewService.isOfficeDocument("application/msword"));
    }

    /**
     * 测试是否为Office文档 - Excel
     */
    @Test
    void testIsOfficeDocument_Excel() {
        assertTrue(officePreviewService.isOfficeDocument("application/vnd.ms-excel"));
    }

    /**
     * 测试是否为Office文档 - 非Office类型
     */
    @Test
    void testIsOfficeDocument_NotOffice() {
        assertFalse(officePreviewService.isOfficeDocument("application/pdf"));
    }

    /**
     * 测试提取Word文本 - 文件不存在
     */
    @Test
    void testExtractTextFromWord_FileNotExists() {
        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            officePreviewService.extractTextFromWord("/nonexistent/path/file.docx");
        });
    }

    /**
     * 测试提取Excel文本 - 文件不存在
     */
    @Test
    void testExtractTextFromExcel_FileNotExists() {
        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            officePreviewService.extractTextFromExcel("/nonexistent/path/file.xlsx");
        });
    }

    /**
     * 测试提取PowerPoint文本 - 文件不存在
     */
    @Test
    void testExtractTextFromPowerPoint_FileNotExists() {
        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            officePreviewService.extractTextFromPowerPoint("/nonexistent/path/file.pptx");
        });
    }

    /**
     * 测试提取Word文本 - 空路径
     */
    @Test
    void testExtractTextFromWord_NullPath() {
        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            officePreviewService.extractTextFromWord(null);
        });

        assertTrue(exception.getMessage().contains("Word路径不能为空"));
    }
}
