<script setup lang="ts">
defineProps<{
  logs: string[]
  phase: string
}>()
</script>

<template>
  <section v-if="logs.length && phase === 'NIGHT'" class="settlement-log">
    <h3>🌙 夜晚结算日志</h3>
    <ul>
      <li v-for="(log, i) in logs" :key="i">{{ log }}</li>
    </ul>
  </section>
</template>

<style scoped>
.settlement-log {
  background: rgba(30, 40, 60, 0.6);
  border: 1px solid var(--border);
  border-radius: 8px;
  padding: 1rem 1.25rem;
  margin-bottom: 1.5rem;
}

h3 {
  margin: 0 0 0.75rem;
  font-size: 0.95rem;
  color: var(--accent);
}

ul {
  margin: 0;
  padding-left: 1.25rem;
}

li {
  font-size: 0.88rem;
  line-height: 1.6;
  color: var(--text);
  margin-bottom: 0.25rem;
}
</style>
