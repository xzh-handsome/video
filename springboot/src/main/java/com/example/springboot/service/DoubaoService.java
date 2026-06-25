package com.example.springboot.service;

import com.example.springboot.config.DoubaoConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DoubaoService {

    private final DoubaoConfig config;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private WebClient webClient;

    private WebClient getWebClient() {
        if (webClient == null) {
            webClient = WebClient.builder()
                    .baseUrl(config.getBaseUrl())
                    .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + config.getApiKey())
                    .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
                    .build();
        }
        return webClient;
    }

    /**
     * 获取视频模型ID
     */
    public String getVideoModelId() {
        return config.getVideoModelId();
    }

    /**
     * 调用文本模型进行聊天
     */
    public String chat(String message, String context) {
        try {
            ObjectNode request = objectMapper.createObjectNode();
            request.put("model", config.getTextModelId());

            ArrayNode messages = objectMapper.createArrayNode();

            if (context != null && !context.isEmpty()) {
                ObjectNode systemMsg = objectMapper.createObjectNode();
                systemMsg.put("role", "system");
                systemMsg.put("content", context);
                messages.add(systemMsg);
            }

            ObjectNode userMsg = objectMapper.createObjectNode();
            userMsg.put("role", "user");
            userMsg.put("content", message);
            messages.add(userMsg);

            request.set("messages", messages);
            request.put("temperature", 0.7);
            request.put("max_tokens", 2048);

            String requestBody = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(request);
            log.info("=== 豆包API调用开始 ===");
            log.info("Base URL: {}", config.getBaseUrl());
            log.info("Model ID: {}", config.getTextModelId());
            log.info("完整URL: {}/chat/completions", config.getBaseUrl());
            log.info("请求体:\n{}", requestBody);

            String response = getWebClient()
                    .post()
                    .uri("/chat/completions")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.info("API响应: {}", response);
            log.info("=== 豆包API调用结束 ===");

            JsonNode responseJson = objectMapper.readTree(response);
            return responseJson.path("choices").get(0).path("message").path("content").asText();
        } catch (WebClientResponseException e) {
            log.error("=== API调用失败 ===");
            log.error("HTTP状态码: {}", e.getStatusCode().value());
            log.error("响应体: {}", e.getResponseBodyAsString());
            log.error("请求URL: {}/chat/completions", config.getBaseUrl());
            log.error("Model ID: {}", config.getTextModelId());

            String errorMsg;
            if (e.getStatusCode().value() == 404) {
                errorMsg = String.format(
                        "API端点不存在 (HTTP 404)。请检查：\n" +
                        "1. Model ID是否正确（需要Endpoint ID，格式如 ep-xxxxxxxxxxxx）\n" +
                        "2. 是否在火山方舟控制台创建了推理接入点\n" +
                        "3. 当前Model ID: %s",
                        config.getTextModelId());
            } else {
                errorMsg = String.format("API调用失败 (HTTP %d): %s",
                        e.getStatusCode().value(), e.getResponseBodyAsString());
            }
            throw new RuntimeException("AI聊天失败: " + errorMsg);
        } catch (Exception e) {
            log.error("调用文本模型失败", e);
            throw new RuntimeException("AI聊天失败: " + e.getMessage());
        }
    }

    /**
     * 生成视频脚本
     */
    public String generateScript(String topic, String style, String duration) {
        String prompt = String.format(
                "请为以下主题生成一个视频脚本：\n主题：%s\n风格：%s\n时长：%s\n\n请按照以下格式输出：\n1. 标题\n2. 开场白\n3. 主要内容（分3-5个部分）\n4. 结尾\n\n要求：\n- 语言生动有趣\n- 适合短视频平台\n- 包含画面描述",
                topic, style, duration
        );
        return chat(prompt, "你是一个专业的视频脚本创作专家");
    }

    /**
     * 分镜拆分
     */
    public String splitStoryboard(String script, String style) {
        String prompt = String.format(
                "请将以下视频脚本拆分成分镜：\n\n脚本内容：\n%s\n\n风格要求：%s\n\n请按照以下JSON格式输出：\n[\n  {\n    \"scene\": 1,\n    \"description\": \"场景描述\",\n    \"dialogue\": \"对话内容\",\n    \"duration\": \"时长\",\n    \"visual\": \"画面描述\"\n  }\n]",
                script, style
        );
        return chat(prompt, "你是一个专业的分镜师");
    }

    /**
     * 生成字幕
     */
    public String generateSubtitle(String script, String language) {
        String prompt = String.format(
                "请为以下视频脚本生成字幕：\n\n脚本内容：\n%s\n\n语言：%s\n\n请生成带有时间轴的字幕文件内容（SRT格式）",
                script, language
        );
        return chat(prompt, "你是一个专业的字幕制作专家");
    }

    /**
     * 内容审核
     */
    public String reviewContent(String content, String type) {
        String prompt = String.format(
                "请审核以下%s内容是否符合规范：\n\n%s\n\n请从以下方面进行审核：\n1. 是否包含违规内容\n2. 是否适合公开发布\n3. 是否有敏感词汇\n4. 整体质量评估\n\n请给出审核结果和修改建议",
                type, content
        );
        return chat(prompt, "你是一个内容审核专家");
    }

    /**
     * 多模态分析
     */
    public String analyzeMultimodal(String text, String imageUrl) {
        String prompt;
        if (imageUrl != null && !imageUrl.isEmpty()) {
            prompt = String.format(
                    "请分析以下内容：\n\n文本：%s\n\n图片URL：%s\n\n请提供：\n1. 内容概述\n2. 情感分析\n3. 关键信息提取\n4. 相关建议",
                    text, imageUrl
            );
        } else {
            prompt = String.format(
                    "请分析以下文本内容：\n\n%s\n\n请提供：\n1. 内容概述\n2. 情感分析\n3. 关键信息提取\n4. 相关建议",
                    text
            );
        }
        return chat(prompt, "你是一个多模态内容分析专家");
    }

    /**
     * 生成视频（调用Seedance模型）
     */
    public String generateVideo(String prompt, String style, String duration) {
        try {
            ObjectNode request = objectMapper.createObjectNode();
            request.put("model", config.getVideoModelId());

            // 构建content数组
            ArrayNode content = objectMapper.createArrayNode();
            ObjectNode textContent = objectMapper.createObjectNode();
            textContent.put("type", "text");
            textContent.put("text", prompt);
            content.add(textContent);
            request.set("content", content);

            String requestBody = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(request);
            log.info("=== 视频生成API调用开始 ===");
            log.info("Model ID: {}", config.getVideoModelId());
            log.info("Base URL: {}", config.getBaseUrl());
            log.info("请求体:\n{}", requestBody);

            String response = getWebClient()
                    .post()
                    .uri("/contents/generations/tasks")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.info("视频生成API响应: {}", response);

            JsonNode responseJson = objectMapper.readTree(response);

            // 检查是否有错误
            if (responseJson.has("error")) {
                String error = responseJson.get("error").toString();
                log.error("视频生成API返回错误: {}", error);
                throw new RuntimeException("视频生成API错误: " + error);
            }

            // 获取任务ID
            String taskId = null;
            if (responseJson.has("id")) {
                taskId = responseJson.path("id").asText();
            } else if (responseJson.has("task_id")) {
                taskId = responseJson.path("task_id").asText();
            } else if (responseJson.has("taskId")) {
                taskId = responseJson.path("taskId").asText();
            }

            if (taskId == null || taskId.isEmpty()) {
                log.error("视频生成API未返回任务ID, 响应: {}", response);
                throw new RuntimeException("视频生成API未返回任务ID");
            }

            log.info("视频生成任务ID: {}", taskId);
            return taskId;
        } catch (WebClientResponseException e) {
            log.error("=== 视频生成API调用失败 ===");
            log.error("HTTP状态码: {}", e.getStatusCode().value());
            log.error("响应体: {}", e.getResponseBodyAsString());
            throw new RuntimeException("视频生成失败 (HTTP " + e.getStatusCode().value() + "): " + e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("调用视频模型失败", e);
            throw new RuntimeException("视频生成失败: " + e.getMessage());
        }
    }

    /**
     * 查询视频生成状态
     */
    public Map<String, Object> getVideoStatus(String taskId) {
        try {
            log.info("查询视频状态: taskId={}", taskId);

            String response = getWebClient()
                    .get()
                    .uri("/contents/generations/tasks/" + taskId)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.info("视频状态响应: {}", response);
            return objectMapper.readValue(response, Map.class);
        } catch (Exception e) {
            log.error("查询视频状态失败", e);
            throw new RuntimeException("查询视频状态失败: " + e.getMessage());
        }
    }
}
