/**
 * API Request/Response Types for Java Backend Integration
 */

export interface OptimizationRequest {
  targetPrompt: string
}

export interface StreamHandlers {
  onToken?: (token: string) => void
  onComplete?: (fullResponse: string) => void
  onError?: (error: string) => void
}
