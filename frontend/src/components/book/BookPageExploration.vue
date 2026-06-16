<script setup lang="ts">
import { computed } from 'vue'
import type { ExplorationPlan, GameState } from '../../types/game'
import { CARRY_ITEMS, ROLE_ICONS } from '../../types/game'

const props = defineProps<{
  game: GameState
  exploration: ExplorationPlan
}>()

const emit = defineEmits<{
  'update:exploration': [value: ExplorationPlan]
}>()

const aliveSurvivors = computed(() => props.game.survivors.filter((s) => s.alive && s.inDorm))
const selectedSurvivor = computed(() =>
  props.game.survivors.find((s) => s.id === props.exploration.survivorId),
)
const selectedLocation = computed(() =>
  props.game.locations.find((loc) => loc.id === props.exploration.location),
)
const activeCount = computed(() => props.game.activeExpeditions.length)
const maxExpeditions = computed(() => props.game.unlockedDormRooms)
const canDispatch = computed(() => activeCount.value < maxExpeditions.value)
const nextLockedRoom = computed(() => props.game.dormRooms.find((room) => !room.unlocked))

function selectAction(actionType: ExplorationPlan['actionType']) {
  emit('update:exploration', {
    ...props.exploration,
    actionType,
    carriedItems: actionType === 'DORM_CLEARING' ? [] : props.exploration.carriedItems,
  })
}

function selectSurvivor(id: string) {
  emit('update:exploration', { ...props.exploration, survivorId: id })
}

function selectLocation(id: string) {
  emit('update:exploration', { ...props.exploration, location: id })
}

function toggleItem(key: string) {
  const items = [...props.exploration.carriedItems]
  const idx = items.indexOf(key)
  if (idx >= 0) {
    items.splice(idx, 1)
  } else if (canCarry(key)) {
    items.push(key)
  }
  emit('update:exploration', { ...props.exploration, carriedItems: items })
}

type CarryKey = 'battery' | 'toolbox' | 'medicine' | 'bandage'

function getStock(key: CarryKey) {
  return props.game.resources[key]
}

function canCarry(key: string) {
  if (!isCarryKey(key)) return false
  const count = props.exploration.carriedItems.filter((i) => i === key).length
  return count < getStock(key)
}

function isCarryKey(key: string): key is CarryKey {
  return ['battery', 'toolbox', 'medicine', 'bandage'].includes(key)
}

function stockCount(key: string) {
  return isCarryKey(key) ? getStock(key) : 0
}

function hasItem(key: string) {
  return props.exploration.carriedItems.includes(key)
}
</script>

