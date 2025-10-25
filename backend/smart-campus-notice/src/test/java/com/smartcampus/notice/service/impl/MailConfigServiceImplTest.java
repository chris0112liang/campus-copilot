package com.smartcampus.notice.service.impl;
import com.smartcampus.notice.BaseTest;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.notice.dto.MailConfigSaveDTO;
import com.smartcampus.notice.dto.MailConfigUpdateDTO;
import com.smartcampus.notice.entity.MailConfig;
import com.smartcampus.notice.factory.MailSenderFactory;
import com.smartcampus.notice.mapper.MailConfigMapper;
import com.smartcampus.notice.vo.MailConfigVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * MailConfigService 单元测试 - TDD方式
 * <p>测试邮箱配置的增删改查功能</p>
 *
 * @author BaSui
 * @date 2025-10-16
 */
@SuppressWarnings("unchecked")
class MailConfigServiceImplTest extends BaseTest {

    @Mock
    private MailConfigMapper mailConfigMapper;

    @Mock
    private MailSenderFactory mailSenderFactory;

    @InjectMocks
    private MailConfigServiceImpl mailConfigService;

    private MailConfig testConfig;
    private MailConfigSaveDTO testSaveDTO;
    private MailConfigUpdateDTO testUpdateDTO;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 准备测试数据
        testConfig = createTestMailConfig(1L, "QQ邮箱", "smtp.qq.com", 587, 
            "test@qq.com", "password123", "notice", true);

        testSaveDTO = new MailConfigSaveDTO();
        testSaveDTO.setName("Gmail");
        testSaveDTO.setHost("smtp.gmail.com");
        testSaveDTO.setPort(587);
        testSaveDTO.setUsername("test@gmail.com");
        testSaveDTO.setPassword("password456");
        testSaveDTO.setScenario("finance");
        testSaveDTO.setProtocol("smtp");
        testSaveDTO.setEncoding("UTF-8");
        testSaveDTO.setSslEnabled(true);
        testSaveDTO.setAuthEnabled(true);

