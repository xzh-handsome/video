package com.example.springboot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final TaskService taskService;
    private final MaterialService materialService;

    public Map<String, Object> stats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("tasks", taskService.listAll().size());
        stats.put("materials", materialService.stats());
        return stats;
    }
}
