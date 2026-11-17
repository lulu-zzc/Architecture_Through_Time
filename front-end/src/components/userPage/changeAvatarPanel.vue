<script setup>
defineProps({
  user: {
    type: Object,
    default: null,
  },
})
</script>

<template>
  <section class="section-panel">
    <h2>Change Avatar</h2>
    <p>Choose a new look for your profile.</p>

    <img
      v-if="user?.avatar"
      class="avatar-preview"
      :src="user.avatar"
      alt="Current avatar"
    >
    <div v-else class="avatar-preview avatar-placeholder">
      <el-icon><User /></el-icon>
    </div>

    <span class="section-note">Avatar editing will appear here.</span>
  </section>
</template>

<style scoped>
.avatar-preview {
  display: block;
  width: 110px;
  height: 110px;
  margin-top: 28px;
  border: 3px solid #e0d5c3;
  border-radius: 50%;
  object-fit: cover;
}

.avatar-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f4eee3;
  color: #7a6a54;
  font-size: 55px;
}

.section-note {
  display: block;
  margin-top: 18px;
  color: #7a6a54;
  font-size: 13px;
}
</style>