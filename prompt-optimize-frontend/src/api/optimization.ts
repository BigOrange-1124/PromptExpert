import axios from 'axios'
import type { OptimizationRequest, StreamHandlers } from './types'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/prompt'

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  },
  timeout: 120000 // 2 minutes
})

/**
 * Optimization API Service
 */
export const optimizationApi = {
  /**
   * Optimize a prompt with streaming (SSE)
   * 后端返回 Flux<String>，Spring AI 会将其转换为 SSE 格式
   */
  async optimizePromptStream(
    request: OptimizationRequest,
    handlers: StreamHandlers
  ): Promise<void> {
    const url = `${API_BASE_URL}/optimize/prompt/stream`

    try {
      const response = await fetch(url, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(request)
      })

      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`)
      }

      const reader = response.body?.getReader()
      const decoder = new TextDecoder()

      if (!reader) {
        throw new Error('No response body')
      }

      let buffer = ''

      while (true) {
        const { done, value } = await reader.read()

        if (done) break

        // 解码数据块
        const chunk = decoder.decode(value, { stream: true })

        // 处理 SSE 格式: data:token\n
        const lines = chunk.split('\n')

        for (const line of lines) {
          if (line.startsWith('data:')) {
            const data = line.slice(5).trim()

            // 跳过空行和 [DONE]
            if (!data || data === '[DONE]') {
              continue
            }

            // 发送 token
            handlers.onToken?.(data)
          } else if (line.trim() && !line.startsWith('data:')) {
            // 非 data: 开头的行，可能是纯文本流
            handlers.onToken?.(line)
          }
        }
      }

      handlers.onComplete?.('')
    } catch (error) {
      console.error('Streaming optimization error:', error)
      handlers.onError?.(error instanceof Error ? error.message : 'Unknown error')
      throw error
    }
  }
}
