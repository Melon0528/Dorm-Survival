import { ref, computed } from 'vue'
import type { GameState, PageSubmit } from '../types/game'
import { acceptRecruit, createGame, fetchGame, nextPage, previousPage, rejectRecruit } from '../api/game'

const game = ref<GameState | null>(null)
const loading = ref(false)
const error = ref<string | null>(null)
const flipDirection = ref<'next' | 'prev'>('next')

export function useGame() {
  const aliveCount = computed(() =>
    game.value?.survivors.filter((s) => s.alive).length ?? 0,
  )

  async function startNewGame() {
    loading.value = true
    error.value = null
    try {
      game.value = await createGame()
    } catch (e) {
      error.value = '无法连接后端，请确认 Spring Boot 已启动（端口 8080）'
      console.error(e)
    } finally {
      loading.value = false
    }
  }

  async function refresh() {
    if (!game.value) return
    loading.value = true
    error.value = null
    try {
      game.value = await fetchGame(game.value.gameId)
    } catch (e) {
      error.value = '刷新游戏状态失败'
      console.error(e)
    } finally {
      loading.value = false
    }
  }

  async function goNextPage(submit?: PageSubmit) {
    if (!game.value || game.value.gameOver) return
    loading.value = true
    error.value = null
    flipDirection.value = 'next'
    try {
      game.value = await nextPage(game.value.gameId, submit)
    } catch (e) {
      error.value = e instanceof Error ? e.message : '翻页失败'
      console.error(e)
    } finally {
      loading.value = false
    }
  }

  async function goPrevPage() {
    if (!game.value || game.value.bookPage <= 1) return
    loading.value = true
    error.value = null
    flipDirection.value = 'prev'
    try {
      game.value = await previousPage(game.value.gameId)
    } catch (e) {
      error.value = e instanceof Error ? e.message : '翻页失败'
      console.error(e)
    } finally {
      loading.value = false
    }
  }

  async function acceptPendingRecruit(recruitId: string) {
    if (!game.value) return
    loading.value = true
    error.value = null
    try {
      game.value = await acceptRecruit(game.value.gameId, recruitId)
    } catch (e) {
      error.value = e instanceof Error ? e.message : '收留幸存者失败'
      console.error(e)
    } finally {
      loading.value = false
    }
  }

  async function rejectPendingRecruit(recruitId: string) {
    if (!game.value) return
    loading.value = true
    error.value = null
    try {
      game.value = await rejectRecruit(game.value.gameId, recruitId)
    } catch (e) {
      error.value = e instanceof Error ? e.message : '拒绝幸存者失败'
      console.error(e)
    } finally {
      loading.value = false
    }
  }

  return {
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
  }
}
