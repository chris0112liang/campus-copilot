package com.smartcampus.auth.service.impl;

import com.smartcampus.auth.dto.CasValidationResponse;
import com.smartcampus.auth.service.CasService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * CAS认证服务实现
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "auth.cas.enabled", havingValue = "true")
public class CasServiceImpl implements CasService {
    
    private final String casServerUrl;
    private final String serviceUrl;
    private final RestTemplate restTemplate;
    
    public CasServiceImpl(
            @Value("${auth.cas.server-url}") String casServerUrl,
            @Value("${auth.cas.service-url}") String serviceUrl,
            RestTemplate restTemplate) {
        this.casServerUrl = casServerUrl;
        this.serviceUrl = serviceUrl;
        this.restTemplate = restTemplate;
    }
    
    @Override
    public String generateLoginUrl() {
        return UriComponentsBuilder.fromUriString(casServerUrl + "/login")
                .queryParam("service", serviceUrl)
                .toUriString();
    }
    
    @Override
    public CasValidationResponse validateServiceTicket(String ticket) {
        if (!StringUtils.hasText(ticket)) {
            throw new IllegalArgumentException("Service ticket cannot be empty");
        }
        
        try {
            // 构建验证URL
            String validateUrl = UriComponentsBuilder.fromUriString(casServerUrl + "/serviceValidate")
                    .queryParam("service", URLEncoder.encode(serviceUrl, StandardCharsets.UTF_8))
                    .queryParam("ticket", ticket)
                    .toUriString();
            
            log.info("Validating CAS ticket: {}", validateUrl);
            
            // 调用CAS Server验证票据
            String xmlResponse = restTemplate.getForObject(validateUrl, String.class);
            
            log.debug("CAS validation response: {}", xmlResponse);
            
            // 解析XML响应
            return parseValidationResponse(xmlResponse);
        } catch (Exception e) {
            log.error("Failed to validate CAS ticket: {}", ticket, e);
            throw new RuntimeException("Failed to validate CAS ticket", e);
        }
    }
    
    @Override
    public String generateLogoutUrl() {
        return casServerUrl + "/logout";
    }
    
    @Override
    public String generateLogoutUrl(String callbackUrl) {
        return UriComponentsBuilder.fromUriString(casServerUrl + "/logout")
                .queryParam("service", callbackUrl)
                .toUriString();
    }
    
    /**
     * 解析CAS验证响应XML
     */
    private CasValidationResponse parseValidationResponse(String xmlResponse) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new ByteArrayInputStream(xmlResponse.getBytes(StandardCharsets.UTF_8)));
        
        CasValidationResponse response = new CasValidationResponse();
        
        // 检查是否认证成功
        NodeList successNodes = doc.getElementsByTagNameNS("http://www.yale.edu/tp/cas", "authenticationSuccess");
        if (successNodes.getLength() > 0) {
            response.setSuccess(true);
            Element successElement = (Element) successNodes.item(0);
            
            // 提取用户名
            NodeList userNodes = successElement.getElementsByTagNameNS("http://www.yale.edu/tp/cas", "user");
            if (userNodes.getLength() > 0) {
                response.setUsername(userNodes.item(0).getTextContent());
            }
            
            // 提取属性
            NodeList attributesNodes = successElement.getElementsByTagNameNS("http://www.yale.edu/tp/cas", "attributes");
            if (attributesNodes.getLength() > 0) {
                Element attributesElement = (Element) attributesNodes.item(0);
                
                // 邮箱
                NodeList emailNodes = attributesElement.getElementsByTagNameNS("http://www.yale.edu/tp/cas", "email");
                if (emailNodes.getLength() > 0) {
                    response.setEmail(emailNodes.item(0).getTextContent());
                }
                
                // 显示名称
                NodeList displayNameNodes = attributesElement.getElementsByTagNameNS("http://www.yale.edu/tp/cas", "displayName");
                if (displayNameNodes.getLength() > 0) {
                    response.setDisplayName(displayNameNodes.item(0).getTextContent());
                }
            }
        } else {
            // 检查失败原因
            NodeList failureNodes = doc.getElementsByTagNameNS("http://www.yale.edu/tp/cas", "authenticationFailure");
            if (failureNodes.getLength() > 0) {
                response.setSuccess(false);
                Element failureElement = (Element) failureNodes.item(0);
                response.setErrorCode(failureElement.getAttribute("code"));
                String errorText = failureElement.getTextContent().trim();
                // 组合错误代码和错误消息
                response.setErrorMessage(response.getErrorCode() + ": " + errorText);
            }
        }
        
        return response;
    }
}
