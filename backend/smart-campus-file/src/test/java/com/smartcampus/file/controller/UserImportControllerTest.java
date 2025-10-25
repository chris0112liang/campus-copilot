package com.smartcampus.file.controller;
import com.smartcampus.common.test.BaseUnitTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.file.dto.ImportResultDTO;
import com.smartcampus.file.service.UserImportService;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 用户批量导入控制器测试类
 *
 * 测试覆盖:
 * 1. 下载导入模板（成功）
 * 2. 批量导入用户（成功、部分失败、全部失败、文件格式错误）
 * 3. 导出导入结果（成功）
 *
 * @author BaSui
 * @date 2025-10-10
 */
@DisplayName("用户批量导入Controller测试")
class UserImportControllerTest extends BaseUnitTest {

    @Mock(lenient = true)  // 艹！避免UnnecessaryStubbing异常
    private UserImportService userImportService;

    @InjectMocks
    private UserImportController userImportController;

    @Mock(lenient = true)
    private HttpServletResponse response;

    @Mock(lenient = true)
    private ServletOutputStream outputStream;

    private MockMultipartFile testExcel;
    private ImportResultDTO testResult;

    @BeforeEach
    public void setUp() {
        // 准备测试Excel文件
        testExcel = new MockMultipartFile(
                "file",
                "users.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "excel content".getBytes()
        );

        // 准备测试导入结果
        testResult = new ImportResultDTO();
        testResult.setTotalCount(10);
        testResult.setSuccessCount(8);
        testResult.setFailCount(2); // 艹，修正为failCount
        testResult.setErrors(Arrays.asList(
                "第3行：手机号码格式不正确",
                "第5行：邮箱格式不正确"
        ));

        // Mock ServletOutputStream
        try {
            when(response.getOutputStream()).thenReturn(outputStream);
        } catch (IOException e) {
            throw new RuntimeException("Mock设置失败", e);
        }
    }

    @Test
    @DisplayName("下载导入模板 - 成功")
    void testDownloadTemplate_Success() throws IOException {
        // 执行测试
        userImportController.downloadTemplate(response);

        // 验证响应头设置
        verify(response, times(1)).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(response, times(1)).setCharacterEncoding("utf-8");
        verify(response, times(1)).setHeader(eq("Content-Disposition"), anyString());
        verify(response, times(1)).getOutputStream();
    }

    @Test
    @DisplayName("批量导入用户 - 全部成功")
    void testImportUsers_AllSuccess() {
        // 准备导入结果 - 全部成功
        ImportResultDTO successResult = new ImportResultDTO();
        successResult.setTotalCount(10);
        successResult.setSuccessCount(10);
        successResult.setFailCount(0); // 艹，修正为failCount
        successResult.setErrors(Arrays.asList());

        // Mock行为
        when(userImportService.importUsers(any())).thenReturn(successResult);

        // 执行测试
        var result = userImportController.importUsers(testExcel);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(10, result.getData().getTotalCount());
        assertEquals(10, result.getData().getSuccessCount());
        assertEquals(0, result.getData().getFailCount()); // 艹，修正为failCount
        assertTrue(result.getData().getErrors().isEmpty());

        // 验证调用
        verify(userImportService, times(1)).importUsers(any());
    }

    @Test
    @DisplayName("批量导入用户 - 部分失败")
    void testImportUsers_PartialFailure() {
        // Mock行为
        when(userImportService.importUsers(any())).thenReturn(testResult);

        // 执行测试
        var result = userImportController.importUsers(testExcel);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(10, result.getData().getTotalCount());
        assertEquals(8, result.getData().getSuccessCount());
        assertEquals(2, result.getData().getFailCount()); // 艹，修正为failCount
        assertEquals(2, result.getData().getErrors().size());

        // 验证调用
        verify(userImportService, times(1)).importUsers(any());
    }

    @Test
    @DisplayName("批量导入用户 - 全部失败")
    void testImportUsers_AllFailure() {
        // 准备导入结果 - 全部失败
        ImportResultDTO failureResult = new ImportResultDTO();
        failureResult.setTotalCount(5);
        failureResult.setSuccessCount(0);
        failureResult.setFailCount(5); // 艹，修正为failCount
        failureResult.setErrors(Arrays.asList(
                "第1行：用户名不能为空",
                "第2行：真实姓名不能为空",
                "第3行：手机号码格式不正确",
                "第4行：邮箱格式不正确",
                "第5行：角色代码无效"
        ));

        // Mock行为
        when(userImportService.importUsers(any())).thenReturn(failureResult);

        // 执行测试
        var result = userImportController.importUsers(testExcel);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(5, result.getData().getTotalCount());
        assertEquals(0, result.getData().getSuccessCount());
        assertEquals(5, result.getData().getFailCount()); // 艹，修正为failCount
        assertEquals(5, result.getData().getErrors().size());

        // 验证调用
        verify(userImportService, times(1)).importUsers(any());
    }

