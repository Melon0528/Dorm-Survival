<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import type { ExplorationPlan, GameState, PageSubmit, RationPlan } from '../types/game'
import { BOOK_PAGES } from '../types/game'
import BookPageSettlement from './book/BookPageSettlement.vue'
import BookPageRation from './book/BookPageRation.vue'
import BookPageExploration from './book/BookPageExploration.vue'
import BookPageEvent from './book/BookPageEvent.vue'

const props = defineProps<{
  game: GameState
  loading: boolean
  error: string | null
  flipDirection: 'next' | 'prev'
}>()

const emit = defineEmits<{
  next: [submit?: PageSubmit]
  prev: []
  refresh: []
  newGame: []
}>()

const rationPlan = ref<RationPlan>({ foodRecipientIds: [], waterRecipientIds: [], medicineRecipientIds: [] })
const exploration = ref<ExplorationPlan>({
  actionType: 'CAMPUS_SEARCH',
  survivorId: '',
  location: '',
  carriedItems: [],
})
const eventChoice = ref<number | null>(null)
const animating = ref(false)

watch(
  () => props.game.bookPage,
  (page, oldPage) => {
    if (page === 2 && oldPage !== 2) {
      rationPlan.value = { foodRecipientIds: [], waterRecipientIds: [], medicineRecipientIds: [] }
    }
    if (page === 3 && oldPage !== 3) {
      const first = props.game.survivors.find((s) => s.alive && s.inDorm)
      exploration.value = {
        actionType: 'CAMPUS_SEARCH',
        survivorId: first?.id ?? '',
        location: props.game.locations[0]?.id ?? '',
        carriedItems: [],
      }
    }
    if (page === 4 && oldPage !== 4) {
      eventChoice.value = null
    }
    animating.value = true
    setTimeout(() => { animating.value = false }, 600)
  },
)

const isLastPage = computed(() => props.game.bookPage === 4)
const hasBookData = computed(() => Number.isInteger(props.game.bookPage) && props.game.bookPage >= 1)
const hasLockedDormRoom = computed(() => props.game.dormRooms.some((room) => !room.unlocked))

const nextLabel = computed(() => {
  if (isLastPage.value) return '下一天 →'
  return '下一页 →'
})

function handleNext() {
  const page = props.game.bookPage
  if (page === 2) {
    emit('next', { ration: { ...rationPlan.value } })
  } else if (page === 3) {
    if (props.game.activeExpeditions.length >= props.game.unlockedDormRooms) {
      emit('next')
      return
    }
    if (!exploration.value.survivorId) return
    if (exploration.value.actionType === 'CAMPUS_SEARCH' && !exploration.value.location) return
    emit('next', { exploration: { ...exploration.value } })
  } else if (page === 4) {
    if (eventChoice.value === null) return
    emit('next', { eventChoiceIndex: eventChoice.value })
  } else {
    emit('next')
  }
}

const canNext = computed(() => {
  if (!hasBookData.value) return false
  if (props.loading || props.game.gameOver) return false
  if (props.game.bookPage === 3) {
    if (props.game.activeExpeditions.length >= props.game.unlockedDormRooms) return true
    if (!exploration.value.survivorId) return false
    if (exploration.value.actionType === 'DORM_CLEARING') return hasLockedDormRoom.value
    return !!exploration.value.location
  }
  if (props.game.bookPage === 4) {
    return eventChoice.value !== null
  }
  return true
})
</script>

<template>
  <div class="book-game">
    <header class="book-header">
      <div class="title-area">
        <h1>宿舍求生</h1>
        <span class="sub">求生日记 · 第 {{ game.day }} / {{ game.maxDays }} 天</span>
      </div>
      <div class="page-tabs">
        <span
          v-for="p in BOOK_PAGES"
          :key="p.num"
          class="tab"
          :class="{ active: game.bookPage === p.num, done: game.bookPage > p.num }"
        >
          {{ p.num }}. {{ p.label }}
        </span>
      </div>
      <p class="narrative">{{ game.narrative }}</p>
      <p v-if="game.gameOver && game.ending" class="ending">🎬 {{ game.ending }}</p>
    </header>

    <div
      v-if="hasBookData"
      class="book"
      :class="[flipDirection, { animating }]"
    >
      <div class="book-spine" />
      <div class="book-page">
        <div class="page-inner">
          <BookPageSettlement v-if="game.bookPage === 1" :game="game" />
          <BookPageRation
            v-else-if="game.bookPage === 2"
            :game="game"
            :ration-plan="rationPlan"
            @update:ration-plan="rationPlan = $event"
          />
          <BookPageExploration
            v-else-if="game.bookPage === 3"
            :game="game"
            :exploration="exploration"
            @update:exploration="exploration = $event"
          />
          <BookPageEvent
            v-else-if="game.bookPage === 4"
            :game="game"
            :selected-choice="eventChoice"
            @update:selected-choice="eventChoice = $event"
          />
        </div>
      </div>
    </div>

    <div v-else class="book book-missing">
      <div class="book-spine" />
      <div class="book-page">
        <div class="page-inner missing-inner">
          <h2>流程书数据未加载</h2>
          <p>当前 8080 端口返回的是旧版后端数据，没有 <code>bookPage</code> 字段，所以流程书无法显示内容。</p>
          <p>请先运行 <code>stop.bat</code>，再运行 <code>start.bat</code>。新版启动脚本已经改成会自动停止旧服务。</p>
          <button type="button" class="btn-primary" :disabled="loading" @click="emit('newGame')">
            重新连接
          </button>
        </div>
      </div>
    </div>

    <nav class="book-nav">
      <button
        type="button"
        class="btn-secondary"
        :disabled="loading || game.bookPage <= 1 || game.gameOver"
        @click="emit('prev')"
      >
        ← 上一页
      </button>
      <button
        type="button"
        class="btn-primary"
        :disabled="!canNext"
        @click="handleNext"
      >
        {{ nextLabel }}
      </button>
      <button type="button" class="btn-secondary" :disabled="loading" @click="emit('refresh')">
        刷新
      </button>
      <button type="button" class="btn-secondary" :disabled="loading" @click="emit('newGame')">
        新游戏
      </button>
    </nav>

    <p v-if="error" class="error">{{ error }}</p>
  </div>
