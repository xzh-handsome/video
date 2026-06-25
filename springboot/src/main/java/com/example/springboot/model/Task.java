package com.example.springboot.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Task {
    private String id;
    private String title;
    private String description;
    private String type;
    private String status;
    private String script;
    private String storyboard;
    private String videoUrl;
    private String style;
    private String duration;
    private String aspectRatio;
    private String resolution;
    private String topic;
    private Integer progress;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
