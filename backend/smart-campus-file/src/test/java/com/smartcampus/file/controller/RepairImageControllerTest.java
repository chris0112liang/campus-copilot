package com.smartcampus.file.controller;
import com.smartcampus.file.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.file.dto.FileInfoVO;
import com.smartcampus.file.service.FileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 报修图片管理控制器测试类
 *
 * 测试覆盖:
 * 1. 上传报修图片（成功、批量上传、指定报修ID）
 * 2. 获取报修图片（成功、无图片、报修不存在）
 * 3. 删除报修图片（成功、图片不存在、无权限）
 *
 * @author BaSui
 * @date 2025-10-10
 */
@DisplayName("报修图片管理Controller测试")
class RepairImageControllerTest extends BaseTest {

    @Mock(lenient = true)  // 艹！避免UnnecessaryStubbing异常
    private FileService fileService;

    @InjectMocks
    private RepairImageController repairImageController;

    private MockMultipartFile testImage1;
    private MockMultipartFile testImage2;
    private FileInfo testFileInfo1;
    private FileInfo testFileInfo2;
    private FileInfoVO testFileVO1;
    private FileInfoVO testFileVO2;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 准备测试图片文件
        testImage1 = new MockMultipartFile(
                "files",
                "repair1.jpg",
                "image/jpeg",
                "test repair image 1".getBytes()
        );

        testImage2 = new MockMultipartFile(
                "files",
                "repair2.jpg",
                "image/jpeg",
                "test repair image 2".getBytes()
        );

        // 准备测试文件信息
        testFileInfo1 = new FileInfo();
        testFileInfo1.setId(1L);
        testFileInfo1.setFileName("repair1.jpg");
        testFileInfo1.setOriginalName("repair1.jpg");
        testFileInfo1.setFileType("image/jpeg");
        testFileInfo1.setBusinessType("REPAIR");
        testFileInfo1.setBusinessId(100L);

        testFileInfo2 = new FileInfo();
        testFileInfo2.setId(2L);
        testFileInfo2.setFileName("repair2.jpg");
        testFileInfo2.setOriginalName("repair2.jpg");
        testFileInfo2.setFileType("image/jpeg");
        testFileInfo2.setBusinessType("REPAIR");
        testFileInfo2.setBusinessId(100L);

        // 准备测试文件VO
        testFileVO1 = new FileInfoVO();
        testFileVO1.setId(1L);
        testFileVO1.setOriginalName("repair1.jpg");
        testFileVO1.setFileType("image/jpeg");
        testFileVO1.setFileSize(1024L);
        testFileVO1.setFileUrl("http://localhost:8100/api/files/1");

