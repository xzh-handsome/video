package com.example.springboot.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Material {
    private String id;
    private String name;
    private String type;
    private String category;
    private String url;
    private LocalDateTime createTime;
}
