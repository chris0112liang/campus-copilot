package com.smartcampus.notice.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.notice.dto.MailSendDTO;
import com.smartcampus.notice.dto.MailHistoryQueryDTO;
import com.smartcampus.notice.dto.MailHistorySaveDTO;
import com.smartcampus.notice.entity.MailHistory;
import com.smartcampus.notice.service.MailService;
import com.smartcampus.notice.service.MailHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 邮件管理控制器
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 艹，这个邮件ControllerBaSui我写得很简洁，提供邮件发送、测试配置等功能！
 */
@Slf4j
@RestController
@RequestMapping("/api/mail")
@RequiredArgsConstructor
@Tag(name = "邮件管理", description = "提供邮件发送、测试配置等功能")
public class MailController {

    private final MailService mailService;
    private final MailHistoryService mailHistoryService;

    /**
     * 发送简单文本邮件
     *
     * @param mailDTO 邮件信息
     * @return 发送结果
     */
    @RequirePermission("notice:mail:send")
    @PostMapping("/send/simple")
    @Operation(summary = "发送简单文本邮件", description = "发送纯文本格式的邮件，支持抄送和密送")
    public ApiResult<String> sendSimpleMail(@RequestBody @Parameter(description = "邮件信息") MailSendDTO mailDTO) {
        log.info("收到简单邮件发送请求，收件人: {}, cc: {}, bcc: {}, 主题: {}",
                 mailDTO.getTo(), mailDTO.getCc(), mailDTO.getBcc(), mailDTO.getSubject());

        mailService.sendSimpleMail(mailDTO.getTo(), mailDTO.getSubject(), mailDTO.getContent(),
                                    mailDTO.getCc(), mailDTO.getBcc());

        return ApiResult.success("邮件发送成功");
    }

    /**
     * 发送HTML邮件
     *
     * @param mailDTO 邮件信息
     * @return 发送结果
     */
    @RequirePermission("notice:mail:send")
    @PostMapping("/send/html")
    @Operation(summary = "发送HTML邮件", description = "发送HTML格式的邮件，支持抄送和密送")
    public ApiResult<String> sendHtmlMail(@RequestBody @Parameter(description = "邮件信息") MailSendDTO mailDTO) {
        log.info("收到HTML邮件发送请求，收件人: {}, cc: {}, bcc: {}, 主题: {}",
                 mailDTO.getTo(), mailDTO.getCc(), mailDTO.getBcc(), mailDTO.getSubject());

        mailService.sendHtmlMail(mailDTO.getTo(), mailDTO.getSubject(), mailDTO.getContent(),
                                  mailDTO.getCc(), mailDTO.getBcc());

        return ApiResult.success("HTML邮件发送成功");
    }

    /**
     * 异步发送简单邮件
     *
     * @param mailDTO 邮件信息
     * @return 发送结果
     */
    @RequirePermission("notice:mail:send")
    @PostMapping("/send/simple/async")
    @Operation(summary = "异步发送简单邮件", description = "异步发送纯文本格式的邮件（不阻塞主线程），支持抄送和密送")
    public ApiResult<String> sendSimpleMailAsync(@RequestBody @Parameter(description = "邮件信息") MailSendDTO mailDTO) {
        log.info("收到异步简单邮件发送请求，收件人: {}, cc: {}, bcc: {}, 主题: {}",
                 mailDTO.getTo(), mailDTO.getCc(), mailDTO.getBcc(), mailDTO.getSubject());

        mailService.sendSimpleMailAsync(mailDTO.getTo(), mailDTO.getSubject(), mailDTO.getContent(),
                                         mailDTO.getCc(), mailDTO.getBcc());

        return ApiResult.success("邮件已提交异步发送队列");
    }

    /**
     * 异步发送HTML邮件
     *
     * @param mailDTO 邮件信息
     * @return 发送结果
     */
    @RequirePermission("notice:mail:send")
    @PostMapping("/send/html/async")
    @Operation(summary = "异步发送HTML邮件", description = "异步发送HTML格式的邮件（不阻塞主线程），支持抄送和密送")
    public ApiResult<String> sendHtmlMailAsync(@RequestBody @Parameter(description = "邮件信息") MailSendDTO mailDTO) {
        log.info("收到异步HTML邮件发送请求，收件人: {}, cc: {}, bcc: {}, 主题: {}",
                 mailDTO.getTo(), mailDTO.getCc(), mailDTO.getBcc(), mailDTO.getSubject());

        mailService.sendHtmlMailAsync(mailDTO.getTo(), mailDTO.getSubject(), mailDTO.getContent(),
                                       mailDTO.getCc(), mailDTO.getBcc());

        return ApiResult.success("HTML邮件已提交异步发送队列");
    }

    /**
     * 测试邮件配置
     *
     * @param testEmail 测试邮箱地址
     * @return 测试结果
     */
    @RequirePermission("notice:mail:test")
    @GetMapping("/test")
    @Operation(summary = "测试邮件配置", description = "向指定邮箱发送测试邮件，验证邮件服务配置是否正确")
    public ApiResult<String> testMailConfig(
            @RequestParam @Parameter(description = "测试邮箱地址", required = true) String testEmail
    ) {
        log.info("收到邮件配置测试请求，测试邮箱: {}", testEmail);

        String result = mailService.testMailConfig(testEmail);

        return ApiResult.success(result);
    }
    /**
     * 分页查询邮件发送历史记录
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @RequirePermission("notice:mail:history:query")
    @GetMapping("/history/page")
    @Operation(summary = "分页查询邮件历史", description = "查询邮件发送历史记录，支持按发件人、收件人、主题、状态、日期范围筛选")
    public ApiResult<PageResult<MailHistory>> pageMailHistory(
            @Parameter(description = "查询条件") MailHistoryQueryDTO queryDTO
    ) {
        log.info("收到邮件历史分页查询请求，pageNum: {}, pageSize: {}, status: {}",
                 queryDTO.getPageNum(), queryDTO.getPageSize(), queryDTO.getStatus());

        PageResult<MailHistory> result = mailHistoryService.pageHistory(queryDTO);

        return ApiResult.success(result);
    }

    /**
     * 批量发送邮件并保存历史记录
     *
     * @param dtoList 邮件列表
     * @return 发送结果
     */
    @RequirePermission("notice:mail:send")
    @PostMapping("/send/batch")
    @Operation(summary = "批量发送邮件", description = "批量发送邮件并保存历史记录，适用于批量通知、营销邮件等场景")
    public ApiResult<String> batchSendMail(
            @RequestBody @Parameter(description = "邮件列表") java.util.List<MailHistorySaveDTO> dtoList
    ) {
        log.info("收到批量邮件发送请求，邮件数量: {}", dtoList.size());

        int successCount = mailHistoryService.batchSendAndSave(dtoList);

        return ApiResult.success("批量发送完成，成功: " + successCount + "/" + dtoList.size());
    }

    /**
     * 重发邮件
     *
     * @param id 邮件历史记录ID
     * @return 重发结果
     */
    @RequirePermission("notice:mail:resend")
    @PostMapping("/history/{id}/resend")
    @Operation(summary = "重发邮件", description = "根据历史记录ID重新发送邮件，适用于发送失败或需要重复发送的场景")
    public ApiResult<String> resendMail(
            @PathVariable @Parameter(description = "邮件历史记录ID", required = true) Long id
    ) {
        log.info("收到邮件重发请求，历史记录ID: {}", id);

        boolean success = mailHistoryService.resendMail(id);

        return success ? ApiResult.success("邮件重发成功") : ApiResult.error("邮件重发失败");
    }
}

