package com.smartcampus.common.util.web;

import lombok.extern.slf4j.Slf4j;
import org.owasp.encoder.Encode;

import java.util.regex.Pattern;

/**
 * XSS攻击防护工具类
 *
 * <p>使用OWASP Java Encoder库进行XSS过滤，防止跨站脚本攻击</p>
 *
 * <h3>主要功能：</h3>
 * <ul>
 *   <li>HTML内容过滤 - 转义HTML特殊字符</li>
 *   <li>JavaScript内容过滤 - 转义JavaScript特殊字符</li>
 *   <li>SQL注入防护 - 过滤SQL关键字</li>
 *   <li>危险脚本检测 - 检测并移除危险标签</li>
 * </ul>
 *
 * <h3>使用场景：</h3>
 * <pre>
 * {@code
 * // 过滤用户输入的HTML内容
 * String safeHtml = XSSUtil.cleanHtml(userInput);
 *
 * // 过滤用户输入的JavaScript内容
 * String safeJs = XSSUtil.cleanJavaScript(userInput);
 *
 * // 综合清理（推荐）
 * String cleanInput = XSSUtil.clean(userInput);
 * }
 * </pre>
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
public class XSSUtil {

    /**
     * 危险脚本模式（script、iframe、onclick等）
     */
    private static final Pattern[] SCRIPT_PATTERNS = {
            Pattern.compile("<script[^>]*?>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
            Pattern.compile("<iframe[^>]*?>.*?</iframe>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
            Pattern.compile("<object[^>]*?>.*?</object>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
            Pattern.compile("<embed[^>]*?>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("eval\\((.*)\\)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("expression\\((.*)\\)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("vbscript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onload(.*?)=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onerror(.*?)=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onclick(.*?)=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onmouseover(.*?)=", Pattern.CASE_INSENSITIVE)
    };

    /**
     * SQL注入关键字模式
     */
    private static final Pattern[] SQL_PATTERNS = {
            Pattern.compile("\\bselect\\b.*\\bfrom\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\binsert\\b.*\\binto\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bupdate\\b.*\\bset\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bdelete\\b.*\\bfrom\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bdrop\\b.*\\btable\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bexec\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bexecute\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bor\\b.*=.*", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\band\\b.*=.*", Pattern.CASE_INSENSITIVE)
    };

    /**
     * 综合清理（推荐使用）
     *
     * <p>依次执行以下清理步骤：</p>
     * <ol>
     *   <li>移除危险脚本标签</li>
     *   <li>转义HTML特殊字符</li>
     *   <li>过滤SQL注入关键字</li>
     * </ol>
     *
     * @param value 待清理的字符串
     * @return 清理后的安全字符串
     */
    public static String clean(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        try {
            // 1. 移除危险脚本
            value = stripXSS(value);

            // 2. HTML转义
            value = Encode.forHtml(value);

            // 3. 过滤SQL注入
            value = stripSQL(value);

            return value;
        } catch (Exception e) {
            log.error("XSS清理失败: value={}", value, e);
            // 清理失败，返回空字符串（安全第一）
            return "";
        }
    }

    /**
     * 清理HTML内容（转义HTML特殊字符）
     *
     * <p>将以下字符转义为HTML实体：</p>
     * <ul>
     *   <li>{@code <} → {@code &lt;}</li>
     *   <li>{@code >} → {@code &gt;}</li>
     *   <li>{@code &} → {@code &amp;}</li>
     *   <li>{@code "} → {@code &quot;}</li>
     *   <li>{@code '} → {@code &#x27;}</li>
     * </ul>
     *
     * @param value 待清理的HTML内容
     * @return 转义后的安全HTML内容
     */
    public static String cleanHtml(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return Encode.forHtml(value);
    }

    /**
     * 清理JavaScript内容（转义JavaScript特殊字符）
     *
     * <p>转义以下特殊字符，防止JavaScript注入：</p>
     * <ul>
     *   <li>单引号、双引号</li>
     *   <li>反斜杠</li>
     *   <li>换行符、回车符</li>
     * </ul>
     *
     * @param value 待清理的JavaScript内容
     * @return 转义后的安全JavaScript内容
     */
    public static String cleanJavaScript(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return Encode.forJavaScript(value);
    }

    /**
     * 清理URL内容（URL编码）
     *
     * @param value 待清理的URL
     * @return URL编码后的安全内容
     */
    public static String cleanUrl(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return Encode.forUriComponent(value);
    }

    /**
     * 清理CSS内容（转义CSS特殊字符）
     *
     * @param value 待清理的CSS内容
     * @return 转义后的安全CSS内容
     */
    public static String cleanCss(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return Encode.forCssString(value);
    }

    /**
     * 移除XSS攻击脚本（移除危险标签和事件）
     *
     * <p>使用正则表达式移除以下危险内容：</p>
     * <ul>
     *   <li>{@code <script>} 标签</li>
     *   <li>{@code <iframe>} 标签</li>
     *   <li>{@code <object>} 标签</li>
     *   <li>{@code <embed>} 标签</li>
     *   <li>{@code javascript:} 协议</li>
     *   <li>{@code onload}、{@code onerror} 等事件属性</li>
     * </ul>
     *
     * @param value 待清理的字符串
     * @return 移除危险脚本后的字符串
     */
    private static String stripXSS(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        // 移除所有危险脚本模式
        for (Pattern pattern : SCRIPT_PATTERNS) {
            value = pattern.matcher(value).replaceAll("");
        }

        return value;
    }

    /**
     * 过滤SQL注入关键字
     *
     * <p>检测并移除以下SQL关键字组合：</p>
     * <ul>
     *   <li>SELECT ... FROM</li>
     *   <li>INSERT ... INTO</li>
     *   <li>UPDATE ... SET</li>
     *   <li>DELETE ... FROM</li>
     *   <li>DROP TABLE</li>
     *   <li>OR/AND 条件注入</li>
     * </ul>
     *
     * @param value 待过滤的字符串
     * @return 过滤SQL注入后的字符串
     */
    private static String stripSQL(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        // 检测SQL注入模式
        for (Pattern pattern : SQL_PATTERNS) {
            if (pattern.matcher(value).find()) {
                log.warn("检测到SQL注入尝试: value={}", value);
                // 检测到SQL注入，返回空字符串
                return "";
            }
        }

        return value;
    }

    /**
     * 检查字符串是否包含XSS攻击脚本
     *
     * @param value 待检查的字符串
     * @return true-包含XSS脚本，false-安全
     */
    public static boolean containsXSS(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }

        // 检查是否匹配任何危险脚本模式
        for (Pattern pattern : SCRIPT_PATTERNS) {
            if (pattern.matcher(value).find()) {
                log.warn("检测到XSS攻击尝试: value={}", value);
                return true;
            }
        }

        return false;
    }

    /**
     * 检查字符串是否包含SQL注入
     *
     * @param value 待检查的字符串
     * @return true-包含SQL注入，false-安全
     */
    public static boolean containsSQL(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }

        // 检查是否匹配任何SQL注入模式
        for (Pattern pattern : SQL_PATTERNS) {
            if (pattern.matcher(value).find()) {
                log.warn("检测到SQL注入尝试: value={}", value);
                return true;
            }
        }

        return false;
    }
}
