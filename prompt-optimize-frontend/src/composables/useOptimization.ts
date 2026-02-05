import { ref, reactive } from 'vue'
import { optimizationApi } from '@/api'
import type { OptimizationRequest } from '@/api'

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
