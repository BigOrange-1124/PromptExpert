# 测试和部署指南 / Testing and Deployment Guide

## 环境准备 / Environment Setup

### 必需软件 / Required Software

1. **Java 开发环境**
   - Java 17+ (下载：https://adoptium.net/)
   - Maven 3.8+ (下载：https://maven.apache.org/download.cgi)

2. **Node.js 开发环境**
   - Node.js 18+ (下载：https://nodejs.org/)
   - npm 或 pnpm

3. **AI 服务 API Keys**
   - OpenAI API Key (可选)：https://platform.openai.com/
   - Anthropic API Key (可选)：https://console.anthropic.com/
   - Google AI API Key (可选)：https://makersuite.google.com/app/apikey

## 开发环境测试 / Development Testing

### 1. 环境变量配置

创建 `.env` 文件或设置系统环境变量：

```bash
# Windows (Command Prompt)
set OPENAI_API_KEY=sk-xxx
set ANTHROPIC_API_KEY=sk-ant-xxx
set GOOGLE_API_KEY=xxx

# Windows (PowerShell)
$env:OPENAI_API_KEY="sk-xxx"
$env:ANTHROPIC_API_KEY="sk-ant-xxx"
$env:GOOGLE_API_KEY="xxx"

# Linux/Mac
export OPENAI_API_KEY=sk-xxx
export ANTHROPIC_API_KEY=sk-ant-xxx
export GOOGLE_API_KEY=xxx
```

### 2. 启动后端服务

**方法 1：使用 Maven**
```bash
cd prompt-optimize-backend
mvn spring-boot:run
```

**方法 2：使用 IDE**
- IntelliJ IDEA：打开 `prompt-optimize-backend` 项目，运行 `PromptOptimizerApplication`
- Eclipse：导入 Maven 项目，运行主类

验证后端：
```bash
curl http://localhost:8080/api/models
```

应该返回模型列表 JSON。

### 3. 启动前端服务

```bash
cd prompt-optimize-frontend
npm install
npm run dev
```

访问：http://localhost:5173

### 4. 使用启动脚本（推荐）

**Windows:**
```bash
start.bat
```

**Linux/Mac:**
```bash
chmod +x start.sh
./start.sh
```

## 功能测试清单 / Testing Checklist

### 后端 API 测试

#### 1. 模型管理测试
```bash
# 获取所有模型
curl http://localhost:8080/api/models

# 预期结果：
# - 返回 5 个模型配置
# - 包含 GPT-4, GPT-3.5, Claude 3 Opus, Claude 3 Sonnet, Gemini Pro
```

#### 2. 模板管理测试
```bash
# 获取所有模板
curl http://localhost:8080/api/templates

# 预期结果：
# - 返回 5 个模板
# - 包含 optimize-basic, optimize-system, optimize-user, iterate, context-optimize
```

#### 3. 优化功能测试（非流式）
```bash
curl -X POST http://localhost:8080/api/optimize/prompt \
  -H "Content-Type: application/json" \
  -d '{
    "targetPrompt": "Write a story about a robot",
    "modelKey": "gpt-3.5-turbo",
    "optimizationMode": "user"
  }'

# 预期结果：
# - 返回优化后的提示词
# - 包含 recordId, version, chainId 等元数据
# - success: true
```

#### 4. 优化功能测试（流式）
使用 SSE 客户端或浏览器访问：
```bash
curl -N -X POST http://localhost:8080/api/optimize/prompt/stream \
  -H "Content-Type: application/json" \
  -d '{
    "targetPrompt": "Write a story about a robot",
    "modelKey": "gpt-3.5-turbo"
  }'
```

#### 5. 迭代优化测试
```bash
# 先执行一次优化，获取 recordId
# 然后使用 recordId 进行迭代

curl -X POST http://localhost:8080/api/optimize/iterate \
  -H "Content-Type: application/json" \
  -d '{
    "lastOptimizedPrompt": "之前的优化结果",
    "iterateInput": "Make it more creative",
    "modelKey": "gpt-3.5-turbo",
    "recordId": "之前的recordId"
  }'
```

#### 6. 历史记录测试
```bash
# 获取所有历史
curl http://localhost:8080/api/history

# 获取版本链
curl http://localhost:8080/api/history/chain/{chainId}

# 删除记录
curl -X DELETE http://localhost:8080/api/history/{id}
```

### 前端功能测试

#### 1. 基础优化流程
- [ ] 输入原始提示词
- [ ] 选择 AI 模型
- [ ] 点击 "Optimize" 按钮
- [ ] 查看优化结果
- [ ] 复制优化结果

#### 2. 流式优化测试
- [ ] 输入原始提示词
- [ ] 点击 "Optimize (Stream)" 按钮
- [ ] 观察实时输出效果
- [ ] 验证最终结果完整性

#### 3. 迭代优化测试
- [ ] 完成一次基础优化
- [ ] 点击 "Iterate" 按钮
- [ ] 验证版本号递增
- [ ] 查看链式记录

#### 4. 历史记录测试
- [ ] 执行多次优化
- [ ] 查看右侧历史记录列表
- [ ] 点击历史记录项
- [ ] 验证内容正确加载

#### 5. 模板选择测试
- [ ] 尝试不同的模板
- [ ] 验证模板效果差异

## 常见问题排查 / Troubleshooting

### 后端问题

**问题 1: 端口 8080 被占用**
```
解决方法：
1. 修改 application.yml 中的 server.port
2. 或停止占用 8080 端口的程序
```

**问题 2: API Key 无效**
```
解决方法：
1. 检查环境变量是否正确设置
2. 验证 API Key 是否有效
3. 查看 application.yml 配置
```

**问题 3: Maven 依赖下载失败**
```
解决方法：
1. 配置 Maven 镜像源（阿里云）
2. 检查网络连接
3. 使用 mvn clean install -U 强制更新
```

### 前端问题

**问题 1: 端口 5173 被占用**
```
解决方法：
1. 修改 vite.config.ts 中的 server.port
2. 或停止占用 5173 端口的程序
```

**问题 2: 无法连接后端 API**
```
解决方法：
1. 确认后端服务已启动
2. 检查 .env.development 中的 VITE_API_BASE_URL
3. 查看浏览器控制台的网络请求错误
```

**问题 3: npm install 失败**
```
解决方法：
1. 清除缓存：npm cache clean --force
2. 删除 node_modules 和 package-lock.json
3. 重新安装：npm install
4. 或使用淘宝镜像：npm config set registry https://registry.npmmirror.com
```

## 生产环境部署 / Production Deployment

### 1. 前端构建

```bash
cd prompt-optimize-frontend
npm run build
```

构建产物在 `dist/` 目录。

### 2. 后端打包

```bash
cd prompt-optimize-backend
mvn clean package
```

打包产物在 `target/prompt-optimize-backend-1.0.0.jar`。

### 3. Nginx 配置示例

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 前端静态文件
    location / {
        root /path/to/prompt-optimize-frontend/dist;
        try_files $uri $uri/ /index.html;
    }

    # 后端 API 代理
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;

        # SSE 支持
        proxy_buffering off;
        proxy_cache off;
        proxy_read_timeout 3600s;
        proxy_send_timeout 3600s;
    }
}
```

### 4. 后端服务部署

使用 systemd 服务（Linux）：

```ini
[Unit]
Description=Prompt Optimizer Backend
After=network.target

[Service]
Type=simple
User=your-user
WorkingDirectory=/path/to/prompt-optimize-backend
ExecStart=/usr/bin/java -jar /path/to/prompt-optimize-backend-1.0.0.jar
Restart=always
Environment=OPENAI_API_KEY=your_key
Environment=ANTHROPIC_API_KEY=your_key

[Install]
WantedBy=multi-user.target
```

### 5. Docker 部署（可选）

创建 `Dockerfile`：

```dockerfile
# 多阶段构建
FROM maven:3.8-openjdk-17 AS build
WORKDIR /app
COPY prompt-optimize-backend/pom.xml .
COPY prompt-optimize-backend/src ./src
RUN mvn clean package -DskipTests

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

构建和运行：

```bash
docker build -t prompt-optimizer-backend .
docker run -p 8080:8080 \
  -e OPENAI_API_KEY=your_key \
  -e ANTHROPIC_API_KEY=your_key \
  prompt-optimizer-backend
```

## 性能优化建议 / Performance Optimization

### 后端优化

1. **连接池配置**
   - 调整 OkHttp 连接池大小
   - 配置合理的超时时间

2. **缓存策略**
   - 模板数据缓存
   - API 响应缓存（如适用）

3. **数据库优化**（如果从内存迁移到数据库）
   - 添加适当的索引
   - 使用连接池（HikariCP）

### 前端优化

1. **代码分割**
   - 使用路由级别的代码分割
   - 懒加载组件

2. **资源优化**
   - 图片压缩
   - CSS/JS 压缩和混淆

3. **CDN 加速**
   - 静态资源使用 CDN
   - API 请求使用 CDN 加速

## 监控和日志 / Monitoring and Logging

### 后端日志

日志配置在 `application.yml`：

```yaml
logging:
  level:
    com.promptoptimizer: INFO
  file:
    name: logs/prompt-optimizer.log
  pattern:
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
```

### 前端错误监控

建议集成 Sentry 或类似服务：

```javascript
import * as Sentry from "@sentry/vue";

Sentry.init({
  app,
  dsn: "your-dsn",
  environment: import.meta.env.MODE
});
```

## 安全建议 / Security Recommendations

1. **API Key 保护**
   - 不要在代码中硬编码 API Key
   - 使用环境变量或密钥管理服务
   - 定期轮换 API Key

2. **CORS 配置**
   - 生产环境仅允许可信域名
   - 不要使用 `*` 作为 allowed-origins

3. **输入验证**
   - 验证所有用户输入
   - 防止 SQL 注入（如果使用数据库）
   - 限制请求大小

4. **HTTPS**
   - 生产环境强制使用 HTTPS
   - 配置 SSL 证书

## 下一步扩展 / Future Enhancements

1. **数据库集成**
   - PostgreSQL/MongoDB 持久化
   - 数据迁移和备份

2. **用户认证**
   - JWT 认证
   - OAuth 2.0 集成

3. **更多 AI 模型**
   - 本地模型支持（Ollama）
   - 自定义模型配置

4. **协作功能**
   - 提示词分享
   - 团队工作空间

5. **高级分析**
   - 优化效果评分
   - A/B 测试
   - 使用统计

## 测试报告模板 / Test Report Template

```markdown
# Prompt Optimizer 测试报告

**测试日期：** YYYY-MM-DD
**测试人员：** 姓名
**环境：** 开发/测试/生产

## 测试结果总结

- 测试用例总数：XX
- 通过：XX
- 失败：XX
- 阻塞：XX

## 详细测试结果

| 功能模块 | 测试项 | 状态 | 备注 |
|---------|-------|------|------|
| 后端 API | 模型获取 | ✅/❌ | |
| 后端 API | 基础优化 | ✅/❌ | |
| 后端 API | 流式优化 | ✅/❌ | |
| 前端 UI | 优化流程 | ✅/❌ | |
| 前端 UI | 历史记录 | ✅/❌ | |

## 缺陷列表

| ID | 严重性 | 描述 | 状态 |
|----|-------|------|------|
| 1 | 高/中/低 | | |

## 建议

（改进建议和优化建议）
```
