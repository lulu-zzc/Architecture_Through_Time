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
    <article v-for="item in items" :key="item.id" class="history-item">
      <div class="mock-photo">
        <el-icon><Camera /></el-icon>
        <span>{{ item.title }}</span>
      </div>
      <div class="history-meta">
        <span>Uploaded</span>
        <time :datetime="item.at">
          {{ item.at.replace('T', ' ').slice(0, 16) }}
        </time>
      </div>
    </article>
  </div>

  <div v-else class="history-empty">No photos uploaded yet.</div>
</template>
