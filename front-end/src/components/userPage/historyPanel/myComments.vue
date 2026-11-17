<script setup>
defineProps({
  items: {
    type: Array,
    default: () => [],
  },
})
</script>

<template>
  <div v-if="items.length" class="history-grid">
    <article v-for="item in items" :key="item.id" class="mock-comment">
      <strong>{{ item.building }}</strong>
      <p>{{ item.text }}</p>
      <time :datetime="item.at">
        {{ item.at.replace('T', ' ').slice(0, 16) }}
      </time>
    </article>
  </div>

  <div v-else class="history-empty">No comments yet.</div>
</template>