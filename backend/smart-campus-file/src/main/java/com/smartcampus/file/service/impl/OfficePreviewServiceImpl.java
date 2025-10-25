package com.smartcampus.file.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.file.service.OfficePreviewService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * Office文档预览服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 基于Apache POI实现Office文档预览、文本提取等功能
 */
@Slf4j
@Service
public class OfficePreviewServiceImpl implements OfficePreviewService {

    @Override
    public String extractTextFromWord(String docPath) throws IOException {
        validateFilePath(docPath, "Word");

        StringBuilder text = new StringBuilder();

        try (FileInputStream fis = new FileInputStream(docPath);
             XWPFDocument document = new XWPFDocument(fis)) {

            for (XWPFParagraph paragraph : document.getParagraphs()) {
                text.append(paragraph.getText()).append("\n");
            }

            log.debug("提取Word文本成功：path={}, textLength={}", docPath, text.length());
            return text.toString();
        } catch (IOException e) {
            log.error("提取Word文本失败：path={}", docPath, e);
            throw new IOException("提取Word文本失败：" + e.getMessage(), e);
        }
    }

    @Override
    public String extractTextFromExcel(String excelPath) throws IOException {
        validateFilePath(excelPath, "Excel");

        StringBuilder text = new StringBuilder();

        try (FileInputStream fis = new FileInputStream(excelPath);
             Workbook workbook = WorkbookFactory.create(fis)) {

            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                text.append("Sheet: ").append(sheet.getSheetName()).append("\n");

                for (Row row : sheet) {
                    for (Cell cell : row) {
                        text.append(getCellValue(cell)).append("\t");
                    }
                    text.append("\n");
                }
                text.append("\n");
            }

            log.debug("提取Excel文本成功：path={}, textLength={}", excelPath, text.length());
            return text.toString();
        } catch (IOException e) {
            log.error("提取Excel文本失败：path={}", excelPath, e);
            throw new IOException("提取Excel文本失败：" + e.getMessage(), e);
        }
    }

    @Override
    public String extractTextFromPowerPoint(String pptPath) throws IOException {
        validateFilePath(pptPath, "PowerPoint");

        StringBuilder text = new StringBuilder();

        try (FileInputStream fis = new FileInputStream(pptPath);
             XMLSlideShow ppt = new XMLSlideShow(fis)) {

            int slideNum = 1;
            for (XSLFSlide slide : ppt.getSlides()) {
                text.append("Slide ").append(slideNum++).append(":\n");

                for (org.apache.poi.xslf.usermodel.XSLFShape shape : slide.getShapes()) {
                    if (shape instanceof XSLFTextShape) {
                        XSLFTextShape textShape = (XSLFTextShape) shape;
                        text.append(textShape.getText()).append("\n");
                    }
                }
                text.append("\n");
            }

            log.debug("提取PowerPoint文本成功：path={}, textLength={}", pptPath, text.length());
            return text.toString();
        } catch (IOException e) {
            log.error("提取PowerPoint文本失败：path={}", pptPath, e);
            throw new IOException("提取PowerPoint文本失败：" + e.getMessage(), e);
        }
    }

    @Override
    public boolean isWord(String contentType) {
        if (contentType == null) {
            return false;
        }
        return contentType.equals("application/msword") ||
                contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
    }

    @Override
    public boolean isExcel(String contentType) {
        if (contentType == null) {
            return false;
        }
        return contentType.equals("application/vnd.ms-excel") ||
                contentType.equals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    @Override
    public boolean isPowerPoint(String contentType) {
        if (contentType == null) {
            return false;
        }
        return contentType.equals("application/vnd.ms-powerpoint") ||
                contentType.equals("application/vnd.openxmlformats-officedocument.presentationml.presentation");
    }

    @Override
    public boolean isOfficeDocument(String contentType) {
        return isWord(contentType) || isExcel(contentType) || isPowerPoint(contentType);
    }

    /**
     * 获取单元格值
     */
    private String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return String.valueOf(cell.getNumericCellValue());
                } catch (Exception e) {
                    return cell.getStringCellValue();
                }
            case BLANK:
                return "";
            default:
                return "";
        }
    }

    /**
     * 验证文件路径
     */
    private void validateFilePath(String filePath, String fileType) {
        if (filePath == null || filePath.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, fileType + "路径不能为空");
        }

        File file = new File(filePath);
        if (!file.exists()) {
            throw new BusinessException(ErrorCode.NOT_FOUND, fileType + "文件不存在");
        }

        if (!file.isFile()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "路径不是文件");
        }
    }
}
