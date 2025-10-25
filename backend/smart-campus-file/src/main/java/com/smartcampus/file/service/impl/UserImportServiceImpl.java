package com.smartcampus.file.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.file.dto.ImportResultDTO;
import com.smartcampus.file.dto.UserImportDTO;
import com.smartcampus.file.service.UserImportService;
import com.smartcampus.system.entity.Role;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import com.smartcampus.system.service.RoleService;
import com.smartcampus.system.service.UserRoleService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户批量导入服务实现
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserImportServiceImpl implements UserImportService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleService roleService;
    private final UserRoleService userRoleService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportResultDTO importUsers(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "文件不能为空");
        }

        long startTime = System.currentTimeMillis();
        
        try {
            // 读取Excel数据
            List<UserImportDTO> dataList = EasyExcel.read(file.getInputStream())
                    .head(UserImportDTO.class)
                    .sheet()
                    .doReadSync();

            if (dataList == null || dataList.isEmpty()) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "Excel文件没有数据");
            }

            int successCount = 0;
            int failCount = 0;
            List<String> errors = new ArrayList<>();

            // 逐行处理数据
            for (int i = 0; i < dataList.size(); i++) {
                try {
                    UserImportDTO dto = dataList.get(i);
                    validateUserImport(dto, i + 2); // Excel行号从2开始（含表头）
                    createUserFromImport(dto);
                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    errors.add("第" + (i + 2) + "行：" + e.getMessage());
                    log.warn("用户导入失败，第{}行：{}", i + 2, e.getMessage());
                }
            }

            long duration = System.currentTimeMillis() - startTime;
            
            log.info("用户批量导入完成：总数={}, 成功={}, 失败={}, 耗时={}ms", 
                    dataList.size(), successCount, failCount, duration);

            return ImportResultDTO.builder()
                    .totalCount(dataList.size())
                    .successCount(successCount)
                    .failCount(failCount)
                    .errors(errors)
                    .duration(duration)
                    .build();

        } catch (IOException e) {
            log.error("Excel文件读取失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "Excel文件读取失败");
        }
    }

    /**
     * 校验导入数据
     */
    private void validateUserImport(UserImportDTO dto, int rowNum) {
        if (dto.getUsername() == null || dto.getUsername().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "用户名不能为空");
        }
        
        if (dto.getRealName() == null || dto.getRealName().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "姓名不能为空");
        }

        if (dto.getRoleCode() == null || dto.getRoleCode().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "角色编码不能为空");
        }

        // 校验角色编码是否合法
        if (!List.of("ADMIN", "TEACHER", "STUDENT").contains(dto.getRoleCode().toUpperCase())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, 
                    "角色编码无效，只能是ADMIN/TEACHER/STUDENT");
        }

        // 校验邮箱格式（如果提供）
        if (dto.getEmail() != null && !dto.getEmail().isEmpty()) {
            if (!dto.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "邮箱格式不正确");
            }
        }

        // 校验手机号格式（如果提供）
        if (dto.getPhone() != null && !dto.getPhone().isEmpty()) {
            if (!dto.getPhone().matches("^1[3-9]\\d{9}$")) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "手机号格式不正确");
            }
        }
    }

    /**
     * 从导入数据创建用户
     */
    private void createUserFromImport(UserImportDTO dto) {
        // 1. 检查用户名是否已存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, dto.getUsername());
        Long count = userMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException(ErrorCode.USERNAME_ALREADY_EXISTS, 
                    "用户名 " + dto.getUsername() + " 已存在");
        }

        // 2. 检查邮箱是否已存在（如果提供）
        if (dto.getEmail() != null && !dto.getEmail().isEmpty()) {
            queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getEmail, dto.getEmail());
            count = userMapper.selectCount(queryWrapper);
            if (count > 0) {
                throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS, 
                        "邮箱 " + dto.getEmail() + " 已存在");
            }
        }

        // 3. 检查手机号是否已存在（如果提供）
        if (dto.getPhone() != null && !dto.getPhone().isEmpty()) {
            queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getPhone, dto.getPhone());
            count = userMapper.selectCount(queryWrapper);
            if (count > 0) {
                throw new BusinessException(ErrorCode.PHONE_ALREADY_EXISTS, 
                        "手机号 " + dto.getPhone() + " 已存在");
            }
        }

        // 4. 创建用户对象
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setRealName(dto.getRealName());
        
        // 生成默认密码：用户名@123
        String defaultPassword = dto.getUsername() + "@123";
        user.setPassword(passwordEncoder.encode(defaultPassword));
        
        // 设置性别
        if (dto.getGender() != null) {
            if ("男".equals(dto.getGender())) {
                user.setGender(1);
            } else if ("女".equals(dto.getGender())) {
                user.setGender(2);
            } else {
                user.setGender(0);
            }
        } else {
            user.setGender(0);
        }
        
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setStatus(1); // 默认启用
        
        // 设置备注（包含角色信息和学号/工号）
        StringBuilder remark = new StringBuilder();
        remark.append("批量导入，角色：").append(dto.getRoleCode());
        if (dto.getStudentNo() != null && !dto.getStudentNo().isEmpty()) {
            remark.append("，学号/工号：").append(dto.getStudentNo());
        }
        user.setRemark(remark.toString());

        // 5. 保存用户
        int rows = userMapper.insert(user);
        if (rows == 0) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "用户创建失败");
        }

        log.info("用户导入成功：username={}, realName={}, id={}", 
                dto.getUsername(), dto.getRealName(), user.getId());
        
        // 6. 分配角色
        if (dto.getRoleCode() != null && !dto.getRoleCode().isEmpty()) {
            assignRoleToUser(user.getId(), dto.getRoleCode());
        }
    }

    /**
     * 为用户分配角色
     *
     * @param userId   用户ID
     * @param roleCode 角色编码
     */
    private void assignRoleToUser(Long userId, String roleCode) {
        try {
            // 1. 根据角色编码查询角色
            Role role = roleService.getRoleByKey(roleCode.toUpperCase());
            
            if (role == null) {
                log.warn("角色不存在，跳过分配：roleCode={}, userId={}", roleCode, userId);
                return;
            }

            // 2. 分配角色
            boolean success = userRoleService.assignRole(userId, role.getId());
            
            if (success) {
                log.info("角色分配成功：userId={}, roleId={}, roleName={}", 
                        userId, role.getId(), role.getRoleName());
            } else {
                log.warn("角色分配失败：userId={}, roleId={}", userId, role.getId());
            }
        } catch (Exception e) {
            log.error("角色分配异常：userId={}, roleCode={}", userId, roleCode, e);
            // 角色分配失败不影响用户导入，仅记录日志
        }
    }

    @Override
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = "user_import_template.xlsx";
        response.setHeader("Content-disposition", "attachment;filename=" + fileName);

        // 创建模板数据
        List<UserImportDTO> data = List.of(new UserImportDTO());

        EasyExcel.write(response.getOutputStream(), UserImportDTO.class)
                .sheet("用户导入模板")
                .doWrite(data);

        log.info("下载用户导入模板成功");
    }

    @Override
    public byte[] exportImportResult(ImportResultDTO result) throws IOException {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            // 创建导入结果数据
            List<Map<String, Object>> dataList = new ArrayList<>();
            
            // 添加汇总信息
            Map<String, Object> summary = new HashMap<>();
            summary.put("项目", "总数");
            summary.put("数量", result.getTotalCount());
            dataList.add(summary);
            
            summary = new HashMap<>();
            summary.put("项目", "成功");
            summary.put("数量", result.getSuccessCount());
            dataList.add(summary);
            
            summary = new HashMap<>();
            summary.put("项目", "失败");
            summary.put("数量", result.getFailCount());
            dataList.add(summary);
            
            summary = new HashMap<>();
            summary.put("项目", "耗时（毫秒）");
            summary.put("数量", result.getDuration());
            dataList.add(summary);
            
            // 添加空行
            dataList.add(new HashMap<>());
            
            // 添加错误详情标题
            Map<String, Object> errorTitle = new HashMap<>();
            errorTitle.put("项目", "错误详情");
            errorTitle.put("数量", "");
            dataList.add(errorTitle);
            
            // 添加错误详情
            if (result.getErrors() != null && !result.getErrors().isEmpty()) {
                for (String error : result.getErrors()) {
                    Map<String, Object> errorRow = new HashMap<>();
                    errorRow.put("项目", error);
                    errorRow.put("数量", "");
                    dataList.add(errorRow);
                }
            } else {
                Map<String, Object> noError = new HashMap<>();
                noError.put("项目", "无错误");
                noError.put("数量", "");
                dataList.add(noError);
            }
            
            // 写入Excel
            EasyExcel.write(outputStream)
                    .head(createExportHead())
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                    .sheet("导入结果")
                    .doWrite(dataList);
            
            log.info("导出导入结果成功：totalCount={}, successCount={}, failCount={}", 
                    result.getTotalCount(), result.getSuccessCount(), result.getFailCount());
            
            return outputStream.toByteArray();
        }
    }

    /**
     * 创建导出表头
     */
    private List<List<String>> createExportHead() {
        List<List<String>> head = new ArrayList<>();
        head.add(List.of("项目"));
        head.add(List.of("数量"));
        return head;
    }
}
