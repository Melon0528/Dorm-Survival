<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useGame } from './composables/useGame'
import BookGame from './components/BookGame.vue'
import ResourcePanel from './components/ResourcePanel.vue'
import type { PageSubmit, Survivor } from './types/game'

type Panel = 'characters' | 'resources' | 'recruits' | 'book'

const {
  game,
  loading,
  error,
  aliveCount,
  flipDirection,
  startNewGame,
  refresh,
  goNextPage,
  goPrevPage,
  acceptPendingRecruit,
  rejectPendingRecruit,
} = useGame()

const activePanel = ref<Panel | null>(null)
const isFullscreen = ref(false)
const dayTransitionDay = ref<number | null>(null)
let dayTransitionTimer: ReturnType<typeof setTimeout> | null = null
const backgroundStyle = computed(() => ({
  '--scene-bg': `url('${game.value?.backgroundImage ?? '/backgrounds/default.png'}')`,
}))

function onNext(submit?: PageSubmit) {
  goNextPage(submit)
}

function avatarSrc(survivor: Survivor) {
  const avatars: Record<string, string> = {
    PROGRAMMER: '/avatars/programmer.svg',
    ATHLETE: '/avatars/athlete.svg',
    SCHOLAR: '/avatars/scholar.svg',
    SOCIALITE: '/avatars/socialite.svg',
  }
  return avatars[survivor.role] ?? '/avatars/programmer.svg'
}

async function toggleFullscreen() {
  if (!document.fullscreenElement) {
    await document.documentElement.requestFullscreen()
  } else {
    await document.exitFullscreen()
  }
}

function syncFullscreen() {
  isFullscreen.value = !!document.fullscreenElement
}

function showDayTransition(day: number) {
  if (dayTransitionTimer) {
    clearTimeout(dayTransitionTimer)
  }

  dayTransitionDay.value = day
  dayTransitionTimer = setTimeout(() => {
    dayTransitionDay.value = null
    dayTransitionTimer = null
  }, 3000)
}

watch(
  () => game.value?.day,
  (day, oldDay) => {
    if (day === undefined || oldDay === undefined || day <= oldDay) return

    activePanel.value = null
    showDayTransition(day)
  },
)

onMounted(() => {
  startNewGame()
  document.addEventListener('fullscreenchange', syncFullscreen)
})

onUnmounted(() => {
  document.removeEventListener('fullscreenchange', syncFullscreen)
  if (dayTransitionTimer) {
    clearTimeout(dayTransitionTimer)
  }
})
</script>