<template>
  <div class="page-content">
    <h2 class="page-title">第 {{ game.day }} 天 · 第3页 · 外出搜刮</h2>
    <p class="page-desc">每解锁一间宿舍，就能同时派出一名成员。可以去校园搜刮，也可以清理本层宿舍扩大收留容量。</p>

    <section v-if="game.activeExpeditions.length" class="expedition-card">
      <h3>当前外出成员 · {{ activeCount }} / {{ maxExpeditions }}</h3>
      <p>
        已解锁 {{ game.unlockedDormRooms }} 间宿舍，最多可同时派出 {{ maxExpeditions }} 人。
      </p>
      <ul>
        <li v-for="expedition in game.activeExpeditions" :key="expedition.survivorId">
          {{ expedition.survivorName }}（{{ expedition.roleDisplayName }}）
          正在 {{ expedition.locationName }}
          <span v-if="expedition.actionType === 'DORM_CLEARING'">排查 {{ game.currentFloor }}0{{ expedition.clearingRoomNumber }} 宿舍</span>
          <span v-else>搜刮物资</span>
          ，还需 {{ expedition.daysRemaining }} 天。
        </li>
      </ul>
    </section>

    <template v-if="canDispatch">
    <div class="selection-summary">
      <strong>当前选择：</strong>
      <span>{{ exploration.actionType === 'DORM_CLEARING' ? '清理宿舍' : '校园搜刮' }}</span>
      <span>{{ selectedSurvivor?.name ?? '未选择成员' }}</span>
      <span v-if="exploration.actionType === 'CAMPUS_SEARCH'">
        {{ selectedLocation ? `${selectedLocation.name} · ${selectedLocation.searchDays ?? 1} 天` : '未选择地点' }}
      </span>
      <span v-else>
        {{ nextLockedRoom ? `${nextLockedRoom.roomLabel} 宿舍 · 当前 ${nextLockedRoom.clearingProgress}%` : '本层已清理完毕' }}
      </span>
      <span v-if="exploration.actionType === 'CAMPUS_SEARCH'">携带 {{ exploration.carriedItems.length }} 件道具</span>
    </div>

    <section>
      <h3>1. 选择行动</h3>
      <div class="action-grid">
        <button
          type="button"
          class="action-btn"
          :class="{ active: exploration.actionType === 'CAMPUS_SEARCH' }"
          @click="selectAction('CAMPUS_SEARCH')"
        >
          校园搜刮
          <small>前往食堂、超市等地点获取物资</small>
        </button>
        <button
          type="button"
          class="action-btn"
          :class="{ active: exploration.actionType === 'DORM_CLEARING' }"
          :disabled="!nextLockedRoom"
          @click="selectAction('DORM_CLEARING')"
        >
          清理宿舍
          <small>楼梯间有大门，逐间清理可解锁床位</small>
        </button>
      </div>
    </section>

    <section>
      <h3>2. 选择行动成员</h3>
      <div class="pick-grid">
        <button
          v-for="s in aliveSurvivors"
          :key="s.id"
          type="button"
          class="pick-btn"
          :class="{ active: exploration.survivorId === s.id }"
          @click="selectSurvivor(s.id)"
        >
          {{ ROLE_ICONS[s.role] }} {{ s.name }}
          <small>战{{ s.effectiveCombat }} 体{{ s.effectiveStamina }}</small>
        </button>
      </div>
    </section>

    <section v-if="exploration.actionType === 'CAMPUS_SEARCH'">
      <h3>3. 选择目的地</h3>
      <div class="location-grid">
        <button
          v-for="loc in game.locations"
          :key="loc.id"
          type="button"
          class="loc-btn"
          :class="{ active: exploration.location === loc.id }"
          @click="selectLocation(loc.id)"
        >
          <strong>{{ loc.name }}</strong>
          <span>{{ loc.trait }}</span>
          <small>耗时 {{ loc.searchDays ?? 1 }} 天</small>
          <em>危险 {{ '★'.repeat(loc.danger) }}{{ '☆'.repeat(4 - loc.danger) }}</em>
        </button>
      </div>
    </section>

    <section v-else class="clearing-info">
      <h3>3. 清理进度</h3>
      <p>这是一栋校宿舍，一层楼共有 5 间房。每层楼梯之间都有大门，清理完房间后能把丧尸隔在门外，并解锁新的宿舍容量。</p>
      <div v-if="nextLockedRoom" class="room-progress">
        <strong>{{ nextLockedRoom.roomLabel }} 宿舍</strong>
        <span>{{ nextLockedRoom.clearingProgress }}%</span>
      </div>
      <p v-else>本层所有宿舍都已经清理完毕。</p>
    </section>

    <section v-if="exploration.actionType === 'CAMPUS_SEARCH'">
      <h3>4. 携带特殊道具（可选，会消耗库存）</h3>
      <div class="item-grid">
        <button
          v-for="item in CARRY_ITEMS"
          :key="item.key"
          type="button"
          class="item-btn"
          :class="{ active: hasItem(item.key), disabled: !hasItem(item.key) && !canCarry(item.key) }"
          @click="toggleItem(item.key)"
        >
          {{ item.icon }} {{ item.label }}
          <small>库存 {{ stockCount(item.key) }}</small>
        </button>
      </div>
    </section>
    </template>
    <p v-else class="empty">今日可用派遣名额已满，可以直接进入宿舍事件。</p>
  </div>
