import axios from 'axios'
import type { OptimizationRequest, OptimizationResponse, StreamHandlers } from './types'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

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
   * Optimize a prompt (non-streaming)
   */
  async optimizePrompt(request: OptimizationRequest): Promise<OptimizationResponse> {
    try {
      const response = await apiClient.post<OptimizationResponse>('/optimize/prompt', request)
      return response.data
    } catch (error) {
      console.error('Optimization error:', error)
      throw error
    }
  },

  /**
   * Optimize a prompt with streaming (SSE)
   */
  async optimizePromptStream(
    request: OptimizationRequest,
    handlers: StreamHandlers
  ): Promise<OptimizationResponse> {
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
      let fullResponse = ''

      if (!reader) {
        throw new Error('No response body')
      }

      const buffer: string[] = []

      while (true) {
        const { done, value } = await reader.read()

        if (done) break

        const chunk = decoder.decode(value, { stream: true })
        const lines = chunk.split('\n')

        for (const line of lines) {
          if (line.startsWith('data:')) {
            const data = line.slice(5).trim()

            if (data === '[DONE]') {
              if (handlers.onComplete && fullResponse) {
                handlers.onComplete(fullResponse)
              }
              break
            }

            try {
              // Check if this is metadata event
              if (line.includes('event: metadata')) {
                const metadata = JSON.parse(data)
                return metadata as OptimizationResponse
              }

              // Check if this is error event
              if (line.includes('event: error')) {
                if (handlers.onError) {
                  handlers.onError(data)
                }
                break
              }

              // Regular text content
              if (data) {
                fullResponse += data
                buffer.push(data)
                handlers.onToken?.(data)
              }
            } catch (e) {
              // Not valid JSON, treat as text
              fullResponse += data
              buffer.push(data)
              handlers.onToken?.(data)
            }
          }
        }
      }

      // Return after stream completes
      // The metadata event should have already returned the response
      return {
        optimizedPrompt: fullResponse,
        recordId: '',
        version: 1,
        chainId: '',
        modelKey: request.modelKey,
        success: true
      }
    } catch (error) {
      console.error('Streaming optimization error:', error)
      handlers.onError?.(error instanceof Error ? error.message : 'Unknown error')
      throw error
    }
  },

  /**
   * Iterate on an existing optimization
   */
  async iteratePrompt(request: OptimizationRequest): Promise<OptimizationResponse> {
    try {
      const response = await apiClient.post<OptimizationResponse>('/optimize/iterate', request)
      return response.data
    } catch (error) {
      console.error('Iteration error:', error)
      throw error
    }
  }
}
