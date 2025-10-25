package com.smartcampus.card.integration;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.card.service.AuthorityValidationService;
import com.smartcampus.card.service.CardMerchantService;
import com.smartcampus.card.vo.MerchantVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 商户管理权限集成测试
 *
 * 验证 AuthorityValidationService 搭配真实安全链路时，
 * 具备/缺失权限的请求能否正确放行或拦截。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
@DisplayName("商户管理权限集成测试")
class CardMerchantSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CardMerchantService merchantService;

    @MockBean
    private RedisTemplate<String, Object> redisTemplate;

    @SpyBean
    private AuthorityValidationService authorityValidationService;

    @Test
    @DisplayName("拥有 card:merchant:list 权限可正常访问分页接口")
    @WithMockUser(authorities = "card:merchant:list")
    void pageMerchant_WithProperAuthority_ShouldSucceed() throws Exception {
        Page<MerchantVO> page = new Page<>(1, 10);
        MerchantVO merchant = new MerchantVO();
        merchant.setId(1L);
        merchant.setMerchantCode("M001");
        merchant.setMerchantName("综合食堂");
        merchant.setMerchantType("CANTEEN");
        merchant.setCommissionRate(new BigDecimal("0.02"));
        merchant.setCreateTime(LocalDateTime.now());
        page.setRecords(Collections.singletonList(merchant));
        page.setTotal(1);

        when(merchantService.pageMerchant(any())).thenReturn(page);

        mockMvc.perform(get("/api/card/merchant/page")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.data.total", is(1)));

        verify(merchantService, times(1)).pageMerchant(any());
    }

    @Test
    @DisplayName("缺少权限访问分页接口返回403")
    @WithMockUser(authorities = "other:permission")
    void pageMerchant_WithoutAuthority_ShouldBeForbidden() throws Exception {
        assertThrows(AccessDeniedException.class, () ->
            authorityValidationService.ensureAuthority("card:merchant:list")
        );

        mockMvc.perform(get("/api/card/merchant/page")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isForbidden());

        verify(merchantService, never()).pageMerchant(any());
    }

    @Test
    @DisplayName("拥有结算权限的任意一个即可执行结算")
    @WithMockUser(authorities = "card:merchant:settlement")
    void settleMerchant_WithAnyAllowedAuthority_ShouldPass() throws Exception {
        when(merchantService.settleMerchant(eq(1L), any(), any())).thenReturn("SETTLE_OK");

        mockMvc.perform(post("/api/card/merchant/1/settlement")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.data", is("SETTLE_OK")));

        verify(merchantService, times(1)).settleMerchant(eq(1L), any(), any());
    }

    @Test
    @DisplayName("没有结算权限时结算接口返回403")
    @WithMockUser(authorities = "card:merchant:list")
    void settleMerchant_WithoutAuthority_ShouldBeForbidden() throws Exception {
        assertThrows(AccessDeniedException.class, () ->
            authorityValidationService.ensureAuthority("card:merchant:settle", "card:merchant:settlement")
        );

        mockMvc.perform(post("/api/card/merchant/1/settlement")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(merchantService, never()).settleMerchant(anyLong(), any(), any());
    }
}
