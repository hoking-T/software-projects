# 数据驱动的智能健身俱乐部管理系统（fitclub-system）

依据《实验报告_数据驱动的智能健身俱乐部管理系统》生成的完整可运行工程，覆盖 26 项功能需求 F01–F26、16 张数据表、4 个统计视图、三角色 RBAC 与数据权限隔离、预约并发防冲突、支付幂等、打卡核销、ECharts 看板与 Docker Compose 三容器部署。

## 1. 工程结构

```text
fitclub-system/
├── db/
│   ├── schema.sql                  # 16 张表 + 4 个统计视图（MySQL 8.0.37）
│   └── data.sql                    # 演示种子数据（密码统一 123456）
├── backend/                        # Spring Boot 3.2.5 / Java 17 / MyBatis-Plus 3.5.7
│   ├── pom.xml                     # 含 JaCoCo 覆盖率门槛（行 80% / 分支 70%）
│   ├── Dockerfile
│   └── src/main/java/com/fitclub/
│       ├── common/                 # Result / PageResult / ErrorCode / 全局异常
│       ├── config/                 # 分页、Caffeine 缓存、OpenAPI、BCrypt、CORS、异步线程池
│       ├── security/               # JWT、RBAC 路径拦截、@DataScope AOP 数据权限
│       ├── job/                    # 到期卡、未到店预约定时任务
│       └── module/                 # auth / member / coach / resource / card / payment / booking / checkin / stats / finance / audit
│   └── src/main/resources/mapper/  # BookingMapper.xml / CheckinMapper.xml / StatsMapper.xml / MemberMapper.xml
├── frontend/                       # Vue 3 + Vite 5 + Element Plus + Pinia + Vue Router + ECharts 5
├── deploy/
│   ├── docker-compose.yml          # MySQL 8 + Backend + Nginx 三容器
│   ├── nginx.conf
│   └── deploy.sh
├── tests/jmeter/fitclub-load.jmx   # 200 并发性能压测脚本
└── .github/workflows/ci.yml        # Maven verify + 前端构建
```

## 2. 本地快速启动

前置条件：JDK 17+、Maven 3.9+、Node 20+、MySQL 8.0.37+。

```bash
# 1) 初始化数据库
mysql -u root -p < db/schema.sql
mysql -u root -p < db/data.sql

# 2) 启动后端（默认 8080）
cd backend && mvn spring-boot:run

# 3) 启动前端（默认 5173，已代理 /api -> 127.0.0.1:8080）
cd frontend && npm install && npm run dev
```

演示账号（密码均为 `123456`）：

| 角色 | 账号 | 说明 |
|---|---|---|
| 管理员 | `admin` | 全局数据权限、看板、基础数据、对账、审计 |
| 教练 | `coach001` | 仅本人学员数据（v_coach_student + @DataScope） |
| 会员 | `member001` | 仅本人数据，持有效季卡，可直接预约/打卡 |

接口文档：`http://127.0.0.1:8080/swagger-ui/index.html`；健康检查：`/actuator/health`。

## 3. Docker Compose 一键部署

```bash
cp .env.example .env
bash deploy/deploy.sh
# 访问 http://127.0.0.1  ，API 与静态资源由 Nginx 统一转发
```

## 4. 关键设计与验收口径

| 关注点 | 实现位置 | 验收口径 |
|---|---|---|
| 预约防冲突 | `BookingServiceImpl` + `BookingMapper.xml` + `schema.sql` | `SELECT ... FOR UPDATE` 行锁 + 半开区间重叠 `start_time < #{endTime} AND end_time > #{startTime}` + 生成列 `active_flag` 与唯一索引 `uk_coach_slot`；重复成功预约数 = 0 |
| 预约取消 | `BookingMapper.cancelIfAllowed` | 仅开始前 ≥2 小时且状态 BOOKED 可取消；取消后生成列变 NULL 立即释放时段 |
| 支付幂等 | `PaymentServiceImpl` | `Idempotency-Key` + `UNPAID → PAYING` CAS + 成功流水唯一 + 同事务写订单/流水/自动开卡；重复成功流水数 = 0 |
| 打卡核销 | `CheckinServiceImpl` + `CheckinMapper.xml` | 窗口 `[start−30min, end+30min]`；预约行锁防重复核销；器械“时段重叠 + 人员计数”；时长按预约时段计，消耗按项目分类系数估算；次卡扣减 1 次并在归零时置 EXHAUSTED |
| 数据权限 | `JwtAuthFilter` + `@DataScope` + `DataScopeAspect` | 管理员全局 / 会员仅本人 / 教练仅本人学员；越权 403；手机号脱敏；密码 BCrypt；日志敏感字段掩码 |
| 统计口径 | `StatsMapper.xml` + `StatsServiceImpl` | 出勤率 = 已打卡核销预约数 ÷ 有效预约数（BOOKED/COMPLETED/NO_SHOW），散客 WALK_IN 不计；管理员看板 Caffeine 缓存 60 秒 |
| 操作审计 | `@OperationLog` + `OperationLogAspect` | 环绕通知 finally 写日志，独立线程池异步，参数脱敏并截断 1000 字符，登录成功/失败均留痕 |

## 5. 测试与质量门槛

```bash
# 后端单元测试 + JaCoCo 覆盖率检查（行 ≥80%，分支 ≥70%）
cd backend && mvn -B verify
# 当前实测：119 个用例全部通过，行覆盖率 90.66%，分支覆盖率 73.76%

# 前端生产构建
cd frontend && npm run build

# 并发性能测试（需先启动服务）
jmeter -n -t tests/jmeter/fitclub-load.jmx -l result.jtl -e -o report
```

性能目标（对应报告 2.2 节）：200 并发线程下预约 P95 ≤ 500ms、看板 P95 ≤ 800ms、错误率 0%；登录 ≥200 TPS、预约 ≥150 TPS、看板 ≥50 TPS。

## 6. 常见错误码

`BOOKING_CONFLICT` 409 时段冲突 ｜ `BOOKING_FULL` 409 项目满额 ｜ `CHECKIN_WINDOW_CLOSED` 409 不在打卡窗口 ｜ `EQUIPMENT_UNAVAILABLE` 409 器械不可用 ｜ `CARD_INVALID` 400 卡无效或过期 ｜ `CANCEL_NOT_ALLOWED` 409 取消窗口已过 ｜ `FORBIDDEN` 403 越权。前端 `src/utils/request.js` 已统一映射中文提示。