</template>

<style scoped>
.book-game {
  height: 100%;
  max-width: 1060px;
  margin: 0 auto;
  padding: 0.45rem 1rem 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.book-header {
  text-align: center;
  margin-bottom: 0.75rem;
  flex: 0 0 auto;
}

.title-area h1 {
  margin: 0;
  font-size: 1.35rem;
  letter-spacing: 0.12em;
}

.sub {
  font-size: 0.85rem;
  color: var(--text-muted);
}

.page-tabs {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 0.4rem;
  margin: 0.45rem 0 0.35rem;
}

.tab {
  font-size: 0.78rem;
  padding: 0.3rem 0.65rem;
  border-radius: 999px;
  background: rgba(255,255,255,0.04);
  color: var(--text-muted);
  border: 1px solid transparent;
}

.tab.active {
  border-color: var(--accent);
  color: var(--accent);
  background: rgba(200,160,80,0.1);
}

.tab.done {
  color: #6fcf85;
}

.narrative {
  font-size: 0.78rem;
  color: var(--text-muted);
  margin: 0;
}

.ending {
  color: #6fcf85;
  font-weight: 600;
  margin-top: 0.5rem;
}

.book {
  position: relative;
  perspective: 1800px;
  flex: 1 1 auto;
  min-height: 0;
}

.book-spine {
  position: absolute;
  left: 0; top: 0; bottom: 0;
  width: 12px;
  background: linear-gradient(90deg, #3d2b1f, #5c4033);
  border-radius: 4px 0 0 4px;
  box-shadow: inset -2px 0 6px rgba(0,0,0,0.4);
  z-index: 2;
}

.book-page {
  margin-left: 8px;
  height: 100%;
  min-height: 0;
  background:
    radial-gradient(circle at 20% 15%, rgba(90, 59, 36, 0.08), transparent 30%),
    linear-gradient(135deg, #e6d1a5 0%, #c9b184 54%, #9d7f52 100%);
  color: #2c2416;
  border-radius: 2px 8px 8px 2px;
  box-shadow:
    4px 4px 20px rgba(0,0,0,0.45),
    inset 0 0 40px rgba(139, 90, 43, 0.08);
  transform-origin: left center;
  transition: transform 0.55s ease, opacity 0.35s ease;
}

.book.animating.next .book-page {
  animation: pageFlipNext 0.55s ease;
}

.book.animating.prev .book-page {
  animation: pageFlipPrev 0.55s ease;
}

@keyframes pageFlipNext {
  0% { transform: rotateY(0deg); opacity: 1; }
  45% { transform: rotateY(-12deg); opacity: 0.7; }
  100% { transform: rotateY(0deg); opacity: 1; }
}

@keyframes pageFlipPrev {
  0% { transform: rotateY(0deg); }
  45% { transform: rotateY(8deg); }
  100% { transform: rotateY(0deg); }
}

.page-inner {
  height: 100%;
  min-height: 0;
  overflow: auto;
  padding: 1rem 1.35rem 1rem 1.65rem;
}

.page-inner :deep(.ration-panel) {
  border-color: #c4a574;
  background: rgba(0,0,0,0.22);
  color: var(--text);
}

.page-inner :deep(.log-book) {
  background: rgba(0,0,0,0.22);
  border-color: rgba(205, 116, 50, 0.35);
  color: var(--text);
}

.book-nav {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-top: 0.75rem;
  flex: 0 0 auto;
}

.missing-inner h2 {
  margin-top: 0;
  color: var(--accent);
}

.missing-inner code {
  padding: 0.08rem 0.28rem;
  border-radius: 4px;
  background: rgba(92, 64, 51, 0.14);
}

.error {
  text-align: center;
  color: #e74c3c;
  margin-top: 1rem;
}

</style>
