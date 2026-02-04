import { ref } from 'vue'
import { templateApi } from '@/api'
import type { TemplateDTO } from '@/api'

export function useTemplates() {
  const templates = ref<TemplateDTO[]>([])
  const isLoading = ref(false)
  const error = ref<string | null>(null)

  /**
   * Load all templates
   */
  async function loadTemplates() {
    isLoading.value = true
    error.value = null

    try {
      templates.value = await templateApi.getAllTemplates()
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Failed to load templates'
      error.value = message
      throw err
    } finally {
      isLoading.value = false
    }
  }

  /**
   * Load templates by type
   */
  async function loadTemplatesByType(type: string) {
    isLoading.value = true
    error.value = null

    try {
      templates.value = await templateApi.getTemplatesByType(type)
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Failed to load templates'
      error.value = message
      throw err
    } finally {
      isLoading.value = false
    }
  }

  return {
    templates,
    isLoading,
    error,
    loadTemplates,
    loadTemplatesByType
  }
}
