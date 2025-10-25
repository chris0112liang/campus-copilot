package com.smartcampus.file.service.impl;

import com.smartcampus.file.service.OSSStorageService;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 本地文件存储服务测试（TDD方式）
 * 
 * @author BaSui
 * @date 2025-10-23
 */
@DisplayName("本地文件存储服务测试")
class LocalFileStorageServiceImplTest {

    private OSSStorageService storageService;
    private String testStorageDir;

    @BeforeEach
    void setUp() throws IOException {
        // 创建临时存储目录
        testStorageDir = System.getProperty("java.io.tmpdir") + "/test-oss-storage";
        Path storagePath = Paths.get(testStorageDir);
        if (!Files.exists(storagePath)) {
            Files.createDirectories(storagePath);
        }
        
        // 初始化服务（使用临时目录）
        storageService = new LocalFileStorageServiceImpl(testStorageDir, "http://localhost:8080/files/");
    }

    @AfterEach
    void tearDown() throws IOException {
        // 清理测试文件
        Path storagePath = Paths.get(testStorageDir);
        if (Files.exists(storagePath)) {
            Files.walk(storagePath)
                .sorted((p1, p2) -> -p1.compareTo(p2)) // 反向排序，先删除文件再删除目录
                .map(Path::toFile)
                .forEach(File::delete);
        }
    }

    @Nested
    @DisplayName("文件上传测试")
    class UploadTests {

        @Test
        @DisplayName("应该成功上传MultipartFile")
        void testUploadMultipartFile() throws IOException {
            // Given: 准备测试文件
            byte[] content = "Hello, OSS Storage!".getBytes();
            MultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                content
            );
            String fileName = "uploads/test.txt";

            // When: 上传文件
            String fileUrl = storageService.uploadFile(file, fileName);

            // Then: 验证上传成功
            assertNotNull(fileUrl, "文件URL不应为null");
            assertTrue(fileUrl.contains(fileName), "文件URL应包含文件名");
            assertTrue(storageService.doesFileExist(fileName), "文件应该存在");
        }

        @Test
        @DisplayName("应该成功上传InputStream")
        void testUploadInputStream() throws IOException {
            // Given: 准备输入流
            byte[] content = "Stream upload test".getBytes();
            String fileName = "uploads/stream-test.txt";

            // When: 使用流上传
            String fileUrl = storageService.uploadFile(
                new java.io.ByteArrayInputStream(content),
                fileName,
                "text/plain",
                content.length
            );

            // Then: 验证上传成功
            assertNotNull(fileUrl);
            assertTrue(storageService.doesFileExist(fileName));
        }

