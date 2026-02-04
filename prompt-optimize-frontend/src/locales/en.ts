export default {
  common: {
    appName: 'Prompt Optimizer',
    appDescription: 'Optimize your prompts with AI-powered analysis'
  },
  header: {
    title: 'Prompt Optimizer',
    subtitle: 'Optimize your prompts with AI-powered analysis'
  },
  input: {
    title: 'Original Prompt',
    placeholder: 'Enter your prompt here...',
    label: 'Your Prompt'
  },
  model: {
    label: 'AI Model',
    placeholder: 'Select a model...',
    select: 'Select a model'
  },
  template: {
    label: 'Template',
    basic: 'Basic Optimization',
    system: 'System Prompt Optimization',
    user: 'User Prompt Optimization',
    iterate: 'Iterative Optimization',
    context: 'Context-Aware Optimization'
  },
  buttons: {
    optimize: 'Optimize',
    optimizeStream: 'Optimize (Stream)',
    iterate: 'Iterate',
    copy: 'Copy',
    copied: 'Copied!',
    refresh: 'Refresh'
  },
  result: {
    title: 'Optimized Prompt',
    version: 'Version',
    placeholder: 'Optimized prompt will appear here...'
  },
  history: {
    title: 'History',
    empty: 'No history yet',
    loading: 'Loading...'
  },
  status: {
    optimizing: 'Optimizing...',
    streaming: 'Streaming...',
    error: 'Error'
  },
  errors: {
    noPrompt: 'Please enter a prompt',
    noModel: 'Please select a model',
    optimizationFailed: 'Optimization failed',
    iterationFailed: 'Iteration failed'
  }
}
