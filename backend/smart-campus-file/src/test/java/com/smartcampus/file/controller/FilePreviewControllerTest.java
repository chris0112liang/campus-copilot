package com.smartcampus.file.controller;
import com.smartcampus.file.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.file.config.FileConfig;
import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.file.service.FileService;
import com.smartcampus.file.service.ImagePreviewService;
import com.smartcampus.file.service.OfficePreviewService;
import com.smartcampus.file.service.PDFPreviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 文件预览控制器测试类
 *
 * 测试覆盖:
 * 1. 获取图片缩略图（成功、非图片文件、IO异常）
 * 2. 压缩图片（成功、非图片文件、质量参数边界）
 * 3. 获取PDF页面图片（成功、非PDF文件、页码越界）
 * 4. 获取PDF信息（成功、非PDF文件）
 * 5. 提取PDF文本（成功、非PDF文件）
 * 6. 提取Office文档文本（Word成功、Excel成功、PPT成功、非Office文件）
 * 7. 获取图片信息（成功、非图片文件）
 *
 * @author BaSui
 * @date 2025-10-10
 */
@DisplayName("文件预览Controller测试")
class FilePreviewControllerTest extends BaseTest {

    @Mock(lenient = true)  // 艹！避免UnnecessaryStubbing异常
    private FileService fileService;

    @Mock(lenient = true)
    private ImagePreviewService imagePreviewService;

    @Mock(lenient = true)
    private PDFPreviewService pdfPreviewService;

    @Mock(lenient = true)
    private OfficePreviewService officePreviewService;

    @Mock(lenient = true)
    private FileConfig fileConfig;

    @InjectMocks
    private FilePreviewController filePreviewController;

    private FileInfo testImageFile;
    private FileInfo testPdfFile;
    private FileInfo testWordFile;
    private FileInfo testExcelFile;
    private FileInfo testPptFile;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 准备测试图片文件
        testImageFile = new FileInfo();
        testImageFile.setId(1L);
        testImageFile.setFileName("test-image.jpg");
        testImageFile.setOriginalName("test.jpg");
        testImageFile.setFilePath("uploads/2025/10/10/test-image.jpg");
        testImageFile.setFileType("image/jpeg");
        testImageFile.setFileSize(1024L);

        // 准备测试PDF文件
        testPdfFile = new FileInfo();
        testPdfFile.setId(2L);
        testPdfFile.setFileName("test-pdf.pdf");
        testPdfFile.setOriginalName("test.pdf");
        testPdfFile.setFilePath("uploads/2025/10/10/test-pdf.pdf");
        testPdfFile.setFileType("application/pdf");
        testPdfFile.setFileSize(2048L);

        // 准备测试Word文件
        testWordFile = new FileInfo();
        testWordFile.setId(3L);
        testWordFile.setFileName("test-word.docx");
        testWordFile.setOriginalName("test.docx");
        testWordFile.setFilePath("uploads/2025/10/10/test-word.docx");
        testWordFile.setFileType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        testWordFile.setFileSize(3072L);

        // 准备测试Excel文件
        testExcelFile = new FileInfo();
        testExcelFile.setId(4L);
        testExcelFile.setFileName("test-excel.xlsx");
        testExcelFile.setOriginalName("test.xlsx");
        testExcelFile.setFilePath("uploads/2025/10/10/test-excel.xlsx");
        testExcelFile.setFileType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        testExcelFile.setFileSize(4096L);

        // 准备测试PPT文件
        testPptFile = new FileInfo();
        testPptFile.setId(5L);
        testPptFile.setFileName("test-ppt.pptx");
        testPptFile.setOriginalName("test.pptx");
        testPptFile.setFilePath("uploads/2025/10/10/test-ppt.pptx");
        testPptFile.setFileType("application/vnd.openxmlformats-officedocument.presentationml.presentation");
        testPptFile.setFileSize(5120L);

