<script setup lang="ts">
import type { Survivor } from '../types/game'
import { ROLE_ICONS } from '../types/game'

defineProps<{
  survivor: Survivor
  selected?: boolean
}>()

defineEmits<{
  select: [id: string]
}>()

function statPercent(value: number) {
  return Math.min(100, Math.max(0, value))
}
</script>

<template>
  <article
    class="survivor-card"
    :class="{
      selected,
      dead: !survivor.alive,
      infected: survivor.infectionStage !== '健康',
    }"
    @click="$emit('select', survivor.id)"
  >
    <header class="card-header">
      <span class="avatar">{{ ROLE_ICONS[survivor.role] ?? '👤' }}</span>
      <div class="identity">
        <h3>{{ survivor.name }}</h3>
        <span class="role">{{ survivor.roleDisplayName }}</span>
      </div>
      <span class="infection-badge" :class="{ danger: survivor.infectionStage !== '健康' }">
        {{ survivor.infectionStage }}
      </span>
    </header>

    <p class="trait">{{ survivor.trait }}</p>

    <div class="health-bar">
      <div class="bar-label">
        <span>生命值</span>
        <span>{{ survivor.health }} / {{ survivor.maxHealth }}</span>
      </div>
      <div class="bar-track">
        <div
          class="bar-fill health"
          :style="{ width: `${(survivor.health / survivor.maxHealth) * 100}%` }"
        />
      </div>
    </div>

    <div class="stats">
      <div class="stat">
        <span class="stat-label">体力</span>
        <div class="bar-track small">
          <div class="bar-fill stamina" :style="{ width: `${statPercent(survivor.stamina)}%` }" />
        </div>
        <span class="stat-value">
          {{ survivor.effectiveStamina }}
          <template v-if="survivor.effectiveStamina !== survivor.stamina">
            ({{ survivor.stamina }})
          </template>
        </span>
      </div>
      <div class="stat">
        <span class="stat-label">智力</span>
        <div class="bar-track small">
          <div class="bar-fill intel" :style="{ width: `${statPercent(survivor.intelligence)}%` }" />
        </div>
        <span class="stat-value">{{ survivor.intelligence }}</span>
      </div>
      <div class="stat">
        <span class="stat-label">战斗</span>
        <div class="bar-track small">
          <div class="bar-fill combat" :style="{ width: `${statPercent(survivor.combat)}%` }" />
        </div>
        <span class="stat-value">
          {{ survivor.effectiveCombat }}
          <template v-if="survivor.effectiveCombat !== survivor.combat">
            ({{ survivor.combat }})
          </template>
        </span>
      </div>
    </div>

    <footer class="status">
      <span v-if="!survivor.inDorm" class="tag warning">外出中</span>
      <span v-if="!survivor.alive" class="tag danger">已死亡</span>
      <span class="status-text">{{ survivor.statusMessage }}</span>
    </footer>
  </article>
</template>

<style scoped>
.survivor-card {
  background: var(--card-bg);
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 1rem;
  cursor: pointer;
  transition: border-color 0.2s, transform 0.15s, box-shadow 0.2s;
}

.survivor-card:hover {
  border-color: var(--accent-dim);
  transform: translateY(-2px);
}

.survivor-card.selected {
  border-color: var(--accent);
  box-shadow: 0 0 0 1px var(--accent), 0 8px 24px rgba(0, 0, 0, 0.3);
}

.survivor-card.dead {
  opacity: 0.55;
  filter: grayscale(0.6);
}

.survivor-card.infected {
  border-color: rgba(220, 80, 60, 0.5);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 0.5rem;
}

.avatar {
  font-size: 2rem;
  line-height: 1;
}

.identity h3 {
  margin: 0;
  font-size: 1.1rem;
}

.role {
  font-size: 0.85rem;
  color: var(--text-muted);
}

.infection-badge {
  margin-left: auto;
  font-size: 0.75rem;
  padding: 0.2rem 0.5rem;
  border-radius: 999px;
  background: rgba(80, 180, 100, 0.15);
  color: #6fcf85;
}

.infection-badge.danger {
  background: rgba(220, 80, 60, 0.15);
  color: #e07060;
}

.trait {
  font-size: 0.82rem;
  color: var(--text-muted);
  margin: 0 0 0.75rem;
  line-height: 1.4;
}

.bar-label {
  display: flex;
  justify-content: space-between;
  font-size: 0.78rem;
  color: var(--text-muted);
  margin-bottom: 0.25rem;
}

.bar-track {
  height: 8px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 4px;
  overflow: hidden;
}

.bar-track.small {
  height: 6px;
  flex: 1;
}

.bar-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.3s;
}

.bar-fill.health { background: linear-gradient(90deg, #c0392b, #e74c3c); }
.bar-fill.stamina { background: linear-gradient(90deg, #27ae60, #2ecc71); }
.bar-fill.intel { background: linear-gradient(90deg, #2980b9, #3498db); }
.bar-fill.combat { background: linear-gradient(90deg, #d35400, #e67e22); }

.health-bar {
  margin-bottom: 0.75rem;
}

.stats {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.stat {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.stat-label {
  width: 2rem;
  font-size: 0.78rem;
  color: var(--text-muted);
  flex-shrink: 0;
}

.stat-value {
  width: 3rem;
  text-align: right;
  font-size: 0.82rem;
  flex-shrink: 0;
}

.status {
  margin-top: 0.75rem;
  padding-top: 0.75rem;
  border-top: 1px solid var(--border);
  display: flex;
  align-items: center;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.tag {
  font-size: 0.72rem;
  padding: 0.15rem 0.4rem;
  border-radius: 4px;
}

.tag.warning {
  background: rgba(241, 196, 15, 0.15);
  color: #f1c40f;
}

.tag.danger {
  background: rgba(231, 76, 60, 0.15);
  color: #e74c3c;
}

.status-text {
  font-size: 0.8rem;
  color: var(--text-muted);
}
</style>
