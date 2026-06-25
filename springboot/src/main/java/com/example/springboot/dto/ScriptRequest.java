package com.example.springboot.dto;

import lombok.Data;

@Data
public class ScriptRequest {
    private String topic;
    private String style;
    private String duration;
}