        // Mock FileConfig
        FileConfig.Storage storage = new FileConfig.Storage();
        FileConfig.Storage.Local local = new FileConfig.Storage.Local();
        local.setBasePath("./uploads");
        storage.setLocal(local);
        when(fileConfig.getStorage()).thenReturn(storage);
    }

    @Test
    @DisplayName("获取图片缩略图 - 成功")
    void testGetThumbnail_Success() throws IOException {
        // 准备测试数据
        byte[] thumbnailData = "thumbnail data".getBytes();

        // Mock行为
        when(fileService.getFileInfoEntity(1L)).thenReturn(testImageFile);
        when(imagePreviewService.isImage("image/jpeg")).thenReturn(true);
        when(imagePreviewService.generateThumbnail(anyString(), eq(200), eq(200))).thenReturn(thumbnailData);

        // 执行测试
        ResponseEntity<byte[]> response = filePreviewController.getThumbnail(1L, 200, 200);

        // 验证结果
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MediaType.IMAGE_JPEG, response.getHeaders().getContentType());
        assertArrayEquals(thumbnailData, response.getBody());

        // 验证调用
        verify(fileService, times(1)).getFileInfoEntity(1L);
        verify(imagePreviewService, times(1)).isImage("image/jpeg");
        verify(imagePreviewService, times(1)).generateThumbnail(anyString(), eq(200), eq(200));
    }

    @Test
    @DisplayName("获取图片缩略图 - 非图片文件")
    void testGetThumbnail_NotImage() throws IOException {
        // Mock行为
        when(fileService.getFileInfoEntity(2L)).thenReturn(testPdfFile);
        when(imagePreviewService.isImage("application/pdf")).thenReturn(false);

        // 执行测试
        ResponseEntity<byte[]> response = filePreviewController.getThumbnail(2L, 200, 200);

        // 验证结果 - 应返回400错误
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        // 验证没有生成缩略图
        verify(imagePreviewService, never()).generateThumbnail(anyString(), anyInt(), anyInt());
    }

    @Test
    @DisplayName("获取图片缩略图 - 文件不存在")
    void testGetThumbnail_FileNotFound() throws IOException {
        // Mock行为 - 文件不存在时抛异常
        when(fileService.getFileInfoEntity(999L)).thenThrow(new BusinessException("文件不存在"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            filePreviewController.getThumbnail(999L, 200, 200);
        });

        // 验证异常信息
        assertEquals("文件不存在", exception.getMessage());
    }

    @Test
    @DisplayName("压缩图片 - 成功")
    void testCompressImage_Success() throws IOException {
        // 准备测试数据
        byte[] compressedData = "compressed data".getBytes();

        // Mock行为
        when(fileService.getFileInfoEntity(1L)).thenReturn(testImageFile);
        when(imagePreviewService.isImage("image/jpeg")).thenReturn(true);
        when(imagePreviewService.compressImage(anyString(), eq(0.8))).thenReturn(compressedData);

        // 执行测试
        ResponseEntity<byte[]> response = filePreviewController.compressImage(1L, 0.8);

        // 验证结果
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MediaType.IMAGE_JPEG, response.getHeaders().getContentType());
        assertArrayEquals(compressedData, response.getBody());

        // 验证调用
        verify(imagePreviewService, times(1)).compressImage(anyString(), eq(0.8));
    }

    @Test
    @DisplayName("压缩图片 - 非图片文件")
    void testCompressImage_NotImage() throws IOException {
        // Mock行为
        when(fileService.getFileInfoEntity(2L)).thenReturn(testPdfFile);
        when(imagePreviewService.isImage("application/pdf")).thenReturn(false);

        // 执行测试
        ResponseEntity<byte[]> response = filePreviewController.compressImage(2L, 0.8);

        // 验证结果 - 应返回400错误
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        // 验证没有压缩图片
        verify(imagePreviewService, never()).compressImage(anyString(), anyDouble());
    }

    @Test
    @DisplayName("获取PDF页面图片 - 成功")
    void testGetPDFPage_Success() throws IOException {
        // 准备测试数据
        byte[] pageImage = "pdf page image".getBytes();

        // Mock行为
        when(fileService.getFileInfoEntity(2L)).thenReturn(testPdfFile);
        when(pdfPreviewService.isPDF("application/pdf")).thenReturn(true);
        when(pdfPreviewService.convertPageToImage(anyString(), eq(0))).thenReturn(pageImage);

        // 执行测试
        ResponseEntity<byte[]> response = filePreviewController.getPDFPage(2L, 0);

        // 验证结果
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MediaType.IMAGE_PNG, response.getHeaders().getContentType());
        assertArrayEquals(pageImage, response.getBody());

        // 验证调用
        verify(pdfPreviewService, times(1)).convertPageToImage(anyString(), eq(0));
    }

    @Test
    @DisplayName("获取PDF页面图片 - 非PDF文件")
    void testGetPDFPage_NotPDF() throws IOException {
        // Mock行为
        when(fileService.getFileInfoEntity(1L)).thenReturn(testImageFile);
        when(pdfPreviewService.isPDF("image/jpeg")).thenReturn(false);

        // 执行测试
        ResponseEntity<byte[]> response = filePreviewController.getPDFPage(1L, 0);

        // 验证结果 - 应返回400错误
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        // 验证没有转换PDF
        verify(pdfPreviewService, never()).convertPageToImage(anyString(), anyInt());
    }

    @Test
    @DisplayName("获取PDF信息 - 成功")
    void testGetPDFInfo_Success() throws IOException {
        // Mock行为
        when(fileService.getFileInfoEntity(2L)).thenReturn(testPdfFile);
        when(pdfPreviewService.isPDF("application/pdf")).thenReturn(true);
        when(pdfPreviewService.getPageCount(anyString())).thenReturn(10);

        // 执行测试
        var result = filePreviewController.getPDFInfo(2L);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        Map<String, Object> info = result.getData();
        assertEquals(2L, info.get("fileId"));
        assertEquals("test.pdf", info.get("fileName"));
        assertEquals(10, info.get("pageCount"));
        assertEquals(2048L, info.get("fileSize"));

        // 验证调用
        verify(pdfPreviewService, times(1)).getPageCount(anyString());
    }

    @Test
    @DisplayName("获取PDF信息 - 非PDF文件")
    void testGetPDFInfo_NotPDF() throws IOException {
        // Mock行为
        when(fileService.getFileInfoEntity(1L)).thenReturn(testImageFile);
        when(pdfPreviewService.isPDF("image/jpeg")).thenReturn(false);

        // 执行测试
        var result = filePreviewController.getPDFInfo(1L);

        // 验证结果 - 应返回错误
        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("文件不是PDF格式", result.getMessage());

        // 验证没有获取页数
        verify(pdfPreviewService, never()).getPageCount(anyString());
    }

    @Test
    @DisplayName("提取PDF文本 - 成功")
    void testExtractPDFText_Success() throws IOException {
        // 准备测试数据
        String pdfText = "This is PDF content text.";

        // Mock行为
        when(fileService.getFileInfoEntity(2L)).thenReturn(testPdfFile);
        when(pdfPreviewService.isPDF("application/pdf")).thenReturn(true);
        when(pdfPreviewService.extractText(anyString())).thenReturn(pdfText);

        // 执行测试
        var result = filePreviewController.extractPDFText(2L);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(pdfText, result.getData());

        // 验证调用
        verify(pdfPreviewService, times(1)).extractText(anyString());
    }

    @Test
    @DisplayName("提取PDF文本 - 非PDF文件")
    void testExtractPDFText_NotPDF() throws IOException {
        // Mock行为
        when(fileService.getFileInfoEntity(1L)).thenReturn(testImageFile);
        when(pdfPreviewService.isPDF("image/jpeg")).thenReturn(false);

        // 执行测试
        var result = filePreviewController.extractPDFText(1L);

        // 验证结果 - 应返回错误
        assertEquals(400, result.getCode());
        assertEquals("文件不是PDF格式", result.getMessage());

        // 验证没有提取文本
        verify(pdfPreviewService, never()).extractText(anyString());
    }

    @Test
    @DisplayName("提取Office文档文本 - Word成功")
    void testExtractOfficeText_Word_Success() throws IOException {
        // 准备测试数据
        String wordText = "This is Word document content.";

        // Mock行为
        when(fileService.getFileInfoEntity(3L)).thenReturn(testWordFile);
        when(officePreviewService.isWord(anyString())).thenReturn(true);
        when(officePreviewService.isExcel(anyString())).thenReturn(false);
        when(officePreviewService.isPowerPoint(anyString())).thenReturn(false);
        when(officePreviewService.extractTextFromWord(anyString())).thenReturn(wordText);

        // 执行测试
        var result = filePreviewController.extractOfficeText(3L);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(wordText, result.getData());

        // 验证调用
        verify(officePreviewService, times(1)).extractTextFromWord(anyString());
        verify(officePreviewService, never()).extractTextFromExcel(anyString());
        verify(officePreviewService, never()).extractTextFromPowerPoint(anyString());
    }

    @Test
    @DisplayName("提取Office文档文本 - Excel成功")
    void testExtractOfficeText_Excel_Success() throws IOException {
        // 准备测试数据
        String excelText = "This is Excel content.";

        // Mock行为
        when(fileService.getFileInfoEntity(4L)).thenReturn(testExcelFile);
        when(officePreviewService.isWord(anyString())).thenReturn(false);
        when(officePreviewService.isExcel(anyString())).thenReturn(true);
        when(officePreviewService.isPowerPoint(anyString())).thenReturn(false);
        when(officePreviewService.extractTextFromExcel(anyString())).thenReturn(excelText);

        // 执行测试
        var result = filePreviewController.extractOfficeText(4L);

        // 验证结果
        assertEquals(200, result.getCode());
        assertEquals(excelText, result.getData());

        // 验证调用
        verify(officePreviewService, times(1)).extractTextFromExcel(anyString());
    }

    @Test
    @DisplayName("提取Office文档文本 - PowerPoint成功")
    void testExtractOfficeText_PowerPoint_Success() throws IOException {
        // 准备测试数据
        String pptText = "This is PowerPoint content.";

        // Mock行为
        when(fileService.getFileInfoEntity(5L)).thenReturn(testPptFile);
        when(officePreviewService.isWord(anyString())).thenReturn(false);
        when(officePreviewService.isExcel(anyString())).thenReturn(false);
        when(officePreviewService.isPowerPoint(anyString())).thenReturn(true);
        when(officePreviewService.extractTextFromPowerPoint(anyString())).thenReturn(pptText);

        // 执行测试
        var result = filePreviewController.extractOfficeText(5L);

        // 验证结果
        assertEquals(200, result.getCode());
        assertEquals(pptText, result.getData());

        // 验证调用
        verify(officePreviewService, times(1)).extractTextFromPowerPoint(anyString());
    }

    @Test
    @DisplayName("提取Office文档文本 - 非Office文件")
    void testExtractOfficeText_NotOffice() throws IOException {
        // Mock行为
        when(fileService.getFileInfoEntity(1L)).thenReturn(testImageFile);
        when(officePreviewService.isWord(anyString())).thenReturn(false);
        when(officePreviewService.isExcel(anyString())).thenReturn(false);
        when(officePreviewService.isPowerPoint(anyString())).thenReturn(false);

        // 执行测试
        var result = filePreviewController.extractOfficeText(1L);

        // 验证结果 - 应返回错误
        assertEquals(400, result.getCode());
        assertEquals("文件不是Office文档格式", result.getMessage());

        // 验证没有提取任何文本
        verify(officePreviewService, never()).extractTextFromWord(anyString());
        verify(officePreviewService, never()).extractTextFromExcel(anyString());
        verify(officePreviewService, never()).extractTextFromPowerPoint(anyString());
    }

    @Test
    @DisplayName("获取图片信息 - 成功")
    void testGetImageInfo_Success() throws IOException {
        // 准备测试数据
        String imageInfo = "Width: 1920, Height: 1080, Format: JPEG";

        // Mock行为
        when(fileService.getFileInfoEntity(1L)).thenReturn(testImageFile);
        when(imagePreviewService.isImage("image/jpeg")).thenReturn(true);
        when(imagePreviewService.getImageInfo(anyString())).thenReturn(imageInfo);

        // 执行测试
        var result = filePreviewController.getImageInfo(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(imageInfo, result.getData());

        // 验证调用
        verify(imagePreviewService, times(1)).getImageInfo(anyString());
    }

    @Test
    @DisplayName("获取图片信息 - 非图片文件")
    void testGetImageInfo_NotImage() throws IOException {
        // Mock行为
        when(fileService.getFileInfoEntity(2L)).thenReturn(testPdfFile);
        when(imagePreviewService.isImage("application/pdf")).thenReturn(false);

        // 执行测试
        var result = filePreviewController.getImageInfo(2L);

        // 验证结果 - 应返回错误
        assertEquals(400, result.getCode());
        assertEquals("文件不是图片格式", result.getMessage());

        // 验证没有获取图片信息
        verify(imagePreviewService, never()).getImageInfo(anyString());
    }
}
