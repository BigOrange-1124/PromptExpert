# 快速启动指南 / Quick Start Guide

## 5 分钟快速开始 / 5-Minute Quick Start

### 第一步：准备环境 (1 分钟)

确保已安装：
- ✅ Java 17+
- ✅ Maven 3.8+
- ✅ Node.js 18+

**检查版本：**
```bash
java -version
mvn -version
node --version
```

### 第二步：配置 API Keys (1 分钟)

选择一种方式配置 AI API Keys：

**方式 A：环境变量（推荐）**
```bash
# Windows
set OPENAI_API_KEY=sk-xxx

# Linux/Mac
export OPENAI_API_KEY=sk-xxx
```

**方式 B：直接修改配置文件**

编辑 `prompt-optimize-backend/src/main/resources/application.yml`，找到并修改：
```yaml
ai:
  openai:
    api-key: sk-your-actual-key-here
```

### 第三步：启动服务 (2 分钟)

**Windows 用户：**
```bash
start.bat
```

**Linux/Mac 用户：**
```bash
chmod +x start.sh
./start.sh
```

**手动启动（如果脚本失败）：**

终端 1 - 启动后端：
```bash
cd prompt-optimize-backend
mvn spring-boot:run
```

终端 2 - 启动前端：
```bash
cd prompt-optimize-frontend
npm install
npm run dev
```

### 第四步：开始使用 (1 分钟)

1. 打开浏览器访问：http://localhost:5173
2. 在输入框中输入提示词，例如：
   ```
   Write a story about a robot learning to love
   ```
3. 选择 AI 模型（推荐 GPT-3.5 Turbo 测试）
4. 点击 "Optimize" 按钮
5. 等待优化结果，查看并复制使用

## 验证安装 / Verify Installation

### 检查后端状态
```bash
curl http://localhost:8080/api/models
```

应该返回模型列表 JSON。

### 检查前端状态
打开浏览器访问 http://localhost:5173，应该看到应用界面。

## 常见启动问题 / Common Startup Issues

### 问题 1：端口被占用
```
Error: Port 8080 is already in use
```

**解决方法：**

修改后端端口：
```yaml
# prompt-optimize-backend/src/main/resources/application.yml
server:
  port: 8081  # 改为其他端口
```

修改前端代理：
```typescript
// prompt-optimize-frontend/vite.config.ts
proxy: {
  '/api': {
    target: 'http://localhost:8081'  # 改为对应端口
  }
}
```

### 问题 2：Maven 依赖下载慢
```
[INFO] Downloading from central: https://repo.maven.apache.org/...
```

**解决方法：**

配置阿里云镜像，创建 `~/.m2/settings.xml`：
```xml
<mirrors>
  <mirror>
    <id>aliyun</id>
    <mirrorOf>central</mirrorOf>
    <url>https://maven.aliyun.com/repository/public</url>
  </mirror>
</mirrors>
```

### 问题 3：前端 npm install 慢
```bash
# 使用淘宝镜像
npm config set registry https://registry.npmmirror.com
npm install
```

### 问题 4：API Key 无效
```
Error: OpenAI API key not configured
```

**解决方法：**

1. 检查环境变量是否正确设置
2. 确认 API Key 格式正确
3. 验证 API Key 是否有效且有余额

## 第一个示例 / First Example

### 示例 1：优化系统提示词

**输入：**
```
You are a helpful assistant.
```

**设置：**
- 模型：GPT-3.5 Turbo
- 模板：System Prompt Optimization

**预期输出：**
```
You are an intelligent and helpful AI assistant designed to provide accurate,
thoughtful, and friendly responses to user inquiries. Your role is to assist
users by answering questions, offering suggestions, and providing support
across a wide range of topics while maintaining a conversational and
professional tone.
```

### 示例 2：优化用户提示词

**输入：**
```
tell me a joke
```

**设置：**
- 模型：GPT-3.5 Turbo
- 模板：User Prompt Optimization

**预期输出：**
```
Could you please share a humorous joke that would be appropriate for a
general audience? I'm looking for something clever and entertaining.
```

### 示例 3：迭代优化

1. 第一次优化后，点击 "Iterate"
2. 观察版本号递增（version: 1 → 2）
3. 查看优化结果的进一步改进

## 下一步 / Next Steps

1. ✅ 尝试不同的优化模板
2. ✅ 测试流式输出效果
3. ✅ 查看历史记录功能
4. ✅ 尝试迭代优化
5. 📖 阅读完整文档：[README.md](./README.md)
6. 🧪 运行测试：查看 [TESTING.md](./TESTING.md)

## 获取帮助 / Get Help

- 📖 查看完整文档：[README.md](./README.md)
- 🧪 测试指南：[TESTING.md](./TESTING.md)
- 📋 项目总结：[PROJECT_SUMMARY.md](./PROJECT_SUMMARY.md)
- 🐛 报告问题：GitHub Issues

## 卸载和清理 / Uninstall and Cleanup

### 停止服务
```bash
# 关闭启动的命令行窗口
# 或按 Ctrl+C 停止服务
```

### 清理数据（可选）
```bash
# 删除构建产物
cd prompt-optimize-backend
mvn clean

cd ../prompt-optimize-frontend
rm -rf node_modules dist
```

---

**准备好了吗？运行 `start.bat` (Windows) 或 `./start.sh` (Linux/Mac) 开始使用！**

🚀 Happy Optimizing!
