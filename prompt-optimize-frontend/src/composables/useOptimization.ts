import { ref, reactive } from 'vue'
import { optimizationApi } from '@/api'
import type { OptimizationRequest } from '@/api'

/**
 * 格式化优化后的文本，确保换行和标题正确显示
 */
function formatOptimizedText(text: string): string {
  if (!text) return ''

  return text
    // 在 ##, ### 等标题前确保有换行（处理在同一行的情况）
    .replace(/([^\n])(#{1,6}\s)/g, '$1\n\n$2')
    // 处理连在一起的列表项：在 - 列表项前的单词后换行（如 "Author-xxx"）
    .replace(/(\w|[^\s-])(-)(?=\s*\w)/g, '$1\n\n-')
    // 在 - 列表项前确保有换行（除非是连续列表）
    .replace(/([^\n-])(-\s)/g, '$1\n$2')
    // 确保数字列表也有换行
    .replace(/([^\n])(\d+\.\s)/g, '$1\n$2')
    // 标题后如果是列表项，确保有换行
    .replace(/(#{1,6}\s[^\n]+)(-)/g, '$1\n\n$2')
    // 清理多余的空行（超过2个连续空行）
    .replace(/\n{3,}/g, '\n\n')
    // 去除首尾空白
    .trim()
}

export function useOptimization() {
  const isLoading = ref(false)
  const isStreaming = ref(false)
  const error = ref<string | null>(null)
  const result = reactive({
    optimizedPrompt: ''
  })

  /**
   * Optimize a prompt with streaming
   */
  async function optimizePromptStream(
    request: OptimizationRequest,
    onToken?: (token: string) => void
  ) {
    console.log('[useOptimization] Starting stream optimization')
    isStreaming.value = true
    error.value = null
    let streamedText = ''

    try {
      console.log('[useOptimization] Calling API...')
      await optimizationApi.optimizePromptStream(
        request,
        {
          onToken: (token) => {
            console.log('[useOptimization] Received token')
            streamedText += token
            result.optimizedPrompt = streamedText
            onToken?.(token)
          },
          onComplete: () => {
            console.log('[useOptimization] Stream complete, total length:', streamedText.length)
            // 格式化最终结果
            result.optimizedPrompt = formatOptimizedText(streamedText)
          },
          onError: (err) => {
            console.error('[useOptimization] Stream error:', err)
            error.value = err
          }
        }
      )

      console.log('[useOptimization] Optimization completed')
    } catch (err) {
      console.error('[useOptimization] Optimization error:', err)
      const message = err instanceof Error ? err.message : 'Unknown error'
      error.value = message
      throw err
    } finally {
      console.log('[useOptimization] Streaming finished, resetting isStreaming')
      isStreaming.value = false
    }
  }

  /**
   * Reset the optimization state
   */
  function reset() {
    result.optimizedPrompt = ''
    error.value = null
  }

  return {
    isLoading,
    isStreaming,
    error,
    result,
    optimizePromptStream,
    reset
  }
}
