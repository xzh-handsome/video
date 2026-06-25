package com.example.springboot.dto;

import lombok.Data;

@Data
public class ChatRequest {
    private String message;
    private String context;
}
