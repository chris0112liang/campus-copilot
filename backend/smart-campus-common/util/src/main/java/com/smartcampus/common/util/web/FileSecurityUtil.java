package com.smartcampus.common.util.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 文件安全工具类
 *
 * <p>提供文件上传安全校验功能，包括：</p>
 * <ul>
 *   <li>文件类型白名单校验（扩展名 + MIME类型）</li>
 *   <li>Magic Number验证（文件头验证，防止伪造文件类型）</li>
 *   <li>文件名安全处理（防止路径遍历攻击）</li>
 *   <li>文件内容安全扫描（检测恶意脚本）</li>
 * </ul>
 *
 * <h3>使用示例：</h3>
 * <pre>
 * // 校验文件是否安全
 * if (!FileSecurityUtil.isFileSafe(file)) {
 *     throw new BusinessException("文件不安全");
 * }
 *
 * // 校验文件类型
 * if (!FileSecurityUtil.isAllowedFileType(file, "image")) {
 *     throw new BusinessException("不支持的文件类型");
 * }
 *
 * // 清理文件名
 * String safeName = FileSecurityUtil.sanitizeFileName(file.getOriginalFilename());
 * </pre>
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
public class FileSecurityUtil {

    // ========================================
    // 文件类型白名单（扩展名 + MIME类型）
    // ========================================

    /**
     * 图片文件白名单
     */
    private static final Map<String, List<String>> IMAGE_WHITELIST = new HashMap<>();
    static {
        IMAGE_WHITELIST.put(".jpg", Arrays.asList("image/jpeg", "image/jpg"));
        IMAGE_WHITELIST.put(".jpeg", Arrays.asList("image/jpeg", "image/jpg"));
        IMAGE_WHITELIST.put(".png", Collections.singletonList("image/png"));
        IMAGE_WHITELIST.put(".gif", Collections.singletonList("image/gif"));
        IMAGE_WHITELIST.put(".bmp", Collections.singletonList("image/bmp"));
        IMAGE_WHITELIST.put(".webp", Collections.singletonList("image/webp"));
    }