    @Test
    @DisplayName("批量导入用户 - 文件为空")
    void testImportUsers_EmptyFile() {
        // 准备空文件
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file", "", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", new byte[0]);

        // Mock行为 - 文件为空时抛异常
        when(userImportService.importUsers(any()))
                .thenThrow(new BusinessException("文件不能为空"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userImportController.importUsers(emptyFile);
        });

        // 验证异常信息
        assertEquals("文件不能为空", exception.getMessage());

        // 验证调用
        verify(userImportService, times(1)).importUsers(any());
    }

    @Test
    @DisplayName("批量导入用户 - 文件格式错误")
    void testImportUsers_InvalidFileFormat() {
        // 准备错误格式文件
        MockMultipartFile invalidFile = new MockMultipartFile(
                "file", "users.txt", "text/plain", "not an excel file".getBytes());

        // Mock行为 - 文件格式错误时抛异常
        when(userImportService.importUsers(any()))
                .thenThrow(new BusinessException("文件格式不正确，请上传Excel文件"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userImportController.importUsers(invalidFile);
        });

        // 验证异常信息
        assertEquals("文件格式不正确，请上传Excel文件", exception.getMessage());
    }

    @Test
    @DisplayName("批量导入用户 - Excel读取异常")
    void testImportUsers_ExcelReadException() {
        // Mock行为 - Excel读取异常
        when(userImportService.importUsers(any()))
                .thenThrow(new BusinessException("Excel文件读取失败"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userImportController.importUsers(testExcel);
        });

        // 验证异常信息
        assertEquals("Excel文件读取失败", exception.getMessage());
    }

    @Test
    @DisplayName("导出导入结果 - 成功")
    void testExportImportResult_Success() throws IOException {
        // 准备Mock数据
        byte[] excelData = "export excel data".getBytes();

        // Mock行为
        when(userImportService.exportImportResult(any())).thenReturn(excelData);
        doNothing().when(outputStream).write(any(byte[].class));
        doNothing().when(outputStream).flush();

        // 执行测试
        assertDoesNotThrow(() -> {
            userImportController.exportImportResult(testResult, response);
        });

        // 验证响应头设置
        verify(response, times(1)).setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(response, times(1)).setCharacterEncoding("utf-8");
        verify(response, times(1)).setHeader(eq("Content-Disposition"), anyString());
        verify(response, times(1)).setContentLength(excelData.length);

        // 验证调用
        verify(userImportService, times(1)).exportImportResult(any());
        verify(outputStream, times(1)).write(excelData);
        verify(outputStream, times(1)).flush();
    }

    @Test
    @DisplayName("导出导入结果 - 空结果")
    void testExportImportResult_EmptyResult() throws IOException {
        // 准备空结果
        ImportResultDTO emptyResult = new ImportResultDTO();
        emptyResult.setTotalCount(0);
        emptyResult.setSuccessCount(0);
        emptyResult.setFailCount(0); // 艹，修正为failCount

        byte[] emptyExcelData = "empty excel".getBytes();

        // Mock行为
        when(userImportService.exportImportResult(any())).thenReturn(emptyExcelData);
        doNothing().when(outputStream).write(any(byte[].class));
        doNothing().when(outputStream).flush();

        // 执行测试
        assertDoesNotThrow(() -> {
            userImportController.exportImportResult(emptyResult, response);
        });

        // 验证调用
        verify(userImportService, times(1)).exportImportResult(any());
        verify(outputStream, times(1)).write(emptyExcelData);
    }

    @Test
    @DisplayName("导出导入结果 - 输出流异常")
    void testExportImportResult_OutputStreamException() throws IOException {
        // 准备Mock数据
        byte[] excelData = "excel data".getBytes();

        // Mock行为 - 输出流写入异常
        when(userImportService.exportImportResult(any())).thenReturn(excelData);
        doThrow(new IOException("输出流写入失败")).when(outputStream).write(any(byte[].class));

        // 执行测试并验证异常
        assertThrows(IOException.class, () -> {
            userImportController.exportImportResult(testResult, response);
        });

        // 验证调用
        verify(userImportService, times(1)).exportImportResult(any());
        verify(outputStream, times(1)).write(excelData);
    }
}
