import axios from 'axios'
import type { ModelConfigDTO } from './types'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
})

/**
 * Model API Service
 */
export const modelApi = {
  /**
   * Get all available models
   */
  async getAllModels(): Promise<ModelConfigDTO[]> {
    const response = await apiClient.get<ModelConfigDTO[]>('/models')
    return response.data
  },

  /**
   * Get a specific model by ID
   */
  async getModel(id: string): Promise<ModelConfigDTO> {
    const response = await apiClient.get<ModelConfigDTO>(`/models/${id}`)
    return response.data
  }
}
