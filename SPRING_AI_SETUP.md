# Spring AI 集成说明

## 📋 概述

项目已成功集成 **Spring AI**，使用 `ChatClient` API 调用智谱 AI (GLM) 模型。

## 🔄 主要变更

### 后端 (Java Spring Boot)

#### 1. **AILlmService.java** - 使用 Spring AI ChatClient

```java
// 非流式调用
ChatClient chatClient = ChatClient.builder(chatModel).build();
String response = chatClient.prompt()
    .user(prompt)
    .call()
    .content();

// 流式调用
chatClient.prompt()
    .user(prompt)
    .stream()
    .content()
    .subscribe(
        token -> onToken.accept(token),
        error -> {},
        () -> onComplete.accept(fullResponse.toString())
    );
```

#### 2. **application.yml** - Spring AI 配置

```yaml
spring:
  ai:
    openai:
      api-key: ${ZHIPU_API_KEY:your-api-key-here}
      base-url: https://open.bigmodel.cn/api/paas/v4
      chat:
        options:
          model: glm-4-flash
          temperature: 0.7
```

#### 3. **pom.xml** - 添加 Spring AI 依赖

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-openai-spring-boot-starter</artifactId>
</dependency>
```

#### 4. **移除的内容**
- ❌ 迭代功能 (`iteratePrompt` 方法)
- ❌ OkHttp 依赖
- ❌ 手动 API 调用代码
- ❌ `getApiKeyForModel` 方法

### 前端 (Vue 3)

#### 1. **MarkdownRenderer.vue** - 新建组件

使用 `markdown-it` 渲染 AI 输出，支持：
- 标题 (h1-h6)
- 粗体、斜体
- 代码块
- 列表、引用
- 表格、链接

#### 2. **移除的内容**
- ❌ 迭代按钮和相关逻辑
- ❌ `iteratePrompt` API 调用
- ❌ `FIXED_TEMPLATES` 和 `FIXED_MODELS` 常量

## 🚀 启动方式

### 方式一：使用启动脚本（推荐）

1. **编辑 `start-with-zhipu-key.bat`**
   ```bat
   set ZHIPU_API_KEY=你的智谱AI密钥
   ```

2. **运行启动脚本**
   ```bash
   cd prompt-optimize-backend
   start-with-zhipu-key.bat
   ```

### 方式二：设置环境变量

**Windows:**
```cmd
set ZHIPU_API_KEY=你的密钥
mvn spring-boot:run
```

**Linux/Mac:**
```bash
export ZHIPU_API_KEY=你的密钥
mvn spring-boot:run
```

### 方式三：直接修改 application.yml

```yaml
spring:
  ai:
    openai:
      api-key: 你的实际密钥
```

## 📦 依赖说明

### 后端依赖
- `spring-ai-openai-spring-boot-starter` - Spring AI 核心库
- Spring Boot 3.2.0
- Java 17

### 前端依赖
- `markdown-it` - Markdown 渲染
- Vue 3 + TypeScript
- Tailwind CSS

## ✅ 验证

### 前端编译
```bash
cd prompt-optimize-frontend
npm install
npm run build
```

### 后端编译
```bash
cd prompt-optimize-backend
mvn clean compile
```

## 🎯 API 端点

| 端点 | 方法 | 描述 |
|------|------|------|
| `/prompt/optimize/models` | GET | 获取可用模型列表 |
| `/prompt/optimize/prompt` | POST | 优化提示词（非流式）|
| `/prompt/optimize/prompt/stream` | POST | 优化提示词（流式）|

## 📝 配置模型

编辑 `fixed-models.json`：

```json
{
  "models": [
    {
      "id": "GLM-4.7",
      "name": "GLM-4.7 Flash",
      "modelKey": "glm-4.7-flash",
      "providerId": "zhipu"
    }
  ]
}
```

## 🔧 故障排除

### 1. 编译错误
- 确保使用 Java 17
- 确保 Maven 3.6+
- 检查网络连接（需要下载 Spring AI 依赖）

### 2. API 调用失败
- 检查 `ZHIPU_API_KEY` 是否正确设置
- 确认智谱 AI API 可用
- 查看日志：`logging.level.org.springframework.ai=DEBUG`

### 3. 前端显示问题
- Markdown 渲染需要 `markdown-it` 库
- 检查浏览器控制台错误

## 📚 参考资料

- [Spring AI 官方文档](https://docs.spring.io/spring-ai/reference/)
- [智谱 AI API 文档](https://open.bigmodel.cn/dev/api)
- [markdown-it 文档](https://github.com/markdown-it/markdown-it)
