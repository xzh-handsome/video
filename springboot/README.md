# Spring Boot AI视频生成后端

## 项目简介

这是一个基于Spring Boot的AI视频生成后端服务，集成了豆包（Doubao）大模型API，提供以下功能：

- AI聊天对话
- 视频脚本生成
- 分镜拆分
- 字幕生成
- 内容审核
- 多模态分析
- 视频生成（Seedance模型）
- 任务管理
- 素材管理
- 文件上传

## 技术栈

- Spring Boot 4.1.0
- Java 17
- WebFlux（响应式HTTP客户端）
- Lombok
- Jackson（JSON处理）

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+

### 2. 配置API密钥

在 `src/main/resources/application.properties` 中配置你的豆包API密钥：

```properties
doubao.api-key=你的API密钥
doubao.text-model-id=模型ID
doubao.video-model-id=视频模型ID
```

### 3. 启动项目

```bash
cd springboot
mvn spring-boot:run
```

或者使用IDE直接运行 `SpringbootApplication.java`

### 4. 访问服务

- 服务地址: http://localhost:8080
- API基础路径: /api

## API接口

### AI相关接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/ai/chat | POST | AI聊天 |
| /api/ai/script/generate | POST | 生成视频脚本 |
| /api/ai/storyboard/split | POST | 分镜拆分 |
| /api/ai/subtitle/generate | POST | 生成字幕 |
| /api/ai/content/review | POST | 内容审核 |
| /api/ai/multimodal/analyze | POST | 多模态分析 |
| /api/ai/video/generate | POST | 生成视频 |
| /api/ai/video/status/{taskId} | GET | 查询视频状态 |

### 任务管理接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/tasks | GET | 获取任务列表 |
| /api/tasks/{id} | GET | 获取任务详情 |
| /api/tasks | POST | 创建任务 |
| /api/tasks/{id} | DELETE | 删除任务 |
| /api/tasks/optimize | POST | 优化任务 |
| /api/tasks/batch | POST | 批量创建任务 |

### 素材管理接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/materials | GET | 获取素材列表 |
| /api/materials/stats | GET | 获取素材统计 |

### 管理接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/admin/stats | GET | 获取统计数据 |

### 文件上传接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/upload/image | POST | 上传图片 |

## 请求示例

### AI聊天

```json
POST /api/ai/chat
{
  "message": "请帮我写一个关于春天的视频脚本",
  "context": "你是一个视频创作专家"
}
```

### 生成视频脚本

```json
POST /api/ai/script/generate
{
  "topic": "春天的美景",
  "style": "清新自然",
  "duration": "60秒"
}
```

### 生成视频

```json
POST /api/ai/video/generate
{
  "prompt": "一个美丽的春天花园，樱花盛开",
  "style": "写实",
  "duration": "10秒"
}
```

## 配置说明

### application.properties

```properties
# 服务器端口
server.port=8080

# 豆包API配置
doubao.api-key=你的API密钥
doubao.base-url=https://ark.cn-beijing.volces.com/api/v3
doubao.text-model-id=文本模型ID
doubao.video-model-id=视频模型ID

# 文件上传配置
upload.dir=./uploads
spring.servlet.multipart.max-file-size=50MB
spring.servlet.multipart.max-request-size=50MB
```

## 注意事项

1. API密钥请妥善保管，不要提交到代码仓库
2. 视频生成可能需要较长时间，建议使用异步方式
3. 文件上传默认保存在项目根目录的uploads文件夹
4. 跨域配置已允许所有来源，生产环境请根据需要调整

## 开发说明

### 项目结构

```
src/main/java/com/example/springboot/
├── config/           # 配置类
│   ├── CorsConfig.java
│   └── DoubaoConfig.java
├── controller/       # 控制器
│   ├── AdminController.java
│   ├── AiController.java
│   ├── MaterialController.java
│   ├── TaskController.java
│   └── UploadController.java
├── dto/              # 数据传输对象
│   ├── ChatRequest.java
│   ├── ContentReviewRequest.java
│   ├── MultimodalRequest.java
│   ├── ScriptRequest.java
│   ├── StoryboardRequest.java
│   ├── SubtitleRequest.java
│   └── VideoRequest.java
├── model/            # 实体类
│   ├── ApiResponse.java
│   ├── Material.java
│   └── Task.java
├── service/          # 服务类
│   ├── AdminService.java
│   ├── DoubaoService.java
│   ├── MaterialService.java
│   └── TaskService.java
└── SpringbootApplication.java
```

## 许可证

MIT License
