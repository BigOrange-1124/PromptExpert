<template>
  <div class="min-h-screen bg-gray-50 dark:bg-gray-900">
    <div class="container mx-auto px-4 py-8">
      <!-- Header with Language Switcher -->
      <header class="mb-8 flex justify-between items-start">
        <div>
          <h1 class="text-4xl font-bold text-gray-800 dark:text-white mb-2">
            {{ t('header.title') }}
          </h1>
          <p class="text-gray-600 dark:text-gray-400">
            {{ t('header.subtitle') }}
          </p>
        </div>

        <!-- Language Switcher -->
        <div class="flex gap-2">
          <button
            @click="changeLanguage('zh')"
            :class="locale === 'zh' ? 'bg-blue-600 text-white' : 'bg-gray-200 text-gray-700 dark:bg-gray-700 dark:text-gray-300'"
            class="px-3 py-1 rounded-lg text-sm font-medium transition-colors"
          >
            中文
          </button>
          <button
            @click="changeLanguage('en')"
            :class="locale === 'en' ? 'bg-blue-600 text-white' : 'bg-gray-200 text-gray-700 dark:bg-gray-700 dark:text-gray-300'"
            class="px-3 py-1 rounded-lg text-sm font-medium transition-colors"
          >
            EN
          </button>
        </div>
      </header>

      <!-- Main Content -->
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <!-- Input Section -->
        <div class="lg:col-span-2 space-y-6">
          <!-- Prompt Input -->
          <div class="bg-white dark:bg-gray-800 rounded-lg shadow p-6">
            <h2 class="text-xl font-semibold mb-4 text-gray-800 dark:text-white">
              {{ t('input.title') }}
            </h2>
            <textarea
              v-model="originalPrompt"
              class="w-full h-40 p-3 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white dark:bg-gray-700 text-gray-900 dark:text-white resize-none"
              :placeholder="t('input.placeholder')"
            ></textarea>

            <!-- Options -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4 mt-4">
              <!-- Model Selection -->
              <div>
                <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  {{ t('model.label') }}
                </label>
                <select
                  v-model="selectedModel"
                  class="w-full p-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="">{{ t('model.placeholder') }}</option>
                  <option v-for="model in models" :key="model.id" :value="model.modelKey">
                    {{ model.name }}
                  </option>
                </select>
              </div>

              <!-- Template Selection -->
              <div>
                <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  {{ t('template.label') }}
                </label>
                <select
                  v-model="selectedTemplate"
                  class="w-full p-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="">{{ t('template.basic') }}</option>
                  <option v-for="template in templates" :key="template.id" :value="template.id">
                    {{ template.name }}
                  </option>
                </select>
              </div>
            </div>

            <!-- Action Buttons -->
            <div class="flex gap-3 mt-6">
              <button
                @click="handleOptimize(false)"
                :disabled="!canOptimize || optimizeResult.isLoading"
                class="px-6 py-2 bg-blue-600 hover:bg-blue-700 text-white font-medium rounded-lg disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
              >
                {{ optimizeResult.isLoading ? t('status.optimizing') : t('buttons.optimize') }}
              </button>
              <button
                @click="handleOptimize(true)"
                :disabled="!canOptimize || optimizeResult.isStreaming"
                class="px-6 py-2 bg-green-600 hover:bg-green-700 text-white font-medium rounded-lg disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
              >
                {{ optimizeResult.isStreaming ? t('status.streaming') : t('buttons.optimizeStream') }}
              </button>
              <button
                @click="handleIterate"
                :disabled="!canIterate || optimizeResult.isLoading"
                class="px-6 py-2 bg-purple-600 hover:bg-purple-700 text-white font-medium rounded-lg disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
              >
                {{ t('buttons.iterate') }}
              </button>
            </div>

            <!-- Error Message -->
            <div v-if="optimizeResult.error" class="mt-4 p-3 bg-red-100 dark:bg-red-900 border border-red-400 dark:border-red-700 text-red-700 dark:text-red-200 rounded-lg">
              {{ optimizeResult.error }}
            </div>
          </div>

          <!-- Optimized Result -->
          <div class="bg-white dark:bg-gray-800 rounded-lg shadow p-6">
            <div class="flex justify-between items-center mb-4">
              <h2 class="text-xl font-semibold text-gray-800 dark:text-white">
                {{ t('result.title') }}
              </h2>
              <span v-if="optimizeResult.result.recordId" class="text-sm text-gray-500 dark:text-gray-400">
                {{ t('result.version') }}: {{ optimizeResult.result.version }}
              </span>
            </div>
            <div class="relative">
              <textarea
                v-model="optimizeResult.result.optimizedPrompt"
                class="w-full h-64 p-3 border border-gray-300 dark:border-gray-600 rounded-lg bg-gray-50 dark:bg-gray-700 text-gray-900 dark:text-white resize-none"
                :placeholder="t('result.placeholder')"
                readonly
              ></textarea>
              <button
                v-if="optimizeResult.result.optimizedPrompt"
                @click="copyToClipboard"
                class="absolute top-2 right-2 px-3 py-1 bg-gray-200 dark:bg-gray-600 hover:bg-gray-300 dark:hover:bg-gray-500 text-gray-700 dark:text-gray-300 text-sm rounded transition-colors"
              >
                {{ copied ? t('buttons.copied') : t('buttons.copy') }}
              </button>
            </div>
          </div>
        </div>

        <!-- Sidebar -->
        <div class="space-y-6">
          <!-- History -->
          <div class="bg-white dark:bg-gray-800 rounded-lg shadow p-6">
            <div class="flex justify-between items-center mb-4">
              <h2 class="text-xl font-semibold text-gray-800 dark:text-white">
                {{ t('history.title') }}
              </h2>
              <button
                @click="loadHistoryData"
                class="text-sm text-blue-600 hover:text-blue-700 dark:text-blue-400"
              >
                {{ t('buttons.refresh') }}
              </button>
            </div>
            <div v-if="historyLoading" class="text-center py-4 text-gray-500">
              {{ t('history.loading') }}
            </div>
            <div v-else-if="history.length === 0" class="text-center py-4 text-gray-500">
              {{ t('history.empty') }}
            </div>
            <div v-else class="space-y-2 max-h-96 overflow-y-auto">
              <div
                v-for="record in history.slice(0, 10)"
                :key="record.id"
                @click="selectHistoryRecord(record)"
                class="p-3 bg-gray-50 dark:bg-gray-700 rounded cursor-pointer hover:bg-gray-100 dark:hover:bg-gray-600 transition-colors"
              >
                <div class="text-sm font-medium text-gray-800 dark:text-white truncate">
                  {{ record.originalPrompt.substring(0, 50) }}...
                </div>
                <div class="text-xs text-gray-500 dark:text-gray-400 mt-1">
                  {{ new Date(record.timestamp).toLocaleString() }}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { useOptimization } from './composables/useOptimization'
