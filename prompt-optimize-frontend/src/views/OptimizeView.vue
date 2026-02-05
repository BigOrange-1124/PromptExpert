<template>
  <div class="relative min-h-screen">
    <!-- Ambient Background -->
    <AmbientBackground />

    <!-- Main Content -->
    <div class="relative z-10 container mx-auto px-4 py-8">
      <!-- Header -->
      <header class="mb-8 text-center">
        <!-- Logo -->
        <div class="flex justify-center mb-6">
          <div class="w-16 h-16 bg-gradient-to-br from-purple-500 to-pink-500 rounded-2xl flex items-center justify-center shadow-lg">
            <svg class="w-10 h-10 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 10V3L4 14h7v7l9-11h-7z" />
            </svg>
          </div>
        </div>

        <h1 class="text-4xl font-bold text-white mb-2">
          {{ t('header.title') }}
        </h1>
        <p class="text-white/60 mb-4">
          {{ t('header.subtitle') }}
        </p>

        <!-- Language Switcher -->
        <div class="flex gap-2 justify-center items-center">
          <button
            @click="handleLanguageChange('zh')"
            :class="locale === 'zh' ? 'bg-purple-600' : 'bg-white/10'"
            class="px-4 py-2 rounded-lg text-sm font-medium text-white transition-all hover:bg-purple-600"
          >
            中文
          </button>
          <button
            @click="handleLanguageChange('en')"
            :class="locale === 'en' ? 'bg-purple-600' : 'bg-white/10'"
            class="px-4 py-2 rounded-lg text-sm font-medium text-white transition-all hover:bg-purple-600"
          >
            EN
          </button>
        </div>

        <!-- Language change notice -->
        <div v-if="showLanguageNotice" class="mt-4 text-yellow-300 text-sm animate-pulse">
          {{ t('language.notice') }}
        </div>
      </header>

      <!-- Main Grid -->
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 max-w-7xl mx-auto">
        <!-- Left Column - Input -->
        <div class="space-y-4">
          <!-- Model Info -->
          <div class="flex items-center gap-2 text-white/60 text-sm">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 10V3L4 14h7v7l9-11h-7z" />
            </svg>
            <span>Powered by {{ models }}</span>
          </div>

          <!-- Input Card -->
          <div class="ambient-card p-6">
            <h2 class="text-lg font-semibold text-white mb-4">
              {{ t('input.title') }}
            </h2>
            <textarea
              v-model="originalPrompt"
              class="ambient-input h-64 resize-none"
              :placeholder="t('input.placeholder')"
            ></textarea>

            <!-- Action Button -->
            <button
              @click="handleOptimizeStream"
              :disabled="!canOptimize || isStreaming"
              class="ambient-button w-full mt-4"
            >
              <span v-if="isStreaming">{{ t('status.streaming') }}</span>
              <span v-else>{{ t('buttons.optimize') }}</span>
            </button>

            <!-- Error Message -->
            <div v-if="error" class="mt-4 p-3 bg-red-500/20 border border-red-500/50 text-red-200 rounded-lg text-sm">
              {{ error }}
            </div>
          </div>
        </div>

        <!-- Right Column - Result -->
        <div class="lg:sticky lg:top-6 h-fit">
          <div class="ambient-card p-6">
            <div class="flex justify-between items-center mb-4">
              <h2 class="text-lg font-semibold text-white">
                {{ t('result.title') }}
              </h2>
              <button
                v-if="result.optimizedPrompt"
                @click="copyToClipboard"
                class="px-3 py-1 bg-white/10 hover:bg-white/20 text-white text-sm rounded transition-all"
              >
                {{ copied ? t('buttons.copied') : t('buttons.copy') }}
              </button>
            </div>

            <div class="relative">
              <div
                v-if="result.optimizedPrompt"
                class="ambient-input h-96 overflow-y-auto"
                ref="resultContainer"
              >
                <MarkdownRenderer :content="result.optimizedPrompt" />
              </div>
              <div v-else class="ambient-input h-96 flex items-center justify-center text-white/40">
                {{ t('result.placeholder') }}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, nextTick, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useOptimization } from '@/composables/useOptimization'
import type { OptimizationRequest } from '@/api'
import AmbientBackground from '@/components/AmbientBackground.vue'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'

const { t, locale } = useI18n()

const originalPrompt = ref('')
const models = 'QWEN3'
const copied = ref(false)
const showLanguageNotice = ref(false)
const resultContainer = ref<HTMLElement | null>(null)

// 解构获取响应式状态
const { isLoading, isStreaming, error, result, optimizePromptStream } = useOptimization()

const canOptimize = computed(() => {
  return originalPrompt.value.length > 0
})

// 自动滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (resultContainer.value) {
      resultContainer.value.scrollTop = resultContainer.value.scrollHeight
    }
  })
}

// 监听结果变化，自动滚动
watch(() => result.optimizedPrompt, () => {
  scrollToBottom()
})

// 监听语言切换
function handleLanguageChange(lang: string) {
  const oldLocale = locale.value
  locale.value = lang
  localStorage.setItem('locale', lang)

  // 如果语言改变且已有内容，显示提示
  if (oldLocale !== lang && (originalPrompt.value || result.optimizedPrompt)) {
    showLanguageNotice.value = true
    setTimeout(() => {
      showLanguageNotice.value = false
    }, 3000)
  }
}

function changeLanguage(lang: string) {
  handleLanguageChange(lang)
}

async function handleOptimizeStream() {
  if (!canOptimize.value) {
    console.log('[OptimizeView] Cannot optimize - input empty')
    return
  }

  console.log('[OptimizeView] Starting optimization with QWEN3')

  const request: OptimizationRequest = {
    targetPrompt: originalPrompt.value
  }

  console.log('[OptimizeView] Request:', request)

  // Clear previous result
  result.optimizedPrompt = ''

  try {
    await optimizePromptStream(request, (token) => {
      console.log('[OptimizeView] Token received')
    })
    console.log('[OptimizeView] Optimization completed')
  } catch (err) {
    console.error('[OptimizeView] Optimization failed:', err)
  }
}

async function copyToClipboard() {
  await navigator.clipboard.writeText(result.optimizedPrompt)
  copied.value = true
  setTimeout(() => { copied.value = false }, 2000)
}

onMounted(() => {
  // Load locale from localStorage
  const savedLocale = localStorage.getItem('locale')
  if (savedLocale) {
    locale.value = savedLocale as 'zh' | 'en'
  }
})
</script>
