package com.smartcampus.file.service.impl;
import com.smartcampus.common.test.BaseUnitTest;

import com.smartcampus.common.core.exception.BusinessException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 图片预览服务测试类
 * <p>艹，这个测试BaSui我需要创建临时图片文件来测试参数验证！</p>
 *
 * @author BaSui
 * @date 2025-10-10
 */
class ImagePreviewServiceImplTest extends BaseUnitTest {

    @InjectMocks
    private ImagePreviewServiceImpl imagePreviewService;

    private File tempImageFile;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);

        // 艹！创建一个临时测试图片文件（100x100的白色图片）
        try {
            tempImageFile = Files.createTempFile("test-image", ".jpg").toFile();
            BufferedImage testImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
            ImageIO.write(testImage, "jpg", tempImageFile);
        } catch (IOException e) {
            throw new RuntimeException("创建测试图片失败", e);
        }
    }

    @AfterEach
    void tearDown() {
        // 艹！测试完清理临时文件
        if (tempImageFile != null && tempImageFile.exists()) {
            tempImageFile.delete();
        }
    }

    /**
     * 测试是否为图片
     */
    @Test
    void testIsImage_JPEG() {
        assertTrue(imagePreviewService.isImage("image/jpeg"));
    }

    /**
     * 测试是否为图片 - PNG
     */
    @Test
    void testIsImage_PNG() {
        assertTrue(imagePreviewService.isImage("image/png"));
    }

    /**
     * 测试是否为图片 - 非图片类型
     */
    @Test
    void testIsImage_NotImage() {
        assertFalse(imagePreviewService.isImage("application/pdf"));
    }

    /**
     * 测试是否为图片 - 空类型
     */
    @Test
    void testIsImage_Null() {
        assertFalse(imagePreviewService.isImage(null));
    }

    /**
     * 测试生成缩略图 - 文件不存在
     */
    @Test
    void testGenerateThumbnail_FileNotExists() {
        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            imagePreviewService.generateThumbnail("/nonexistent/path/image.jpg", 200, 200);
        });
    }

    /**
     * 测试按比例生成缩略图 - 无效比例
     */
    @Test
    void testGenerateThumbnailByScale_InvalidScale() {
        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            imagePreviewService.generateThumbnailByScale(tempImageFile.getAbsolutePath(), 1.5);
        });

        assertTrue(exception.getMessage().contains("缩放比例必须在0-1之间"));
    }

    /**
     * 测试压缩图片 - 无效质量参数
     */
    @Test
    void testCompressImage_InvalidQuality() {
        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            imagePreviewService.compressImage(tempImageFile.getAbsolutePath(), 1.5);
        });

        assertTrue(exception.getMessage().contains("压缩质量必须在0-1之间"));
    }

    /**
     * 测试压缩图片到指定大小 - 无效大小
     */
    @Test
    void testCompressImageToSize_InvalidSize() {
        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            imagePreviewService.compressImageToSize(tempImageFile.getAbsolutePath(), -100);
        });

        assertTrue(exception.getMessage().contains("最大文件大小必须大于0"));
    }

    /**
     * 测试获取图片信息 - 空路径
     */
    @Test
    void testGetImageInfo_NullPath() {
        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            imagePreviewService.getImageInfo(null);
        });

        assertTrue(exception.getMessage().contains("图片路径不能为空"));
    }
}
