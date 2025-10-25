package com.smartcampus.file.controller;

import com.alibaba.excel.EasyExcel;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.file.dto.ImportResultDTO;
import com.smartcampus.file.dto.UserImportDTO;
import com.smartcampus.file.service.UserImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户批量导入控制器
 *
 * @author BaSui
 * @date 2025-10-09
 */
@RestController
@RequestMapping("/api/users/import")
@RequiredArgsConstructor
@Tag(name = "用户批量导入", description = "用户批量导入功能")
public class UserImportController {

    private final UserImportService userImportService;

    /**
     * 下载用户导入模板
     */
    @Operation(summary = "下载导入模板", description = "下载用户批量导入Excel模板")
    @RequirePermission("file:import:query")
    @GetMapping("/template")
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-Disposition", "attachment; filename=user_import_template.xlsx");

        // 创建示例数据
        List<UserImportDTO> exampleData = new ArrayList<>();
        UserImportDTO example = new UserImportDTO();
        example.setUsername("zhangsan");
        example.setRealName("张三");
        example.setGender("男");
        example.setEmail("zhangsan@example.com");
        example.setPhone("13800138000");
        example.setRoleCode("STUDENT");
        example.setStudentNo("2025001");
        exampleData.add(example);

        EasyExcel.write(response.getOutputStream(), UserImportDTO.class)
                .sheet("用户数据")
                .doWrite(exampleData);
    }

    /**
     * 批量导入用户
     */
    @OperationLog(module = "用户管理", type = "IMPORT", description = "批量导入用户")
    @Operation(summary = "批量导入用户", description = "通过Excel批量导入用户数据")
    @RequirePermission("file:import:create")
    @PostMapping
    public ApiResult<ImportResultDTO> importUsers(
            @RequestParam("file") MultipartFile file) {
        
        ImportResultDTO result = userImportService.importUsers(file);
        return ApiResult.success(result);
    }

    /**
     * 导出导入结果
     */
    @Operation(summary = "导出导入结果", description = "将导入结果导出为Excel文件")
    @RequirePermission("file:import:query")
    @PostMapping("/export-result")
    public void exportImportResult(
            @RequestBody ImportResultDTO result,
            HttpServletResponse response) throws IOException {
        
        byte[] excelData = userImportService.exportImportResult(result);
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-Disposition", "attachment; filename=import_result.xlsx");
        response.setContentLength(excelData.length);
        
        response.getOutputStream().write(excelData);
        response.getOutputStream().flush();
    }
}
