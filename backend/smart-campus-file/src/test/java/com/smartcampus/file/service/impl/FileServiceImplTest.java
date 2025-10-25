package com.smartcampus.file.service.impl;
import com.smartcampus.file.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.file.config.FileConfig;
import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.file.repository.FileInfoRepository;
import com.smartcampus.file.service.FileDedupService;
import com.smartcampus.file.service.ImagePreviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 文件服务测试类
 *
 * 测试覆盖:
 * 1. 文件上传（成功、空文件、文件过大、类型不支持）
 * 2. 文件秒传（MD5重复检测）
 * 3. 文件删除（成功、文件不存在）
 * 4. 文件查询（按ID、按业务类型）
 *
 * @author BaSui
 * @date 2025-10-10
 */
@DisplayName("文件服务测试")
class FileServiceImplTest extends BaseTest {

    @Mock
    private FileInfoRepository fileInfoRepository;

    @Mock(lenient = true)  // 艹！使用lenient避免UnnecessaryStubbing异常
    private FileConfig fileConfig;

    @Mock
    private FileDedupService fileDedupService;

    @Mock
    private ImagePreviewService imagePreviewService;

    @InjectMocks
    private FileServiceImpl fileService;

    private MockMultipartFile testFile;
    private FileConfig.Upload uploadConfig;
    private FileConfig.Storage storageConfig;
    private FileConfig.Storage.Local localConfig;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 准备测试文件
        testFile = new MockMultipartFile(
                "file",
                "test.jpg",
                "image/jpeg",
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0}
        );

        // 准备文件配置
        uploadConfig = new FileConfig.Upload();
        uploadConfig.setMaxSize(10 * 1024 * 1024L); // 10MB
        uploadConfig.setAllowedTypes(java.util.Arrays.asList(
                "image/jpeg", "image/png", "application/pdf"
        ));

        localConfig = new FileConfig.Storage.Local();
        localConfig.setBasePath("./uploads");

        storageConfig = new FileConfig.Storage();
        storageConfig.setType("local"); // BaSui我修复这个SB的NullPointer问题！
        storageConfig.setLocal(localConfig);

        when(fileConfig.getUpload()).thenReturn(uploadConfig);
        when(fileConfig.getStorage()).thenReturn(storageConfig);
    }

    @Test
    @DisplayName("上传文件 - 成功")
    void testUploadFile_Success() throws IOException {
        // 准备Mock数据
        when(fileDedupService.calculateMD5(any())).thenReturn("test-md5");
        when(fileDedupService.findByMD5("test-md5")).thenReturn(null);
        when(imagePreviewService.isImage("image/jpeg")).thenReturn(true);
        when(fileInfoRepository.insert(any(FileInfo.class))).thenAnswer(invocation -> {
            FileInfo fileInfo = invocation.getArgument(0);
            fileInfo.setId(1L);
            return 1;
        });

        // 执行测试
        FileInfo result = fileService.uploadFile(testFile, "TEST", 1L);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("test.jpg", result.getOriginalName());
        assertEquals("TEST", result.getBusinessType());
        assertEquals(1L, result.getBusinessId());

        // 验证调用
        verify(fileInfoRepository, times(1)).insert(any(FileInfo.class));
    }

    @Test
    @DisplayName("上传文件 - 空文件校验")
    void testUploadFile_EmptyFile() {
        // 准备空文件
        MockMultipartFile emptyFile = new MockMultipartFile(
            "file", "", "image/jpeg", new byte[0]);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            fileService.uploadFile(emptyFile, "TEST", 1L);
        });

        // 验证异常信息
        assertEquals("文件不能为空", exception.getMessage());

        // 验证没有调用insert
        verify(fileInfoRepository, never()).insert(any(FileInfo.class));
    }

    @Test
    @DisplayName("上传文件 - 文件过大校验")
    void testUploadFile_FileTooLarge() {
        // 准备大文件（超过10MB限制）
        byte[] largeContent = new byte[11 * 1024 * 1024]; // 11MB
        MockMultipartFile largeFile = new MockMultipartFile(
            "file", "large.jpg", "image/jpeg", largeContent);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            fileService.uploadFile(largeFile, "TEST", 1L);
        });

        // 验证异常信息 - 艹！实际消息是"文件大小超过限制（10MB）"
        assertTrue(exception.getMessage().contains("文件大小超过限制"));

        // 验证没有调用insert
        verify(fileInfoRepository, never()).insert(any(FileInfo.class));
    }

    @Test
    @DisplayName("上传文件 - 文件类型不支持")
    void testUploadFile_UnsupportedType() {
        // 准备不支持的文件类型
        MockMultipartFile unsupportedFile = new MockMultipartFile(
            "file", "test.exe", "application/x-msdownload", "test".getBytes());

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            fileService.uploadFile(unsupportedFile, "TEST", 1L);
        });

        // 验证异常信息
        assertEquals("不支持的文件类型", exception.getMessage());

        // 验证没有调用insert
        verify(fileInfoRepository, never()).insert(any(FileInfo.class));
    }

    @Test
    @DisplayName("文件秒传 - MD5重复检测")
    void testUploadFile_FastUpload() throws IOException {
        // 准备Mock数据 - 存在相同MD5的文件
        FileInfo existingFile = new FileInfo();
        existingFile.setId(100L);
        existingFile.setFileName("existing-file.jpg");
        existingFile.setFilePath("/uploads/2025/10/10/existing-file.jpg");
        existingFile.setFileSize(testFile.getSize());
        existingFile.setFileType("image/jpeg");
        existingFile.setFileExt(".jpg");
        existingFile.setStorageType("LOCAL");

        when(fileDedupService.calculateMD5(any())).thenReturn("duplicate-md5");
        when(fileDedupService.findByMD5("duplicate-md5")).thenReturn(existingFile);
        when(fileInfoRepository.insert(any(FileInfo.class))).thenAnswer(invocation -> {
            FileInfo fileInfo = invocation.getArgument(0);
            fileInfo.setId(2L);
            return 1;
        });

        // 执行测试
        FileInfo result = fileService.uploadFile(testFile, "TEST", 1L);

        // 验证结果 - 应该创建新记录但指向同一个物理文件
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals(existingFile.getFilePath(), result.getFilePath()); // 物理路径相同
        assertEquals("test.jpg", result.getOriginalName()); // 但原始文件名不同
        assertEquals("duplicate-md5", result.getFileMd5());

        // 验证调用 - 应该插入新记录，但不会真正保存文件
        verify(fileInfoRepository, times(1)).insert(any(FileInfo.class));
    }

    @Test
    @DisplayName("删除文件 - 成功")
    void testDeleteFile_Success() {
        // 准备Mock数据
        FileInfo fileInfo = new FileInfo();
        fileInfo.setId(1L);
        fileInfo.setFilePath("/uploads/test.jpg");
        fileInfo.setStorageType("LOCAL");

        when(fileInfoRepository.selectById(1L)).thenReturn(fileInfo);
        when(fileInfoRepository.deleteById(1L)).thenReturn(1);

        // 执行测试
        assertDoesNotThrow(() -> fileService.deleteFile(1L));

        // 验证调用
        verify(fileInfoRepository, times(1)).selectById(1L);
        verify(fileInfoRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("删除文件 - 文件不存在")
    void testDeleteFile_NotFound() {
        // 准备Mock数据 - 文件不存在
        when(fileInfoRepository.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            fileService.deleteFile(1L);
        });

        // 验证异常信息
        assertEquals("文件不存在", exception.getMessage());

        // 验证没有调用deleteById
        verify(fileInfoRepository, never()).deleteById(any(Long.class));
    }

    @Test
    @DisplayName("查询文件详情 - 成功")
    void testGetFileInfo_Success() {
        // 准备Mock数据
        FileInfo fileInfo = new FileInfo();
        fileInfo.setId(1L);
        fileInfo.setFileName("test-file.jpg");
        fileInfo.setOriginalName("test.jpg");
        fileInfo.setFileSize(1024L);
        fileInfo.setFileType("image/jpeg");

        when(fileInfoRepository.selectById(1L)).thenReturn(fileInfo);

        // 执行测试
        com.smartcampus.file.dto.FileInfoVO result = fileService.getFileInfo(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("test.jpg", result.getOriginalName());
        assertEquals("image/jpeg", result.getFileType());

        // ✅ 性能优化完成! convertToVO现在直接从fileInfo生成URL,不再重复查询数据库
        // 验证调用 - 只调用1次selectById (在getFileInfoEntity方法中)
        verify(fileInfoRepository, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("查询文件详情 - 文件不存在")
    void testGetFileInfo_NotFound() {
        // 准备Mock数据 - 文件不存在
        when(fileInfoRepository.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            fileService.getFileInfo(1L);
        });

        // 验证异常信息
        assertEquals("文件不存在", exception.getMessage());
    }
}
