# Nginx 部署指南 / Nginx Deployment Guide

[中文](#中文) | [English](#english)

---

## 中文

### 目录
1. [环境要求](#环境要求)
2. [部署架构](#部署架构)
3. [部署步骤](#部署步骤)
4. [Nginx 配置说明](#nginx-配置说明)
5. [常见问题](#常见问题)

---

### 环境要求

- **Nginx**: 1.18+ (推荐使用最新稳定版)
- **Java**: 17+
- **Node.js**: 18+ (仅构建时需要)
- **操作系统**: Linux (Ubuntu 20.04+, CentOS 7+) 或 Windows Server

---

### 部署架构

```
                    ┌─────────────┐
                    │   Nginx     │
                    │  (80/443)   │
                    └──────┬──────┘
                           │
              ┌────────────┴────────────┐
              │                         │
         ┌────▼────┐              ┌────▼──────────┐
         │  前端   │              │   后端 API     │
         │ 静态文件 │              │  (localhost:  │
         │   dist/ │              │   8080)       │
         └─────────┘              └───────────────┘
```

---

### 部署步骤

#### 1. 构建前端

```bash
cd prompt-expert-frontend
npm install
npm run build
```

构建完成后，`dist` 目录包含所有静态文件。

#### 2. 构建后端

```bash
cd prompt-expert-backend
mvn clean package -DskipTests
```

构建完成后，JAR 文件在 `target/prompt-expert-backend-1.0.0.jar`

#### 3. 安装 Nginx

**Ubuntu/Debian:**
```bash
sudo apt update
sudo apt install nginx
```

**CentOS/RHEL:**
```bash
sudo yum install nginx
```

**Windows:**
从 [nginx.org](http://nginx.org/en/download.html) 下载并解压

#### 4. 部署静态文件

```bash
# 创建部署目录
sudo mkdir -p /var/www/prompt-expert

# 复制前端构建文件
sudo cp -r prompt-expert-frontend/dist/* /var/www/prompt-expert/

# 设置权限
sudo chown -R www-data:www-data /var/www/prompt-expert  # Ubuntu/Debian
# sudo chown -R nginx:nginx /var/www/prompt-expert       # CentOS/RHEL
```

#### 5. 部署 Nginx 配置

```bash
# 复制配置文件
sudo cp nginx/prompt-expert.conf /etc/nginx/sites-available/

# 创建软链接启用站点
sudo ln -s /etc/nginx/sites-available/prompt-expert.conf /etc/nginx/sites-enabled/

# 测试配置
sudo nginx -t

# 重启 Nginx
sudo systemctl restart nginx
```

#### 6. 启动后端服务

```bash
# 使用启动脚本
cd prompt-expert-backend
chmod +x start-backend.sh
./start-backend.sh

# 或使用 systemd 服务（推荐，见下文）
```

---

### Nginx 配置说明

#### 关键配置项

**1. SSE (Server-Sent Events) 配置**

后端使用流式响应，需要特殊配置：

```nginx
location /prompt-expert/ {
    proxy_pass http://prompt_expert_backend;

    # SSE 必需配置
    proxy_set_header Connection '';
    proxy_http_version 1.1;
    chunked_transfer_encoding off;
    proxy_buffering off;
    proxy_cache off;

    # 长连接超时
    proxy_read_timeout 3600s;
    proxy_send_timeout 3600s;
}
```

**2. 静态文件缓存**

```nginx
# 静态资源长期缓存
location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
    expires 1y;
    add_header Cache-Control "public, immutable";
}

# HTML 文件不缓存
location ~* \.html$ {
    expires -1;
    add_header Cache-Control "no-cache, no-store, must-revalidate";
}
```

**3. Vue Router History 模式**

```nginx
location / {
    root /var/www/prompt-expert/dist;
    try_files $uri $uri/ /index.html;  # 重要：所有路由返回 index.html
}
```

**4. HTTPS 配置（生产环境）**

```nginx
listen 443 ssl http2;
ssl_certificate /path/to/certificate.crt;
ssl_certificate_key /path/to/private.key;
ssl_protocols TLSv1.2 TLSv1.3;
```

#### 环境变量配置

**生产环境（推荐使用外部配置文件）**

创建 `/etc/prompt-expert/application-prod.yml`:

```yaml
spring:
  ai:
    openai:
      api-key: ${AI_API_KEY}
      base-url: ${AI_BASE_URL}
      chat:
        options:
          model: ${AI_MODEL}

server:
  port: 8080
```

启动命令：
```bash
export AI_API_KEY="your-api-key"
export AI_BASE_URL="https://dashscope.aliyuncs.com/compatible-mode"
export AI_MODEL="qwen3-max-2026-01-23"

java -jar \
  --spring.profiles.active=prod \
  --spring.config.location=/etc/prompt-expert/ \
  prompt-expert-backend-1.0.0.jar
```

---

### 创建 systemd 服务（推荐）

创建服务文件 `/etc/systemd/system/prompt-expert.service`:

```ini
[Unit]
Description=Prompt Expert Backend Service
After=network.target

[Service]
Type=simple
User=www-data
WorkingDirectory=/opt/prompt-expert
Environment="AI_API_KEY=your-api-key"
Environment="AI_BASE_URL=https://dashscope.aliyuncs.com/compatible-mode"
Environment="AI_MODEL=qwen3-max-2026-01-23"
ExecStart=/usr/bin/java -jar /opt/prompt-expert/prompt-expert-backend-1.0.0.jar
Restart=on-failure
RestartSec=10
StandardOutput=journal
StandardError=journal
SyslogIdentifier=prompt-expert

[Install]
WantedBy=multi-user.target
```

管理服务：
```bash
# 重载 systemd
sudo systemctl daemon-reload

# 启动服务
sudo systemctl start prompt-expert

# 设置开机自启
sudo systemctl enable prompt-expert

# 查看状态
sudo systemctl status prompt-expert

# 查看日志
sudo journalctl -u prompt-expert -f

# 重启服务
sudo systemctl restart prompt-expert
```

---

### 常见问题

#### 1. SSE 流式响应中断

**症状**：流式输出中途停止

**解决方案**：
```nginx
# 确保关闭缓冲和缓存
proxy_buffering off;
proxy_cache off;

# 增加超时时间
proxy_read_timeout 3600s;
```

#### 2. 502 Bad Gateway

**原因**：后端服务未启动或端口错误

**检查**：
```bash
# 检查后端是否运行
curl http://localhost:8080/prompt-expert/optimize/

# 查看后端日志
tail -f prompt.log

# 检查端口
netstat -tlnp | grep 8080
```

#### 3. CORS 错误

**解决方案**：在 Nginx 中添加 CORS 头
```nginx
add_header Access-Control-Allow-Origin * always;
add_header Access-Control-Allow-Methods "GET, POST, OPTIONS" always;
add_header Access-Control-Allow-Headers "Origin, X-Requested-With, Content-Type, Accept, Authorization" always;
```

或在后端 `@CrossOrigin` 注解中允许特定域名。

#### 4. 静态文件 404

**检查**：
```bash
# 确认文件存在
ls -la /var/www/prompt-expert/dist/

# 检查权限
ls -l /var/www/prompt-expert/

# 检查 Nginx 用户
ps aux | grep nginx
```

#### 5. 前端路由刷新 404

**解决方案**：确保配置了 `try_files`
```nginx
location / {
    try_files $uri $uri/ /index.html;
}
```

---

---

## English

### Table of Contents
1. [Prerequisites](#prerequisites)
2. [Deployment Architecture](#deployment-architecture)
3. [Deployment Steps](#deployment-steps)
4. [Nginx Configuration](#nginx-configuration)
5. [Troubleshooting](#troubleshooting)

---

### Prerequisites

- **Nginx**: 1.18+ (latest stable recommended)
- **Java**: 17+
- **Node.js**: 18+ (build time only)
- **OS**: Linux (Ubuntu 20.04+, CentOS 7+) or Windows Server

---

### Deployment Architecture

```
                    ┌─────────────┐
                    │   Nginx     │
                    │  (80/443)   │
                    └──────┬──────┘
                           │
              ┌────────────┴────────────┐
              │                         │
         ┌────▼────┐              ┌────▼──────────┐
         │ Frontend│              │  Backend API   │
         │  static │              │  (localhost:   │
         │  files  │              │   8080)        │
         └─────────┘              └───────────────┘
```

---

### Deployment Steps

#### 1. Build Frontend

```bash
cd prompt-expert-frontend
npm install
npm run build
```

The `dist` directory will contain all static files.

#### 2. Build Backend

```bash
cd prompt-expert-backend
mvn clean package -DskipTests
```

JAR file: `target/prompt-expert-backend-1.0.0.jar`

#### 3. Install Nginx

**Ubuntu/Debian:**
```bash
sudo apt update
sudo apt install nginx
```

**CentOS/RHEL:**
```bash
sudo yum install nginx
```

**Windows:**
Download from [nginx.org](http://nginx.org/en/download.html)

#### 4. Deploy Static Files

```bash
# Create deployment directory
sudo mkdir -p /var/www/prompt-expert

# Copy frontend build files
sudo cp -r prompt-expert-frontend/dist/* /var/www/prompt-expert/

# Set permissions
sudo chown -R www-data:www-data /var/www/prompt-expert  # Ubuntu/Debian
# sudo chown -R nginx:nginx /var/www/prompt-expert       # CentOS/RHEL
```

#### 5. Deploy Nginx Configuration

```bash
# Copy configuration
sudo cp nginx/prompt-expert.conf /etc/nginx/sites-available/

# Create symlink to enable site
sudo ln -s /etc/nginx/sites-available/prompt-expert.conf /etc/nginx/sites-enabled/

# Test configuration
sudo nginx -t

# Restart Nginx
sudo systemctl restart nginx
```

#### 6. Start Backend Service

```bash
# Using startup script
cd prompt-expert-backend
chmod +x start-backend.sh
./start-backend.sh

# Or use systemd service (recommended, see below)
```

---

### Nginx Configuration

#### Key Configuration Options

**1. SSE (Server-Sent Events) Configuration**

Backend uses streaming responses, requires special config:

```nginx
location /prompt-expert/ {
    proxy_pass http://prompt_expert_backend;

    # Required for SSE
    proxy_set_header Connection '';
    proxy_http_version 1.1;
    chunked_transfer_encoding off;
    proxy_buffering off;
    proxy_cache off;

    # Long timeout
    proxy_read_timeout 3600s;
    proxy_send_timeout 3600s;
}
```

**2. Static File Caching**

```nginx
# Long-term cache for assets
location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
    expires 1y;
    add_header Cache-Control "public, immutable";
}

# No cache for HTML
location ~* \.html$ {
    expires -1;
    add_header Cache-Control "no-cache, no-store, must-revalidate";
}
```

**3. Vue Router History Mode**

```nginx
location / {
    root /var/www/prompt-expert/dist;
    try_files $uri $uri/ /index.html;  # Important: all routes return index.html
}
```

**4. HTTPS Configuration (Production)**

```nginx
listen 443 ssl http2;
ssl_certificate /path/to/certificate.crt;
ssl_certificate_key /path/to/private.key;
ssl_protocols TLSv1.2 TLSv1.3;
```

---

### Create systemd Service (Recommended)

Create service file `/etc/systemd/system/prompt-expert.service`:

```ini
[Unit]
Description=Prompt Expert Backend Service
After=network.target

[Service]
Type=simple
User=www-data
WorkingDirectory=/opt/prompt-expert
Environment="AI_API_KEY=your-api-key"
Environment="AI_BASE_URL=https://dashscope.aliyuncs.com/compatible-mode"
Environment="AI_MODEL=qwen3-max-2026-01-23"
ExecStart=/usr/bin/java -jar /opt/prompt-expert/prompt-expert-backend-1.0.0.jar
Restart=on-failure
RestartSec=10
StandardOutput=journal
StandardError=journal
SyslogIdentifier=prompt-expert

[Install]
WantedBy=multi-user.target
```

Manage service:
```bash
# Reload systemd
sudo systemctl daemon-reload

# Start service
sudo systemctl start prompt-expert

# Enable on boot
sudo systemctl enable prompt-expert

# Check status
sudo systemctl status prompt-expert

# View logs
sudo journalctl -u prompt-expert -f

# Restart service
sudo systemctl restart prompt-expert
```

---

### Troubleshooting

#### 1. SSE Streaming Interrupted

**Symptom**: Streaming stops mid-way

**Solution**:
```nginx
# Ensure buffering and caching are disabled
proxy_buffering off;
proxy_cache off;

# Increase timeout
proxy_read_timeout 3600s;
```

#### 2. 502 Bad Gateway

**Cause**: Backend not running or wrong port

**Check**:
```bash
# Check if backend is running
curl http://localhost:8080/prompt-expert/optimize/

# View backend logs
tail -f prompt.log

# Check port
netstat -tlnp | grep 8080
```

#### 3. CORS Errors

**Solution**: Add CORS headers in Nginx
```nginx
add_header Access-Control-Allow-Origin * always;
add_header Access-Control-Allow-Methods "GET, POST, OPTIONS" always;
add_header Access-Control-Allow-Headers "Origin, X-Requested-With, Content-Type, Accept, Authorization" always;
```

Or allow specific domain in backend `@CrossOrigin` annotation.

#### 4. Static Files 404

**Check**:
```bash
# Verify files exist
ls -la /var/www/prompt-expert/dist/

# Check permissions
ls -l /var/www/prompt-expert/

# Check Nginx user
ps aux | grep nginx
```

#### 5. Frontend Route Refresh 404

**Solution**: Ensure `try_files` is configured
```nginx
location / {
    try_files $uri $uri/ /index.html;
}
```

---

## Quick Reference / 快速参考

### Useful Commands

```bash
# Test Nginx configuration
sudo nginx -t

# Reload Nginx
sudo systemctl reload nginx

# View Nginx logs
sudo tail -f /var/log/nginx/prompt-expert-error.log

# Check backend service
sudo systemctl status prompt-expert

# Restart backend
sudo systemctl restart prompt-expert

# View all services
sudo systemctl list-units --type=service
```

### File Locations

- **Nginx config**: `/etc/nginx/sites-available/prompt-expert.conf`
- **Frontend files**: `/var/www/prompt-expert/`
- **Backend JAR**: `/opt/prompt-expert/prompt-expert-backend-1.0.0.jar`
- **Nginx logs**: `/var/log/nginx/`
- **Service logs**: `journalctl -u prompt-expert`

---

<div align="center">

**Made with ❤️ by Prompt Expert Team**

**提示词专家团队倾情打造**

</div>
