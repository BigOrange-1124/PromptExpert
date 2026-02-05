/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_API_BASE_URL: string
  // 可以在这里添加更多的环境变量类型定义
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