        testFileVO2 = new FileInfoVO();
        testFileVO2.setId(2L);
        testFileVO2.setOriginalName("repair2.jpg");
        testFileVO2.setFileType("image/jpeg");
        testFileVO2.setFileSize(1024L);
        testFileVO2.setFileUrl("http://localhost:8100/api/files/2");
    }

    @Test
    @DisplayName("上传报修图片 - 单张成功")
    void testUploadRepairImages_SingleImage_Success() {
        // 准备测试数据
        List<MultipartFile> files = Arrays.asList(testImage1);
        Long repairId = 100L;

        // Mock行为
        when(fileService.uploadFiles(anyList(), eq("REPAIR"), eq(repairId)))
                .thenReturn(Arrays.asList(testFileInfo1));
        when(fileService.getFileInfo(1L)).thenReturn(testFileVO1);

        // 执行测试
        ApiResult<List<FileInfoVO>> result = repairImageController.uploadRepairImages(files, repairId);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().size());
        assertEquals("repair1.jpg", result.getData().get(0).getOriginalName());

        // 验证调用
        verify(fileService, times(1)).uploadFiles(anyList(), eq("REPAIR"), eq(repairId));
        verify(fileService, times(1)).getFileInfo(1L);
    }

    @Test
    @DisplayName("上传报修图片 - 批量上传成功")
    void testUploadRepairImages_MultipleImages_Success() {
        // 准备测试数据
        List<MultipartFile> files = Arrays.asList(testImage1, testImage2);
        Long repairId = 100L;

        // Mock行为
        when(fileService.uploadFiles(anyList(), eq("REPAIR"), eq(repairId)))
                .thenReturn(Arrays.asList(testFileInfo1, testFileInfo2));
        when(fileService.getFileInfo(1L)).thenReturn(testFileVO1);
        when(fileService.getFileInfo(2L)).thenReturn(testFileVO2);

        // 执行测试
        ApiResult<List<FileInfoVO>> result = repairImageController.uploadRepairImages(files, repairId);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(2, result.getData().size());
        assertEquals("repair1.jpg", result.getData().get(0).getOriginalName());
        assertEquals("repair2.jpg", result.getData().get(1).getOriginalName());

        // 验证调用
        verify(fileService, times(1)).uploadFiles(anyList(), eq("REPAIR"), eq(repairId));
        verify(fileService, times(1)).getFileInfo(1L);
        verify(fileService, times(1)).getFileInfo(2L);
    }

    @Test
    @DisplayName("上传报修图片 - 未指定报修ID")
    void testUploadRepairImages_WithoutRepairId_Success() {
        // 准备测试数据
        List<MultipartFile> files = Arrays.asList(testImage1);

        // 修改测试数据的businessId为null
        testFileInfo1.setBusinessId(null);

        // Mock行为
        when(fileService.uploadFiles(anyList(), eq("REPAIR"), isNull()))
                .thenReturn(Arrays.asList(testFileInfo1));
        when(fileService.getFileInfo(1L)).thenReturn(testFileVO1);

        // 执行测试
        ApiResult<List<FileInfoVO>> result = repairImageController.uploadRepairImages(files, null);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().size());

        // 验证调用 - repairId为null
        verify(fileService, times(1)).uploadFiles(anyList(), eq("REPAIR"), isNull());
    }

    @Test
    @DisplayName("上传报修图片 - 文件列表为空")
    void testUploadRepairImages_EmptyFileList() {
        // 准备测试数据
        List<MultipartFile> files = Arrays.asList();
        Long repairId = 100L;

        // Mock行为 - 空文件列表抛异常
        when(fileService.uploadFiles(anyList(), eq("REPAIR"), eq(repairId)))
                .thenThrow(new BusinessException("文件列表不能为空"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            repairImageController.uploadRepairImages(files, repairId);
        });

        // 验证异常信息
        assertEquals("文件列表不能为空", exception.getMessage());
    }

    @Test
    @DisplayName("上传报修图片 - 文件类型不支持")
    void testUploadRepairImages_UnsupportedFileType() {
        // 准备测试数据 - 非图片文件
        MockMultipartFile invalidFile = new MockMultipartFile(
                "files",
                "repair.txt",
                "text/plain",
                "test text file".getBytes()
        );
        List<MultipartFile> files = Arrays.asList(invalidFile);
        Long repairId = 100L;

        // Mock行为 - 不支持的文件类型抛异常
        when(fileService.uploadFiles(anyList(), eq("REPAIR"), eq(repairId)))
                .thenThrow(new BusinessException("不支持的文件类型"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            repairImageController.uploadRepairImages(files, repairId);
        });

        // 验证异常信息
        assertEquals("不支持的文件类型", exception.getMessage());
    }

    @Test
    @DisplayName("获取报修图片 - 成功")
    void testGetRepairImages_Success() {
        // 准备测试数据
        Long repairId = 100L;

        // Mock行为
        when(fileService.listByBusiness("REPAIR", repairId))
                .thenReturn(Arrays.asList(testFileVO1, testFileVO2));

        // 执行测试
        ApiResult<List<FileInfoVO>> result = repairImageController.getRepairImages(repairId);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(2, result.getData().size());
        assertEquals("repair1.jpg", result.getData().get(0).getOriginalName());
        assertEquals("repair2.jpg", result.getData().get(1).getOriginalName());

        // 验证调用
        verify(fileService, times(1)).listByBusiness("REPAIR", repairId);
    }

    @Test
    @DisplayName("获取报修图片 - 无图片")
    void testGetRepairImages_NoImages() {
        // 准备测试数据
        Long repairId = 100L;

        // Mock行为 - 返回空列表
        when(fileService.listByBusiness("REPAIR", repairId))
                .thenReturn(Arrays.asList());

        // 执行测试
        ApiResult<List<FileInfoVO>> result = repairImageController.getRepairImages(repairId);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(0, result.getData().size());

        // 验证调用
        verify(fileService, times(1)).listByBusiness("REPAIR", repairId);
    }

    @Test
    @DisplayName("获取报修图片 - 报修不存在")
    void testGetRepairImages_RepairNotFound() {
        // 准备测试数据
        Long repairId = 999L;

        // Mock行为 - 报修不存在时抛异常
        when(fileService.listByBusiness("REPAIR", repairId))
                .thenThrow(new BusinessException("报修记录不存在"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            repairImageController.getRepairImages(repairId);
        });

        // 验证异常信息
        assertEquals("报修记录不存在", exception.getMessage());
    }

    @Test
    @DisplayName("删除报修图片 - 成功")
    void testDeleteRepairImage_Success() {
        // 准备测试数据
        Long imageId = 1L;
        Long repairId = 100L;

        // Mock行为
        doNothing().when(fileService).deleteFile(imageId);

        // 执行测试
        ApiResult<Void> result = repairImageController.deleteRepairImage(imageId, repairId);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());

        // 验证调用
        verify(fileService, times(1)).deleteFile(imageId);
    }

    @Test
    @DisplayName("删除报修图片 - 图片不存在")
    void testDeleteRepairImage_ImageNotFound() {
        // 准备测试数据
        Long imageId = 999L;
        Long repairId = 100L;

        // Mock行为 - 图片不存在时抛异常
        doThrow(new BusinessException("图片不存在")).when(fileService).deleteFile(imageId);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            repairImageController.deleteRepairImage(imageId, repairId);
        });

        // 验证异常信息
        assertEquals("图片不存在", exception.getMessage());

        // 验证调用
        verify(fileService, times(1)).deleteFile(imageId);
    }

    @Test
    @DisplayName("删除报修图片 - 无权限删除")
    void testDeleteRepairImage_NoPermission() {
        // 准备测试数据
        Long imageId = 1L;
        Long repairId = 100L;

        // Mock行为 - 无权限时抛异常
        doThrow(new BusinessException("无权限删除此图片")).when(fileService).deleteFile(imageId);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            repairImageController.deleteRepairImage(imageId, repairId);
        });

        // 验证异常信息
        assertEquals("无权限删除此图片", exception.getMessage());
    }

    @Test
    @DisplayName("上传报修图片 - 文件大小超限")
    void testUploadRepairImages_FileTooLarge() {
        // 准备测试数据 - 大文件
        byte[] largeContent = new byte[11 * 1024 * 1024]; // 11MB
        MockMultipartFile largeFile = new MockMultipartFile(
                "files",
                "large-repair.jpg",
                "image/jpeg",
                largeContent
        );
        List<MultipartFile> files = Arrays.asList(largeFile);
        Long repairId = 100L;

        // Mock行为 - 文件过大时抛异常
        when(fileService.uploadFiles(anyList(), eq("REPAIR"), eq(repairId)))
                .thenThrow(new BusinessException("文件大小不能超过10MB"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            repairImageController.uploadRepairImages(files, repairId);
        });

        // 验证异常信息
        assertEquals("文件大小不能超过10MB", exception.getMessage());
    }
}
