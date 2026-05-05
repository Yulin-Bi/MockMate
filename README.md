# 🎯 MockMate — AI 模拟面试官

MockMate 是一款开源的 AI 模拟面试工具。上传简历和岗位描述（JD），自定义面试风格、考察重点和追问逻辑，AI 即化身面试官进行文字模拟面试。每道题回答后，AI 不仅给出评价，还给出**正确答案和示范作答**，让用户在面试中边面边学。面试结束后提供完整复盘，含追问路径可视化和薄弱点标记，下次可针对性加练。

> **用户自备 API Key**，项目完全开源，数据 100% 存储在本地，保护隐私。

---

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Spring Boot 3.4 + Java 21 |
| 前端 | Next.js 16 + React 19 + TypeScript |
| 数据库 | H2 文件模式（零外部依赖） |
| 文件存储 | 本地文件系统 `./data/materials/` |
| LLM 调用 | 标准 OpenAI 兼容格式 `POST /chat/completions` |

---

## 快速启动

> 前置要求：**Java 21+** 和 **Node.js 20+**。

### 1. 启动后端

```bash
cd mockmate-backend

# 首次启动会自动创建 ./data/ 目录（数据库 + 文件存储）
mvn spring-boot:run
```

后端默认运行在 **http://localhost:8080**。

> 数据目录结构（自动创建）：
> ```
> ./data/
>   db/          ← H2 数据库文件
>   materials/   ← 上传的简历/JD 文件
> ```

### 2. 启动前端

```bash
cd mockmate-frontend

npm install
npm run dev
```

前端默认运行在 **http://localhost:3000**。

### 3. 配置 API Key

打开浏览器访问 http://localhost:3000/settings，填入你的大模型 API 信息：

| 参数 | 说明 |
|---|---|
| **供应商名称** | 任意标识，如 `deepseek`、`openai` |
| **API Key** | 你的 API Key |
| **Base URL** | API 端点地址（见下方常用配置） |
| **模型名称** | 模型标识符 |

**常用配置参考：**

| 供应商 | Base URL | 模型名称 |
|---|---|---|
| DeepSeek | `https://api.deepseek.com` | `deepseek-chat` |
| OpenAI | `https://api.openai.com/v1` | `gpt-4o-mini` |
| 通义千问 | `https://dashscope.aliyuncs.com/compatible-mode/v1` | `qwen-turbo` |
| Moonshot | `https://api.moonshot.cn/v1` | `moonshot-v1-8k` |
| Ollama（本地） | `http://localhost:11434/v1` | `llama3` |

> 任何兼容 OpenAI Chat Completions 格式的 API 都可以使用。

---

## 使用流程

```
上传简历+JD → 创建面试配置 → 开始面试 → 逐轮问答+AI评价 → 结束 → 复盘
```

1. **上传资料** — 上传简历（PDF）和岗位描述，AI 自动解析内容
2. **配置面试规则** — 设置提问风格、考察重点、追问逻辑
3. **开始面试** — AI 基于你的资料出题，你逐题作答
4. **即时反馈** — 每道题答完 AI 给出评价 + 正确答案/示范作答
5. **复盘** — 查看完整对话、追问路径可视化、薄弱知识点，并可针对性加练

---

## 项目结构

```
test-autocode/
├── mockmate-backend/          # Spring Boot 后端
│   ├── src/main/java/com/mockmate/
│   │   ├── config/            # 全局配置（API Key 管理）
│   │   ├── material/          # 资料上传/解析模块
│   │   ├── interview/         # 面试引擎（核心）
│   │   ├── llm/               # LLM 调用服务
│   │   └── review/            # 复盘模块
│   └── pom.xml
├── mockmate-frontend/         # Next.js 前端
│   ├── src/app/
│   │   ├── dashboard/         # 控制台
│   │   ├── materials/         # 资料管理页
│   │   ├── configs/           # 面试配置页
│   │   ├── interview/[id]/    # 面试进行页
│   │   ├── review/[id]/       # 复盘详情页
│   │   └── settings/          # API Key 配置页
│   └── package.json
└── PRD.md                     # 产品需求文档
```

---

## API 概览

| 方法 | 路径 | 说明 |
|---|---|---|
| POST/GET | `/api/config` | 全局 LLM 配置 |
| POST | `/api/materials/upload` | 上传简历/JD |
| GET | `/api/materials` | 资料列表 |
| DELETE | `/api/materials/{id}` | 删除资料 |
| POST | `/api/interviews/configs` | 创建面试配置 |
| GET | `/api/interviews/configs` | 配置列表 |
| POST | `/api/interviews/start` | 开始面试 |
| POST | `/api/interviews/{id}/answer` | 提交回答 |
| POST | `/api/interviews/{id}/end` | 结束面试 |
| GET | `/api/interviews/{id}/history` | 面试对话记录 |
| GET | `/api/reviews/{id}` | 复盘数据（含追问路径+薄弱点） |
| GET | `/api/reviews/weaknesses` | 未解决薄弱点列表 |
| POST | `/api/reviews/practice` | 薄弱点加练 |

---

## 设计决策

- **无登录 / 单用户模式**：开源场景下不需要认证系统，配置文件存本地
- **H2 文件数据库**：零外部依赖，数据文件存放在 `./data/db/`
- **文件本地存储**：上传的简历和 JD 存在 `./data/materials/`，数据库只存路径
- **OpenAI 兼容格式**：`LlmService` 走标准 `POST /chat/completions`，支持 DeepSeek、OpenAI、通义千问、Ollama 等
- **MVP 策略**：先实现单轮面试闭环，逐步丰富追问路径可视化和薄弱点加练

---

## 开源协议

MockMate 采用 **MIT** 协议开源，欢迎社区使用和贡献。

---

## 非范围（本期不做）

- 语音输入 / 语音合成
- 多人协作 / 面试房间
- 视频面试
- 复杂评分系统（雷达图、量化评分）
- 企业级权限管理（RBAC）
