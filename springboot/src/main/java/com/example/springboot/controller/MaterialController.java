package com.example.springboot.controller;

import com.example.springboot.model.ApiResponse;
import com.example.springboot.model.Material;
import com.example.springboot.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @GetMapping
    public ApiResponse<List<Material>> list(@RequestParam(required = false) String category) {
        return ApiResponse.success(materialService.list(category));
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats() {
        return ApiResponse.success(materialService.stats());
    }
}
