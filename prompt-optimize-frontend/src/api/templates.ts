import axios from 'axios'
import type { TemplateDTO } from './types'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
})

/**
 * Template API Service
 */
export const templateApi = {
  /**
   * Get all templates
   */
  async getAllTemplates(): Promise<TemplateDTO[]> {
    const response = await apiClient.get<TemplateDTO[]>('/templates')
    return response.data
  },

  /**
   * Get a specific template by ID
   */
  async getTemplate(id: string): Promise<TemplateDTO> {
    const response = await apiClient.get<TemplateDTO>(`/templates/${id}`)
    return response.data
  },

  /**
   * Get templates by type
   */
  async getTemplatesByType(type: string): Promise<TemplateDTO[]> {
    const response = await apiClient.get<TemplateDTO[]>(`/templates/type/${type}`)
    return response.data
  }
}
