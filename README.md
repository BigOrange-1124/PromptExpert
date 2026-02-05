# Prompt Optimizer

基于 Vue 3 + Spring Boot 的轻量级提示词优化服务，集成智谱AI

A lightweight text optimization service built with Vue 3 and Spring Boot, integrated with Zhipu AI.

---

## 目录 / Table of Contents

- [功能特性](#功能特性--features)
- [环境要求](#环境要求--prerequisites)
- [快速开始](#快速开始--quick-start)
- [安装指南](#安装指南--installation-guide)
- [使用说明](#使用说明--usage)
- [API 文档](#api-文档--api-documentation)
- [开发说明](#开发说明--development)
- [测试指南](#测试指南--testing)

---

## 功能特性 / Features

### 核心功能 / Core Features
- 🤖 **AI模型支持**: 智谱AI GLM-4-Flash
- 📝 **提示词优化**: 使用AI优化和改进提示词
- 🔄 **迭代优化**: 在已有优化基础上继续改进
- 📊 **版本管理**: 跟踪优化历史和版本链
- 🎨 **模板系统**: 多种优化模板（基础、系统、用户、上下文感知）
- ⚡ **流式响应**: 支持SSE实时流式输出
- 💾 **历史记录**: 保存和查看所有优化记录
- 🌍 **国际化**: 支持中英文切换

### 技术特性 / Technical Features
- 前后端分离架构
- REST API + SSE流式接口
- 文件持久化存储（JSON格式）
- TypeScript全栈类型安全
- 响应式设计，支持暗黑模式

---

## 环境要求 / Prerequisites

### 后端环境 / Backend
- **Java 17+** (推荐使用 Eclipse Temurin JDK)
- **Maven 3.8+**

### 前端环境 / Frontend
- **Node.js 18+**
- **npm 或 pnpm**

### AI服务 / AI Service
- 智谱AI API Key (从 https://open.bigmodel.cn/ 获取)

---

## 快速开始 / Quick Start

### 5分钟快速启动

#### 第一步：配置API Key (1分钟)

**方式A：环境变量（推荐）**

Windows CMD:
```bash
set ZHIPU_API_KEY=your-actual-api-key
```

Windows PowerShell:
```bash
$env:ZHIPU_API_KEY="your-actual-api-key"
```

Linux/Mac:
```bash
export ZHIPU_API_KEY=your-actual-api-key
```

**方式B：修改配置文件**

编辑 `prompt-optimize-backend/src/main/resources/application.yml`:
```yaml
ai:
  zhipu:
    api-key: "your-actual-api-key"
```

#### 第二步：启动服务 (2分钟)

**Windows用户：**
```bash
start.bat
```

**Linux/Mac用户：**
```bash
chmod +x start.sh
./start.sh
```

**手动启动（如果脚本失败）：**

终端1 - 启动后端：
```bash
cd prompt-optimize-backend
mvn spring-boot:run
```

终端2 - 启动前端：
```bash
cd prompt-optimize-frontend
npm install
npm run dev
```

#### 第三步：开始使用 (1分钟)

1. 打开浏览器访问：http://localhost:5173
2. 在输入框中输入要优化的提示词
3. 选择AI模型和优化模板
4. 点击"Optimize"按钮
5. 查看优化结果

---

## 安装指南 / Installation Guide

### Java 17 安装

#### Windows - 使用 winget（推荐）

以管理员身份打开 PowerShell：
```powershell
winget install EclipseAdoptium.Temurin.17.JDK
refreshenv
```

#### 手动安装

1. 访问：https://adoptium.net/zh-CN/temurin/releases/?version=17
2. 选择：
   - Version: 17.x.x (LTS)
   - Operating System: Windows
   - Architecture: x64
   - Package Type: MSI
3. 下载并安装

验证安装：
```bash
java -version  # 应显示 17.x.x 或更高
```

### Maven 安装

#### Windows - 使用 winget（推荐）
```powershell
winget install Apache.Maven
refreshenv
```

#### 手动安装

1. 访问：https://maven.apache.org/download.cgi
2. 下载 `apache-maven-3.9.x-bin.zip`
3. 解压到 `C:\Program Files\Maven`
4. 添加环境变量：
   - 变量名：`MAVEN_HOME`
   - 变量值：`C:\Program Files\Maven\apache-maven-3.9.x`
   - 编辑Path，添加：`%MAVEN_HOME%\bin`

验证安装：
```bash
mvn -version
```

### Node.js 安装

1. 访问：https://nodejs.org/
2. 下载LTS版本并安装

验证安装：
```bash
node --version  # 应显示 v18.x.x 或更高
npm --version
```

---

## 使用说明 / Usage

### 基础优化流程

1. **输入提示词**: 在"Original Prompt"输入框中输入要优化的提示词
2. **选择模型**: 选择GLM-4-Flash模型
3. **选择模板**: 选择优化模板（可选，默认使用基础模板）
   - Basic Optimization - 基础优化
   - System Prompt Optimization - 系统提示词优化
   - User Prompt Optimization - 用户提示词优化
   - Context-Aware Optimization - 上下文感知优化
   - Iterative Optimization - 迭代优化
4. **开始优化**: 点击"Optimize"按钮
5. **查看结果**: 查看优化结果并可以复制使用

### 迭代优化

1. 完成基础优化后，点击"Iterate"按钮
2. 输入进一步的改进要求
3. 系统会在当前优化结果基础上继续改进
4. 版本号会自动递增

### 查看历史

- 右侧边栏显示最近优化记录
- 点击历史记录可以查看之前的结果
- 记录包含原始提示词、优化结果、时间戳等信息
- 支持版本切换和比较

### 语言切换

- 点击右上角的语言按钮（中文/EN）
- 界面会立即切换语言
- 模板内容也会相应切换

---

## API 文档 / API Documentation

### 基础URL
```
http://localhost:8080/api
```

### 模型管理

#### 获取所有模型
```http
GET /api/models
```

响应示例：
```json
[
  {
    "id": "glm-4-flash-model",
    "name": "GLM-4 Flash",
    "providerId": "zhipu",
    "modelKey": "glm-4-flash",
    "baseUrl": "https://open.bigmodel.cn/api/paas/v4",
    "enabled": true
  }
]
```

### 模板管理

#### 获取所有模板
```http
GET /api/templates
Headers:
  Accept-Language: zh
```

响应示例：
```json
[
  {
    "id": "optimize-basic",
    "name": "基础优化",
    "content": "你是一个专业的提示词优化专家...",
    "templateType": "optimize",
    "language": "both",
    "enabled": true
  }
]
```

#### 创建模板
```http
POST /api/templates
Content-Type: application/json

{
  "name": {
    "zh": "自定义模板",
    "en": "Custom Template"
  },
  "content": {
    "zh": "模板内容...",
    "en": "Template content..."
  },
  "templateType": "optimize",
  "language": "both"
}
```

#### 更新模板
```http
PUT /api/templates/{id}
Content-Type: application/json

{
  "name": {
    "zh": "更新后的名称",
    "en": "Updated Name"
  },
  "content": {
    "zh": "更新后的内容",
    "en": "Updated content"
  }
}
```

#### 删除模板
```http
DELETE /api/templates/{id}
```

### 优化接口

#### 非流式优化
```http
POST /api/optimize/prompt
Content-Type: application/json

{
  "targetPrompt": "你的提示词",
  "modelKey": "glm-4-flash",
  "templateId": "optimize-basic",
  "optimizationMode": "user"
}
```

响应示例：
```json
{
  "optimizedPrompt": "优化后的提示词...",
  "modelUsed": "glm-4-flash",
  "optimizationMode": "user",
  "timestamp": "2026-02-05T10:30:00"
}
```

#### 流式优化 (SSE)
```http
POST /api/optimize/prompt/stream
Content-Type: application/json

{
  "targetPrompt": "你的提示词",
  "modelKey": "glm-4-flash",
  "templateId": "optimize-basic"
}
```

响应：Server-Sent Events流

#### 迭代优化
```http
POST /api/optimize/iterate
Content-Type: application/json

{
  "lastOptimizedPrompt": "上一次的优化结果",
  "iterateInput": "进一步改进要求",
  "modelKey": "glm-4-flash",
  "recordId": "上一条记录的ID"
}
```

### 历史记录

#### 获取所有历史记录
```http
GET /api/history
```

#### 获取特定记录
```http
GET /api/history/{id}
```

---

## 开发说明 / Development

### 项目结构

```
promptOptimize/
├── prompt-optimize-backend/          # Spring Boot 后端
│   ├── src/main/java/
│   │   └── com/promptoptimizer/
│   │       ├── config/              # 配置类
│   │       ├── controller/          # REST控制器
│   │       ├── service/             # 业务逻辑
│   │       ├── model/               # 数据模型
│   │       │   ├── dto/            # DTO对象
│   │       │   └── entity/         # 实体类
│   │       └── util/               # 工具类
│   ├── data/                       # 数据存储目录
│   │   ├── models.json             # 模型配置
│   │   ├── templates.json          # 模板配置
│   │   └── backups/                # 备份文件
│   └── pom.xml
├── prompt-optimize-frontend/         # Vue 3 前端
│   ├── src/
│   │   ├── api/                    # API服务层
│   │   ├── components/             # Vue组件
│   │   ├── views/                  # 页面视图
│   │   ├── locales/                # 国际化文件
│   │   └── router/                 # 路由配置
│   └── package.json
└── README.md
```

### 后端关键技术点

#### 文件存储服务
- **FileStorageService**: JSON文件读写，自动备份
- **MemoryStorageService**: 内存缓存层，启动时加载
- 数据存储在 `data/` 目录
- 支持自动备份（默认保留5个备份）

#### 模板国际化
- Template实体支持多语言字段
- Controller根据Accept-Language头返回对应语言
- 前端自动添加语言头

#### AI集成
- 使用OkHttp调用智谱AI API
- 支持流式和非流式响应
- 统一的ChatClient接口（便于扩展到Spring AI）

### 前端关键技术点

#### 组件化架构
- **OptimizeView**: 主优化视图
- **TemplateManagement**: 模板管理页面
- **组件拆分**: Header, PromptInput, ModelSelector等

#### 国际化
- Vue I18n实现中英文切换
- API请求自动携带语言头
- 模板内容根据语言动态加载

#### 路由管理
```typescript
// 路由配置
{ path: '/', name: 'optimize', component: OptimizeView }
{ path: '/templates', name: 'templates', component: TemplateManagement }
```

### 添加新的AI提供商

1. 在 `AILlmService.java` 中添加调用方法
2. 在 `application.yml` 中添加配置
3. 在 `data/models.json` 中添加模型定义
4. 重启后端服务

### 自定义模板

模板使用Mustache语法，支持变量：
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

---

## 测试指南 / Testing

详细的测试指南请参考：[TESTING.md](./TESTING.md)

### 快速验证

#### 检查后端状态
```bash
curl http://localhost:8080/api/models
```

应返回模型列表JSON。

#### 检查前端状态
访问 http://localhost:5173，应看到应用界面。

### 端口检查
```bash
# Windows
netstat -ano | findstr :8080
netstat -ano | findstr :5173

# Linux/Mac
lsof -i :8080
lsof -i :5173
```

---

## 部署 / Deployment

### 生产环境配置

#### 1. 前端构建
```bash
cd prompt-optimize-frontend
npm run build
```

构建产物在 `dist/` 目录。

#### 2. 后端打包
```bash
cd prompt-optimize-backend
mvn clean package
```

生成JAR文件在 `target/` 目录。

#### 3. 使用Nginx部署前端

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 前端静态文件
    location / {
        root /path/to/dist;
        try_files $uri $uri/ /index.html;
    }

    # API代理
    location /api {
        proxy_pass http://localhost:8080/api;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

#### 4. 运行后端服务
```bash
java -jar prompt-optimize-backend.jar --spring.profiles.active=prod
```

### Docker部署

使用提供的 `docker-compose.yml`：

```bash
docker-compose up -d
```

---

## 常见问题 / FAQ

### Q1: 端口被占用怎么办？

**错误信息：**
```
Port 8080 is already in use
```

**解决方法：**

修改后端端口（`application.yml`）：
```yaml
server:
  port: 8081  # 改为其他端口
```

修改前端代理（`vite.config.ts`）：
```typescript
proxy: {
  '/api': {
    target: 'http://localhost:8081'
  }
}
```

### Q2: Maven依赖下载慢？

**解决方法：**

配置阿里云镜像，创建 `~/.m2/settings.xml`：
```xml
<?xml version="1.0" encoding="UTF-8"?>
<settings>
  <mirrors>
    <mirror>
      <id>aliyun</id>
      <mirrorOf>central</mirrorOf>
      <url>https://maven.aliyun.com/repository/public</url>
    </mirror>
  </mirrors>
</settings>
```

### Q3: 前端npm install慢？

**解决方法：**

使用淘宝镜像：
```bash
npm config set registry https://registry.npmmirror.com
npm install
```

### Q4: 如何选择合适的AI模型？

当前使用智谱AI的GLM-4-Flash模型：
- **速度快**: 适合快速迭代和测试
- **成本低**: Flash版本性价比高
- **中文友好**: 针对中文优化

### Q5: 数据保存在哪里？

数据保存在后端的 `data/` 目录：
- `models.json` - 模型配置
- `templates.json` - 模板配置
- `backups/` - 自动备份文件

重启后数据不会丢失，但建议定期备份整个 `data/` 目录。

### Q6: 如何备份数据？

**自动备份：**
系统会自动保留最近5个版本的备份文件。

**手动备份：**
```bash
cp -r prompt-optimize-backend/data backup-data-$(date +%Y%m%d)
```

### Q7: 如何恢复数据？

```bash
# 停止服务
# 恢复备份
cp prompt-optimize-backend/data/backups/models_20260205_100000.bak \
   prompt-optimize-backend/data/models.json

# 重启服务
```

---

## 许可证 / License

MIT License

---

## 贡献 / Contributing

欢迎提交Issue和Pull Request！

### 贡献指南

1. Fork项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启Pull Request

---

## 联系方式 / Contact

如有问题或建议，请通过GitHub Issues联系。

---

## 更新日志 / Changelog

### v1.0.0 (2026-02-05)
- ✅ 基础优化功能
- ✅ 智谱AI集成
- ✅ 文件持久化存储
- ✅ 模板国际化
- ✅ 模板管理界面
- ✅ 前端组件化重构
- ✅ 中英文切换

---

**🚀 Happy Optimizing!**
