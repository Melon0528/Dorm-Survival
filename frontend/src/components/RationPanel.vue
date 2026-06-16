<script setup lang="ts">
import { computed } from 'vue'
import type { Survivor } from '../types/game'
import { ROLE_ICONS } from '../types/game'

export interface RationPlan {
  foodRecipientIds: string[]
  waterRecipientIds: string[]
  medicineRecipientIds: string[]
}

const props = defineProps<{
  survivors: Survivor[]
  foodStock: number
  waterStock: number
  medicineStock: number
  modelValue: RationPlan
}>()

const emit = defineEmits<{
  'update:modelValue': [value: RationPlan]
}>()

const aliveSurvivors = computed(() => props.survivors.filter((s) => s.alive && s.inDorm))

const foodAssigned = computed(() => props.modelValue.foodRecipientIds.length)
const waterAssigned = computed(() => props.modelValue.waterRecipientIds.length)
const medicineAssigned = computed(() => props.modelValue.medicineRecipientIds.length)

const foodRemaining = computed(() => props.foodStock - foodAssigned.value)
const waterRemaining = computed(() => props.waterStock - waterAssigned.value)
const medicineRemaining = computed(() => props.medicineStock - medicineAssigned.value)

function hasFood(id: string) {
  return props.modelValue.foodRecipientIds.includes(id)
}

function hasWater(id: string) {
  return props.modelValue.waterRecipientIds.includes(id)
}

function hasMedicine(id: string) {
  return props.modelValue.medicineRecipientIds.includes(id)
}

function toggleFood(id: string) {
  const ids = [...props.modelValue.foodRecipientIds]
  const idx = ids.indexOf(id)
  if (idx >= 0) {
    ids.splice(idx, 1)
  } else if (foodRemaining.value > 0) {
    ids.push(id)
  }
  emit('update:modelValue', { ...props.modelValue, foodRecipientIds: ids })
}

function toggleWater(id: string) {
  const ids = [...props.modelValue.waterRecipientIds]
  const idx = ids.indexOf(id)
  if (idx >= 0) {
    ids.splice(idx, 1)
  } else if (waterRemaining.value > 0) {
    ids.push(id)
  }
  emit('update:modelValue', { ...props.modelValue, waterRecipientIds: ids })
}

function toggleMedicine(survivor: Survivor) {
  if (!canUseMedicine(survivor)) return
  const ids = [...props.modelValue.medicineRecipientIds]
  const idx = ids.indexOf(survivor.id)
  if (idx >= 0) {
    ids.splice(idx, 1)
  } else if (medicineRemaining.value > 0) {
    ids.push(survivor.id)
  }
  emit('update:modelValue', { ...props.modelValue, medicineRecipientIds: ids })
}

function feedAll() {
  const ids = aliveSurvivors.value.slice(0, props.foodStock).map((s) => s.id)
  emit('update:modelValue', { ...props.modelValue, foodRecipientIds: ids })
}

function waterAll() {
  const ids = aliveSurvivors.value.slice(0, props.waterStock).map((s) => s.id)
  emit('update:modelValue', { ...props.modelValue, waterRecipientIds: ids })
}

function clearAll() {
  emit('update:modelValue', { foodRecipientIds: [], waterRecipientIds: [], medicineRecipientIds: [] })
}

function canUseMedicine(survivor: Survivor) {
  return survivor.alive
    && survivor.inDorm
    && survivor.infectionStage !== '健康'
    && survivor.infectionStage !== '尸变'
}
</script>