<template>
  <div class="app">
    <main class="home" :style="backgroundStyle">
      <header v-if="game" class="home-header">
        <div>
          <h1>宿舍求生</h1>
          <p>Zombie Dorm · 第 {{ game.day }} / {{ game.maxDays }} 天</p>
        </div>
        <div class="top-actions">
          <button class="btn-secondary compact" type="button" @click="toggleFullscreen">
            {{ isFullscreen ? '退出全屏' : '全屏显示' }}
          </button>
          <button class="btn-secondary compact" :disabled="loading" type="button" @click="startNewGame">
            新游戏
          </button>
        </div>
      </header>

      <nav v-if="!activePanel" class="main-actions" aria-label="主菜单">
        <button
          class="menu-btn"
          :class="{ active: activePanel === 'characters' }"
          :disabled="!game"
          @click="activePanel = 'characters'"
        >
          查看成员状态
        </button>
        <button
          class="menu-btn"
          :class="{ active: activePanel === 'resources' }"
          :disabled="!game"
          @click="activePanel = 'resources'"
        >
          查看剩余物资
        </button>
        <button
          class="menu-btn"
          :class="{ active: activePanel === 'recruits' }"
          :disabled="!game"
          @click="activePanel = 'recruits'"
        >
          收留幸存者
          <small v-if="game?.pendingRecruits.length">{{ game.pendingRecruits.length }}</small>
        </button>
        <button
          class="menu-btn"
          :class="{ active: activePanel === 'book' }"
          :disabled="!game"
          @click="activePanel = 'book'"
        >
          打开流程书
        </button>
      </nav>

      <section v-if="game && activePanel === 'characters'" class="floating-panel character-panel">
        <button class="panel-close" type="button" aria-label="关闭弹窗" @click="activePanel = null">
          ×
        </button>
        <div class="panel-title">
          <h2>宿舍成员</h2>
          <span>{{ aliveCount }} / 4 存活</span>
        </div>

        <div class="character-grid">
          <article
            v-for="s in game.survivors"
            :key="s.id"
            class="character-card"
            :class="{ dead: !s.alive }"
          >
            <img class="avatar" :src="avatarSrc(s)" :alt="`${s.name}头像`">
            <div class="character-info">
              <div class="name-row">
                <h3>{{ s.name }}</h3>
                <span>{{ s.roleDisplayName }}</span>
              </div>
              <p class="trait">{{ s.trait }}</p>
              <div class="status-row">
                <span :class="{ danger: s.hungerDays > 0 }">🍞 {{ s.hungerStatus }}</span>
                <span :class="{ danger: s.thirstDays > 0 }">💧 {{ s.thirstStatus }}</span>
                <span :class="{ danger: s.infectionStage !== '健康' }">🧬 {{ s.infectionStage }}</span>
              </div>
              <div class="stats">
                <span>体力 {{ s.effectiveStamina }}</span>
                <span>智力 {{ s.intelligence }}</span>
                <span>战斗 {{ s.effectiveCombat }}</span>
                <span>生命 {{ s.health }}/{{ s.maxHealth }}</span>
              </div>
              <p class="message">{{ s.inDorm ? s.statusMessage : `外出中 · ${s.statusMessage}` }}</p>
            </div>
          </article>
        </div>
      </section>

      <section v-else-if="game && activePanel === 'resources'" class="floating-panel resources-panel">
        <button class="panel-close" type="button" aria-label="关闭弹窗" @click="activePanel = null">
          ×
        </button>
        <div class="panel-title">
          <h2>剩余物资</h2>
          <span>基础资源与特殊物资</span>
        </div>
        <ResourcePanel
          :resources="game.resources"
          :daily-food-need="game.dailyFoodNeed"
          :daily-water-need="game.dailyWaterNeed"
          :resource-warnings="game.resourceWarnings"
          :alive-count="aliveCount"
        />
        <div class="resource-summary">
          <p>基础：食物 {{ game.resources.food }} · 饮用水 {{ game.resources.water }} · 药品 {{ game.resources.medicine }} · 绷带 {{ game.resources.bandage }}</p>
          <p>特殊：电池 {{ game.resources.battery }} · 工具箱 {{ game.resources.toolbox }} · 零件 {{ game.resources.parts }} · 汽油 {{ game.resources.gasoline }}</p>
        </div>
      </section>

      <section v-else-if="game && activePanel === 'recruits'" class="floating-panel recruits-panel">
        <button class="panel-close" type="button" aria-label="关闭弹窗" @click="activePanel = null">
          ×
        </button>
        <div class="panel-title">
          <h2>收留幸存者</h2>
          <span>床位 {{ game.dormOccupancy }} / {{ game.dormCapacity }} · 已解锁 {{ game.unlockedDormRooms }} 间宿舍</span>
        </div>

        <div class="dorm-progress">
          <article
            v-for="room in game.dormRooms"
            :key="room.roomLabel"
            class="room-card"
            :class="{ unlocked: room.unlocked }"
          >
            <strong>{{ room.roomLabel }}</strong>
            <span>{{ room.unlocked ? '已解锁' : `${room.clearingProgress}%` }}</span>
          </article>
        </div>

        <p class="recruit-tip">
          这层宿舍楼共有 5 间房。楼梯间之间有大门，派人一间一间清理后，才能安全扩大收留容量。
        </p>

        <div v-if="game.pendingRecruits.length" class="recruit-list">
          <article
            v-for="recruit in game.pendingRecruits"
            :key="recruit.id"
            class="recruit-card"
          >
            <div>
              <h3>{{ recruit.survivor.name }}</h3>
              <span>{{ recruit.source }} · {{ recruit.survivor.roleDisplayName }}</span>
            </div>
            <p>{{ recruit.survivor.trait }}</p>
            <div class="stats">
              <span>体力 {{ recruit.survivor.stamina }}</span>
              <span>智力 {{ recruit.survivor.intelligence }}</span>
              <span>战斗 {{ recruit.survivor.combat }}</span>
              <span>生命 {{ recruit.survivor.health }}/{{ recruit.survivor.maxHealth }}</span>
              <span>感染 {{ recruit.survivor.infectionStage }}</span>
            </div>
            <div class="recruit-actions">
              <button
                class="btn-primary compact"
                type="button"
                :disabled="loading || game.dormOccupancy >= game.dormCapacity"
                @click="acceptPendingRecruit(recruit.id)"
              >
                收留
              </button>
              <button
                class="btn-secondary compact"
                type="button"
                :disabled="loading"
                @click="rejectPendingRecruit(recruit.id)"
              >
                拒绝
              </button>
            </div>
          </article>
        </div>
        <p v-else class="empty-panel">暂无待收留幸存者。可以通过敲门事件、走廊交涉或社牛广播遇到新人。</p>
      </section>

      <section v-else-if="game && activePanel === 'book'" class="floating-panel book-panel">
        <button class="panel-close" type="button" aria-label="关闭弹窗" @click="activePanel = null">
          ×
        </button>
        <div class="panel-title">
          <h2>流程书</h2>
          <span>结算 · 分配 · 出行 · 事件 · 下一天</span>
        </div>
        <BookGame
          :game="game"
          :loading="loading"
          :error="error"
          :flip-direction="flipDirection"
          @next="onNext"
          @prev="goPrevPage"
          @refresh="refresh"
          @new-game="startNewGame"
        />
      </section>

      <p v-if="error && activePanel !== 'book'" class="error">{{ error }}</p>
      <button v-if="error && !game" class="retry-btn btn-primary" @click="startNewGame">重试连接</button>
      <p v-if="loading" class="loading-tip">处理中...</p>

      <Transition name="day-curtain">
        <div v-if="dayTransitionDay !== null" class="day-transition" role="status" aria-live="polite">
          <div class="day-transition-card">
            <strong>第 {{ dayTransitionDay }} 天</strong>
          </div>
        </div>
      </Transition>
    </main>
  </div>
