package com.example.springboot.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class FileStorageService {

    @Value("${data.dir:./data}")
    private String dataDir;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, Object> stores = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        try {
            Files.createDirectories(Path.of(dataDir));
            log.info("数据目录创建成功: {}", dataDir);
        } catch (IOException e) {
            log.error("创建数据目录失败", e);
        }
    }

    /**
     * 获取或创建集合存储
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> getStore(String name, Class<T> elementClass) {
        return (List<T>) stores.computeIfAbsent(name, k -> loadList(name, elementClass));
    }

    /**
     * 保存集合到文件
     */
    public <T> void saveStore(String name, List<T> list) {
        try {
            File file = new File(dataDir, name + ".json");
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, list);
            log.debug("保存数据到: {}", file.getAbsolutePath());
        } catch (IOException e) {
            log.error("保存数据失败: {}", name, e);
        }
    }

    /**
     * 从文件加载集合
     */
    @SuppressWarnings("unchecked")
    private <T> List<T> loadList(String name, Class<T> elementClass) {
        try {
            File file = new File(dataDir, name + ".json");
            if (file.exists()) {
                return objectMapper.readValue(file,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, elementClass));
            }
        } catch (IOException e) {
            log.error("加载数据失败: {}", name, e);
        }
        return new ArrayList<>();
    }
}
