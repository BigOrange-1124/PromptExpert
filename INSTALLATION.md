# 后端服务启动指南

## 快速检查

### 方法 1：使用 winget 快速安装（推荐）

**以管理员身份打开 PowerShell**，复制粘贴以下命令：

```powershell
# 安装 Java 17
winget install EclipseAdoptium.Temurin.17.JDK

# 安装 Maven
winget install Apache.Maven

# 刷新环境变量
refreshenv

# 或手动刷新
$env:Path = [System.Environment]::GetEnvironmentVariable("Path","Machine") + ";" + [System.Environment]::GetEnvironmentVariable("Path","User")
```

**关闭并重新打开终端**，然后验证：

```bash
java -version
mvn -version
```

### 方法 2：手动安装

#### 安装 Java 17

1. 访问：https://adoptium.net/zh-CN/temurin/releases/?version=17
2. 选择：
   - Version: 17.x.x (LTS)
   - Operating System: Windows
   - Architecture: x64 (64-bit)
   - Package Type: MSI (.msi installer)
3. 下载并双击安装包
4. 安装完成后，打开新的命令提示符验证：
   ```bash
   java -version
   ```

#### 安装 Maven

1. 访问：https://maven.apache.org/download.cgi
2. 下载 `apache-maven-3.9.x-bin.zip`
3. 解压到 `C:\Program Files\Maven`
4. 添加环境变量：
   - 右键"此电脑" → 属性 → 高级系统设置 → 环境变量
   - 新建系统变量：
     - 变量名：`MAVEN_HOME`
     - 变量值：`C:\Program Files\Maven\apache-maven-3.9.x`
   - 编辑 Path 变量，添加：
     - `%MAVEN_HOME%\bin`
5. 打开新的命令提示符验证：
   ```bash
   mvn -version
   ```

## 启动后端服务

### 步骤 1：配置 API Key（可选但推荐）

**方式 A：环境变量（推荐）**

在命令提示符中：
```bash
# Windows CMD
set OPENAI_API_KEY=sk-your-key-here

# Windows PowerShell
$env:OPENAI_API_KEY="sk-your-key-here"
```

**方式 B：修改配置文件**

编辑：`prompt-optimize-backend\src\main\resources\application.yml`

找到并修改：
```yaml
ai:
  openai:
    api-key: "sk-你的实际API密钥"
```

### 步骤 2：启动服务

**方式 A：使用启动脚本**
```bash
start-backend.bat
```

**方式 B：手动启动**
```bash
cd prompt-optimize-backend
mvn spring-boot:run
```

### 步骤 3：验证后端

等待看到以下输出：
```
Started PromptOptimizerApplication in X.XXX seconds
```

然后测试：
```bash
curl http://localhost:8080/api/models
```

或在浏览器访问：
```
http://localhost:8080/api/models
```

应该返回 JSON 格式的模型列表。

## 完整启动流程（一键启动）

### 1. 打开两个终端窗口

**终端 1 - 前端（已启动）:**
```bash
cd prompt-optimize-frontend
npm run dev
```

**终端 2 - 后端:**
```bash
cd prompt-optimize-backend
mvn spring-boot:run
```

### 2. 访问应用

打开浏览器访问：http://localhost:5173

## 常见问题

### Q1: Java 版本不兼容
```
Error: Java version is too low
```

**解决：** 确保安装 Java 17 或更高版本：
```bash
java -version  # 应显示 17.x.x 或更高
```

### Q2: Maven 依赖下载慢
```
[INFO] Downloading from central...
```

**解决：** 配置阿里云镜像

创建文件：`C:\Users\你的用户名\.m2\settings.xml`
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

### Q3: 端口 8080 被占用
```
Port 8080 is already in use
```

**解决：** 查找并关闭占用端口的程序
```bash
netstat -ano | findstr :8080
taskkill /PID <进程ID> /F
```

或修改端口：
编辑 `application.yml`：
```yaml
server:
  port: 8081  # 改为其他端口
```

### Q4: API Key 无效
```
Error: OpenAI API key not configured
```

**解决：**
1. 确认 API Key 已正确设置
2. 检查环境变量是否生效：
   ```bash
   echo %OPENAI_API_KEY%
   ```
3. 重新启动后端服务

## 无 Java/Maven 环境的替代方案

### 方案：使用简化版前端（直接调用 AI API）

如果不想安装 Java/Maven，我可以帮您创建一个简化版前端，直接调用 OpenAI API，不依赖后端。

需要吗？请告诉我！

## Docker 方式（需要 Docker Desktop）

如果已安装 Docker Desktop：

```bash
cd D:\WorkSpace\promptOptimize
docker-compose up
```

## 下一步

1. ✅ 前端已运行在 http://localhost:5173
2. ⏳ 安装 Java 和 Maven（见上方）
3. ⏳ 启动后端服务
4. 🔑 配置 API Key
5. 🎉 开始使用！

需要帮助安装 Java/Maven 或创建替代方案吗？
