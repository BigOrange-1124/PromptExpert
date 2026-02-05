<template>
  <div class="markdown-content" v-html="renderedHtml"></div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import MarkdownIt from 'markdown-it'

interface Props {
  content: string
}

const props = defineProps<Props>()

// Configure markdown-it
const md = new MarkdownIt({
  html: false,        // Disable HTML tags in source
  linkify: true,      // Autoconvert URL-like text to links
  typographer: true,  // Enable some language-neutral replacement and quotes beautification
  breaks: false,      // Don't convert single \n to <br>, use proper markdown paragraphs
})

const renderedHtml = computed(() => {
  if (!props.content) return ''
  // 先格式化内容，再渲染
  const formatted = formatContent(props.content)
  return md.render(formatted)
})

// 格式化内容：处理换行和标题
function formatContent(text: string): string {
  return text
    // 在 ##, ### 等标题前确保有换行
    .replace(/([^\n])(#{1,6}\s)/g, '$1\n\n$2')
    // 在 - 列表项前确保有换行
    .replace(/([^\n-])(-\s)/g, '$1\n$2')
    // 清理多余的空行
    .replace(/\n{3,}/g, '\n\n')
    .trim()
}
</script>

<style scoped>
.markdown-content {
  line-height: 1.6;
  color: #e2e8f0;
  white-space: normal;
  word-wrap: break-word;
}

.markdown-content :deep(h1),
.markdown-content :deep(h2),
.markdown-content :deep(h3),
.markdown-content :deep(h4),
.markdown-content :deep(h5),
.markdown-content :deep(h6) {
  font-weight: 600;
  margin-top: 1em;
  margin-bottom: 0.5em;
  line-height: 1.3;
}

.markdown-content :deep(h1) { font-size: 1.1em; border-bottom: 1px solid rgba(255,255,255,0.1); padding-bottom: 0.2em; }
.markdown-content :deep(h2) { font-size: 1.05em; border-bottom: 1px solid rgba(255,255,255,0.08); padding-bottom: 0.2em; }
.markdown-content :deep(h3) { font-size: 1em; }
.markdown-content :deep(h4) { font-size: 0.98em; }
.markdown-content :deep(h5) { font-size: 0.96em; }
.markdown-content :deep(h6) { font-size: 0.94em; }

.markdown-content :deep(p) {
  margin: 0.6em 0;
  font-size: 1em;
  line-height: 1.6;
}

.markdown-content :deep(strong) {
  font-weight: 700;
  color: #fff;
}

.markdown-content :deep(em) {
  font-style: italic;
}

.markdown-content :deep(code) {
  background: rgba(255, 255, 255, 0.1);
  padding: 0.2em 0.4em;
  border-radius: 3px;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 0.9em;
}

.markdown-content :deep(pre) {
  background: rgba(0, 0, 0, 0.3);
  padding: 1em;
  border-radius: 6px;
  overflow-x: auto;
  margin: 1em 0;
}

.markdown-content :deep(pre code) {
  background: transparent;
  padding: 0;
}

.markdown-content :deep(ul),
.markdown-content :deep(ol) {
  margin: 0.5em 0;
  padding-left: 2em;
}

.markdown-content :deep(li) {
  margin: 0.25em 0;
}

.markdown-content :deep(blockquote) {
  border-left: 4px solid rgba(139, 92, 246, 0.5);
  padding-left: 1em;
  margin: 1em 0;
  color: rgba(255, 255, 255, 0.7);
  font-style: italic;
}

.markdown-content :deep(a) {
  color: #a78bfa;
  text-decoration: none;
}

.markdown-content :deep(a:hover) {
  text-decoration: underline;
}

.markdown-content :deep(table) {
  border-collapse: collapse;
  width: 100%;
  margin: 1em 0;
}

.markdown-content :deep(th),
.markdown-content :deep(td) {
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 0.5em;
}

.markdown-content :deep(th) {
  background: rgba(255, 255, 255, 0.05);
  font-weight: 600;
}

.markdown-content :deep(hr) {
  border: none;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  margin: 2em 0;
}
</style>
