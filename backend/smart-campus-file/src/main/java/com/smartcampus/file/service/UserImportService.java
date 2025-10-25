package com.smartcampus.file.service;

import com.smartcampus.file.dto.ImportResultDTO;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 用户批量导入服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
public interface UserImportService {

    /**
     * 下载导入模板
     *
     * @param response HTTP响应
     * @throws IOException IO异常
     */
    void downloadTemplate(HttpServletResponse response) throws IOException;

    /**
     * 批量导入用户
     *
     * @param file Excel文件
     * @return 导入结果
     */
    ImportResultDTO importUsers(MultipartFile file);

    /**
     * 导出导入结果
     *
     * @param result 导入结果
     * @return Excel字节数组
     * @throws IOException IO异常
     */
    byte[] exportImportResult(ImportResultDTO result) throws IOException;
}
