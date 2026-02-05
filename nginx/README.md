# Nginx 配置文件说明 / Nginx Configuration Guide

本目录包含 Prompt Expert 项目的 Nginx 配置文件和部署脚本。

This directory contains Nginx configuration files and deployment scripts for the Prompt Expert project.

---

## 📁 文件说明 / Files Description

### Linux/Mac 配置

- **`prompt-expert.conf`** - 完整的生产环境 Nginx 配置
  - HTTPS 支持
  - 静态文件服务
  - API 代理
  - SSE (Server-Sent Events) 支持
  - 缓存策略
  - 安全头配置

### Windows 配置

- **`prompt-expert-windows.conf`** - Windows 版本的 Nginx 配置
  - 适用于本地开发测试
  - 简化配置，移除 HTTPS
  - 相对路径支持

### 部署脚本

- **`deploy-windows.bat`** - Windows 自动化部署工具
  - 一键部署前端文件和配置
  - 自动启动/停止/重启 Nginx
  - 查看日志和状态

---

## 🚀 快速开始 / Quick Start

### Windows 部署（推荐用于开发测试）

#### 1. 安装 Nginx

1. 下载 Nginx for Windows: http://nginx.org/en/download.html
2. 解压到 `C:\nginx`（或其他目录）
3. 确保目录结构如下：

```
C:\nginx\
├── conf\
├── html\
├── logs\
└── nginx.exe
```

#### 2. 运行部署脚本

双击运行 `deploy-windows.bat`，然后按照提示操作：

```
1. 部署 Deploy         - 复制前端文件和配置
2. 启动 Nginx Start     - 启动 Nginx 服务
3. 停止 Nginx Stop      - 停止 Nginx 服务
4. 重启 Nginx Restart   - 重启 Nginx 服务
5. 查看状态 Status      - 查看 Nginx 运行状态
6. 测试配置 Test        - 测试配置文件是否正确
7. 查看日志 Logs        - 查看访问和错误日志
8. 退出 Exit           - 退出脚本
```

#### 3. 访问应用

打开浏览器访问: `http://localhost:8081`

---

### Linux/Mac 部署（推荐用于生产环境）

详细的部署步骤请参考项目根目录的 **[DEPLOYMENT.md](../DEPLOYMENT.md)** 文件。

#### 快速命令

```bash
# 1. 复制配置文件
sudo cp nginx/prompt-expert.conf /etc/nginx/sites-available/

# 2. 创建软链接
sudo ln -s /etc/nginx/sites-available/prompt-expert.conf /etc/nginx/sites-enabled/

# 3. 部署前端文件
sudo mkdir -p /var/www/prompt-expert
sudo cp -r prompt-expert-frontend/dist/* /var/www/prompt-expert/

# 4. 测试配置
sudo nginx -t

# 5. 重启 Nginx
sudo systemctl restart nginx
```

---

## ⚙️ 配置要点 / Key Configuration Points

### SSE (Server-Sent Events) 配置

后端使用流式响应，Nginx 必须正确配置：

```nginx
location /prompt-expert/ {
    proxy_pass http://prompt_expert_backend;

    # 必需配置
    proxy_set_header Connection '';
    proxy_http_version 1.1;
    chunked_transfer_encoding off;
    proxy_buffering off;
    proxy_cache off;
    proxy_read_timeout 3600s;
    proxy_send_timeout 3600s;
}
```

### Vue Router History 模式

支持前端路由刷新：

```nginx
location / {
    root /var/www/prompt-expert/dist;
    try_files $uri $uri/ /index.html;
}
```

### 静态资源缓存

优化加载性能：

```nginx
# JS/CSS/图片等长期缓存
location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2)$ {
    expires 1y;
    add_header Cache-Control "public, immutable";
}

# HTML 文件不缓存
location ~* \.html$ {
    expires -1;
    add_header Cache-Control "no-cache";
}
```

---

## 🔧 常见问题 / Troubleshooting

### 1. 端口冲突

如果 8081 端口被占用，修改配置文件中的监听端口：

```nginx
server {
    listen       8081;  # 改为其他端口
    server_name  localhost;
}
```

### 2. SSE 流式输出中断

确保以下配置正确：

```nginx
proxy_buffering off;
proxy_cache off;
```

### 3. 后端连接失败 (502 Bad Gateway)

检查：
- 后端服务是否启动：`curl http://localhost:8080/prompt-expert/optimize/`
- 后端端口是否正确
- 防火墙是否允许连接

### 4. 静态文件 404

检查：
- 前端是否已构建：`cd prompt-expert-frontend && npm run build`
- 文件路径是否正确
- Nginx 用户是否有读取权限

---

## 📝 配置对比 / Configuration Comparison

| 特性 / Feature | Windows 配置 | Linux 配置 |
|---|---|---|
| 使用场景 / Use Case | 开发测试 | 生产环境 |
| HTTPS | ❌ | ✅ |
| SSL 证书 | ❌ | ✅ |
| 安全头 | ❌ | ✅ |
| Gzip 压缩 | ✅ | ✅ |
| 缓存策略 | ✅ | ✅ |
| SSE 支持 | ✅ | ✅ |
| 日志格式 | 标准 | 标准 |

---

## 📚 更多资源 / More Resources

- [Nginx 官方文档](http://nginx.org/en/docs/)
- [Nginx 中文文档](http://www.nginx.cn/doc/)
- [项目部署完整指南](../DEPLOYMENT.md)
- [项目主文档](../README.md)

---

## 🆘 获取帮助 / Getting Help

如果遇到问题：

1. 查看日志文件
   - Windows: `C:\nginx\logs\`
   - Linux: `/var/log/nginx/`

2. 检查配置语法
   ```bash
   nginx -t
   ```

3. 查看进程状态
   ```bash
   # Windows
   tasklist | findstr nginx

   # Linux
   ps aux | grep nginx
   ```

4. 查看完整文档：[DEPLOYMENT.md](../DEPLOYMENT.md)

---

<div align="center">

**Made with ❤️ by Prompt Expert Team**

**提示词专家团队倾情打造**

</div>
