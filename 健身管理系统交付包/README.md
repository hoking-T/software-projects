# 健身管理系统（演示交付版）

## 当前交付内容
- `web-demo/index.html`：可直接双击打开的静态网页演示；包含管理员数据看板、会员购卡页、会员训练安排页、教练工作台四类页面，橙色主视觉、卡片布局与图表均为纯 HTML/CSS/JS 实现，离线可用。
- `frontend/`：Vue 3 + Vite 单页应用，已加入**登录页**、路由守卫、Pinia 状态管理和 axios 请求封装，登录后进入演示主界面。
- `backend/`：Spring Boot 3 / Java 17 分层工程（controller / service / repository / entity / security / config），含 JWT 登录认证、会员 / 教练 / 会员卡 / 预约 / 缴费订单 CRUD、数据看板、闸机演示与 DeepSeek AI 推荐接口（模型不可用时自动降级规则推荐）。
- `database/schema.sql`：MySQL 8 表结构参考（应用默认用 JPA 自动建表 + 内置演示数据，无需手动执行）。
- `docs/`：部署、DeepSeek 接入、测试与答辩材料。

> 说明：这是可运行的课程演示 MVP/工程起点，不应误认为 F01-F34 已全部完成生产级实现。演示数据由后端启动时自动初始化；真实闸机 SDK 联调、真实 DeepSeek 调用、支付幂等与并发控制仍需继续开发。

## 快速启动（推荐：开箱即跑）

后端默认使用 **H2 内存数据库**，无需安装 MySQL，首次启动自动建表并写入演示账号与示例数据：

```bash
cd backend
mvn spring-boot:run
```

> 若命令行提示 `mvn` 不是命令，可直接用 IntelliJ IDEA 打开 `backend` 目录运行；若下载依赖超时，说明 Maven Central 访问不畅，可在 `~/.m2/settings.xml` 配置阿里云镜像（本项目已为当前机器写入该配置）。

前端（另开终端）：

```bash
cd frontend
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`，会先进入登录页。开发环境下 Vite 已把 `/api` 代理到 `http://localhost:8080`。

## 演示账号

| 角色 | 用户名 | 密码 |
|---|---|---|
| 管理员 | `admin` | `admin123` |
| 教练 | `coach` | `coach123` |
| 会员 | `member` | `member123` |

> 演示账号仅用于本地开发演示。正式部署请创建独立账号并配置 BCrypt 密码哈希，禁止沿用公开默认密码。

## 切换 MySQL（可选）

默认 dev 环境用 H2；需要落库到 MySQL 时：

```bash
cd backend
$env:SPRING_PROFILES_ACTIVE="mysql"   # Windows PowerShell
mvn spring-boot:run
```

MySQL 连接默认 `jdbc:mysql://localhost:3306/fitness_db`，账号密码可用环境变量 `DB_URL` / `DB_USER` / `DB_PASSWORD` 覆盖（见 `application-mysql.yml`）。表结构由 JPA 自动创建，`database/schema.sql` 仅作参考。

## DeepSeek AI 推荐接入

AI 健身顾问由后端调用 DeepSeek 的 OpenAI 兼容接口，Key 只保存在后端环境变量，不下发前端。未配置 Key 或模型调用失败时，接口自动回退到规则推荐。

| 变量 | 说明 | 默认值 |
|---|---|---|
| `DEEPSEEK_API_KEY` | DeepSeek 密钥（必填，未配置则走规则推荐） | 空 |
| `DEEPSEEK_MODEL` | 模型名，以控制台模型列表为准 | `deepseek-chat` |
| `DEEPSEEK_BASE_URL` | 接口地址 | `https://api.deepseek.com` |
| `DEEPSEEK_TIMEOUT` | 超时秒数 | 20 |
| `DEEPSEEK_MAX_TOKENS` | 最大输出 token | 512 |
| `DEEPSEEK_TEMPERATURE` | 随机性 | 0.7 |

PowerShell 临时启动示例（端口按实际情况）：

