import { ref, reactive } from 'vue'
import { optimizationApi } from '@/api'
import type { OptimizationRequest, OptimizationResponse } from '@/api'

export function useOptimization() {
  const isLoading = ref(false)
  const isStreaming = ref(false)
  const error = ref<string | null>(null)
  const result = reactive<OptimizationResponse>({
    optimizedPrompt: '',
    recordId: '',
    version: 1,
    chainId: '',
    modelKey: '',
    success: false
  })

  /**
   * Optimize a prompt (non-streaming)
   */
  async function optimizePrompt(request: OptimizationRequest) {
    isLoading.value = true
    error.value = null

    try {
      const response = await optimizationApi.optimizePrompt(request)

      if (response.success) {
        Object.assign(result, response)
      } else {
        error.value = response.error || 'Optimization failed'
      }

      return response
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Unknown error'
      error.value = message
      throw err
    } finally {
      isLoading.value = false
    }
  }

  /**
   * Optimize a prompt with streaming
   */
  async function optimizePromptStream(
    request: OptimizationRequest,
    onToken?: (token: string) => void
  ) {
    isStreaming.value = true
    error.value = null
    let streamedText = ''

    try {
      const response = await optimizationApi.optimizePromptStream(
        request,
        {
          onToken: (token) => {
            streamedText += token
            onToken?.(token)
          },
          onComplete: (fullResponse) => {
            streamedText = fullResponse
          },
          onError: (err) => {
            error.value = err
          }
        }
      )

      Object.assign(result, response)
      result.optimizedPrompt = streamedText

      return response
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Unknown error'
      error.value = message
      throw err
    } finally {
      isStreaming.value = false
    }
  }

  /**
   * Iterate on an existing optimization
   */
  async function iteratePrompt(request: OptimizationRequest) {
    isLoading.value = true
    error.value = null

    try {
      const response = await optimizationApi.iteratePrompt(request)

      if (response.success) {
        Object.assign(result, response)
      } else {
        error.value = response.error || 'Iteration failed'
      }

      return response
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Unknown error'
      error.value = message
      throw err
    } finally {
      isLoading.value = false
    }
  }

  /**
   * Reset the optimization state
   */
  function reset() {
    result.optimizedPrompt = ''
    result.recordId = ''
    result.version = 1
    result.chainId = ''
    result.modelKey = ''
    result.success = false
    error.value = null
  }

  return {
    isLoading,
    isStreaming,
    error,
    result,
    optimizePrompt,
    optimizePromptStream,
    iteratePrompt,
    reset
  }
}
