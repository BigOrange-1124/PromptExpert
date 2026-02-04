# Prompt Optimizer

基于 Vue + Java 的轻量级文本优化服务

A lightweight text optimization service built with Vue 3 and Spring Boot.

## 项目架构 / Architecture

```
promptOptimize/
├── prompt-optimize-backend/    # Java Spring Boot 后端
│   ├── src/main/java/
│   └── pom.xml
├── prompt-optimize-frontend/   # Vue 3 前端
│   ├── src/
│   └── package.json
└── README.md
```

## 功能特性 / Features

### 核心功能 / Core Features
- 🤖 **多 AI 模型支持**: OpenAI GPT-4, Anthropic Claude, Google Gemini
- 📝 **提示词优化**: 使用 AI 优化和改进提示词
- 🔄 **迭代优化**: 在已有优化基础上继续改进
- 📊 **版本管理**: 跟踪优化历史和版本链
- 🎨 **模板系统**: 多种优化模板（基础、系统、用户、上下文感知）
- ⚡ **流式响应**: 支持 SSE 实时流式输出
- 💾 **历史记录**: 保存和查看所有优化记录

### 技术特性 / Technical Features
- 前后端分离架构
- REST API + SSE 流式接口
- 内存存储（可扩展为数据库）
- TypeScript 全栈类型安全
- 响应式设计，支持暗黑模式

## 快速开始 / Quick Start

### 环境要求 / Prerequisites

- **后端**: Java 17+, Maven 3.8+
- **前端**: Node.js 18+, npm/pnpm
- **AI 服务**: OpenAI/Anthropic/Google API Key

### 1. 配置 API Keys

创建环境变量文件（建议使用系统环境变量）：

```bash
# OpenAI
export OPENAI_API_KEY=sk-xxx

# Anthropic
export ANTHROPIC_API_KEY=sk-ant-xxx

# Google AI
export GOOGLE_API_KEY=xxx
```

或在后端 `application.yml` 中配置。

### 2. 启动后端服务

```bash
cd prompt-optimize-backend
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动

### 3. 启动前端服务

```bash
cd prompt-optimize-frontend
npm install
npm run dev
```

前端应用将在 `http://localhost:5173` 启动

### 4. 访问应用

打开浏览器访问 `http://localhost:5173`

## 使用说明 / Usage

### 基础优化流程

1. 在 "Original Prompt" 输入框中输入要优化的提示词
2. 选择 AI 模型（如 GPT-4, Claude 3）
3. 选择优化模板（可选，默认使用基础模板）
4. 点击 "Optimize" 按钮进行优化
5. 查看优化结果并可以复制使用

### 迭代优化

1. 完成基础优化后，点击 "Iterate" 按钮
2. 系统会在当前优化结果基础上继续改进
3. 版本号会自动递增

### 查看历史

- 右侧边栏显示最近 10 条优化记录
- 点击历史记录可以查看之前的结果
- 记录包含原始提示词、优化结果、时间戳等信息

## API 文档 / API Documentation

### 优化接口

#### 非流式优化
```http
POST /api/optimize/prompt
Content-Type: application/json

{
  "targetPrompt": "你的提示词",
  "modelKey": "gpt-4",
  "templateId": "optimize-basic",
  "optimizationMode": "user"
}
```

#### 流式优化 (SSE)
```http
POST /api/optimize/prompt/stream
Content-Type: application/json

{
  "targetPrompt": "你的提示词",
  "modelKey": "gpt-4"
}
```

#### 迭代优化
```http
POST /api/optimize/iterate
Content-Type: application/json

{
  "lastOptimizedPrompt": "上一次的优化结果",
  "iterateInput": "进一步改进要求",
  "modelKey": "gpt-4",
  "recordId": "上一条记录的ID"
}
```

### 其他接口

查看完整 API 文档：
- [后端 README](./prompt-optimize-backend/README.md)
- [前端 README](./prompt-optimize-frontend/README.md)

## 开发说明 / Development

### 项目结构

#### 后端 (Spring Boot)
```
prompt-optimize-backend/
├── config/          # 配置类（CORS, Security, AI）
├── controller/      # REST 控制器
├── service/         # 业务逻辑服务
├── model/          # 数据模型和 DTO
│   ├── dto/        # 数据传输对象
│   └── entity/     # 实体类
├── util/           # 工具类
└── resources/      # 配置文件和模板
```

#### 前端 (Vue 3)
```
prompt-optimize-frontend/
├── api/            # API 服务层
├── composables/    # Vue 组合式函数
├── components/     # Vue 组件
└── App.vue         # 主应用组件
```

### 添加新的 AI 提供商

1. 在 `AILlmService.java` 中添加新的调用方法
2. 在 `application.yml` 中添加配置
3. 在 `MemoryStorageService.java` 中添加默认模型

### 自定义模板

模板使用 Mustache 语法，支持以下变量：

- `{{originalPrompt}}` - 原始提示词
- `{{optimizationMode}}` - 优化模式
- `{{conversationContext}}` - 会话上下文
- `{{lastOptimizedPrompt}}` - 上次优化结果
- `{{iterateInput}}` - 迭代输入

示例模板：
```text
你是一个专业的提示词优化专家。

## 原始提示词
{{originalPrompt}}

## 任务
请分析并优化上述提示词，使其更加清晰、准确、高效。

## 输出格式
直接输出优化后的提示词，无需额外说明。
```

## 部署 / Deployment

### 生产环境配置

1. 前端构建：
```bash
cd prompt-optimize-frontend
npm run build
```

2. 后端打包：
```bash
cd prompt-optimize-backend
mvn clean package
```

3. 使用 Nginx 托管前端静态文件，Java 服务处理 API 请求

### Docker 部署（可选）

```bash
# 构建并启动
docker-compose up -d
```

## 常见问题 / FAQ

### Q: 如何选择合适的 AI 模型？
A:
- **GPT-4**: 综合性能最强，适合复杂优化任务
- **Claude 3 Opus**: 长文本处理能力强，适合大型提示词
- **GPT-3.5 Turbo**: 速度快，成本低，适合简单优化
- **Claude 3 Sonnet**: 性价比高，平衡性能和成本

### Q: 优化结果不理想怎么办？
A: 尝试以下方法：
1. 使用迭代优化功能，提供更具体的要求
2. 切换不同的优化模板
3. 尝试不同的 AI 模型
4. 在原始提示词中提供更多上下文信息

### Q: 数据保存在哪里？
A: 当前版本使用内存存储，重启后数据会清空。可以扩展为使用数据库持久化。

## 许可证 / License

MIT License

## 贡献 / Contributing

欢迎提交 Issue 和 Pull Request！

## 联系方式 / Contact

如有问题或建议，请通过 GitHub Issues 联系。
