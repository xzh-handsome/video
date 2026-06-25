package com.example.springboot.service;

import com.example.springboot.model.VideoStep;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoStepService {

    private final FileStorageService storageService;
    private static final String STORE_NAME = "video_steps";

    public VideoStep createStep(String taskId, String stepName, String stepType, int sortOrder) {
        VideoStep step = new VideoStep();
        step.setId(UUID.randomUUID().toString());
        step.setTaskId(taskId);
        step.setStepName(stepName);
        step.setStepType(stepType);
        step.setStatus("PENDING");
        step.setSortOrder(sortOrder);
        step.setStartTime(LocalDateTime.now());
        step.setCreateTime(LocalDateTime.now());

        List<VideoStep> steps = storageService.getStore(STORE_NAME, VideoStep.class);
        steps.add(step);
        storageService.saveStore(STORE_NAME, steps);
        return step;
    }

    public VideoStep startStep(String stepId, String inputText, String modelName) {
        VideoStep step = findById(stepId);
        if (step == null) throw new RuntimeException("步骤不存在");

        step.setStatus("PROCESSING");
        step.setInputText(inputText);
        step.setModelName(modelName);
        step.setStartTime(LocalDateTime.now());
        updateStep(step);
        return step;
    }

    public VideoStep completeStep(String stepId, String outputText) {
        VideoStep step = findById(stepId);
        if (step == null) throw new RuntimeException("步骤不存在");

        step.setStatus("COMPLETED");
        step.setOutputText(outputText);
        step.setEndTime(LocalDateTime.now());
        if (step.getStartTime() != null) {
            step.setDuration(ChronoUnit.MILLIS.between(step.getStartTime(), step.getEndTime()));
        }
        updateStep(step);
        return step;
    }

    public VideoStep failStep(String stepId, String errorMessage) {
        VideoStep step = findById(stepId);
        if (step == null) throw new RuntimeException("步骤不存在");

        step.setStatus("FAILED");
        step.setErrorMessage(errorMessage);
        step.setEndTime(LocalDateTime.now());
        if (step.getStartTime() != null) {
            step.setDuration(ChronoUnit.MILLIS.between(step.getStartTime(), step.getEndTime()));
        }
        updateStep(step);
        return step;
    }

    public List<VideoStep> getStepsByTaskId(String taskId) {
        return storageService.getStore(STORE_NAME, VideoStep.class)
                .stream()
                .filter(s -> taskId.equals(s.getTaskId()))
                .sorted((a, b) -> Integer.compare(
                        a.getSortOrder() != null ? a.getSortOrder() : 0,
                        b.getSortOrder() != null ? b.getSortOrder() : 0))
                .collect(Collectors.toList());
    }

    private VideoStep findById(String id) {
        return storageService.getStore(STORE_NAME, VideoStep.class)
                .stream()
                .filter(s -> s.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    private void updateStep(VideoStep step) {
        List<VideoStep> steps = storageService.getStore(STORE_NAME, VideoStep.class);
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i).getId().equals(step.getId())) {
                steps.set(i, step);
                break;
            }
        }
        storageService.saveStore(STORE_NAME, steps);
    }
}
