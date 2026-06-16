<script setup lang="ts">
import type { GameState } from '../../types/game'

defineProps<{
  game: GameState
}>()
</script>

<template>
  <div class="page-content">
    <h2 class="page-title">第 {{ game.day }} 天 · 第1页 · 昨日结算</h2>
    <p class="page-desc">回顾上一日探索、事件与夜晚资源消耗的结果。</p>

    <div v-if="game.settlementLogs.length" class="log-book">
      <ul>
        <li v-for="(log, i) in game.settlementLogs" :key="i">{{ log }}</li>
      </ul>
    </div>
    <p v-else class="empty">暂无结算记录，这是求生的第一天。</p>

    <aside class="resource-snapshot">
      <span>🍞 {{ game.resources.food }}</span>
      <span>💧 {{ game.resources.water }}</span>
      <span>💊 {{ game.resources.medicine }}</span>
      <span>🔋 {{ game.resources.battery }}</span>
    </aside>
  </div>
</template>

<style scoped>
.page-content { padding: 0.5rem 0; }
.page-title { margin: 0 0 0.35rem; color: var(--accent); font-size: 1.2rem; }
.page-desc { margin: 0 0 1rem; color: var(--text-muted); font-size: 0.88rem; }
.log-book {
  background: rgba(0, 0, 0, 0.25);
  border: 1px solid var(--border);
  border-radius: 8px;
  padding: 1rem 1.25rem;
  max-height: 320px;
  overflow-y: auto;
}
.log-book ul { margin: 0; padding-left: 1.2rem; }
.log-book li { line-height: 1.7; margin-bottom: 0.35rem; font-size: 0.92rem; }
.empty { color: var(--text-muted); font-style: italic; }
.resource-snapshot {
  display: flex; gap: 1rem; margin-top: 1rem; flex-wrap: wrap;
  font-size: 0.9rem; color: var(--text-muted);
}
</style>