</template>

<style scoped>
.page-content { padding: 0.15rem 0; }
.page-title { margin: 0 0 0.25rem; color: var(--accent); font-size: 1.05rem; }
.page-desc { margin: 0 0 0.65rem; color: var(--text-muted); font-size: 0.8rem; }
section { margin-bottom: 0.8rem; }
section h3 { margin: 0 0 0.4rem; font-size: 0.82rem; color: var(--text-muted); }
.pick-grid, .location-grid, .item-grid, .action-grid {
  display: grid; gap: 0.38rem;
}
.pick-grid { grid-template-columns: repeat(auto-fill, minmax(110px, 1fr)); }
.location-grid { grid-template-columns: repeat(auto-fill, minmax(145px, 1fr)); }
.item-grid { grid-template-columns: repeat(auto-fill, minmax(100px, 1fr)); }
.action-grid { grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); }
.pick-btn, .loc-btn, .item-btn, .action-btn {
  text-align: left; padding: 0.45rem 0.55rem;
  background: rgba(0,0,0,0.25); border: 1px solid var(--border);
  border-radius: 8px; color: var(--text); cursor: pointer;
  font-size: 0.78rem;
}
.pick-btn small, .item-btn small, .action-btn small { display: block; font-size: 0.64rem; color: var(--text-muted); margin-top: 0.12rem; }
.loc-btn strong { display: block; font-size: 0.78rem; }
.loc-btn span { display: block; font-size: 0.66rem; color: var(--text-muted); margin: 0.1rem 0; }
.loc-btn small { display: block; font-size: 0.64rem; color: #f0c77a; margin-bottom: 0.1rem; }
.loc-btn em { font-size: 0.64rem; color: #e07060; font-style: normal; }
.pick-btn.active, .loc-btn.active, .item-btn.active, .action-btn.active {
  border-color: var(--accent);
  background: rgba(200,160,80,0.22);
  box-shadow: inset 0 0 0 1px rgba(247, 216, 137, 0.24);
}
.action-btn:disabled { opacity: 0.45; cursor: not-allowed; }
.item-btn.disabled:not(.active) { opacity: 0.35; cursor: not-allowed; }
.selection-summary {
  display: flex;
  flex-wrap: wrap;
  gap: 0.45rem;
  align-items: center;
  margin-bottom: 0.75rem;
  padding: 0.55rem 0.65rem;
  border: 1px solid rgba(205, 116, 50, 0.35);
  border-radius: 8px;
  background: rgba(0,0,0,0.24);
  color: var(--text);
  font-size: 0.78rem;
}
.selection-summary span {
  padding: 0.16rem 0.42rem;
  border-radius: 999px;
  background: rgba(200,160,80,0.14);
}
.expedition-card {
  padding: 0.9rem;
  border: 1px solid rgba(205, 116, 50, 0.42);
  border-radius: 10px;
  background: rgba(0,0,0,0.28);
}
.expedition-card p {
  margin: 0.35rem 0;
  color: var(--text);
}
.expedition-card small {
  color: var(--text-muted);
}
.expedition-card ul { margin: 0.35rem 0 0; padding-left: 1.1rem; }
.expedition-card li { line-height: 1.5; font-size: 0.78rem; }
.clearing-info {
  padding: 0.65rem;
  border: 1px dashed rgba(205, 116, 50, 0.4);
  border-radius: 8px;
  background: rgba(0,0,0,0.18);
}
.clearing-info p { margin: 0.3rem 0; font-size: 0.76rem; color: var(--text-muted); line-height: 1.5; }
.room-progress {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  padding: 0.45rem 0.55rem;
  border-radius: 8px;
  background: rgba(200,160,80,0.16);
}
.empty { color: var(--text-muted); font-style: italic; }
</style>
