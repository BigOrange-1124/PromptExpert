export default {
  common: {
    appName: '提示词优化器',
    appDescription: '使用 AI 优化您的提示词'
  },
  header: {
    title: '提示词优化器',
    subtitle: '使用 AI 强大的分析能力优化您的提示词'
  },
  input: {
    title: '原始提示词',
    placeholder: '在此输入您的提示词...',
    label: '您的提示词'
  },
  model: {
    label: 'AI 模型',
    placeholder: '选择模型...',
    select: '选择模型'
  },
  template: {
    label: '模板',
    basic: '基础优化',
    system: '系统提示词优化',
    user: '用户提示词优化',
    iterate: '迭代优化',
    context: '上下文感知优化'
  },
  buttons: {
    optimize: '优化',
    optimizeStream: '优化（流式）',
    iterate: '迭代',
    copy: '复制',
    copied: '已复制！',
    refresh: '刷新'
  },
  result: {
    title: '优化后的提示词',
    version: '版本',
    placeholder: '优化后的提示词将显示在这里...'
  },
  history: {
    title: '历史记录',
    empty: '暂无历史记录',
    loading: '加载中...'
  },
  status: {
    optimizing: '优化中...',
    streaming: '流式输出中...',
    error: '错误'
  },
  errors: {
    noPrompt: '请输入提示词',
    noModel: '请选择模型',
    optimizationFailed: '优化失败',
    iterationFailed: '迭代失败'
  }
}
