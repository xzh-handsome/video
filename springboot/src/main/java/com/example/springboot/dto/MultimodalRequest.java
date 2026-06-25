package com.example.springboot.dto;

import lombok.Data;

@Data
public class MultimodalRequest {
    private String text;
    private String imageUrl;
}
