package com.smartcampus.file.service.impl;
import com.smartcampus.file.BaseTest;

import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.file.repository.FileInfoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 文件去重服务测试类
 *
 * @author BaSui
 * @date 2025-10-10
 */
@DisplayName("文件去重服务测试")
class FileDedupServiceImplTest extends BaseTest {

    @Mock
    private FileInfoRepository fileInfoRepository;

    @InjectMocks
    private FileDedupServiceImpl fileDedupService;

    @Test
    @DisplayName("计算文件MD5 - 成功")
    void testCalculateMD5_Success() throws java.io.IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", "test.txt", "text/plain", "test content".getBytes());

        String md5 = fileDedupService.calculateMD5(file);

        assertNotNull(md5);
        assertTrue(md5.length() == 32); // MD5长度为32位
    }

    @Test
    @DisplayName("根据MD5查找文件 - 找到")
    void testFindByMD5_Found() {
        FileInfo mockFile = new FileInfo();
        mockFile.setId(1L);
        mockFile.setFileMd5("test-md5");

        when(fileInfoRepository.selectOne(any())).thenReturn(mockFile);

        FileInfo result = fileDedupService.findByMD5("test-md5");

        assertNotNull(result);
        assertEquals("test-md5", result.getFileMd5());
    }

    @Test
    @DisplayName("根据MD5查找文件 - 未找到")
    void testFindByMD5_NotFound() {
        when(fileInfoRepository.selectOne(any())).thenReturn(null);

        FileInfo result = fileDedupService.findByMD5("test-md5");

        assertNull(result);
    }
}