```powershell
$env:DEEPSEEK_API_KEY = "sk-你的Key"
java -jar backend/target/fitness-api-1.0.0.jar --server.port=8081
```

接口返回 `mode=DEEPSEEK` 表示模型真实回复；`mode=RULE_FALLBACK` 为规则降级，可查看 `message` 字段中的原因。

## Docker 容器化部署

项目已提供 Dockerfile 与 `docker-compose.yml`，可一键拉起前端（Nginx）、后端（Spring Boot）、MySQL 8 三个容器。

### 前置
- 安装并启动 Docker Desktop（Windows）。本机当前未安装 Docker，可在 https://www.docker.com 下载安装。

### 一键启动
在项目根目录执行：

```bash
# 可选：复制环境变量示例并填写（DeepSeek Key 等）
cp .env.example .env

docker compose up -d --build
```

启动后访问：

| 服务 | 地址 | 说明 |
|---|---|---|
| 前端 | http://localhost:8088 | Nginx 托管 Vue 打包产物，`/api` 反代到后端 |
| 后端 | http://localhost:8080 | Spring Boot 接口 |
| MySQL | localhost:3306 | 数据库 `fitness_db` |

### 文件与结构
- `backend/Dockerfile`：多阶段构建，Maven 打包 → JRE 21 运行，内置阿里云 Maven 镜像加速。
- `frontend/Dockerfile`：Node 构建静态产物 → Nginx 托管；`nginx.conf` 处理 SPA 路由回退与 `/api` 转发。
- `docker-compose.yml`：backend 等待 MySQL 健康检查通过后启动；数据库数据存命名卷 `mysql-data`。

### 常用命令

```bash
docker compose up -d --build    # 构建并后台启动
docker compose logs -f backend  # 查看后端日志
docker compose down             # 停止并删除容器（数据卷保留）
docker compose down -v          # 连同数据库数据卷一起删除
```

### 环境变量（`.env`）
`DEEPSEEK_API_KEY`、`DEEPSEEK_MODEL`、`JWT_SECRET`、`DB_PASSWORD`、`MYSQL_ROOT_PASSWORD` 均可通过 `.env` 或系统环境变量注入；`.env` 已在 `.gitignore` 中忽略。


## 后端接口速览

统一返回结构 `{ code, msg, data }`，`code=0` 表示成功。除登录与健康检查外，均需在请求头携带 `Authorization: Bearer <token>`。

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/auth/login` | 登录，返回 token 与用户信息 |
| GET | `/api/auth/me` | 当前登录用户信息 |
| GET | `/api/health` | 健康检查（免认证） |
| GET | `/api/dashboard` | 数据看板聚合数据 |
| GET/POST/PUT/DELETE | `/api/members` | 会员管理 |
| GET/POST/PUT/DELETE | `/api/coaches` | 教练管理 |
| GET | `/api/card-types` | 会员卡种 |
| GET/POST/PUT | `/api/member-cards` | 会员持有的卡 |
| GET/POST/PUT/DELETE | `/api/bookings` | 预约 |
| GET/POST/PUT | `/api/orders` | 缴费订单 |
| POST | `/api/gate/events` | 闸机通行事件 |
| POST | `/api/ai/recommend` | DeepSeek AI 推荐（未配 Key / 调用失败时回退规则推荐） |

## 直接查看静态网页（可跳过前后端）

双击 `web-demo/index.html` 即可在浏览器打开，无需安装依赖、无需联网。

## 安全
- 不要将 DeepSeek API Key 放在前端或提交到 Git，配置在后端环境变量。
- JWT 密钥通过 `JWT_SECRET` 环境变量注入，生产环境务必替换。
- 不要把真实会员手机号或敏感资料写入演示数据库。

## 页面结构说明
登录后进入主界面，左侧导航可在以下视图间切换：数据看板（管理员）、会员管理、教练管理、会员卡购买、缴费管理、项目/器械/场地管理、会员训练安排、教练工作台、智能闸机、AI 健身顾问。
