package com.smartcampus.ai.adapter;
import com.smartcampus.ai.BaseTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.ai.dto.AiModelInfo;
import com.smartcampus.ai.dto.ChatMessage;
import com.smartcampus.ai.entity.AiProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Google AI Gemini Adapter 测试")
class GoogleAiAdapterTest extends BaseTest {

    @InjectMocks
    private GoogleAiAdapter googleAiAdapter;

    @Mock
    private RestTemplate restTemplate;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    private AiProvider testProvider;
    private List<ChatMessage> testMessages;

    @BeforeEach
    public void setUp() {
        super.setUp();
        testProvider = new AiProvider();
        testProvider.setId(3L);
        testProvider.setProviderCode("gemini");
        testProvider.setProviderName("Google AI");
        testProvider.setBaseUrl("https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent");
        testProvider.setStatus((short) 1);

        testMessages = List.of(
            ChatMessage.builder().role("user").content("Explain quantum computing.").build()
        );
    }

    @Test
    @DisplayName("should_BuildCorrectRequestBody_for_GoogleAiFormat")
    void should_BuildCorrectRequestBody_for_GoogleAiFormat() throws Exception {
        // Arrange
        String mockResponseJson = "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"It's complicated.\"}]}}]}";
        ResponseEntity<String> successResponse = new ResponseEntity<>(mockResponseJson, HttpStatus.OK);
        
        // We can't mock System.getenv, so we assume the key is present for this test
        when(restTemplate.exchange(
            any(String.class), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)
        )).thenReturn(successResponse);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<HttpEntity<Map<String, Object>>> entityCaptor = 
                (ArgumentCaptor<HttpEntity<Map<String, Object>>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(HttpEntity.class);

        // Act
        googleAiAdapter.chat(testMessages, testProvider, "gemini-pro", Map.of());

        // Assert
        verify(restTemplate).exchange(any(String.class), eq(HttpMethod.POST), entityCaptor.capture(), eq(String.class));
        
        Map<String, Object> requestBody = entityCaptor.getValue().getBody();
        assertThat(requestBody).isNotNull();
        
        // 1. Check for 'contents' instead of 'messages'
        assertThat(requestBody.get("contents")).isInstanceOf(List.class);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> contents = (List<Map<String, Object>>) requestBody.get("contents");
        assertThat(contents).hasSize(1);

        // 2. Check the structure of a content item
        Map<String, Object> firstContent = contents.get(0);
        assertThat(firstContent.get("role")).isEqualTo("user");
        assertThat(firstContent.get("parts")).isInstanceOf(List.class);

        // 3. Check the structure of a part
        @SuppressWarnings("unchecked")
        List<Map<String, String>> parts = (List<Map<String, String>>) firstContent.get("parts");
        assertThat(parts).hasSize(1);
        assertThat(parts.get(0).get("text")).isEqualTo("Explain quantum computing.");

        // 4. Check for 'generationConfig'
        assertThat(requestBody.get("generationConfig")).isInstanceOf(Map.class);
    }

    @Test
    @DisplayName("should_ParseCorrectResponse_from_GoogleAiFormat")
    void should_ParseCorrectResponse_from_GoogleAiFormat() throws Exception {
        // Arrange
        String expectedText = "Quantum computing is a type of computation that harnesses the collective properties of quantum states.";
        String googleResponseJson = String.format(
            "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"%s\"}]}}]}", expectedText
        );
        ResponseEntity<String> successResponse = new ResponseEntity<>(googleResponseJson, HttpStatus.OK);
        
        when(restTemplate.exchange(
            any(String.class), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)
        )).thenReturn(successResponse);

        // Act
        String actualResponse = googleAiAdapter.chat(testMessages, testProvider, "gemini-pro", Map.of());

        // Assert
        assertThat(actualResponse).isEqualTo(expectedText);
    }

    @Test
    @DisplayName("should_ReturnPredefinedModels_for_GoogleAI")
    void should_ReturnPredefinedModels_for_GoogleAI() throws Exception {
        // Act
        List<AiModelInfo> models = googleAiAdapter.getModels(testProvider);

        // Assert
        assertThat(models).isNotEmpty();
        assertThat(models.stream().anyMatch(m -> m.getId().equals("gemini-pro"))).isTrue();
        assertThat(models.stream().anyMatch(m -> m.getId().equals("gemini-1.5-pro-latest"))).isTrue();
        assertThat(models.stream().anyMatch(m -> m.getId().equals("gemini-2.5-flash"))).isTrue();
    }
}