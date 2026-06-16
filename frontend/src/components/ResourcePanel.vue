<script setup lang="ts">
import { computed } from 'vue'
import type { ResourceStock } from '../types/game'

const props = defineProps<{
  resources: ResourceStock
  dailyFoodNeed: number
  dailyWaterNeed: number
  resourceWarnings: string[]
  aliveCount: number
}>()

const basicItems = [
  { key: 'food' as const, label: '食物', icon: '🍞', dailyNeed: () => props.dailyFoodNeed },
  { key: 'water' as const, label: '饮用水', icon: '💧', dailyNeed: () => props.dailyWaterNeed },
  { key: 'medicine' as const, label: '药品', icon: '💊', dailyNeed: () => 0 },
  { key: 'bandage' as const, label: '绷带', icon: '🩹', dailyNeed: () => 0 },
]

const specialItems = [
  { key: 'battery' as const, label: '电池', icon: '🔋' },
  { key: 'toolbox' as const, label: '工具箱', icon: '🧰' },
  { key: 'parts' as const, label: '零件', icon: '⚙️' },
  { key: 'gasoline' as const, label: '汽油', icon: '⛽' },
] as const

function isLow(key: 'food' | 'water', need: number) {
  return props.resources[key] < need
}

const totalStored = computed(() =>
  props.resources.food +
  props.resources.water +
  props.resources.medicine +
  props.resources.bandage,
)
</script>

<template>
  <aside class="resource-panel">
    <h2>宿舍物资</h2>
    <p class="capacity">容量 {{ totalStored }} / {{ resources.maxCapacity }}</p>
    <p class="daily-need">存活 {{ aliveCount }} 人 · 每人需 1 份食物和 1 份水（库存不一定够所有人）</p>

    <div v-if="resourceWarnings.length" class="warnings">
      <p v-for="(w, i) in resourceWarnings" :key="i" class="warning-item">{{ w }}</p>
    </div>

    <section>
      <h3>基础资源</h3>
      <ul>
        <li
          v-for="item in basicItems"
          :key="item.key"
          :class="{ critical: item.dailyNeed() > 0 && (item.key === 'food' || item.key === 'water') && isLow(item.key, item.dailyNeed()) }"
        >
          <span class="icon">{{ item.icon }}</span>
          <span class="label">{{ item.label }}</span>
          <span class="count">
            {{ resources[item.key] }}
            <span v-if="item.dailyNeed() > 0" class="need">/ {{ item.dailyNeed() }}</span>
          </span>
        </li>
      </ul>
    </section>

    <section>
      <h3>特殊资源</h3>
      <ul>
        <li v-for="item in specialItems" :key="item.key">
          <span class="icon">{{ item.icon }}</span>
          <span class="label">{{ item.label }}</span>
          <span class="count">{{ resources[item.key] }}</span>
        </li>
      </ul>
    </section>
  </aside>
</template>

<style scoped>
.resource-panel {
  background:
    linear-gradient(135deg, rgba(42, 31, 22, 0.92), rgba(13, 11, 9, 0.88));
  border: 1px solid rgba(205, 116, 50, 0.42);
  border-radius: 10px;
  padding: 1rem;
  color: var(--text);
}

h2 {
  margin: 0 0 0.25rem;
  font-size: 1.1rem;
  color: #f7d889;
}

.capacity,
.daily-need {
  margin: 0 0 0.5rem;
  font-size: 0.8rem;
  color: var(--text-muted);
}

.warnings {
  background: rgba(231, 76, 60, 0.08);
  border: 1px solid rgba(231, 76, 60, 0.25);
  border-radius: 8px;
  padding: 0.6rem 0.75rem;
  margin-bottom: 1rem;
}

.warning-item {
  margin: 0;
  font-size: 0.78rem;
  color: #e07060;
  line-height: 1.5;
}

.warning-item + .warning-item {
  margin-top: 0.25rem;
}

section + section {
  margin-top: 1rem;
}

h3 {
  margin: 0 0 0.5rem;
  font-size: 0.85rem;
  color: #cdbf9e;
  font-weight: 500;
}

ul {
  list-style: none;
  margin: 0;
  padding: 0;
}

li {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.4rem 0;
  border-bottom: 1px solid rgba(205, 116, 50, 0.16);
}

li:nth-child(odd) {
  background: rgba(0, 0, 0, 0.12);
}

li.critical {
  background: rgba(231, 76, 60, 0.06);
  border-radius: 4px;
  padding-left: 0.25rem;
  padding-right: 0.25rem;
}

.icon {
  width: 1.5rem;
  text-align: center;
}

.label {
  flex: 1;
  font-size: 0.9rem;
}

.count {
  font-weight: 600;
  font-variant-numeric: tabular-nums;
  color: #f7d889;
}

li.critical .count {
  color: #e74c3c;
}

.need {
  font-size: 0.75rem;
  color: var(--text-muted);
  font-weight: 400;
}
</style>
