package com.smartcampus.file.service;

import com.smartcampus.file.domain.FileInfo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件去重服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 基于MD5实现文件去重，避免重复上传相同文件
 */
public interface FileDedupService {

    /**
     * 计算文件MD5
     *
     * @param file 文件
     * @return MD5值
     * @throws IOException IO异常
     */
    String calculateMD5(MultipartFile file) throws IOException;

    /**
     * 根据MD5查找已存在的文件
     *
     * @param md5 MD5值
     * @return 文件信息，如果不存在返回null
     */
    FileInfo findByMD5(String md5);

    /**
     * 检查文件是否已存在（秒传功能）
     *
     * @param file 文件
     * @return 如果文件已存在返回已有文件信息，否则返回null
     * @throws IOException IO异常
     */
    FileInfo checkDuplicate(MultipartFile file) throws IOException;
}
