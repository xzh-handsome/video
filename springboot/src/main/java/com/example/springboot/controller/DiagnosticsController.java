package com.example.springboot.controller;

import com.example.springboot.config.DoubaoConfig;
import com.example.springboot.model.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/diagnostics")
@RequiredArgsConstructor
public class DiagnosticsController {

    private final DoubaoConfig config;

    @GetMapping("/config")
    public ApiResponse<Map<String, Object>> checkConfig() {
        Map<String, Object> info = new HashMap<>();
        info.put("baseUrl", config.getBaseUrl());
        info.put("apiKeyLength", config.getApiKey() != null ? config.getApiKey().length() : 0);
        info.put("apiKeyPrefix", config.getApiKey() != null ?
                config.getApiKey().substring(0, Math.min(10, config.getApiKey().length())) + "..." : "null");
        info.put("textModelId", config.getTextModelId());
        info.put("videoModelId", config.getVideoModelId());
        return ApiResponse.success(info);
    }
}
