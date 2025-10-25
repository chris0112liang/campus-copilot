package com.smartcampus.file.service.impl;
import com.smartcampus.common.test.BaseUnitTest;

import com.smartcampus.common.core.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PDF预览服务测试类
 *
 * @author BaSui
 * @date 2025-10-10
 */
class PDFPreviewServiceImplTest extends BaseUnitTest {

    @InjectMocks
    private PDFPreviewServiceImpl pdfPreviewService;

    @BeforeEach
    public void setUp() {
        super.setUp();
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试是否为PDF
     */
    @Test
    void testIsPDF_Valid() {
        assertTrue(pdfPreviewService.isPDF("application/pdf"));
    }

    /**
     * 测试是否为PDF - 非PDF类型
     */
    @Test
    void testIsPDF_Invalid() {
        assertFalse(pdfPreviewService.isPDF("application/msword"));
    }

    /**
     * 测试是否为PDF - 空类型
     */
    @Test
    void testIsPDF_Null() {
        assertFalse(pdfPreviewService.isPDF(null));
    }

    /**
     * 测试转换首页为图片 - 文件不存在
     */
    @Test
    void testConvertFirstPageToImage_FileNotExists() {
        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            pdfPreviewService.convertFirstPageToImage("/nonexistent/path/file.pdf");
        });
    }

    /**
     * 测试转换指定页为图片 - 文件不存在
     */
    @Test
    void testConvertPageToImage_FileNotExists() {
        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            pdfPreviewService.convertPageToImage("/nonexistent/path/file.pdf", 0);
        });
    }

    /**
     * 测试转换所有页为图片 - 文件不存在
     */
    @Test
    void testConvertAllPagesToImages_FileNotExists() {
        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            pdfPreviewService.convertAllPagesToImages("/nonexistent/path/file.pdf");
        });
    }

    /**
     * 测试获取页数 - 文件不存在
     */
    @Test
    void testGetPageCount_FileNotExists() {
        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            pdfPreviewService.getPageCount("/nonexistent/path/file.pdf");
        });
    }

    /**
     * 测试提取文本 - 文件不存在
     */
    @Test
    void testExtractText_FileNotExists() {
        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            pdfPreviewService.extractText("/nonexistent/path/file.pdf");
        });
    }

    /**
     * 测试提取文本 - 空路径
     */
    @Test
    void testExtractText_NullPath() {
        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            pdfPreviewService.extractText(null);
        });

        assertTrue(exception.getMessage().contains("PDF路径不能为空"));
    }
}