<template>
  <section class="ration-panel">
    <header>
      <h2>今日口粮分配</h2>
      <p class="hint">类似《60秒》——资源不够所有人用，你必须决定谁吃、谁喝。</p>
    </header>

    <div class="stock-bar">
      <span class="stock food" :class="{ empty: foodRemaining <= 0 }">
        🍞 食物 剩余 {{ foodRemaining }} / {{ foodStock }}
        <em>(已分配 {{ foodAssigned }} 人)</em>
      </span>
      <span class="stock water" :class="{ empty: waterRemaining <= 0 }">
        💧 饮水 剩余 {{ waterRemaining }} / {{ waterStock }}
        <em>(已分配 {{ waterAssigned }} 人)</em>
      </span>
      <span class="stock medicine" :class="{ empty: medicineRemaining <= 0 }">
        💊 药品 剩余 {{ medicineRemaining }} / {{ medicineStock }}
        <em>(已用药 {{ medicineAssigned }} 人)</em>
      </span>
    </div>

    <div class="quick-actions">
      <button type="button" class="btn-mini" :disabled="foodStock === 0" @click="feedAll">
        尽量喂饱
      </button>
      <button type="button" class="btn-mini" :disabled="waterStock === 0" @click="waterAll">
        尽量供水
      </button>
      <button type="button" class="btn-mini ghost" @click="clearAll">清空</button>
    </div>

    <div class="member-list">
      <div
        v-for="s in survivors"
        :key="s.id"
        class="member-row"
        :class="{ dead: !s.alive }"
      >
        <div class="member-info">
          <span class="avatar">{{ ROLE_ICONS[s.role] ?? '👤' }}</span>
          <div>
            <strong>{{ s.name }}</strong>
            <span class="role">{{ s.roleDisplayName }}</span>
          </div>
        </div>

        <div v-if="s.alive && s.inDorm" class="toggles">
          <button
            type="button"
            class="toggle food"
            :class="{ on: hasFood(s.id), disabled: !hasFood(s.id) && foodRemaining <= 0 }"
            @click="toggleFood(s.id)"
          >
            🍞 {{ hasFood(s.id) ? '已分配' : '给食物' }}
          </button>
          <button
            type="button"
            class="toggle water"
            :class="{ on: hasWater(s.id), disabled: !hasWater(s.id) && waterRemaining <= 0 }"
            @click="toggleWater(s.id)"
          >
            💧 {{ hasWater(s.id) ? '已分配' : '给水' }}
          </button>
          <button
            type="button"
            class="toggle medicine"
            :class="{
              on: hasMedicine(s.id),
              disabled: !hasMedicine(s.id) && (!canUseMedicine(s) || medicineRemaining <= 0)
            }"
            @click="toggleMedicine(s)"
          >
            💊 {{ hasMedicine(s.id) ? '已用药' : '用药' }}
          </button>
        </div>
        <span v-else-if="s.alive" class="dead-label">外出搜刮中</span>
        <span v-else class="dead-label">已死亡</span>
      </div>
    </div>

    <p class="footer-note">
      未分到食物 -15 生命 · 未分到水 -10 生命 · 药品可清除潜伏期/发烧/恶化感染
    </p>
  </section>
</template>

<style scoped>
.ration-panel {
  background: var(--card-bg);
  border: 1px solid var(--accent);
  border-radius: 10px;
  padding: 0.8rem;
  margin-bottom: 0;
}

header h2 {
  margin: 0 0 0.25rem;
  font-size: 0.95rem;
  color: var(--accent);
}

.hint {
  margin: 0 0 0.55rem;
  font-size: 0.72rem;
  color: var(--text-muted);
}

.stock-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 0.45rem;
  margin-bottom: 0.5rem;
}

.stock {
  flex: 1;
  min-width: 160px;
  padding: 0.35rem 0.55rem;
  border-radius: 8px;
  font-size: 0.76rem;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid var(--border);
}

.stock em {
  display: block;
  font-size: 0.66rem;
  color: var(--text-muted);
  font-style: normal;
  margin-top: 0.15rem;
}

.stock.empty {
  border-color: rgba(231, 76, 60, 0.4);
  color: #e07060;
}

.quick-actions {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 0.55rem;
}

.btn-mini {
  padding: 0.28rem 0.6rem;
  font-size: 0.7rem;
  border-radius: 6px;
  background: rgba(200, 160, 80, 0.15);
  color: var(--accent);
  border: 1px solid var(--accent-dim);
}

.btn-mini:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.btn-mini.ghost {
  background: transparent;
  color: var(--text-muted);
  border-color: var(--border);
}

.member-list {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.member-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.6rem;
  padding: 0.42rem 0.55rem;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  border: 1px solid var(--border);
}

.member-row.dead {
  opacity: 0.45;
}

.member-info {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.avatar {
  font-size: 1.15rem;
}

.member-info strong {
  display: block;
  font-size: 0.8rem;
}

.role {
  font-size: 0.68rem;
  color: var(--text-muted);
}

.toggles {
  display: flex;
  gap: 0.4rem;
  flex-shrink: 0;
}

.toggle {
  padding: 0.3rem 0.48rem;
  font-size: 0.68rem;
  border-radius: 6px;
  border: 1px solid var(--border);
  background: rgba(255, 255, 255, 0.05);
  color: var(--text-muted);
  white-space: nowrap;
}

.toggle.on.food {
  background: rgba(39, 174, 96, 0.2);
  border-color: #27ae60;
  color: #2ecc71;
}

.toggle.on.water {
  background: rgba(52, 152, 219, 0.2);
  border-color: #3498db;
  color: #5dade2;
}

.toggle.on.medicine {
  background: rgba(155, 89, 182, 0.22);
  border-color: #9b59b6;
  color: #d7a6e8;
}

.toggle.disabled:not(.on) {
  opacity: 0.35;
  cursor: not-allowed;
}

.dead-label {
  font-size: 0.8rem;
  color: var(--text-muted);
}

.footer-note {
  margin: 0.55rem 0 0;
  font-size: 0.68rem;
  color: var(--text-muted);
  text-align: center;
}
</style>