import { useTemplates } from './composables/useTemplates'
import { useModels } from './composables/useModels'
import { useHistory } from './composables/useHistory'
import type { OptimizationRequest } from './api'

const { t, locale } = useI18n()

const originalPrompt = ref('')
const selectedModel = ref('gpt-4')
const selectedTemplate = ref('')
const iterationInput = ref('')
const copied = ref(false)

const optimizeResult = useOptimization()
const { templates, loadTemplates } = useTemplates()
const { models, loadModels } = useModels()
const { history, loadHistory, isLoading: historyLoading } = useHistory()

const canOptimize = computed(() => {
  return originalPrompt.value.trim().length > 0 && selectedModel.value
})

const canIterate = computed(() => {
  return optimizeResult.result.recordId && originalPrompt.value.trim().length > 0
})

function changeLanguage(lang: string) {
  locale.value = lang
  localStorage.setItem('locale', lang)
}

async function handleOptimize(stream: boolean) {
  if (!canOptimize.value) return

  const request: OptimizationRequest = {
    targetPrompt: originalPrompt.value,
    modelKey: selectedModel.value,
    templateId: selectedTemplate.value || undefined,
    optimizationMode: 'user'
  }

  if (stream) {
    await optimizeResult.optimizePromptStream(request)
  } else {
    await optimizeResult.optimizePrompt(request)
  }
}

async function handleIterate() {
  if (!canIterate.value) return

  const request: OptimizationRequest = {
    targetPrompt: optimizeResult.result.optimizedPrompt,
    modelKey: selectedModel.value,
    templateId: 'iterate',
    lastOptimizedPrompt: optimizeResult.result.optimizedPrompt,
    iterateInput: 'Further optimize this prompt',
    recordId: optimizeResult.result.recordId
  }

  await optimizeResult.iteratePrompt(request)
}

async function copyToClipboard() {
  await navigator.clipboard.writeText(optimizeResult.result.optimizedPrompt)
  copied.value = true
  setTimeout(() => { copied.value = false }, 2000)
}

async function loadHistoryData() {
  await loadHistory()
}

function selectHistoryRecord(record: any) {
  originalPrompt.value = record.originalPrompt
  optimizeResult.result.optimizedPrompt = record.optimizedPrompt
  optimizeResult.result.recordId = record.id
  optimizeResult.result.version = record.version
  optimizeResult.result.chainId = record.chainId
}

onMounted(async () => {
  await Promise.all([
    loadTemplates(),
    loadModels(),
    loadHistory()
  ])
})
</script>
