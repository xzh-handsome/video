package com.example.springboot.dto;

import lombok.Data;

@Data
public class VideoRequest {
    private String prompt;
    private String style;
    private String duration;
}
