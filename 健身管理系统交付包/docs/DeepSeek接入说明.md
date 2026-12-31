# DeepSeek API 接入步骤

1. 在 DeepSeek 开放平台登录并创建 API Key。
2. 在后端运行环境设置环境变量 `DEEPSEEK_API_KEY`，不要写入 Vue 代码、SQL、Git 或答辩截图。
3. 按 DeepSeek 当前官方 API 文档配置 `DEEPSEEK_BASE_URL` 与 `DEEPSEEK_MODEL`。模型名称和接口参数以平台最新文档为准。
4. 在 Spring Boot 中新增 `AiProvider` 接口，由 `DeepSeekProvider` 使用服务端 HTTP 客户端调用模型；Controller 不直接持有密钥。
5. 后端先从数据库筛选可用项目和教练，向模型只发送去标识化问卷偏好与候选 ID；要求模型返回 JSON。
6. 后端校验返回的项目/教练 ID 必须存在且处于启用状态；实时可预约推荐还要二次校验课程容量与教练排期。
7. 超时、额度不足、JSON 解析失败时，回退规则推荐。

建议环境变量：
```bash
DEEPSEEK_API_KEY=替换为你自己的密钥
DEEPSEEK_BASE_URL=以官方文档为准
DEEPSEEK_MODEL=以官方文档为准
```
不要把真实密钥发给聊天或写进公开仓库。
