# Prompt Optimizer - Frontend

Vue 3 frontend for the Prompt Optimizer service.

## Prerequisites

- Node.js 18+
- npm or pnpm

## Installation

```bash
npm install
```

## Development

```bash
npm run dev
```

The application will be available at `http://localhost:5173`

## Build

```bash
npm run build
```

## Environment Variables

Create `.env.development` for local development:

```
VITE_API_BASE_URL=http://localhost:8080/prompt
```

Create `.env.production` for production:

```
VITE_API_BASE_URL=https://api.yourdomain.com/prompt
```

## Features

- Prompt optimization with multiple AI models
- Streaming responses
- Iterative optimization
- Version history tracking
- Template selection
- Dark mode support
