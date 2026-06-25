package com.example.springboot.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "doubao")
public class DoubaoConfig {
    /**
     * API密钥
     */
    private String apiKey;

    /**
     * API基础URL
     */
    private String baseUrl = "https://ark.cn-beijing.volces.com/api/v3";

    /**
     * 文本模型ID (Doubao-Seed-2.0-Code)
     */
    private String textModelId;

    /**
     * 视频模型ID (Doubao-Seedance-1.5-pro)
     */
    private String videoModelId;
}