        @Test
        @DisplayName("应该自动创建目录结构")
        void testAutoCreateDirectories() throws IOException {
            // Given: 嵌套路径
            byte[] content = "Nested path test".getBytes();
            MultipartFile file = new MockMultipartFile("file", "test.txt", "text/plain", content);
            String fileName = "uploads/2025/10/23/test.txt";

            // When: 上传到嵌套路径
            String fileUrl = storageService.uploadFile(file, fileName);

            // Then: 验证目录结构创建成功
            assertNotNull(fileUrl);
            assertTrue(storageService.doesFileExist(fileName));
            Path filePath = Paths.get(testStorageDir, fileName);
            assertTrue(Files.exists(filePath), "文件应该存在于嵌套目录中");
        }
    }

    @Nested
    @DisplayName("文件下载测试")
    class DownloadTests {

        @Test
        @DisplayName("应该成功下载已存在的文件")
        void testDownloadExistingFile() throws IOException {
            // Given: 先上传文件
            byte[] originalContent = "Download test content".getBytes();
            MultipartFile file = new MockMultipartFile("file", "download-test.txt", "text/plain", originalContent);
            String fileName = "downloads/test.txt";
            storageService.uploadFile(file, fileName);

            // When: 下载文件
            byte[] downloadedContent = storageService.downloadFile(fileName);

            // Then: 验证下载内容与原内容一致
            assertNotNull(downloadedContent);
            assertArrayEquals(originalContent, downloadedContent, "下载内容应与原内容一致");
        }

        @Test
        @DisplayName("下载不存在的文件应抛出异常")
        void testDownloadNonExistentFile() {
            // Given: 不存在的文件名
            String fileName = "non-existent/file.txt";

            // When & Then: 应抛出IOException
            IOException exception = assertThrows(IOException.class, () -> {
                storageService.downloadFile(fileName);
            });

            assertTrue(exception.getMessage().contains("文件不存在"),
                "异常消息应包含'文件不存在'");
        }
    }

    @Nested
    @DisplayName("文件删除测试")
    class DeleteTests {

        @Test
        @DisplayName("应该成功删除已存在的文件")
        void testDeleteExistingFile() throws IOException {
            // Given: 先上传文件
            byte[] content = "Delete test".getBytes();
            MultipartFile file = new MockMultipartFile("file", "delete-test.txt", "text/plain", content);
            String fileName = "deletes/test.txt";
            storageService.uploadFile(file, fileName);
            assertTrue(storageService.doesFileExist(fileName), "文件应该存在");

            // When: 删除文件
            boolean deleted = storageService.deleteFile(fileName);

            // Then: 验证删除成功
            assertTrue(deleted, "应该返回true表示删除成功");
            assertFalse(storageService.doesFileExist(fileName), "文件应该不存在");
        }

        @Test
        @DisplayName("删除不存在的文件应返回false")
        void testDeleteNonExistentFile() {
            // Given: 不存在的文件名
            String fileName = "non-existent/file.txt";

            // When: 尝试删除
            boolean deleted = storageService.deleteFile(fileName);

            // Then: 应返回false
            assertFalse(deleted, "删除不存在的文件应返回false");
        }
    }

    @Nested
    @DisplayName("文件存在性检查测试")
    class ExistsTests {

        @Test
        @DisplayName("已存在的文件应返回true")
        void testExistingFileExists() throws IOException {
            // Given: 上传文件
            byte[] content = "Exists test".getBytes();
            MultipartFile file = new MockMultipartFile("file", "exists-test.txt", "text/plain", content);
            String fileName = "exists/test.txt";
            storageService.uploadFile(file, fileName);

            // When & Then: 检查文件存在
            assertTrue(storageService.doesFileExist(fileName), "文件应该存在");
        }

        @Test
        @DisplayName("不存在的文件应返回false")
        void testNonExistentFileDoesNotExist() {
            // Given: 不存在的文件名
            String fileName = "non-existent/file.txt";

            // When & Then: 检查文件不存在
            assertFalse(storageService.doesFileExist(fileName), "文件应该不存在");
        }
    }

    @Nested
    @DisplayName("文件URL获取测试")
    class UrlTests {

        @Test
        @DisplayName("应该返回正确的文件访问URL")
        void testGetFileUrl() throws IOException {
            // Given: 上传文件
            byte[] content = "URL test".getBytes();
            MultipartFile file = new MockMultipartFile("file", "url-test.txt", "text/plain", content);
            String fileName = "urls/test.txt";
            storageService.uploadFile(file, fileName);

            // When: 获取文件URL
            String fileUrl = storageService.getFileUrl(fileName);

            // Then: 验证URL格式
            assertNotNull(fileUrl, "文件URL不应为null");
            assertTrue(fileUrl.startsWith("http://"), "URL应以http://开头");
            assertTrue(fileUrl.contains(fileName), "URL应包含文件名");
        }

        @Test
        @DisplayName("应该返回带签名的临时访问URL")
        void testGetPresignedUrl() throws IOException {
            // Given: 上传文件
            byte[] content = "Presigned URL test".getBytes();
            MultipartFile file = new MockMultipartFile("file", "presigned-test.txt", "text/plain", content);
            String fileName = "presigned/test.txt";
            storageService.uploadFile(file, fileName);

            // When: 获取临时URL（有效期3600秒）
            String presignedUrl = storageService.getPresignedUrl(fileName, 3600);

            // Then: 验证URL格式
            assertNotNull(presignedUrl, "临时URL不应为null");
            assertTrue(presignedUrl.startsWith("http://"), "URL应以http://开头");
            assertTrue(presignedUrl.contains(fileName), "URL应包含文件名");
            assertTrue(presignedUrl.contains("expires="), "URL应包含expires参数");
            assertTrue(presignedUrl.contains("signature="), "URL应包含signature参数");
        }
    }

    @Nested
    @DisplayName("边界场景测试")
    class EdgeCaseTests {

        @Test
        @DisplayName("空文件应该能上传成功")
        void testUploadEmptyFile() throws IOException {
            // Given: 空文件
            byte[] content = new byte[0];
            MultipartFile file = new MockMultipartFile("file", "empty.txt", "text/plain", content);
            String fileName = "edge/empty.txt";

            // When: 上传空文件
            String fileUrl = storageService.uploadFile(file, fileName);

            // Then: 验证上传成功
            assertNotNull(fileUrl);
            assertTrue(storageService.doesFileExist(fileName));
            byte[] downloaded = storageService.downloadFile(fileName);
            assertEquals(0, downloaded.length, "下载的文件应该是空的");
        }

        @Test
        @DisplayName("大文件应该能上传成功")
        void testUploadLargeFile() throws IOException {
            // Given: 10MB大文件
            byte[] content = new byte[10 * 1024 * 1024]; // 10MB
            java.util.Arrays.fill(content, (byte) 'A');
            MultipartFile file = new MockMultipartFile("file", "large.bin", "application/octet-stream", content);
            String fileName = "edge/large.bin";

            // When: 上传大文件
            String fileUrl = storageService.uploadFile(file, fileName);

            // Then: 验证上传成功
            assertNotNull(fileUrl);
            assertTrue(storageService.doesFileExist(fileName));
            byte[] downloaded = storageService.downloadFile(fileName);
            assertEquals(content.length, downloaded.length, "下载的文件大小应一致");
        }

        @Test
        @DisplayName("中文文件名应该能正常处理")
        void testChineseFileName() throws IOException {
            // Given: 中文文件名
            byte[] content = "Chinese filename test".getBytes();
            MultipartFile file = new MockMultipartFile("file", "测试文件.txt", "text/plain", content);
            String fileName = "edge/测试文件.txt";

            // When: 上传
            String fileUrl = storageService.uploadFile(file, fileName);

            // Then: 验证成功
            assertNotNull(fileUrl);
            assertTrue(storageService.doesFileExist(fileName));
        }
    }
}
