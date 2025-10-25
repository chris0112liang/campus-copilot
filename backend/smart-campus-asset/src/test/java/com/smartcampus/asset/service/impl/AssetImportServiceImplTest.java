package com.smartcampus.asset.service.impl;
import com.smartcampus.asset.BaseTest;

import com.smartcampus.asset.dto.AssetImportResultDTO;
import com.smartcampus.asset.entity.Asset;
import com.smartcampus.asset.mapper.AssetMapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.file.service.FileService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 资产导入服务测试
 *
 * @author BaSui
 * @date 2025-10-20
 */
class AssetImportServiceImplTest extends BaseTest {

    @Mock
    private AssetMapper assetMapper;

    @Mock
    private FileService fileService;

    @InjectMocks
    private AssetServiceImpl assetService;

    @Test
    void testImportAssets_success() throws IOException {
        // 准备测试数据 - 创建一个有效的CSV文件
        String csvContent = """
                资产名称,资产编码,资产分类,规格型号,单位,数量,单价,总价,采购日期,供应商,存放位置,使用年限,备注
                台式电脑,PC-001,FIXED_ASSET,联想ThinkCentre,台,10,4500.00,45000.00,2024-01-15,联想集团,信息中心机房,5,批量采购
                办公桌,DESK-001,LOW_VALUE_CONSUMABLE,钢木结合,张,20,800.00,16000.00,2024-02-20,办公家具公司,行政楼101,10,新员工配置
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "assets.csv",
                "text/csv",
                csvContent.getBytes(StandardCharsets.UTF_8)
        );

        // Mock FileService
        FileInfo fileInfo = new FileInfo();
        fileInfo.setId(1L);
        fileInfo.setFileName("assets.csv");
        when(fileService.uploadFile(any(MultipartFile.class), eq("ASSET_IMPORT"), isNull()))
                .thenReturn(fileInfo);

        // Mock AssetMapper
        when(assetMapper.insert(any(Asset.class))).thenAnswer(invocation -> {
            Asset asset = invocation.getArgument(0);
            asset.setId(1L);
            return 1;
        });

        // 执行测试
        AssetImportResultDTO result = assetService.importAssets(file);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.getTotalCount());
        assertEquals(2, result.getSuccessCount());
        assertEquals(0, result.getFailureCount());
        assertTrue(result.getErrors().isEmpty());

        // 验证方法调用
        verify(fileService, times(1)).uploadFile(any(MultipartFile.class), eq("ASSET_IMPORT"), isNull());
        verify(assetMapper, times(2)).insert(any(Asset.class));
    }

    @Test
    void testImportAssets_partialSuccess() throws IOException {
        // 准备测试数据 - 包含一条无效数据
        String csvContent = """
                资产名称,资产编码,资产分类,规格型号,单位,数量,单价,总价,采购日期,供应商,存放位置,使用年限,备注
                台式电脑,PC-001,FIXED_ASSET,联想ThinkCentre,台,10,4500.00,45000.00,2024-01-15,联想集团,信息中心机房,5,批量采购
                ,,LOW_VALUE_CONSUMABLE,钢木结合,张,20,800.00,16000.00,2024-02-20,办公家具公司,行政楼101,10,缺少必填字段
                打印机,PRINTER-001,FIXED_ASSET,HP LaserJet,台,5,2000.00,10000.00,2024-03-10,惠普公司,办公室,5,正常数据
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "assets.csv",
                "text/csv",
                csvContent.getBytes(StandardCharsets.UTF_8)
        );

        // Mock FileService
        FileInfo fileInfo = new FileInfo();
        fileInfo.setId(1L);
        when(fileService.uploadFile(any(MultipartFile.class), eq("ASSET_IMPORT"), isNull()))
                .thenReturn(fileInfo);

        // Mock AssetMapper
        when(assetMapper.insert(any(Asset.class))).thenAnswer(invocation -> {
            Asset asset = invocation.getArgument(0);
            asset.setId(1L);
            return 1;
        });

        // 执行测试
        AssetImportResultDTO result = assetService.importAssets(file);

        // 验证结果
        assertNotNull(result);
        assertEquals(3, result.getTotalCount());
        assertEquals(2, result.getSuccessCount());
        assertEquals(1, result.getFailureCount());
        assertEquals(1, result.getErrors().size());

        // 验证错误信息
        String errorMessage = result.getErrors().get(0);
        assertTrue(errorMessage.contains("第3行"));
        assertTrue(errorMessage.contains("资产名称不能为空") || errorMessage.contains("资产编码不能为空"));

