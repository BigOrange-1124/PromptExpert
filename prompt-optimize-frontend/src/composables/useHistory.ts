import { ref } from 'vue'
import { historyApi } from '@/api'
import type { PromptRecord } from '@/api'

export function useHistory() {
  const history = ref<PromptRecord[]>([])
  const isLoading = ref(false)
  const error = ref<string | null>(null)

  /**
   * Load all history
   */
  async function loadHistory() {
    isLoading.value = true
    error.value = null

    try {
      history.value = await historyApi.getAllHistory()
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Failed to load history'
      error.value = message
      throw err
    } finally {
      isLoading.value = false
    }
  }

  /**
   * Load version chain
   */
  async function loadChain(chainId: string) {
    isLoading.value = true
    error.value = null

    try {
      return await historyApi.getChain(chainId)
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Failed to load chain'
      error.value = message
      throw err
    } finally {
      isLoading.value = false
    }
  }

  /**
   * Delete a record
   */
  async function deleteRecord(id: string) {
    error.value = null

    try {
      await historyApi.deleteRecord(id)
      history.value = history.value.filter(r => r.id !== id)
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Failed to delete record'
      error.value = message
      throw err
    }
  }

  return {
    history,
    isLoading,
    error,
    loadHistory,
    loadChain,
    deleteRecord
  }
}
