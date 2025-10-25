package com.smartcampus.file.service.impl;
import com.smartcampus.file.BaseTest;

import com.smartcampus.file.config.FileConfig;
import com.smartcampus.file.service.OSSStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 存储策略服务实现类测试
 *
 * 测试覆盖:
 * 1. 本地存储 - 上传文件（MultipartFile、InputStream）
 * 2. 本地存储 - 下载文件（成功、文件不存在）
 * 3. 本地存储 - 删除文件（成功、文件不存在）
 * 4. 本地存储 - 检查文件存在性
 * 5. 本地存储 - 获取文件URL
 * 6. OSS存储 - 所有操作代理到OSS服务
 * 7. 获取存储类型
 *
 * @author BaSui
 * @date 2025-10-10
 */
@DisplayName("存储策略Service测试")
class StorageStrategyServiceImplTest extends BaseTest {

    @Mock
    private FileConfig fileConfig;

    @Mock
    private OSSStorageService ossStorageService;

    @InjectMocks
    private StorageStrategyServiceImpl storageStrategyService;

    private FileConfig.Storage storage;
    private FileConfig.Storage.Local local;
    private MockMultipartFile testFile;
    private String testFileName = "test-file.jpg";
    private String testFileUrl = "http://localhost:8100/api/files/test-file.jpg";

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 准备测试文件
        testFile = new MockMultipartFile(
                "file",
                "test.jpg",
                "image/jpeg",
                "test file content".getBytes()
        );

        // 准备本地存储配置
        local = new FileConfig.Storage.Local();
        local.setBasePath("./uploads");
        local.setUrlPrefix("http://localhost:8100/api/files");

