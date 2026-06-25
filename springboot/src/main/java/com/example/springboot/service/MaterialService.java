package com.example.springboot.service;

import com.example.springboot.model.Material;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private final FileStorageService storageService;
    private static final String STORE_NAME = "materials";

    public List<Material> list(String category) {
        List<Material> all = storageService.getStore(STORE_NAME, Material.class);
        if (category == null || category.isEmpty()) {
            return all;
        }
        return all.stream()
                .filter(m -> category.equals(m.getCategory()))
                .collect(Collectors.toList());
    }

    public Map<String, Object> stats() {
        Map<String, Object> stats = new HashMap<>();
        List<Material> all = storageService.getStore(STORE_NAME, Material.class);
        stats.put("total", all.size());

        Map<String, Long> byCategory = all.stream()
                .collect(Collectors.groupingBy(
                        m -> m.getCategory() != null ? m.getCategory() : "unknown",
                        Collectors.counting()
                ));
        stats.put("byCategory", byCategory);

        Map<String, Long> byType = all.stream()
                .collect(Collectors.groupingBy(
                        m -> m.getType() != null ? m.getType() : "unknown",
                        Collectors.counting()
                ));
        stats.put("byType", byType);

        return stats;
    }

    public Material create(Material material) {
        material.setId(UUID.randomUUID().toString());
        material.setCreateTime(LocalDateTime.now());

        List<Material> materials = storageService.getStore(STORE_NAME, Material.class);
        materials.add(material);
        storageService.saveStore(STORE_NAME, materials);
        return material;
    }
}
