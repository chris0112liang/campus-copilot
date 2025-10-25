package com.smartcampus.file.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.file.repository.FileInfoRepository;
import com.smartcampus.file.service.FileDedupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * 文件去重服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 基于MD5实现文件去重
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileDedupServiceImpl implements FileDedupService {

    private final FileInfoRepository fileInfoRepository;

    @Override
    public String calculateMD5(MultipartFile file) throws IOException {
        try (InputStream inputStream = file.getInputStream()) {
            String md5 = DigestUtil.md5Hex(inputStream);
            log.debug("计算文件MD5：fileName={}, md5={}", file.getOriginalFilename(), md5);
            return md5;
        }
    }

    @Override
    public FileInfo findByMD5(String md5) {
        if (md5 == null || md5.isEmpty()) {
            return null;
        }

        LambdaQueryWrapper<FileInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FileInfo::getFileMd5, md5)
                .eq(FileInfo::getStatus, 1) // 只查询正常状态的文件
                .last("LIMIT 1");

        FileInfo fileInfo = fileInfoRepository.selectOne(wrapper);
        if (fileInfo != null) {
            log.debug("找到重复文件：md5={}, fileId={}", md5, fileInfo.getId());
        }
        return fileInfo;
    }

    @Override
    public FileInfo checkDuplicate(MultipartFile file) throws IOException {
        String md5 = calculateMD5(file);
        return findByMD5(md5);
    }
}
