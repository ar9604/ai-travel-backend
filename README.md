# AI 旅游行程助手 - 后端

基于 Spring Boot 的旅游行程规划后端服务：调用大模型生成每日行程与预算明细，并通过 SSE 向前端流式推送 AI 对话回复。

## 技术栈

- Spring Boot 3.4 / Java 17
- Spring SseEmitter（SSE 流式推送）
- OkHttp（调用大模型 API）
- JWT（jjwt）：登录鉴权
- HandlerInterceptor：接口统一鉴权

## 核心功能

| 接口 | 说明 |
|------|------|
| `POST /api/user/register` | 注册，成功即签发 JWT |
| `POST /api/user/login` | 登录，校验通过签发 JWT |
| `POST /api/travel/recommend` | 按城市/预算/天数生成行程（需登录） |
| `POST /api/travel/chat` | AI 助手，SSE 流式回复（需登录） |

- 统一响应体 `Result`，DTO 层参数校验（`@NotNull` / `@Min` / `@Max`）
- 除登录注册外的接口由 `AuthInterceptor` 校验 JWT，无效返回 401
- AI 回复通过 `SseEmitter` 按 `data:{"type":"chunk","content":"..."}` 逐段推送

## 启动步骤

1. 配置环境变量 `LLM_API_KEY`，值为大模型平台的 API Key
2. 运行：

```bash
./mvnw spring-boot:run
```

服务默认监听 `8080` 端口。

## 相关仓库

前端（Vue3 + Vant）：ai-travel-frontend
