package com.example.sp.Service.impl;

import com.example.sp.Service.AiService;
import com.example.sp.config.AiConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiServiceImpl implements AiService {

    @Autowired
    private AiConfig aiConfig;

    @Autowired
    private RestTemplate restTemplate; // 建议通过配置类注入，可设置超时

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String chat(List<Map<String, String>> messages, 
                       String model, 
                       Double temperature, 
                       Integer maxTokens, 
                       Double topP, 
                       Integer presencePenalty, 
                       Integer frequencyPenalty, 
                       Boolean stream) {

        // 默认非流式
        boolean isStream = stream != null && stream;

        String apiKey = aiConfig.getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            System.err.println("错误: AI API Key 未配置");
            System.err.println("请设置环境变量 API_KEY 或在 .env 文件中配置 API_KEY=your_key");
            throw new RuntimeException("AI API Key 未配置，请检查环境变量或 .env 文件");
        }

        String url = aiConfig.getApiUrl();
        if (url == null || url.isBlank()) {
            System.err.println("错误: AI API URL 未配置");
            throw new RuntimeException("AI API URL 未配置");
        }
        
        System.out.println("AI配置检查通过 - URL: " + url + ", 模型: " + (model != null ? model : "默认"));

        String useModel = (model != null && !model.isBlank()) ? model : aiConfig.getDefaultModel();

        // 构建请求体
        Map<String, Object> payload = new HashMap<>();
        payload.put("model", useModel);
        payload.put("messages", messages);
        payload.put("stream", isStream); // 只设置一次！

        if (temperature != null && temperature >= 0 && temperature <= 2) {
            payload.put("temperature", temperature);
        }
        if (maxTokens != null && maxTokens > 0) {
            payload.put("max_tokens", maxTokens);
        }
        if (topP != null && topP >= 0 && topP <= 1) {
            payload.put("top_p", topP);
        }
        if (presencePenalty != null && presencePenalty >= -2 && presencePenalty <= 2) {
            payload.put("presence_penalty", presencePenalty);
        }
        if (frequencyPenalty != null && frequencyPenalty >= -2 && frequencyPenalty <= 2) {
            payload.put("frequency_penalty", frequencyPenalty);
        }

        // 请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        // 硅基流动使用 Bearer Token 认证
        headers.setBearerAuth(apiKey);
        // 也可以使用: headers.set("Authorization", "Bearer " + apiKey);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

        // 流式响应目前不支持（可后续扩展 SSE）
        if (isStream) {
            throw new UnsupportedOperationException("当前暂不支持流式响应（stream=true）");
        }

        // 发起请求
        String rawResponse;
        try {
            System.out.println("AI请求URL: " + url);
            System.out.println("AI请求模型: " + useModel);
            System.out.println("AI请求消息数: " + messages.size());
            
            ResponseEntity<String> responseEntity = restTemplate.exchange(
                url, HttpMethod.POST, entity, String.class);
            rawResponse = responseEntity.getBody();
            
            System.out.println("AI响应状态: " + responseEntity.getStatusCode());
            System.out.println("AI响应内容长度: " + (rawResponse != null ? rawResponse.length() : 0));
        } catch (HttpStatusCodeException e) {
            String errorBody = e.getResponseBodyAsString();
            System.err.println("AI请求失败 - 状态码: " + e.getStatusCode().value());
            System.err.println("AI请求失败 - 响应体: " + errorBody);
            throw parseErrorResponse(errorBody, e.getStatusCode().value());
        } catch (Exception e) {
            System.err.println("AI请求异常: " + e.getClass().getName());
            System.err.println("AI请求异常消息: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("AI 请求失败: " + e.getMessage(), e);
        }

        // 解析响应
        return parseContentFromResponse(rawResponse);
    }

    /**
     * 统一解析错误响应（兼容 OpenAI、Groq、DeepSeek、硅基流动等格式）
     */
    private RuntimeException parseErrorResponse(String errorBody, int statusCode) {
        if (errorBody == null || errorBody.isBlank()) {
            return new RuntimeException("AI 请求失败，状态码: " + statusCode);
        }

        try {
            JsonNode root = objectMapper.readTree(errorBody);
            
            // 尝试多种错误格式
            JsonNode messageNode = root.path("error").path("message");
            if (messageNode.isMissingNode() || messageNode.isNull()) {
                messageNode = root.path("message");
            }
            if (messageNode.isMissingNode() || messageNode.isNull()) {
                messageNode = root.path("error");
            }
            
            String message = messageNode.asText("未知错误");
            if ("未知错误".equals(message) && root.has("detail")) {
                message = root.path("detail").asText("未知错误");
            }
            
            String errorMsg = "AI 接口错误 [" + statusCode + "]: " + message;
            System.err.println(errorMsg);
            System.err.println("完整错误响应: " + errorBody);
            return new RuntimeException(errorMsg);
        } catch (Exception e) {
            String errorMsg = "AI 请求失败 [" + statusCode + "]: " + errorBody;
            System.err.println(errorMsg);
            return new RuntimeException(errorMsg);
        }
    }

    /**
     * 从标准响应中提取内容
     */
    private String parseContentFromResponse(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            throw new RuntimeException("AI 返回空响应");
        }

        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode choices = root.path("choices");

            if (!choices.isArray() || choices.isEmpty()) {
                throw new RuntimeException("AI 响应无有效内容（choices为空）");
            }

            JsonNode firstChoice = choices.get(0);
            JsonNode message = firstChoice.path("message");

            // 标准格式：message.content
            JsonNode contentNode = message.path("content");
            if (!contentNode.isMissingNode() && !contentNode.isNull()) {
                return contentNode.asText("").trim();
            }

            // 兼容老版本或某些模型返回的 text 字段（已很少见）
            JsonNode textNode = firstChoice.path("text");
            if (!textNode.isMissingNode() && !textNode.isNull()) {
                return textNode.asText("").trim();
            }

            throw new RuntimeException("AI 响应解析失败：未找到 content 或 text 字段");

        } catch (JsonProcessingException e) {
            throw new RuntimeException("AI 响应 JSON 解析失败: " + e.getMessage());
        }
    }
}