import axios from 'axios'
import type { PromptRecord } from './types'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
})

/**
 * History API Service
 */
export const historyApi = {
  /**
   * Get all optimization records
   */
  async getAllHistory(): Promise<PromptRecord[]> {
    const response = await apiClient.get<PromptRecord[]>('/history')
    return response.data
  },

  /**
   * Get a specific record by ID
   */
  async getRecord(id: string): Promise<PromptRecord> {
    const response = await apiClient.get<PromptRecord>(`/history/${id}`)
    return response.data
  },

  /**
   * Get all versions in a chain
   */
  async getChain(chainId: string): Promise<PromptRecord[]> {
    const response = await apiClient.get<PromptRecord[]>(`/history/chain/${chainId}`)
    return response.data
  },

  /**
   * Delete a specific record
   */
  async deleteRecord(id: string): Promise<void> {
    await apiClient.delete(`/history/${id}`)
  },

  /**
   * Clear all history
   */
  async clearHistory(): Promise<void> {
    await apiClient.delete('/history')
  }
}
