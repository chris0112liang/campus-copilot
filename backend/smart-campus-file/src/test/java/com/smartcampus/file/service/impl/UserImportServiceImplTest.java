package com.smartcampus.file.service.impl;
import com.smartcampus.file.BaseTest;

import com.alibaba.excel.EasyExcel;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.file.dto.ImportResultDTO;
import com.smartcampus.file.dto.UserImportDTO;
import com.smartcampus.system.entity.Role;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import com.smartcampus.system.service.RoleService;
import com.smartcampus.system.service.UserRoleService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@DisplayName("用户批量导入服务测试")
class UserImportServiceImplTest extends BaseTest {

    @InjectMocks
    private UserImportServiceImpl userImportService;

    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private RoleService roleService;
    @Mock
    private UserRoleService userRoleService;

    @Test
    @DisplayName("下载导入模板 - 成功")
    void testDownloadTemplate_Success() throws IOException {
        MockHttpServletResponse response = new MockHttpServletResponse();
        userImportService.downloadTemplate(response);

        assertThat(response.getContentType()).startsWith("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        assertThat(response.getHeader("Content-disposition")).contains("user_import_template.xlsx");
        assertThat(response.getContentAsByteArray()).isNotEmpty();
    }

    @Test
    @DisplayName("批量导入用户 - 成功")
    void testImportUsers_Success() throws IOException {
        // 准备Excel文件
        UserImportDTO user1 = new UserImportDTO();
        user1.setUsername("testuser1");
        user1.setRealName("测试用户1");
        user1.setRoleCode("STUDENT");
        
        MockMultipartFile file = createMockExcelFile(List.of(user1));

        // Mock依赖
        when(userMapper.selectCount(any())).thenReturn(0L);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed_password");
        when(userMapper.insert(any(User.class))).thenReturn(1);
        when(roleService.getRoleByKey("STUDENT")).thenReturn(new Role());
        when(userRoleService.assignRole(any(), any())).thenReturn(true);

        // 执行
        ImportResultDTO result = userImportService.importUsers(file);

        // 断言
        assertThat(result.getTotalCount()).isEqualTo(1);
        assertThat(result.getSuccessCount()).isEqualTo(1);
        assertThat(result.getFailCount()).isEqualTo(0);
    }

    @Test
    @DisplayName("批量导入用户 - 部分失败")
    void testImportUsers_PartialFail() throws IOException {
        // 准备Excel文件 (一个成功, 一个失败)
        UserImportDTO user1 = new UserImportDTO();
        user1.setUsername("testuser1");
        user1.setRealName("测试用户1");
        user1.setRoleCode("STUDENT");

        UserImportDTO user2 = new UserImportDTO(); // 无用户名，将失败
        user2.setRealName("测试用户2");
        user2.setRoleCode("TEACHER");

        MockMultipartFile file = createMockExcelFile(List.of(user1, user2));

        // Mock依赖
        when(userMapper.selectCount(any())).thenReturn(0L);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed_password");
        when(userMapper.insert(any(User.class))).thenReturn(1);
        when(roleService.getRoleByKey(anyString())).thenReturn(new Role());
        when(userRoleService.assignRole(any(), any())).thenReturn(true);

        // 执行
        ImportResultDTO result = userImportService.importUsers(file);

        // 断言
        assertThat(result.getTotalCount()).isEqualTo(2);
        assertThat(result.getSuccessCount()).isEqualTo(1);
        assertThat(result.getFailCount()).isEqualTo(1);
        assertThat(result.getErrors()).hasSize(1);
        assertThat(result.getErrors().get(0)).contains("用户名不能为空");
    }

    @Test
    @DisplayName("批量导入用户 - 文件为空")
    void testImportUsers_FileEmpty() {
        MockMultipartFile file = new MockMultipartFile("file", "test.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", new byte[0]);
        
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userImportService.importUsers(file);
        });
        
        assertThat(exception.getMessage()).isEqualTo("文件不能为空");
    }

    private MockMultipartFile createMockExcelFile(List<UserImportDTO> data) throws IOException {
        try (ByteArrayInputStream is = new ByteArrayInputStream(createExcelBytes(data))) {
            return new MockMultipartFile("file", "test.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", is);
        }
    }

    private byte[] createExcelBytes(List<UserImportDTO> data) {
        try (java.io.ByteArrayOutputStream os = new java.io.ByteArrayOutputStream()) {
            EasyExcel.write(os, UserImportDTO.class).sheet("模板").doWrite(data);
            return os.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