        testUpdateDTO = new MailConfigUpdateDTO();
        testUpdateDTO.setId(1L);
        testUpdateDTO.setName("QQ邮箱更新");
        testUpdateDTO.setHost("smtp.qq.com");
        testUpdateDTO.setPort(465);
    }

    /**
     * 测试：新增邮箱配置成功
     */
    @Test
    void testSaveMailConfig_success() {
        // given
        when(mailConfigMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        // 使用Answer模拟MyBatis-Plus的insert行为，设置ID
        when(mailConfigMapper.insert(any(MailConfig.class))).thenAnswer(invocation -> {
            MailConfig config = invocation.getArgument(0);
            config.setId(1L); // 模拟数据库生成ID
            return 1;
        });

        // when
        Long configId = mailConfigService.saveMailConfig(testSaveDTO);

        // then
        assertNotNull(configId, "新增配置应该返回ID");
        assertEquals(1L, configId, "配置ID应该为1");
        verify(mailConfigMapper, times(1)).selectCount(any(LambdaQueryWrapper.class));
        verify(mailConfigMapper, times(1)).insert(any(MailConfig.class));
    }

    /**
     * 测试：场景标识重复应该抛出异常
     */
    @Test
    void testSaveMailConfig_duplicateScenario_shouldThrowException() {
        // given - 场景已存在
        when(mailConfigMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> mailConfigService.saveMailConfig(testSaveDTO),
            "场景重复应该抛出BusinessException"
        );

        assertTrue(exception.getMessage().contains("场景"), "异常消息应该提示场景重复");
        verify(mailConfigMapper, times(1)).selectCount(any(LambdaQueryWrapper.class));
        verify(mailConfigMapper, never()).insert(any(MailConfig.class));
    }

    /**
     * 测试：更新邮箱配置成功
     */
    @Test
    void testUpdateMailConfig_success() {
        // given
        when(mailConfigMapper.selectById(1L)).thenReturn(testConfig);
        when(mailConfigMapper.updateById(any(MailConfig.class))).thenReturn(1);
        doNothing().when(mailSenderFactory).evictCache(1L);

        // when
        mailConfigService.updateMailConfig(testUpdateDTO);

        // then
        verify(mailConfigMapper, times(1)).selectById(1L);
        verify(mailConfigMapper, times(1)).updateById(any(MailConfig.class));
        verify(mailSenderFactory, times(1)).evictCache(1L);
    }

    /**
     * 测试：更新不存在的配置应该抛出异常
     */
    @Test
    void testUpdateMailConfig_notFound_shouldThrowException() {
        // given
        when(mailConfigMapper.selectById(999L)).thenReturn(null);
        testUpdateDTO.setId(999L);

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> mailConfigService.updateMailConfig(testUpdateDTO),
            "更新不存在的配置应该抛出BusinessException"
        );

        assertTrue(exception.getMessage().contains("不存在"), "异常消息应该提示配置不存在");
        verify(mailConfigMapper, times(1)).selectById(999L);
        verify(mailConfigMapper, never()).updateById(any(MailConfig.class));
    }

    /**
     * 测试：删除邮箱配置成功
     */
    @Test
    void testDeleteMailConfig_success() {
        // given
        when(mailConfigMapper.selectById(1L)).thenReturn(testConfig);
        when(mailConfigMapper.deleteById(1L)).thenReturn(1);
        doNothing().when(mailSenderFactory).evictCache(1L);

        // when
        mailConfigService.deleteMailConfig(1L);

        // then
        verify(mailConfigMapper, times(1)).selectById(1L);
        verify(mailConfigMapper, times(1)).deleteById(1L);
        verify(mailSenderFactory, times(1)).evictCache(1L);
    }

    /**
     * 测试：删除不存在的配置应该抛出异常
     */
    @Test
    void testDeleteMailConfig_notFound_shouldThrowException() {
        // given
        when(mailConfigMapper.selectById(999L)).thenReturn(null);

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> mailConfigService.deleteMailConfig(999L),
            "删除不存在的配置应该抛出BusinessException"
        );

        assertTrue(exception.getMessage().contains("不存在"), "异常消息应该提示配置不存在");
        verify(mailConfigMapper, times(1)).selectById(999L);
        verify(mailConfigMapper, never()).deleteById(999L);
    }

    /**
     * 测试：根据ID查询邮箱配置
     */
    @Test
    void testGetMailConfigById_success() {
        // given
        when(mailConfigMapper.selectById(1L)).thenReturn(testConfig);

        // when
        MailConfigVO configVO = mailConfigService.getMailConfigById(1L);

        // then
        assertNotNull(configVO, "应该返回配置VO");
        assertEquals("QQ邮箱", configVO.getName(), "名称应该匹配");
        assertEquals("smtp.qq.com", configVO.getHost(), "主机应该匹配");
        assertEquals(587, configVO.getPort(), "端口应该匹配");
        verify(mailConfigMapper, times(1)).selectById(1L);
    }

    /**
     * 测试：根据场景标识查询邮箱配置
     */
    @Test
    void testGetMailConfigByScenario_success() {
        // given
        when(mailConfigMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testConfig);

        // when
        MailConfig config = mailConfigService.getMailConfigByScenario("notice");

        // then
        assertNotNull(config, "应该返回配置实体");
        assertEquals("notice", config.getScenario(), "场景应该匹配");
        verify(mailConfigMapper, times(1)).selectOne(any(LambdaQueryWrapper.class));
    }

    /**
     * 测试：场景不存在应该返回null
     */
    @Test
    void testGetMailConfigByScenario_notFound_shouldReturnNull() {
        // given
        when(mailConfigMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        // when
        MailConfig config = mailConfigService.getMailConfigByScenario("nonexistent");

        // then
        assertNull(config, "不存在的场景应该返回null");
        verify(mailConfigMapper, times(1)).selectOne(any(LambdaQueryWrapper.class));
    }

    /**
     * 测试：分页查询邮箱配置
     */
    @Test
    void testPageMailConfigs_success() {
        // given
        List<MailConfig> configList = Arrays.asList(
            testConfig,
            createTestMailConfig(2L, "Gmail", "smtp.gmail.com", 587, 
                "test@gmail.com", "password456", "finance", true)
        );
        
        Page<MailConfig> mockPage = new Page<>(1, 10);
        mockPage.setRecords(configList);
        mockPage.setTotal(2);

        when(mailConfigMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
            .thenReturn(mockPage);

        // when
        Page<MailConfigVO> resultPage = mailConfigService.pageMailConfigs(1, 10, "邮箱", true);

        // then
        assertNotNull(resultPage, "分页结果不应该为空");
        assertEquals(2, resultPage.getTotal(), "总数应该为2");
        assertEquals(2, resultPage.getRecords().size(), "记录数应该为2");
        verify(mailConfigMapper, times(1)).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    /**
     * 测试：启用/禁用邮箱配置
     */
    @Test
    void testToggleMailConfigStatus_success() {
        // given
        when(mailConfigMapper.selectById(1L)).thenReturn(testConfig);
        when(mailConfigMapper.updateById(any(MailConfig.class))).thenReturn(1);
        doNothing().when(mailSenderFactory).evictCache(1L);

        // when - 禁用
        mailConfigService.toggleMailConfigStatus(1L, false);

        // then
        verify(mailConfigMapper, times(1)).selectById(1L);
        verify(mailConfigMapper, times(1)).updateById(argThat((MailConfig config) -> 
            !config.getEnabled() // 应该设置为false
        ));
        verify(mailSenderFactory, times(1)).evictCache(1L);
    }

    /**
     * 测试：获取所有启用的邮箱配置
     */
    @Test
    void testListEnabledConfigs_success() {
        // given
        List<MailConfig> enabledConfigs = Arrays.asList(testConfig);
        when(mailConfigMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(enabledConfigs);

        // when
        List<MailConfig> result = mailConfigService.listEnabledConfigs();

        // then
        assertNotNull(result, "结果不应该为空");
        assertEquals(1, result.size(), "应该返回1个启用的配置");
        assertTrue(result.get(0).getEnabled(), "配置应该是启用状态");
        verify(mailConfigMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
    }

    // ========== 辅助方法 ==========

    /**
     * 创建测试用的邮箱配置
     */
    private MailConfig createTestMailConfig(Long id, String name, String host, Integer port,
                                           String username, String password, String scenario, Boolean enabled) {
        MailConfig config = new MailConfig();
        config.setId(id);
        config.setName(name);
        config.setHost(host);
        config.setPort(port);
        config.setUsername(username);
        config.setPassword(password);
        config.setScenario(scenario);
        config.setProtocol("smtp");
        config.setEncoding("UTF-8");
        config.setSslEnabled(false);
        config.setAuthEnabled(true);
        config.setEnabled(enabled);
        config.setCreateTime(LocalDateTime.now());
        config.setUpdateTime(LocalDateTime.now());
        return config;
    }
}
