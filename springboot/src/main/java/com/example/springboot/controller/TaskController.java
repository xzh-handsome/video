package com.example.springboot.controller;

import com.example.springboot.model.ApiResponse;
import com.example.springboot.model.Task;
import com.example.springboot.model.VideoStep;
import com.example.springboot.service.DoubaoService;
import com.example.springboot.service.TaskService;
import com.example.springboot.service.VideoStepService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;
    private final DoubaoService doubaoService;
    private final VideoStepService videoStepService;

    @GetMapping
    public ApiResponse<List<Task>> list() {
        return ApiResponse.success(taskService.listAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Task> get(@PathVariable String id) {
        Task task = taskService.getById(id);
        if (task == null) {
            return ApiResponse.error("任务不存在");
        }
        return ApiResponse.success(task);
    }

    @PostMapping
    public ApiResponse<Task> create(@RequestBody Task task) {
        return ApiResponse.success(taskService.create(task));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable String id) {
        taskService.delete(id);
        return ApiResponse.success(null);
    }

    @PostMapping("/optimize")
    public ApiResponse<Task> optimize(@RequestBody Map<String, String> request) {
        String taskId = request.get("taskId");
        String instruction = request.get("instruction");
        return ApiResponse.success(taskService.optimize(taskId, instruction));
    }

    @PostMapping("/batch")
    public ApiResponse<List<Task>> batch(@RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<String> topics = (List<String>) request.get("topics");
        String style = (String) request.get("style");
        String duration = (String) request.get("duration");
        return ApiResponse.success(taskService.batchCreate(topics, style, duration));
    }

    /**
     * 获取任务的视频制作步骤
     */
    @GetMapping("/{id}/steps")
    public ApiResponse<List<VideoStep>> getSteps(@PathVariable String id) {
        return ApiResponse.success(videoStepService.getStepsByTaskId(id));
    }

    @GetMapping("/{id}/video")
    public ResponseEntity<Object> getVideo(@PathVariable String id) {
        Task task = taskService.getById(id);
        if (task == null || task.getVideoUrl() == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            // 查询视频状态
            Map<String, Object> videoStatus = doubaoService.getVideoStatus(task.getVideoUrl());
            return ResponseEntity.ok(videoStatus);
        } catch (Exception e) {
            log.error("获取视频失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 获取视频下载地址
     */
    @GetMapping("/{id}/download")
    public ResponseEntity<Object> downloadVideo(@PathVariable String id) {
        log.info("=== 获取视频下载地址, taskId={} ===", id);

        Task task = taskService.getById(id);
        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "任务不存在", "taskId", id));
        }

        if (task.getVideoUrl() == null || task.getVideoUrl().isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "视频尚未生成完成", "status", task.getStatus()));
        }

        try {
            String videoUrl = task.getVideoUrl();

            // 如果是任务ID，先查询状态获取真实URL
            if (!videoUrl.startsWith("http")) {
                Map<String, Object> videoStatus = doubaoService.getVideoStatus(videoUrl);
                videoUrl = extractVideoUrlFromStatus(videoStatus);
            }

            if (videoUrl == null || videoUrl.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "无法获取视频下载地址"));
            }

            log.info("返回视频URL: {}", videoUrl);
            // 直接返回视频URL，让前端跳转下载
            return ResponseEntity.ok(Map.of("url", videoUrl, "filename", "video_" + (task.getTitle() != null ? task.getTitle() : id) + ".mp4"));

        } catch (Exception e) {
            log.error("获取视频地址失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "获取视频地址失败: " + e.getMessage()));
        }
    }

    private String extractVideoUrlFromStatus(Map<String, Object> status) {
        String[] urlFields = {"url", "video_url", "videoUrl", "output_url", "outputUrl"};

        // 1. 在根级别查找
        for (String field : urlFields) {
            if (status.containsKey(field) && status.get(field) instanceof String) {
                return (String) status.get(field);
            }
        }

        // 2. 在content中查找（可能是对象或数组）
        Object content = status.get("content");
        if (content instanceof Map) {
            // content是对象：{"video_url": "https://..."}
            Map<?, ?> contentMap = (Map<?, ?>) content;
            for (String field : urlFields) {
                if (contentMap.containsKey(field)) {
                    return String.valueOf(contentMap.get(field));
                }
            }
        } else if (content instanceof List) {
            // content是数组
            for (Object item : (List<?>) content) {
                if (item instanceof Map) {
                    Map<?, ?> itemMap = (Map<?, ?>) item;
                    for (String field : urlFields) {
                        if (itemMap.containsKey(field)) {
                            return String.valueOf(itemMap.get(field));
                        }
                    }
                }
            }
        }

        return null;
    }
}