</template>

<style scoped>
.app {
  height: 100vh;
  overflow: hidden;
}

.home {
  position: relative;
  z-index: 0;
  height: 100vh;
  overflow: hidden;
  padding: 1rem 1.25rem 5.4rem;
}

.home::before {
  content: '';
  position: fixed;
  inset: 0;
  z-index: -1;
  background-image: var(--scene-bg);
  background-size: cover;
  background-position: center center;
  background-repeat: no-repeat;
  transform: scale(1.02);
}

.home-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 1rem;
  color: #f6f1e8;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.65);
}

.home-header h1 {
  margin: 0;
  font-size: clamp(1.45rem, 2.5vw, 2rem);
  letter-spacing: 0.14em;
}

.home-header p {
  margin: 0.25rem 0 0;
  color: #f1dca8;
}

.compact {
  padding: 0.45rem 0.85rem;
}

.top-actions {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.main-actions {
  position: fixed;
  left: 1.4rem;
  top: 50%;
  transform: translateY(-50%);
  z-index: 20;
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
}

.menu-btn {
  width: 168px;
  padding: 0.82rem 1.1rem;
  border: 1px solid rgba(217, 139, 66, 0.75);
  border-radius: 8px;
  background:
    linear-gradient(180deg, rgba(63, 46, 31, 0.88), rgba(26, 20, 15, 0.9));
  color: #fff4d5;
  font-weight: 700;
  letter-spacing: 0.04em;
  box-shadow:
    inset 0 0 0 1px rgba(255, 226, 168, 0.08),
    0 8px 22px rgba(0, 0, 0, 0.42);
  text-transform: none;
}

.menu-btn.active,
.menu-btn:hover {
  background: rgba(200, 160, 80, 0.9);
  color: #1f160c;
}

.menu-btn:disabled {
  opacity: 0.55;
  cursor: wait;
}

.menu-btn small {
  display: inline-flex;
  min-width: 1.25rem;
  height: 1.25rem;
  margin-left: 0.35rem;
  align-items: center;
  justify-content: center;
  border-radius: 999px;
  background: #f7d889;
  color: #1f160c;
  font-size: 0.72rem;
}

.floating-panel {
  position: relative;
  width: min(980px, calc(100vw - 2.5rem));
  height: min(640px, calc(100vh - 8.6rem));
  margin: 1.2rem auto 0;
  padding: 1rem;
  overflow: hidden;
  border: 1px solid rgba(205, 116, 50, 0.55);
  border-radius: 10px;
  background:
    linear-gradient(135deg, rgba(46, 33, 22, 0.86), rgba(15, 13, 11, 0.82));
  box-shadow: 0 14px 40px rgba(0, 0, 0, 0.45);
  backdrop-filter: blur(1px);
}

.panel-close {
  position: absolute;
  top: 0.6rem;
  right: 0.7rem;
  z-index: 5;
  width: 2rem;
  height: 2rem;
  padding: 0;
  border: 1px solid rgba(205, 116, 50, 0.55);
  border-radius: 6px;
  background:
    linear-gradient(180deg, rgba(91, 47, 28, 0.95), rgba(31, 22, 16, 0.95));
  color: #f7d889;
  font-size: 1.3rem;
  line-height: 1;
  font-weight: 700;
  box-shadow: 0 6px 14px rgba(0, 0, 0, 0.35);
}

.panel-close:hover {
  background: rgba(154, 63, 37, 0.95);
  color: #fff4d5;
}

.panel-title {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  gap: 1rem;
  margin-bottom: 1rem;
  padding-right: 2.4rem;
}

.panel-title h2 {
  margin: 0;
  color: #f7d889;
}

.panel-title span {
  color: #ddd2bd;
  font-size: 0.88rem;
}

.character-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(300px, 1fr));
  gap: 0.75rem;
  height: calc(100% - 2.6rem);
  overflow: auto;
  padding-right: 0.25rem;
}

