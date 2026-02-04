import { ref } from 'vue'
import { modelApi } from '@/api'
import type { ModelConfigDTO } from '@/api'

export function useModels() {
  const models = ref<ModelConfigDTO[]>([])
  const isLoading = ref(false)
  const error = ref<string | null>(null)

  /**
   * Load all available models
   */
  async function loadModels() {
    isLoading.value = true
    error.value = null

    try {
      const allModels = await modelApi.getAllModels()
      models.value = allModels.filter(m => m.enabled)
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Failed to load models'
      error.value = message
      throw err
    } finally {
      isLoading.value = false
    }
  }

  /**
   * Get model by key
   */
  function getModelByKey(modelKey: string) {
    return models.value.find(m => m.modelKey === modelKey)
  }

  return {
    models,
    isLoading,
    error,
    loadModels,
    getModelByKey
  }
}
