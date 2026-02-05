# Prompt Expert / 提示词专家

<div align="center">

**Not that the model isn't strong enough, it's that you haven't used the right prompt.**

**不是模型不够强，而是你还没用对提示词。**

Prompt Expert helps you optimize prompts and make AI understand you better.

提示词专家帮助你优化提示词，让 AI 更懂你。

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-green.svg)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3.4-brightgreen.svg)](https://vuejs.org/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.3-blue.svg)](https://www.typescriptlang.org/)

</div>

---

## Table of Contents / 目录

- [Overview / 概述](#overview--概述)
- [Features / 特性](#features--特性)
- [Tech Stack / 技术栈](#tech-stack--技术栈)
- [Project Structure / 项目结构](#project-structure--项目结构)
- [Getting Started / 快速开始](#getting-started--快速开始)
  - [Prerequisites / 前置要求](#prerequisites--前置要求)
  - [Installation / 安装](#installation--安装)
  - [Configuration / 配置](#configuration--配置)
  - [Running the Project / 运行项目](#running-the-project--运行项目)
- [API Documentation / API文档](#api-documentation--api文档)
- [Development / 开发](#development--开发)
- [License / 许可证](#license--许可证)

---

## Overview / 概述

### English

Prompt Expert is a professional prompt optimization tool powered by AI. It helps users transform simple prompts into structured, high-quality prompts using advanced AI models. The application features a modern, responsive interface with real-time streaming responses and multi-language support.

### 中文

提示词专家是一款由 AI 驱动的专业提示词优化工具。它帮助用户使用先进的 AI 模型将简单的提示词转化为结构化、高质量的提示词。该应用拥有现代化的响应式界面，支持实时流式响应和多语言支持。

---

## Features / 特性

### English

- 🚀 **AI-Powered Optimization**: Leverages advanced AI models (Qwen3) for intelligent prompt optimization
- ⚡ **Real-time Streaming**: Watch your optimized prompts being generated in real-time
- 🎨 **Modern UI**: Beautiful, gradient-based glassmorphism design with smooth animations
- 🌍 **Multi-language Support**: Seamless switching between Chinese and English
- 📱 **Responsive Design**: Works perfectly on desktop, tablet, and mobile devices
- 📋 **One-Click Copy**: Easily copy optimized results to clipboard
- 🔒 **CORS Enabled**: Secure cross-origin resource sharing configuration

### 中文

- 🚀 **AI驱动优化**：利用先进AI模型（Qwen3）进行智能提示词优化
- ⚡ **实时流式输出**：实时查看优化后的提示词生成过程
- 🎨 **现代化界面**：美观的渐变玻璃态设计，流畅的动画效果
- 🌍 **多语言支持**：中文和英语无缝切换
- 📱 **响应式设计**：在桌面、平板和移动设备上完美运行
- 📋 **一键复制**：轻松复制优化结果到剪贴板
- 🔒 **CORS配置**：安全的跨域资源共享配置

---

## Tech Stack / 技术栈

### Backend / 后端

- **Java 17**: Modern Java with enhanced features
- **Spring Boot 3.2.0**: Enterprise-grade application framework
- **Spring AI 1.0.0-M4**: AI integration framework
- **WebFlux**: Reactive, non-blocking web framework
- **Lombok**: Reduce boilerplate code
- **Maven**: Dependency management and build tool

### Frontend / 前端

- **Vue 3.4**: Progressive JavaScript framework
- **TypeScript 5.3**: Type-safe JavaScript superset
- **Vite 5.0**: Lightning-fast build tool
- **Tailwind CSS 3.4**: Utility-first CSS framework
- **Vue Router 4.6**: Official router for Vue.js
- **Pinia 2.1**: State management library
- **Vue I18n 9.14**: Internationalization plugin
- **Markdown It 14.1**: Markdown parser
- **Axios 1.6**: HTTP client

### AI Model / AI模型

- **Qwen3-Max**: Alibaba's advanced large language model via Dashscope API

---

## Project Structure / 项目结构

```
PromptExpert/
├── prompt-expert-backend/          # Spring Boot backend
│   ├── src/main/java/com/promptexpert/
│   │   ├── PromptExpertApplication.java    # Main application entry
│   │   ├── config/                         # Configuration classes
│   │   │   └── QwenChatClientConfigs.java  # AI client config
│   │   ├── controller/                     # REST controllers
│   │   │   └── OptimizationController.java # Optimization API
│   │   ├── service/                        # Business logic
│   │   │   └── OptimizationService.java    # Optimization service
│   │   └── model/dto/                      # Data transfer objects
│   │       └── OptimizationRequest.java    # Request DTO
│   ├── src/main/resources/
│   │   └── application.yml                 # Application configuration
│   └── pom.xml                             # Maven dependencies
│
└── prompt-expert-frontend/         # Vue 3 frontend
    ├── src/
    │   ├── api/                            # API integration
    │   │   ├── optimization.ts             # Optimization API calls
    │   │   └── types.ts                    # TypeScript interfaces
    │   ├── components/                     # Vue components
    │   │   ├── AmbientBackground.vue       # Background effects
    │   │   └── MarkdownRenderer.vue        # Markdown display
    │   ├── composables/                    # Composable functions
    │   │   └── useOptimization.ts          # Optimization logic
    │   ├── locales/                        # i18n translations
    │   │   ├── en.ts                       # English translations
    │   │   └── zh.ts                       # Chinese translations
    │   ├── views/                          # Page components
    │   │   └── OptimizeView.vue            # Main optimization view
    │   ├── App.vue                         # Root component
    │   ├── main.ts                         # Application entry
    │   └── style.css                       # Global styles
    ├── index.html                          # HTML template
    ├── package.json                        # NPM dependencies
    └── vite.config.ts                      # Vite configuration
```

---

## Getting Started / 快速开始

### Prerequisites / 前置要求

#### English

- **Java 17+** installed and configured
- **Maven 3.6+** for backend build
- **Node.js 18+** and **npm/yarn** for frontend build

#### 中文

- 已安装并配置 **Java 17+**
- 后端构建需要 **Maven 3.6+**
- 前端构建需要 **Node.js 18+** 和 **npm/yarn**

### Installation / 安装

#### 1. Clone the Repository / 克隆仓库

```bash
git clone https://github.com/BigOrange-1124/PromptExpert.git
cd PromptExpert
```

#### 2. Backend Setup / 后端设置

```bash
cd prompt-expert-backend

# Configure your API key in src/main/resources/application.yml
# Edit the api-key field with your Qwen API key

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The backend will start on `http://localhost:8111`

后端将在 `http://localhost:8111` 启动

#### 3. Frontend Setup / 前端设置

```bash
cd prompt-expert-frontend

# Install dependencies
npm install

# Start development server
npm run dev
```

The frontend will start on `http://localhost:8081`

前端将在 `http://localhost:8081` 启动

### Configuration / 配置

#### Backend Configuration / 后端配置

Edit `src/main/resources/application.yml`:

编辑 `src/main/resources/application.yml`:

```yaml
spring:
  ai:
    openai:
      api-key: API_KEY  # Replace with your API key / 替换为你的API密钥
      base-url: API_URL
      chat:
        options:
          model: API_MODEL
          temperature: 0.7
```

#### Frontend Configuration / 前端配置

Create a `.env` file in the frontend root directory:

在前端根目录创建 `.env` 文件:

```bash
VITE_API_BASE_URL=http://localhost:8111/prompt-expert
```

### Running the Project / 运行项目

#### Start Backend / 启动后端

```bash
cd prompt-expert-backend
mvn spring-boot:run
```

#### Start Frontend / 启动前端

```bash
cd prompt-expert-frontend
npm run dev
```

#### Access the Application / 访问应用

Open your browser and navigate to:

在浏览器中打开：

```
http://localhost:8081
```

---

## Development / 开发

### Building for Production / 生产构建

#### Backend / 后端

```bash
cd prompt-expert-backend
mvn clean package
java -jar target/prompt-expert-backend-1.0.0.jar
```

#### Frontend / 前端

```bash
cd prompt-expert-frontend
npm run build
```

The built files will be in the `dist/` directory.

构建的文件将在 `dist/` 目录中。

### Code Style / 代码风格

- **Backend**: Follow Spring Boot conventions and Google Java Style Guide
- **Frontend**: Follow Vue 3 Composition API best practices and TypeScript strict mode

---

## Acknowledgments / 致谢

### English

- [Spring AI](https://spring.io/projects/spring-ai) for the amazing AI integration framework
- [Vue.js](https://vuejs.org/) for the elegant frontend framework
- [Tailwind CSS](https://tailwindcss.com/) for the utility-first CSS framework

### 中文

- [Spring AI](https://spring.io/projects/spring-ai) 提供的出色 AI 集成框架
- [Vue.js](https://vuejs.org/) 提供的优雅前端框架
- [Tailwind CSS](https://tailwindcss.com/) 提供的实用优先 CSS 框架

---

<div align="center">

[⬆ Back to Top / 回到顶部](#prompt-expert--提示词专家)

</div>