.character-card {
  display: grid;
  grid-template-columns: 76px 1fr;
  gap: 0.8rem;
  padding: 0.78rem;
  border: 1px solid rgba(211, 126, 63, 0.22);
  border-radius: 8px;
  background: rgba(0, 0, 0, 0.36);
}

.character-card.dead {
  opacity: 0.52;
  filter: grayscale(0.8);
}

.avatar {
  width: 76px;
  height: 76px;
  border-radius: 10px;
  object-fit: cover;
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.4);
}

.name-row {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  gap: 0.7rem;
}

.name-row h3 {
  margin: 0;
  color: #fff4d5;
}

.name-row span,
.trait,
.message {
  color: #d8c9aa;
  font-size: 0.84rem;
}

.trait {
  margin: 0.25rem 0 0.65rem;
}

.status-row,
.stats {
  display: flex;
  gap: 0.45rem;
  flex-wrap: wrap;
  margin-bottom: 0.55rem;
}

.status-row span,
.stats span {
  padding: 0.25rem 0.45rem;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.08);
  color: #f0e7d4;
  font-size: 0.78rem;
}

.status-row .danger {
  background: rgba(231, 76, 60, 0.22);
  color: #ffb1a8;
}

.message {
  margin: 0;
}

.resources-panel :deep(.resource-panel) {
  height: calc(100% - 5rem);
  overflow: auto;
  background:
    linear-gradient(135deg, rgba(35, 26, 18, 0.92), rgba(12, 10, 8, 0.85));
  border-color: rgba(205, 116, 50, 0.4);
}

.resource-summary {
  margin-top: 0.75rem;
  color: #f0e7d4;
  font-size: 0.9rem;
}

.resource-summary p {
  margin: 0.35rem 0;
}

.recruits-panel {
  overflow: auto;
}

.dorm-progress {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(110px, 1fr));
  gap: 0.5rem;
  margin-bottom: 0.75rem;
}

.room-card {
  display: flex;
  justify-content: space-between;
  gap: 0.5rem;
  padding: 0.55rem 0.65rem;
  border: 1px solid rgba(205, 116, 50, 0.28);
  border-radius: 8px;
  background: rgba(0, 0, 0, 0.3);
  color: #d8c9aa;
}

.room-card.unlocked {
  border-color: rgba(111, 207, 133, 0.45);
  color: #bff0c9;
}

.recruit-tip,
.empty-panel {
  color: #d8c9aa;
  font-size: 0.88rem;
  line-height: 1.6;
}

.recruit-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 0.75rem;
  margin-top: 0.85rem;
}