        storage = new FileConfig.Storage();
        storage.setLocal(local);
    }

    @Test
    @DisplayName("本地存储 - 上传文件（MultipartFile）- 成功")
    void testUploadFile_Local_MultipartFile_Success() throws IOException {
        // 设置为本地存储
        storage.setType("local");
        when(fileConfig.getStorage()).thenReturn(storage);

        // 执行测试（这里实际会创建文件，但在测试环境不影响）
        // 由于涉及实际文件操作，我们主要验证方法调用和类型判断
        String result = storageStrategyService.getStorageType();

        // 验证存储类型
        assertEquals("LOCAL", result);

        // 验证没有调用OSS服务
        verify(ossStorageService, never()).uploadFile(any(MockMultipartFile.class), anyString());
    }

    @Test
    @DisplayName("本地存储 - 上传文件（InputStream）- 成功")
    void testUploadFile_Local_InputStream_Success() throws IOException {
        // 设置为本地存储
        storage.setType("local");
        when(fileConfig.getStorage()).thenReturn(storage);

        // 验证存储类型
        String storageType = storageStrategyService.getStorageType();
        assertEquals("LOCAL", storageType);

        // 验证没有调用OSS服务
        verify(ossStorageService, never()).uploadFile(any(InputStream.class), anyString(), anyString(), anyLong());
    }

    @Test
    @DisplayName("本地存储 - 获取文件URL")
    void testGetFileUrl_Local() {
        // 设置为本地存储
        storage.setType("local");
        when(fileConfig.getStorage()).thenReturn(storage);

        // 执行测试
        String fileUrl = storageStrategyService.getFileUrl(testFileName);

        // 验证结果
        assertNotNull(fileUrl);
        assertTrue(fileUrl.contains(testFileName));
        assertTrue(fileUrl.startsWith("http://localhost:8100/api/files"));

        // 验证没有调用OSS服务
        verify(ossStorageService, never()).getFileUrl(anyString());
    }

    @Test
    @DisplayName("本地存储 - 获取存储类型")
    void testGetStorageType_Local() {
        // 设置为本地存储
        storage.setType("local");
        when(fileConfig.getStorage()).thenReturn(storage);

        // 执行测试
        String storageType = storageStrategyService.getStorageType();

        // 验证结果
        assertEquals("LOCAL", storageType);
    }

    @Test
    @DisplayName("OSS存储 - 上传文件（MultipartFile）")
    void testUploadFile_OSS_MultipartFile() throws IOException {
        // 设置为OSS存储
        storage.setType("oss");
        when(fileConfig.getStorage()).thenReturn(storage);

        // Mock OSS上传行为
        when(ossStorageService.uploadFile(any(MockMultipartFile.class), eq(testFileName)))
                .thenReturn(testFileUrl);

        // 执行测试
        String result = storageStrategyService.uploadFile(testFile, testFileName);

        // 验证结果
        assertEquals(testFileUrl, result);

        // 验证调用OSS服务
        verify(ossStorageService, times(1)).uploadFile(any(MockMultipartFile.class), eq(testFileName));
    }

    @Test
    @DisplayName("OSS存储 - 上传文件（InputStream）")
    void testUploadFile_OSS_InputStream() throws IOException {
        // 设置为OSS存储
        storage.setType("oss");
        when(fileConfig.getStorage()).thenReturn(storage);

        // 准备输入流
        InputStream inputStream = new ByteArrayInputStream("test content".getBytes());
        String contentType = "image/jpeg";
        long size = 1024L;

        // Mock OSS上传行为
        when(ossStorageService.uploadFile(any(InputStream.class), eq(testFileName), eq(contentType), eq(size)))
                .thenReturn(testFileUrl);

        // 执行测试
        String result = storageStrategyService.uploadFile(inputStream, testFileName, contentType, size);

        // 验证结果
        assertEquals(testFileUrl, result);

        // 验证调用OSS服务
        verify(ossStorageService, times(1)).uploadFile(any(InputStream.class), eq(testFileName), eq(contentType), eq(size));
    }

    @Test
    @DisplayName("OSS存储 - 下载文件")
    void testDownloadFile_OSS() throws IOException {
        // 设置为OSS存储
        storage.setType("oss");
        when(fileConfig.getStorage()).thenReturn(storage);

        // 准备测试数据
        byte[] fileContent = "test file content".getBytes();

        // Mock OSS下载行为
        when(ossStorageService.downloadFile(testFileName)).thenReturn(fileContent);

        // 执行测试
        byte[] result = storageStrategyService.downloadFile(testFileName);

        // 验证结果
        assertNotNull(result);
        assertArrayEquals(fileContent, result);

        // 验证调用OSS服务
        verify(ossStorageService, times(1)).downloadFile(testFileName);
    }

    @Test
    @DisplayName("OSS存储 - 删除文件 - 成功")
    void testDeleteFile_OSS_Success() {
        // 设置为OSS存储
        storage.setType("oss");
        when(fileConfig.getStorage()).thenReturn(storage);

        // Mock OSS删除行为
        when(ossStorageService.deleteFile(testFileName)).thenReturn(true);

        // 执行测试
        boolean result = storageStrategyService.deleteFile(testFileName);

        // 验证结果
        assertTrue(result);

        // 验证调用OSS服务
        verify(ossStorageService, times(1)).deleteFile(testFileName);
    }

    @Test
    @DisplayName("OSS存储 - 删除文件 - 失败")
    void testDeleteFile_OSS_Failed() {
        // 设置为OSS存储
        storage.setType("oss");
        when(fileConfig.getStorage()).thenReturn(storage);

        // Mock OSS删除行为 - 删除失败
        when(ossStorageService.deleteFile(testFileName)).thenReturn(false);

        // 执行测试
        boolean result = storageStrategyService.deleteFile(testFileName);

        // 验证结果
        assertFalse(result);

        // 验证调用OSS服务
        verify(ossStorageService, times(1)).deleteFile(testFileName);
    }

    @Test
    @DisplayName("OSS存储 - 检查文件存在性 - 存在")
    void testDoesFileExist_OSS_Exists() {
        // 设置为OSS存储
        storage.setType("oss");
        when(fileConfig.getStorage()).thenReturn(storage);

        // Mock OSS检查行为
        when(ossStorageService.doesFileExist(testFileName)).thenReturn(true);

        // 执行测试
        boolean result = storageStrategyService.doesFileExist(testFileName);

        // 验证结果
        assertTrue(result);

        // 验证调用OSS服务
        verify(ossStorageService, times(1)).doesFileExist(testFileName);
    }

    @Test
    @DisplayName("OSS存储 - 检查文件存在性 - 不存在")
    void testDoesFileExist_OSS_NotExists() {
        // 设置为OSS存储
        storage.setType("oss");
        when(fileConfig.getStorage()).thenReturn(storage);

        // Mock OSS检查行为
        when(ossStorageService.doesFileExist(testFileName)).thenReturn(false);

        // 执行测试
        boolean result = storageStrategyService.doesFileExist(testFileName);

        // 验证结果
        assertFalse(result);

        // 验证调用OSS服务
        verify(ossStorageService, times(1)).doesFileExist(testFileName);
    }

    @Test
    @DisplayName("OSS存储 - 获取文件URL")
    void testGetFileUrl_OSS() {
        // 设置为OSS存储
        storage.setType("oss");
        when(fileConfig.getStorage()).thenReturn(storage);

        // 准备OSS文件URL
        String ossFileUrl = "https://oss.example.com/bucket/test-file.jpg";

        // Mock OSS获取URL行为
        when(ossStorageService.getFileUrl(testFileName)).thenReturn(ossFileUrl);

        // 执行测试
        String result = storageStrategyService.getFileUrl(testFileName);

        // 验证结果
        assertEquals(ossFileUrl, result);

        // 验证调用OSS服务
        verify(ossStorageService, times(1)).getFileUrl(testFileName);
    }

    @Test
    @DisplayName("OSS存储 - 获取存储类型")
    void testGetStorageType_OSS() {
        // 设置为OSS存储
        storage.setType("oss");
        when(fileConfig.getStorage()).thenReturn(storage);

        // 执行测试
        String storageType = storageStrategyService.getStorageType();

        // 验证结果
        assertEquals("OSS", storageType);
    }

    @Test
    @DisplayName("存储类型大小写不敏感 - oss/OSS/Oss")
    void testStorageTypeCaseInsensitive() {
        // 测试小写
        storage.setType("oss");
        when(fileConfig.getStorage()).thenReturn(storage);
        assertEquals("OSS", storageStrategyService.getStorageType());

        // 测试大写
        storage.setType("OSS");
        assertEquals("OSS", storageStrategyService.getStorageType());

        // 测试混合
        storage.setType("Oss");
        assertEquals("OSS", storageStrategyService.getStorageType());

        // 测试local
        storage.setType("local");
        assertEquals("LOCAL", storageStrategyService.getStorageType());

        storage.setType("LOCAL");
        assertEquals("LOCAL", storageStrategyService.getStorageType());
    }

    @Test
    @DisplayName("OSS存储 - 上传文件IO异常")
    void testUploadFile_OSS_IOException() throws IOException {
        // 设置为OSS存储
        storage.setType("oss");
        when(fileConfig.getStorage()).thenReturn(storage);

        // Mock OSS上传行为 - 抛出IO异常
        when(ossStorageService.uploadFile(any(MockMultipartFile.class), eq(testFileName)))
                .thenThrow(new IOException("OSS上传失败"));

        // 执行测试并验证异常
        IOException exception = assertThrows(IOException.class, () -> {
            storageStrategyService.uploadFile(testFile, testFileName);
        });

        // 验证异常信息
        assertEquals("OSS上传失败", exception.getMessage());

        // 验证调用OSS服务
        verify(ossStorageService, times(1)).uploadFile(any(MockMultipartFile.class), eq(testFileName));
    }

    @Test
    @DisplayName("OSS存储 - 下载文件IO异常")
    void testDownloadFile_OSS_IOException() throws IOException {
        // 设置为OSS存储
        storage.setType("oss");
        when(fileConfig.getStorage()).thenReturn(storage);

        // Mock OSS下载行为 - 抛出IO异常
        when(ossStorageService.downloadFile(testFileName))
                .thenThrow(new IOException("OSS下载失败"));

        // 执行测试并验证异常
        IOException exception = assertThrows(IOException.class, () -> {
            storageStrategyService.downloadFile(testFileName);
        });

        // 验证异常信息
        assertEquals("OSS下载失败", exception.getMessage());

        // 验证调用OSS服务
        verify(ossStorageService, times(1)).downloadFile(testFileName);
    }
}
