package com.example.springboot.controller;

import com.example.springboot.dto.*;
import com.example.springboot.model.ApiResponse;
import com.example.springboot.service.DoubaoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final DoubaoService doubaoService;

    /**
     * AI聊天
     */
    @PostMapping("/chat")
    public ApiResponse<String> chat(@RequestBody ChatRequest request) {
        try {
            log.info("收到AI聊天请求: message={}", request.getMessage());
            String result = doubaoService.chat(request.getMessage(), request.getContext());
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("AI聊天失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 生成视频脚本
     */
    @PostMapping("/script/generate")
    public ApiResponse<ScriptResponse> generateScript(@RequestBody ScriptRequest request) {
        try {
            log.info("收到脚本生成请求: topic={}", request.getTopic());
            String result = doubaoService.generateScript(
                    request.getTopic(),
                    request.getStyle(),
                    request.getDuration()
            );
            return ApiResponse.success(new ScriptResponse(result));
        } catch (Exception e) {
            log.error("脚本生成失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 分镜拆分
     */
    @PostMapping("/storyboard/split")
    public ApiResponse<StoryboardResponse> splitStoryboard(@RequestBody StoryboardRequest request) {
        try {
            log.info("收到分镜拆分请求");
            String result = doubaoService.splitStoryboard(
                    request.getScript(),
                    request.getStyle()
            );
            return ApiResponse.success(new StoryboardResponse(result));
        } catch (Exception e) {
            log.error("分镜拆分失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 生成字幕
     */
    @PostMapping("/subtitle/generate")
    public ApiResponse<String> generateSubtitle(@RequestBody SubtitleRequest request) {
        try {
            log.info("收到字幕生成请求");
            String result = doubaoService.generateSubtitle(
                    request.getScript(),
                    request.getLanguage()
            );
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("字幕生成失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 内容审核
     */
    @PostMapping("/content/review")
    public ApiResponse<String> reviewContent(@RequestBody ContentReviewRequest request) {
        try {
            log.info("收到内容审核请求: type={}", request.getType());
            String result = doubaoService.reviewContent(
                    request.getContent(),
                    request.getType()
            );
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("内容审核失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 多模态分析
     */
    @PostMapping("/multimodal/analyze")
    public ApiResponse<String> analyzeMultimodal(@RequestBody MultimodalRequest request) {
        try {
            log.info("收到多模态分析请求");
            String result = doubaoService.analyzeMultimodal(
                    request.getText(),
                    request.getImageUrl()
            );
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("多模态分析失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 生成视频
     */
    @PostMapping("/video/generate")
    public ApiResponse<String> generateVideo(@RequestBody VideoRequest request) {
        try {
            log.info("收到视频生成请求: prompt={}", request.getPrompt());
            String taskId = doubaoService.generateVideo(
                    request.getPrompt(),
                    request.getStyle(),
                    request.getDuration()
            );
            return ApiResponse.success(taskId);
        } catch (Exception e) {
            log.error("视频生成失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 查询视频生成状态
     */
    @GetMapping("/video/status/{taskId}")
    public ApiResponse<Object> getVideoStatus(@PathVariable String taskId) {
        try {
            log.info("查询视频状态: taskId={}", taskId);
            Object status = doubaoService.getVideoStatus(taskId);
            return ApiResponse.success(status);
        } catch (Exception e) {
            log.error("查询视频状态失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
}
