package com.example.springboot.service;

import com.example.springboot.model.Task;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {

    private final DoubaoService doubaoService;
    private final FileStorageService storageService;

    private static final String STORE_NAME = "tasks";

    public List<Task> listAll() {
        return storageService.getStore(STORE_NAME, Task.class);
    }

    public Task getById(String id) {
        return listAll().stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Task create(Task task) {
        task.setId(UUID.randomUUID().toString());
        task.setStatus("PROCESSING");
        task.setProgress(0);
        task.setCreateTime(LocalDateTime.now());
        task.setUpdateTime(LocalDateTime.now());

        List<Task> tasks = listAll();
        tasks.add(task);
        storageService.saveStore(STORE_NAME, tasks);

        generateVideoAsync(task);
        return task;
    }

    private void generateVideoAsync(Task task) {
        new Thread(() -> {
            try {
                log.info("=== 开始生成视频, taskId={} ===", task.getId());

                // 步骤1: 准备生成参数
                String prompt = task.getScript() != null ? task.getScript() : task.getTitle();
                if (prompt == null || prompt.isEmpty()) {
                    prompt = task.getTopic();
                }
                if (prompt == null || prompt.isEmpty()) {
                    prompt = "生成一个视频";
                }
                log.info("视频生成prompt: {}", prompt);
                updateTaskProgress(task.getId(), 20, "准备生成参数完成");

                // 步骤2: 调用视频生成API
                updateTaskProgress(task.getId(), 30, "调用视频生成API");
                String videoTaskId = doubaoService.generateVideo(prompt, task.getStyle(), task.getDuration());
                updateTaskProgress(task.getId(), 50, "任务已提交: " + videoTaskId);

                // 保存videoTaskId
                Task current = getById(task.getId());
                if (current != null) {
                    current.setVideoUrl(videoTaskId);
                    current.setUpdateTime(LocalDateTime.now());
                    saveTask(current);
                }

                // 步骤3: 轮询查询状态（最多等待30分钟）
                int maxRetries = 180;
                for (int i = 0; i < maxRetries; i++) {
                    Thread.sleep(10000);

                    try {
                        Map<String, Object> status = doubaoService.getVideoStatus(videoTaskId);
                        log.info("视频状态: {}", status);

                        String state = null;
                        if (status.containsKey("state")) state = (String) status.get("state");
                        else if (status.containsKey("status")) state = (String) status.get("status");
                        else if (status.containsKey("task_status")) state = (String) status.get("task_status");

                        log.info("当前状态: {}", state);

                        if ("succeeded".equals(state) || "completed".equals(state) ||
                            "SUCCESS".equals(state) || "done".equals(state)) {

                            String videoUrl = extractVideoUrl(status);
                            current = getById(task.getId());
                            if (current != null) {
                                if (videoUrl != null && !videoUrl.isEmpty()) {
                                    current.setVideoUrl(videoUrl);
                                }
                                current.setStatus("COMPLETED");
                                current.setProgress(100);
                                current.setUpdateTime(LocalDateTime.now());
                                saveTask(current);
                            }
                            log.info("=== 视频生成完成, taskId={} ===", task.getId());
                            return;

                        } else if ("failed".equals(state) || "FAILED".equals(state) || "error".equals(state)) {
                            current = getById(task.getId());
                            if (current != null) {
                                current.setStatus("FAILED");
                                current.setUpdateTime(LocalDateTime.now());
                                saveTask(current);
                            }
                            log.error("视频生成失败, taskId={}", task.getId());
                            return;
                        }

                        int progress = 50 + (i * 40 / maxRetries);
                        updateTaskProgress(task.getId(), Math.min(progress, 90), "生成中, 状态: " + state);

                    } catch (Exception e) {
                        log.warn("查询视频状态异常", e);
                    }
                }

                // 超时
                current = getById(task.getId());
                if (current != null) {
                    current.setStatus("FAILED");
                    current.setUpdateTime(LocalDateTime.now());
                    saveTask(current);
                }
                log.error("=== 视频生成超时, taskId={} ===", task.getId());

            } catch (Exception e) {
                log.error("视频生成失败", e);
                Task current = getById(task.getId());
                if (current != null) {
                    current.setStatus("FAILED");
                    current.setUpdateTime(LocalDateTime.now());
                    saveTask(current);
                }
            }
        }).start();
    }

    private void updateTaskProgress(String taskId, int progress, String desc) {
        Task task = getById(taskId);
        if (task != null) {
            task.setProgress(progress);
            task.setUpdateTime(LocalDateTime.now());
            if (desc != null) {
                task.setDescription(desc);
            }
            saveTask(task);
        }
    }

    private void saveTask(Task task) {
        List<Task> tasks = listAll();
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId().equals(task.getId())) {
                tasks.set(i, task);
                break;
            }
        }
        storageService.saveStore(STORE_NAME, tasks);
    }

    private String extractVideoUrl(Map<String, Object> status) {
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
            Map<?, ?> contentMap = (Map<?, ?>) content;
            for (String field : urlFields) {
                if (contentMap.containsKey(field)) {
                    return String.valueOf(contentMap.get(field));
                }
            }
        } else if (content instanceof List) {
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

        // 3. 在output中查找
        Object output = status.get("output");
        if (output instanceof Map) {
            Map<?, ?> outputMap = (Map<?, ?>) output;
            for (String field : urlFields) {
                if (outputMap.containsKey(field)) {
                    return String.valueOf(outputMap.get(field));
                }
            }
        }

        return null;
    }

    public void delete(String id) {
        List<Task> tasks = listAll();
        tasks.removeIf(t -> t.getId().equals(id));
        storageService.saveStore(STORE_NAME, tasks);
    }

    public Task optimize(String taskId, String instruction) {
        Task task = getById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        task.setDescription(task.getDescription() + "\n优化要求: " + instruction);
        task.setUpdateTime(LocalDateTime.now());
        saveTask(task);
        return task;
    }

    public List<Task> batchCreate(List<String> topics, String style, String duration) {
        List<Task> tasks = new java.util.ArrayList<>();
        for (String topic : topics) {
            Task task = new Task();
            task.setTitle(topic);
            task.setStyle(style);
            task.setDuration(duration);
            tasks.add(create(task));
        }
        return tasks;
    }
}
