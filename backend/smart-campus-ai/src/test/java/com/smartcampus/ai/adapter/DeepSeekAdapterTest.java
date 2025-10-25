package com.smartcampus.ai.adapter;

import com.smartcampus.ai.BaseTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.ai.dto.AiModelInfo;
import com.smartcampus.ai.dto.ChatMessage;
import com.smartcampus.ai.entity.AiProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@DisplayName("DeepSeek Adapter 测试")
class DeepSeekAdapterTest extends BaseTest {

    @InjectMocks
    private DeepSeekAdapter deepSeekAdapter;

    @Mock
    private RestTemplate restTemplate;

    // WebClient mock is skipped for brevity, similar to OpenAiAdapterTest

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    private AiProvider testProvider;
    private List<ChatMessage> testMessages;

    @BeforeEach
    public void setUp() {
        super.setUp();
        testProvider = new AiProvider();
        testProvider.setId(2L);
        testProvider.setProviderCode("deepseek");
        testProvider.setProviderName("DeepSeek");
        testProvider.setBaseUrl("https://api.deepseek.com");
        testProvider.setApiEndpoint("/v1/chat/completions");
        testProvider.setStatus((short) 1);

        testMessages = List.of(
            ChatMessage.builder().role("user").content("Hello").build()
        );
    }

    @Test
    @DisplayName("should_ReturnChatResponse_when_ChatApiCallSucceeds")
    void should_ReturnChatResponse_when_ChatApiCallSucceeds() throws Exception {
        // Arrange
        String expectedResponse = "你好!";
        String deepSeekResponseJson = String.format(
            "{\"choices\":[{\"message\":{\"content\":\"%s\"}}]}", expectedResponse
        );

        // We can't mock System.getenv, so we assume the key is present for this test
        // In a real scenario, this would be handled by a test-specific configuration
        ResponseEntity<String> successResponse = new ResponseEntity<>(deepSeekResponseJson, HttpStatus.OK);
        when(restTemplate.exchange(
            eq(testProvider.getFullApiUrl()),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            eq(String.class)
        )).thenReturn(successResponse);

        // Act
        String actualResponse = deepSeekAdapter.chat(testMessages, testProvider, "deepseek-chat", Map.of());

        // Assert
        assertThat(actualResponse).isEqualTo(expectedResponse);
    }

    @Test
    @DisplayName("should_ThrowException_when_ChatApiCallFails")
    void should_ThrowException_when_ChatApiCallFails() {
        // Arrange
        ResponseEntity<String> errorResponse = new ResponseEntity<>("Error", HttpStatus.BAD_REQUEST);
        when(restTemplate.exchange(
            any(String.class), any(HttpMethod.class), any(HttpEntity.class), eq(String.class)
        )).thenReturn(errorResponse);

        // Act & Assert
        assertThatThrownBy(() -> deepSeekAdapter.chat(testMessages, testProvider, "deepseek-chat", Map.of()))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("DeepSeek AI Adapter API调用失败");
    }

    @Test
    @DisplayName("should_ReturnPredefinedModels_when_GetModelsIsCalled")
    void should_ReturnPredefinedModels_when_GetModelsIsCalled() throws Exception {
        // Act
        List<AiModelInfo> models = deepSeekAdapter.getModels(testProvider);

        // Assert
        assertThat(models).hasSize(2);
        assertThat(models.get(0).getId()).isEqualTo("deepseek-chat");
        assertThat(models.get(1).getId()).isEqualTo("deepseek-coder");
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_TestConnectionSucceeds")
    void should_ReturnSuccess_when_TestConnectionSucceeds() throws Exception {
        // Arrange
        String mockResponse = "你好，有什么可以帮助你的吗？";
        String deepSeekResponseJson = String.format(
            "{\"choices\":[{\"message\":{\"content\":\"%s\"}}]}", mockResponse
        );
        ResponseEntity<String> successResponse = new ResponseEntity<>(deepSeekResponseJson, HttpStatus.OK);
        when(restTemplate.exchange(
            any(String.class), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)
        )).thenReturn(successResponse);

        // Act
        Map<String, Object> result = deepSeekAdapter.testConnection(testProvider);

        // Assert
        assertThat(result.get("success")).isEqualTo(true);
        assertThat(result.get("message")).isEqualTo("DeepSeek AI Adapter连接测试成功");
        assertThat(result.get("testResponse")).asString().isNotBlank();
    }
}