<script setup lang="ts">
import { BOOK_PAGES } from '../types/game'

defineProps<{
  day: number
  maxDays: number
  bookPage: number
  coreTheme: string
}>()
</script>

<template>
  <header class="game-header">
    <div class="title-block">
      <h1>宿舍求生</h1>
      <span class="subtitle">第 {{ day }} / {{ maxDays }} 天</span>
    </div>

    <div class="page-track">
      <div
        v-for="p in BOOK_PAGES"
        :key="p.num"
        class="page-step"
        :class="{ active: bookPage === p.num, done: bookPage > p.num }"
      >
        <span class="dot" />
        <span>{{ p.label }}</span>
      </div>
    </div>

    <p class="theme">{{ coreTheme }}</p>
  </header>
</template>

<style scoped>
.game-header { text-align: center; margin-bottom: 1.5rem; }
.title-block h1 { margin: 0; font-size: 2rem; letter-spacing: 0.15em; }
.subtitle { font-size: 0.85rem; color: var(--text-muted); }
.page-track { display: flex; justify-content: center; flex-wrap: wrap; gap: 0.5rem; margin: 1rem 0; }
.page-step {
  display: flex; align-items: center; gap: 0.35rem;
  padding: 0.35rem 0.75rem; border-radius: 999px;
  font-size: 0.82rem; color: var(--text-muted);
  background: rgba(255,255,255,0.04);
}
.page-step.active { border: 1px solid var(--accent); color: var(--accent); }
.page-step.done { color: #6fcf85; }
.dot { width: 6px; height: 6px; border-radius: 50%; background: currentColor; }
.theme { font-size: 0.9rem; color: var(--accent-dim); font-style: italic; margin: 0; }
</style>