        // 验证方法调用
        verify(assetMapper, times(2)).insert(any(Asset.class));
    }

    @Test
    void testImportAssets_invalidFileType() {
        // 准备测试数据 - 非CSV文件
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "assets.txt",
                "text/plain",
                "invalid content".getBytes(StandardCharsets.UTF_8)
        );

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            assetService.importAssets(file);
        });

        assertEquals("仅支持CSV格式文件", exception.getMessage());

        // 验证没有调用数据库操作
        verify(assetMapper, never()).insert(any(Asset.class));
    }

    @Test
    void testImportAssets_emptyFile() {
        // 准备测试数据 - 空文件
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "assets.csv",
                "text/csv",
                new byte[0]
        );

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            assetService.importAssets(file);
        });

        assertEquals("文件内容为空", exception.getMessage());

        // 验证没有调用数据库操作
        verify(assetMapper, never()).insert(any(Asset.class));
    }

    @Test
    void testImportAssets_invalidHeader() throws IOException {
        // 准备测试数据 - 表头字段太少（少于3个）
        String csvContent = """
                错误的表头1,错误的表头2
                值1,值2
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "assets.csv",
                "text/csv",
                csvContent.getBytes(StandardCharsets.UTF_8)
        );

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            assetService.importAssets(file);
        });

        assertTrue(exception.getMessage().contains("CSV文件格式错误"));

        // 验证没有调用数据库操作
        verify(assetMapper, never()).insert(any(Asset.class));
    }

    @Test
    void testImportAssets_fileServiceException() throws IOException {
        // 准备测试数据 - 有效的CSV数据
        String csvContent = """
                资产名称,资产编码,资产分类,规格型号,单位,数量,单价,总价,采购日期,供应商,存放位置,使用年限,备注
                台式电脑,PC-001,FIXED_ASSET,联想ThinkCentre,台,10,4500.00,45000.00,2024-01-15,联想集团,信息中心机房,5,正常数据
                """;
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "assets.csv",
                "text/csv",
                csvContent.getBytes(StandardCharsets.UTF_8)
        );

        // Mock AssetMapper正常插入
        when(assetMapper.insert(any(Asset.class))).thenAnswer(invocation -> {
            Asset asset = invocation.getArgument(0);
            asset.setId(1L);
            return 1;
        });

        // Mock FileService抛出异常（文件上传在最后，不影响数据导入）
        when(fileService.uploadFile(any(MultipartFile.class), eq("ASSET_IMPORT"), isNull()))
                .thenThrow(new RuntimeException("文件上传失败"));

        // 执行测试 - 不应该抛出异常，因为文件上传失败被捕获了
        AssetImportResultDTO result = assetService.importAssets(file);

        // 验证结果 - 数据导入成功，但文件上传失败
        assertNotNull(result);
        assertEquals(1, result.getSuccessCount());
        assertEquals(0, result.getFailureCount());
        assertNull(result.getFileId()); // 文件上传失败，所以fileId为null

        // 验证数据库操作被调用
        verify(assetMapper, times(1)).insert(any(Asset.class));
    }

    @Test
    void testImportAssets_duplicateAssetCode() throws IOException {
        // 准备测试数据 - 包含重复的资产编码
        String csvContent = """
                资产名称,资产编码,资产分类,规格型号,单位,数量,单价,总价,采购日期,供应商,存放位置,使用年限,备注
                台式电脑,PC-001,FIXED_ASSET,联想ThinkCentre,台,10,4500.00,45000.00,2024-01-15,联想集团,信息中心机房,5,第一条
                办公桌,PC-001,LOW_VALUE_CONSUMABLE,钢木结合,张,20,800.00,16000.00,2024-02-20,办公家具公司,行政楼101,10,重复编码
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "assets.csv",
                "text/csv",
                csvContent.getBytes(StandardCharsets.UTF_8)
        );

        // Mock FileService
        FileInfo fileInfo = new FileInfo();
        fileInfo.setId(1L);
        when(fileService.uploadFile(any(MultipartFile.class), eq("ASSET_IMPORT"), isNull()))
                .thenReturn(fileInfo);

        // Mock AssetMapper - 第一条成功，第二条失败（编码重复）
        when(assetMapper.insert(any(Asset.class)))
                .thenAnswer(invocation -> {
                    Asset asset = invocation.getArgument(0);
                    asset.setId(1L);
                    return 1;
                })
                .thenThrow(new RuntimeException("资产编码已存在"));

        // 执行测试
        AssetImportResultDTO result = assetService.importAssets(file);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.getTotalCount());
        assertEquals(1, result.getSuccessCount());
        assertEquals(1, result.getFailureCount());
        assertEquals(1, result.getErrors().size());

        // 验证错误信息
        String errorMessage = result.getErrors().get(0);
        assertTrue(errorMessage.contains("第3行"));
        assertTrue(errorMessage.contains("资产编码已存在") || errorMessage.contains("导入失败"));
    }
}
