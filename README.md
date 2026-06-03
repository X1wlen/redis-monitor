## 接口性能监控 + AI 智能分析的运维助手系统。

## 功能特性

1. **AOP 自动监控**：拦截所有 Controller，记录接口耗时
2. **慢接口告警**：超过动态阈值自动告警并写入 MySQL
3. **QPS 统计**：Redis ZSet 滑动窗口，超过 30 触发告警
4. **动态阈值**：数据库存储，运行时修改
5. **AI 慢接口分析**：DeepSeek API 给出优化建议
6. **AI 智能客服**：运维问答（SiliconFlow / DeepSeek）
7. **监控看板**：QPS 趋势图、慢接口列表、阈值配置（Vue3 + Element Plus + ECharts）

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 3.5、MyBatis、MySQL 8、Redis 7、AOP、Knife4j |
| 前端 | Vue 3、Element Plus、ECharts、Vue Router、Axios、Vite |
| AI | Spring AI 1.0（OpenAI 兼容，SiliconFlow / DeepSeek） |

> 说明：项目基于 Spring Boot 3.x（Jakarta EE），与 Spring Boot 2.7 生态兼容的配置思路一致。

## 项目结构

```
easy-monitor/
├── backend/                 # Spring Boot 后端
├── frontend/                # Vue3 前端
├── sql/init.sql             # 数据库初始化
├── sql/migrate.sql          # 已有库升级脚本
├── docker-compose.yml       # 一键部署
├── start.sh / start.bat     # 本地启动脚本
└── README.md
```

## 快速开始

### 1. 初始化数据库

```bash
mysql -u root -p < sql/init.sql
```

若已有旧表结构，执行：

```bash
mysql -u root -p < sql/migrate.sql
```

### 2. 启动 Redis

确保 `localhost:6379` 可用。

### 3. 配置 AI（Spring AI + OpenAI 兼容接口）

**方式一：本地配置文件（推荐）**

```bash
cd backend/src/main/resources
copy application-local.yml.example application-local.yml   # Windows
```

编辑 `application-local.yml`：

```yaml
spring:
  ai:
    openai:
      api-key: sk-你的key
      base-url: https://api.siliconflow.cn    # 或 https://api.deepseek.com
      chat:
        options:
          model: deepseek-ai/DeepSeek-V2.5    # 按平台模型名填写
```

**方式二：环境变量**

| 变量 | 说明 |
|------|------|
| `SPRING_AI_OPENAI_API_KEY` | Spring AI 使用的 API Key（优先） |
| `SILICONFLOW_API_KEY` | 兼容旧变量名 |
| `SPRING_AI_OPENAI_BASE_URL` | 接口地址，默认 SiliconFlow |

配置后**重启后端**生效。

### 4. 启动后端

```bash
cd backend
mvn spring-boot:run
```

或使用根目录脚本：`./start.sh`（Linux/macOS）、`start.bat`（Windows）

后端地址：`http://localhost:8080`  
接口文档：`http://localhost:8080/doc.html`

### 5. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端地址：`http://localhost:5173`

## Docker 一键启动

```bash
# 配置 AI Key（可选）
export DEEPSEEK_API_KEY=your-key

docker compose up -d --build
```

| 服务 | 地址 |
|------|------|
| 前端 | http://localhost |
| 后端 | http://localhost:8080 |
| 文档 | http://localhost:8080/doc.html |
| MySQL | localhost:3306 |
| Redis | localhost:6379 |

## 默认配置

`backend/src/main/resources/application.yml`：

- MySQL：`easy_monitor` / `root` / `123456`
- Redis：`localhost:6379`
- 慢接口默认阈值：`1000` ms（`config.slow_threshold_ms`）

## API 接口

### 监控

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/monitor/stats` | 看板统计 |
| GET | `/monitor/qps/trend?minutes=60` | QPS 趋势 |
| GET | `/monitor/threshold` | 获取阈值 |
| GET | `/monitor/threshold/update?threshold=1000` | 更新阈值 |
| GET | `/monitor/slow-logs` | 最近 10 条慢日志 |
| GET | `/monitor/slow-logs/search` | 慢日志筛选 |

### AI

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/ai/analyze/slow?id=` | AI 分析慢接口 |
| POST | `/ai/chat` | 智能客服对话 |
| GET | `/ai/health` | 健康检查 |

### 测试

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/test/fast` | 快速接口 |
| GET | `/test/slow` | 慢接口（sleep 1.5s） |

## 前端页面

| 路由 | 页面 |
|------|------|
| `/dashboard` | 监控看板（统计卡片 + QPS 图 + 慢接口表） |
| `/slow-logs` | 慢接口列表（筛选 + AI 分析） |
| `/config` | 阈值配置 |
| `/ai` | 智能客服 |

## License

MIT
