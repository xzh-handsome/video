package com.example.springboot.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VideoStep {
    private String id;
    private String taskId;
    private String stepName;
    private String stepType;
    private String status;
    private String inputText;
    private String outputText;
    private String modelName;
    private String errorMessage;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long duration;
    private Integer sortOrder;
    private LocalDateTime createTime;
}
