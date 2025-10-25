package com.smartcampus.file.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.file.service.PDFPreviewService;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * PDF预览服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 基于Apache PDFBox实现PDF预览、转图片、提取文本等功能
 */
@Slf4j
@Service
public class PDFPreviewServiceImpl implements PDFPreviewService {

    /**
     * 默认DPI（影响图片清晰度）
     */
    private static final int DEFAULT_DPI = 150;

    @Override
    public byte[] convertFirstPageToImage(String pdfPath) throws IOException {
        return convertPageToImage(pdfPath, 0);
    }

    @Override
    public byte[] convertPageToImage(String pdfPath, int pageIndex) throws IOException {
        validatePDFPath(pdfPath);

        try (PDDocument document = Loader.loadPDF(new File(pdfPath))) {
            if (pageIndex < 0 || pageIndex >= document.getNumberOfPages()) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, 
                        "页码超出范围：pageIndex=" + pageIndex + ", totalPages=" + document.getNumberOfPages());
            }

            PDFRenderer renderer = new PDFRenderer(document);
            BufferedImage image = renderer.renderImageWithDPI(pageIndex, DEFAULT_DPI);

            try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                ImageIO.write(image, "PNG", outputStream);
                log.debug("PDF转图片成功：path={}, pageIndex={}", pdfPath, pageIndex);
                return outputStream.toByteArray();
            }
        } catch (IOException e) {
            log.error("PDF转图片失败：path={}, pageIndex={}", pdfPath, pageIndex, e);
            throw new IOException("PDF转图片失败：" + e.getMessage(), e);
        }
    }

    @Override
    public List<byte[]> convertAllPagesToImages(String pdfPath) throws IOException {
        validatePDFPath(pdfPath);

        List<byte[]> images = new ArrayList<>();

        try (PDDocument document = Loader.loadPDF(new File(pdfPath))) {
            PDFRenderer renderer = new PDFRenderer(document);
            int pageCount = document.getNumberOfPages();

            for (int i = 0; i < pageCount; i++) {
                BufferedImage image = renderer.renderImageWithDPI(i, DEFAULT_DPI);

                try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                    ImageIO.write(image, "PNG", outputStream);
                    images.add(outputStream.toByteArray());
                }
            }

            log.debug("PDF转图片成功（所有页）：path={}, pageCount={}", pdfPath, pageCount);
            return images;
        } catch (IOException e) {
            log.error("PDF转图片失败（所有页）：path={}", pdfPath, e);
            throw new IOException("PDF转图片失败：" + e.getMessage(), e);
        }
    }

    @Override
    public int getPageCount(String pdfPath) throws IOException {
        validatePDFPath(pdfPath);

        try (PDDocument document = Loader.loadPDF(new File(pdfPath))) {
            int pageCount = document.getNumberOfPages();
            log.debug("获取PDF页数：path={}, pageCount={}", pdfPath, pageCount);
            return pageCount;
        } catch (IOException e) {
            log.error("获取PDF页数失败：path={}", pdfPath, e);
            throw new IOException("获取PDF页数失败：" + e.getMessage(), e);
        }
    }

    @Override
    public String extractText(String pdfPath) throws IOException {
        validatePDFPath(pdfPath);

        try (PDDocument document = Loader.loadPDF(new File(pdfPath))) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            log.debug("提取PDF文本成功：path={}, textLength={}", pdfPath, text.length());
            return text;
        } catch (IOException e) {
            log.error("提取PDF文本失败：path={}", pdfPath, e);
            throw new IOException("提取PDF文本失败：" + e.getMessage(), e);
        }
    }

    @Override
    public boolean isPDF(String contentType) {
        return "application/pdf".equalsIgnoreCase(contentType);
    }

    /**
     * 验证PDF路径
     */
    private void validatePDFPath(String pdfPath) {
        if (pdfPath == null || pdfPath.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "PDF路径不能为空");
        }

        File file = new File(pdfPath);
        if (!file.exists()) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "PDF文件不存在");
        }

        if (!file.isFile()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "路径不是文件");
        }
    }
}
