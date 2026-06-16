<script setup lang="ts">
import { computed } from 'vue'
import type { GameState } from '../../types/game'

const props = defineProps<{
  game: GameState
  selectedChoice: number | null
}>()

defineEmits<{
  'update:selectedChoice': [value: number]
}>()

const isRecruitEvent = computed(() =>
  ['stranger_knock', 'hallway_survivors', 'socialite_broadcast'].includes(props.game.currentEvent?.id ?? ''),
)
</script>

<template>
  <div class="page-content">
    <h2 class="page-title">第 {{ game.day }} 天 · 第4页 · 宿舍事件</h2>
    <p class="page-desc">处理今日宿舍内的突发状况，你的选择将影响全员命运。</p>

    <div v-if="game.currentEvent" class="event-card">
      <h3>{{ game.currentEvent.title }}</h3>
      <p class="event-desc">{{ game.currentEvent.description }}</p>
      <p v-if="isRecruitEvent" class="recruit-note">
        新幸存者会先进入主界面的“收留幸存者”列表，你可以查看属性后再决定是否留下。
      </p>
      <div class="choices">
        <button
          v-for="(choice, i) in game.currentEvent.choices"
          :key="i"
          type="button"
          class="choice-btn"
          :class="{ active: selectedChoice === i }"
          @click="$emit('update:selectedChoice', i)"
        >
          {{ choice }}
        </button>
      </div>
    </div>
    <p v-else class="empty">今日事件加载中…</p>

    <div v-if="game.explorationLogs.length" class="today-log">
      <h4>今日探索回顾</h4>
      <ul>
        <li v-for="(log, i) in game.explorationLogs" :key="i">{{ log }}</li>
      </ul>
    </div>
  </div>
</template>

<style scoped>
.page-content { padding: 0.5rem 0; }
.page-title { margin: 0 0 0.35rem; color: var(--accent); font-size: 1.2rem; }
.page-desc { margin: 0 0 1rem; color: var(--text-muted); font-size: 0.88rem; }
.event-card {
  background: rgba(80, 40, 40, 0.2);
  border: 1px solid rgba(200, 100, 80, 0.35);
  border-radius: 10px;
  padding: 1.25rem;
}
.event-card h3 { margin: 0 0 0.75rem; color: #e07060; }
.event-desc { margin: 0 0 1rem; line-height: 1.6; }
.recruit-note {
  margin: 0 0 1rem;
  padding: 0.55rem 0.7rem;
  border: 1px dashed rgba(199, 139, 59, 0.42);
  border-radius: 8px;
  color: #f0c77a;
  background: rgba(0,0,0,0.22);
  font-size: 0.84rem;
}
.choices { display: flex; flex-direction: column; gap: 0.5rem; }
.choice-btn {
  text-align: left; padding: 0.75rem 1rem;
  background: rgba(0,0,0,0.3); border: 1px solid var(--border);
  border-radius: 8px; color: var(--text); cursor: pointer;
  line-height: 1.4; font-size: 0.9rem;
}
.choice-btn.active {
  border-color: var(--accent);
  background: rgba(200,160,80,0.15);
}
.empty { color: var(--text-muted); font-style: italic; }
.today-log {
  margin-top: 1.25rem; padding-top: 1rem;
  border-top: 1px dashed var(--border);
}
.today-log h4 { margin: 0 0 0.5rem; font-size: 0.85rem; color: var(--text-muted); }
.today-log ul { margin: 0; padding-left: 1.2rem; }
.today-log li { font-size: 0.85rem; line-height: 1.5; margin-bottom: 0.25rem; }
</style>
