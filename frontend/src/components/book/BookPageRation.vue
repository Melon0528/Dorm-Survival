<script setup lang="ts">
import type { GameState, RationPlan } from '../../types/game'
import { ROLE_ICONS } from '../../types/game'
import RationPanel from '../RationPanel.vue'

defineProps<{
  game: GameState
  rationPlan: RationPlan
}>()

defineEmits<{
  'update:rationPlan': [value: RationPlan]
}>()
</script>

<template>
  <div class="page-content">
    <h2 class="page-title">第 {{ game.day }} 天 · 第2页 · 口粮分配</h2>
    <p class="page-desc">查看全员状态，决定今天给谁食物、给谁水——类似《60秒》。</p>

    <div class="status-grid">
      <div v-for="s in game.survivors" :key="s.id" class="status-card" :class="{ dead: !s.alive }">
        <span class="avatar">{{ ROLE_ICONS[s.role] ?? '👤' }}</span>
        <div class="info">
          <strong>{{ s.name }}</strong>
          <span>{{ s.roleDisplayName }} · {{ s.infectionStage }}</span>
          <div class="hp-bar">
            <div class="hp-fill" :style="{ width: `${(s.health / s.maxHealth) * 100}%` }" />
          </div>
          <small>{{ s.health }}/{{ s.maxHealth }} · {{ s.statusMessage }}</small>
        </div>
      </div>
    </div>

    <RationPanel
      :model-value="rationPlan"
      :survivors="game.survivors"
      :food-stock="game.resources.food"
      :water-stock="game.resources.water"
      :medicine-stock="game.resources.medicine"
      @update:model-value="$emit('update:rationPlan', $event)"
    />
  </div>
</template>

<style scoped>
.page-content { padding: 0.15rem 0; }
.page-title { margin: 0 0 0.25rem; color: var(--accent); font-size: 1.05rem; }
.page-desc { margin: 0 0 0.65rem; color: var(--text-muted); font-size: 0.8rem; }
.status-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(190px, 1fr));
  gap: 0.45rem;
  margin-bottom: 0.7rem;
}
.status-card {
  display: flex; gap: 0.45rem; align-items: center;
  padding: 0.45rem; background: rgba(0,0,0,0.2);
  border: 1px solid var(--border); border-radius: 8px;
}
.status-card.dead { opacity: 0.45; }
.avatar { font-size: 1.35rem; }
.info strong { display: block; font-size: 0.82rem; }
.info span { font-size: 0.68rem; color: var(--text-muted); }
.hp-bar {
  height: 4px; background: rgba(255,255,255,0.1);
  border-radius: 2px; margin: 0.3rem 0 0.15rem; overflow: hidden;
}
.hp-fill { height: 100%; background: #e74c3c; }
.info small { font-size: 0.65rem; color: var(--text-muted); }
</style>