    /**
     * 文档文件白名单
     */
    private static final Map<String, List<String>> DOCUMENT_WHITELIST = new HashMap<>();
    static {
        DOCUMENT_WHITELIST.put(".pdf", Collections.singletonList("application/pdf"));
        DOCUMENT_WHITELIST.put(".doc", Arrays.asList("application/msword", "application/vnd.ms-word"));
        DOCUMENT_WHITELIST.put(".docx", Collections.singletonList("application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
        DOCUMENT_WHITELIST.put(".xls", Arrays.asList("application/vnd.ms-excel", "application/x-msexcel"));
        DOCUMENT_WHITELIST.put(".xlsx", Collections.singletonList("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        DOCUMENT_WHITELIST.put(".ppt", Collections.singletonList("application/vnd.ms-powerpoint"));
        DOCUMENT_WHITELIST.put(".pptx", Collections.singletonList("application/vnd.openxmlformats-officedocument.presentationml.presentation"));
        DOCUMENT_WHITELIST.put(".txt", Collections.singletonList("text/plain"));
    }

    /**
     * 视频文件白名单
     */
    private static final Map<String, List<String>> VIDEO_WHITELIST = new HashMap<>();
    static {
        VIDEO_WHITELIST.put(".mp4", Collections.singletonList("video/mp4"));
        VIDEO_WHITELIST.put(".avi", Arrays.asList("video/x-msvideo", "video/avi"));
        VIDEO_WHITELIST.put(".mov", Collections.singletonList("video/quicktime"));
        VIDEO_WHITELIST.put(".wmv", Collections.singletonList("video/x-ms-wmv"));
    }

    /**
     * 音频文件白名单
     */
    private static final Map<String, List<String>> AUDIO_WHITELIST = new HashMap<>();
    static {
        AUDIO_WHITELIST.put(".mp3", Collections.singletonList("audio/mpeg"));
        AUDIO_WHITELIST.put(".wav", Collections.singletonList("audio/wav"));
        AUDIO_WHITELIST.put(".ogg", Collections.singletonList("audio/ogg"));
    }

    // ========================================
    // Magic Number（文件头魔数）
    // ========================================

    /**
     * Magic Number映射表（文件头字节 -> 文件类型）
     */
    private static final Map<String, String> MAGIC_NUMBER_MAP = new HashMap<>();
    static {
        // 图片类型
        MAGIC_NUMBER_MAP.put("FFD8FF", ".jpg");     // JPEG
        MAGIC_NUMBER_MAP.put("89504E47", ".png");   // PNG
        MAGIC_NUMBER_MAP.put("47494638", ".gif");   // GIF
        MAGIC_NUMBER_MAP.put("424D", ".bmp");       // BMP
        MAGIC_NUMBER_MAP.put("52494646", ".webp");  // WebP（RIFF...WEBP）

        // 文档类型
        MAGIC_NUMBER_MAP.put("25504446", ".pdf");   // PDF (%PDF)
        MAGIC_NUMBER_MAP.put("D0CF11E0", ".doc");   // MS Office (DOC/XLS/PPT)
        MAGIC_NUMBER_MAP.put("504B0304", ".docx");  // ZIP-based (DOCX/XLSX/PPTX)

        // 视频类型
        MAGIC_NUMBER_MAP.put("66747970", ".mp4");   // MP4 (....ftyp)
        MAGIC_NUMBER_MAP.put("52494646", ".avi");   // AVI (RIFF)

        // 音频类型
        MAGIC_NUMBER_MAP.put("494433", ".mp3");     // MP3 (ID3)
        MAGIC_NUMBER_MAP.put("52494646", ".wav");   // WAV (RIFF)
    }

    // ========================================
    // 危险文件扩展名黑名单
    // ========================================

    private static final List<String> DANGEROUS_EXTENSIONS = Arrays.asList(
            ".exe", ".bat", ".cmd", ".com", ".pif", ".scr", ".vbs", ".js", ".jar",
            ".sh", ".bash", ".py", ".pl", ".php", ".asp", ".jsp", ".dll", ".so"
    );

    // ========================================
    // 危险文件内容模式（恶意脚本检测）
    // ========================================

    private static final List<Pattern> DANGEROUS_PATTERNS = Arrays.asList(
            Pattern.compile("<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
            Pattern.compile("<iframe[^>]*>.*?</iframe>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
            Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("eval\\(", Pattern.CASE_INSENSITIVE),
            Pattern.compile("base64_decode\\(", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<?php", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<%@", Pattern.CASE_INSENSITIVE)
    );

    // ========================================
    // 核心校验方法
    // ========================================

    /**
     * 综合安全校验（推荐使用）
     *
     * <p>包含以下校验：</p>
     * <ul>
     *   <li>文件名安全校验</li>
     *   <li>文件扩展名白名单校验</li>
     *   <li>Magic Number验证</li>
     *   <li>文件内容安全扫描</li>
     * </ul>
     *
     * @param file 上传的文件
     * @param allowedCategory 允许的文件类别（image/document/video/audio，可选）
     * @return true-安全，false-不安全
     */
    public static boolean isFileSafe(MultipartFile file, String allowedCategory) {
        if (file == null || file.isEmpty()) {
            log.warn("文件为空");
            return false;
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            log.warn("文件名为空");
            return false;
        }

        // 1. 文件名安全校验
        if (!isFileNameSafe(originalFilename)) {
            log.warn("文件名不安全: {}", originalFilename);
            return false;
        }

        // 2. 扩展名黑名单校验
        if (isDangerousExtension(originalFilename)) {
            log.warn("文件扩展名危险: {}", originalFilename);
            return false;
        }

        // 3. 文件类型白名单校验（如果指定了类别）
        if (allowedCategory != null && !allowedCategory.isEmpty()) {
            if (!isAllowedFileType(file, allowedCategory)) {
                log.warn("文件类型不在白名单: category={}, file={}", allowedCategory, originalFilename);
                return false;
            }
        }

        // 4. Magic Number验证
        if (!validateMagicNumber(file)) {
            log.warn("Magic Number验证失败: {}", originalFilename);
            return false;
        }

        // 5. 文件内容安全扫描
        if (containsDangerousContent(file)) {
            log.warn("文件内容包含恶意代码: {}", originalFilename);
            return false;
        }

        return true;
    }

    /**
     * 综合安全校验（不限制文件类别）
     */
    public static boolean isFileSafe(MultipartFile file) {
        return isFileSafe(file, null);
    }

    // ========================================
    // 文件类型白名单校验
    // ========================================

    /**
     * 校验文件类型是否在白名单
     *
     * @param file 上传的文件
     * @param category 文件类别（image/document/video/audio）
     * @return true-允许，false-拒绝
     */
    public static boolean isAllowedFileType(MultipartFile file, String category) {
        String originalFilename = file.getOriginalFilename();
        String contentType = file.getContentType();

        if (originalFilename == null || contentType == null) {
            return false;
        }

        String extension = getFileExtension(originalFilename).toLowerCase();

        Map<String, List<String>> whitelist = getWhitelistByCategory(category);
        if (whitelist == null) {
            return false;
        }

        // 检查扩展名是否在白名单
        if (!whitelist.containsKey(extension)) {
            return false;
        }

        // 检查MIME类型是否匹配
        List<String> allowedMimeTypes = whitelist.get(extension);
        return allowedMimeTypes.contains(contentType);
    }

    /**
     * 根据类别获取白名单
     */
    private static Map<String, List<String>> getWhitelistByCategory(String category) {
        switch (category.toLowerCase()) {
            case "image":
                return IMAGE_WHITELIST;
            case "document":
                return DOCUMENT_WHITELIST;
            case "video":
                return VIDEO_WHITELIST;
            case "audio":
                return AUDIO_WHITELIST;
            default:
                return null;
        }
    }

    // ========================================
    // Magic Number验证
    // ========================================

    /**
     * 验证文件的Magic Number（文件头）
     *
     * <p>读取文件前几个字节，验证是否与扩展名匹配</p>
     *
     * @param file 上传的文件
     * @return true-验证通过，false-验证失败
     */
    public static boolean validateMagicNumber(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            return false;
        }

        String extension = getFileExtension(originalFilename).toLowerCase();

        try (InputStream is = file.getInputStream()) {
            // 读取文件前8个字节
            byte[] header = new byte[8];
            int bytesRead = is.read(header);
            if (bytesRead < 2) {
                return false;
            }

            // 转换为十六进制字符串
            String magicNumber = bytesToHex(header).toUpperCase();

            // 验证Magic Number是否匹配扩展名
            for (Map.Entry<String, String> entry : MAGIC_NUMBER_MAP.entrySet()) {
                if (magicNumber.startsWith(entry.getKey()) && entry.getValue().equals(extension)) {
                    return true;
                }
            }

            // 特殊处理：DOCX/XLSX/PPTX都是ZIP格式（504B0304）
            if (magicNumber.startsWith("504B0304") &&
                    (extension.equals(".docx") || extension.equals(".xlsx") || extension.equals(".pptx"))) {
                return true;
            }

            // 特殊处理：WebP和AVI都可能以RIFF开头
            if (magicNumber.startsWith("52494646")) {
                // 需要进一步判断文件类型
                return extension.equals(".webp") || extension.equals(".avi") || extension.equals(".wav");
            }

            log.warn("Magic Number不匹配: extension={}, magicNumber={}", extension, magicNumber);
            return false;
        } catch (IOException e) {
            log.error("读取文件头失败", e);
            return false;
        }
    }

    /**
     * 字节数组转十六进制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }

    // ========================================
    // 文件名安全校验
    // ========================================

    /**
     * 校验文件名是否安全（防止路径遍历攻击）
     *
     * @param filename 文件名
     * @return true-安全，false-不安全
     */
    public static boolean isFileNameSafe(String filename) {
        if (filename == null || filename.isEmpty()) {
            return false;
        }

        // 检查是否包含路径遍历字符
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            return false;
        }

        // 检查是否包含空字节（Null Byte Injection）
        if (filename.contains("\0")) {
            return false;
        }

        // 检查是否包含控制字符
        for (char c : filename.toCharArray()) {
            if (Character.isISOControl(c)) {
                return false;
            }
        }

        return true;
    }

    /**
     * 清理文件名（移除不安全字符）
     *
     * @param filename 原始文件名
     * @return 安全的文件名
     */
    public static String sanitizeFileName(String filename) {
        if (filename == null || filename.isEmpty()) {
            return filename;
        }

        // 移除路径分隔符
        filename = filename.replace("/", "_").replace("\\", "_");

        // 移除路径遍历
        filename = filename.replace("..", "_");

        // 移除空字节
        filename = filename.replace("\0", "");

        // 移除控制字符
        StringBuilder sb = new StringBuilder();
        for (char c : filename.toCharArray()) {
            if (!Character.isISOControl(c)) {
                sb.append(c);
            }
        }

        return sb.toString();
    }

    // ========================================
    // 文件扩展名处理
    // ========================================

    /**
     * 获取文件扩展名（包含点号）
     *
     * @param filename 文件名
     * @return 扩展名（如 ".jpg"）
     */
    public static String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }

        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == filename.length() - 1) {
            return "";
        }

        return filename.substring(dotIndex).toLowerCase();
    }

    /**
     * 检查扩展名是否危险
     */
    private static boolean isDangerousExtension(String filename) {
        String extension = getFileExtension(filename);
        return DANGEROUS_EXTENSIONS.contains(extension);
    }

    // ========================================
    // 文件内容安全扫描
    // ========================================

    /**
     * 检查文件内容是否包含恶意代码
     *
     * <p>检测常见的Web Shell、脚本注入等恶意内容</p>
     *
     * @param file 上传的文件
     * @return true-包含危险内容，false-安全
     */
    public static boolean containsDangerousContent(MultipartFile file) {
        // 仅扫描文本类文件
        String contentType = file.getContentType();
        if (contentType == null || !isTextFile(contentType)) {
            return false;
        }

        try (InputStream is = file.getInputStream()) {
            // 读取文件内容（最多10KB）
            byte[] buffer = new byte[10240];
            int bytesRead = is.read(buffer);
            if (bytesRead <= 0) {
                return false;
            }

            String content = new String(buffer, 0, bytesRead);

            // 检测危险模式
            for (Pattern pattern : DANGEROUS_PATTERNS) {
                if (pattern.matcher(content).find()) {
                    return true;
                }
            }

            return false;
        } catch (IOException e) {
            log.error("读取文件内容失败", e);
            return false;
        }
    }

    /**
     * 判断是否为文本文件
     */
    private static boolean isTextFile(String contentType) {
        return contentType.startsWith("text/") ||
               contentType.contains("xml") ||
               contentType.contains("json") ||
               contentType.contains("javascript");
    }

    // ========================================
    // 辅助方法
    // ========================================

    /**
     * 生成安全的随机文件名（UUID + 原扩展名）
     *
     * @param originalFilename 原始文件名
     * @return 安全的文件名
     */
    public static String generateSafeFileName(String originalFilename) {
        String extension = getFileExtension(originalFilename);
        return UUID.randomUUID().toString().replace("-", "") + extension;
    }
}
