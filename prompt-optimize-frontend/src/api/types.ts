/**
 * API Request/Response Types for Java Backend Integration
 */

export interface OptimizationRequest {
  targetPrompt: string
  modelKey: string
  templateId?: string
  optimizationMode?: 'system' | 'user'
  conversationContext?: string
  iterateInput?: string
  lastOptimizedPrompt?: string
  recordId?: string
}

export interface OptimizationResponse {
  optimizedPrompt: string
  recordId: string
  version: number
  chainId: string
  modelKey: string
  templateId?: string
  success: boolean
  error?: string
}

export interface TemplateDTO {
  id: string
  name: string
  content: string
  templateType: string
  language: string
  description: string
}

export interface ModelConfigDTO {
  id: string
  name: string
  providerId: string
  modelKey: string
  enabled: boolean
  baseUrl: string
  apiKey?: string
}

export interface PromptRecord {
  id: string
  originalPrompt: string
  optimizedPrompt: string
  modelKey: string
  templateId?: string
  timestamp: string
  version: number
  previousId?: string
  chainId: string
}

export interface StreamHandlers {
  onToken?: (token: string) => void
  onComplete?: (fullResponse: string) => void
  onError?: (error: string) => void
}