.recruit-card {
  padding: 0.85rem;
  border: 1px solid rgba(205, 116, 50, 0.34);
  border-radius: 10px;
  background: rgba(0, 0, 0, 0.34);
}

.recruit-card h3 {
  margin: 0;
  color: #fff4d5;
}

.recruit-card p {
  margin: 0.45rem 0 0.65rem;
  color: #d8c9aa;
  font-size: 0.84rem;
}

.recruit-card > div:first-child {
  display: flex;
  justify-content: space-between;
  gap: 0.75rem;
  align-items: baseline;
}

.recruit-card > div:first-child span {
  color: #f0c77a;
  font-size: 0.8rem;
}

.recruit-actions {
  display: flex;
  gap: 0.5rem;
  margin-top: 0.75rem;
}

.book-panel {
  display: flex;
  flex-direction: column;
}

.book-panel :deep(.book-game) {
  flex: 1 1 auto;
  min-height: 0;
  width: 100%;
  max-width: none;
  padding: 0;
}

.book-panel :deep(.book-header) {
  margin-bottom: 0.55rem;
}

.book-panel :deep(.book-page) {
  background:
    radial-gradient(circle at 18% 12%, rgba(171, 109, 48, 0.12), transparent 32%),
    linear-gradient(135deg, #6d5330 0%, #3a2a1b 55%, #18120d 100%);
  color: #f0e3c6;
  border: 1px solid rgba(205, 116, 50, 0.45);
}

.book-panel :deep(.page-inner),
.book-panel :deep(.missing-inner) {
  color: #f0e3c6;
}

.book-panel :deep(.page-title),
.book-panel :deep(.missing-inner h2) {
  color: #f7d889;
}

.book-panel :deep(.page-desc),
.book-panel :deep(.sub),
.book-panel :deep(.narrative) {
  color: #cdbf9e;
}

.book-panel :deep(.log-book),
.book-panel :deep(.status-card),
.book-panel :deep(.ration-panel),
.book-panel :deep(.event-card),
.book-panel :deep(.choice-btn),
.book-panel :deep(.pick-btn),
.book-panel :deep(.loc-btn),
.book-panel :deep(.item-btn) {
  background: rgba(0, 0, 0, 0.26);
  border-color: rgba(205, 116, 50, 0.32);
  color: #f0e3c6;
}

.book-panel :deep(.book-nav) {
  margin-top: 0.55rem;
}

.book-shell {
  overflow: hidden;
  padding-bottom: 0;
}

.loading {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: #fff4d5;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.7);
}

.error {
  color: #ffb1a8;
  text-align: center;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.7);
}

.loading-tip {
  position: fixed;
  right: 1.5rem;
  bottom: 1.5rem;
  color: #fff4d5;
}

.retry-btn {
  position: fixed;
  right: 1.5rem;
  bottom: 4rem;
}

.day-transition {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: grid;
  place-items: center;
  pointer-events: none;
  background: #000;
}

.day-transition-card {
  text-align: center;
  animation: dayTextFade 3s ease both;
}

.day-transition-card strong {
  display: block;
  font-size: clamp(2.4rem, 8vw, 5rem);
  letter-spacing: 0.18em;
  color: #fff;
  font-weight: 600;
  text-shadow: 0 0 18px rgba(255, 255, 255, 0.28);
}

.day-curtain-enter-active,
.day-curtain-leave-active {
  transition: opacity 0.3s ease;
}

.day-curtain-enter-from,
.day-curtain-leave-to {
  opacity: 0;
}

@keyframes dayTextFade {
  0% {
    opacity: 0;
    transform: scale(0.96);
  }
  18%,
  82% {
    opacity: 1;
    transform: scale(1);
  }
  100% {
    opacity: 0;
    transform: scale(1.04);
  }
}

@media (max-width: 760px) {
  .main-actions {
    left: 1rem;
    top: auto;
    bottom: 1rem;
    transform: none;
  }

  .menu-btn {
    width: 132px;
    padding: 0.75rem 0.7rem;
    font-size: 0.82rem;
  }

  .character-grid {
    grid-template-columns: 1fr;
  }

  .character-card {
    grid-template-columns: 72px 1fr;
  }

  .avatar {
    width: 72px;
    height: 72px;
  }
}
</style>
