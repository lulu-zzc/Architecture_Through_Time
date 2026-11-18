<script setup>
import {
  computed,
  nextTick,
  onActivated,
  onMounted,
  ref
} from 'vue'
import {
  deleteGalleryApi,
  deleteAllApi,
  searchByUserApi
} from '@/api/gallery'
import { ElMessage } from 'element-plus'

const pageSize = 4

// photos 只保存后端返回的当前页照片。
const photos = ref([])
const totalImages = ref(0)
const currentPage = ref(1)
const loading = ref(true)
const loadError = ref('')

const portraitImages = ref({})
const confirmation = ref(null)
const confirming = ref(false)
const confirmError = ref('')
const cancelButton = ref(null)

let latestRequest = 0
let hasActivated = false

const totalPages = computed(() =>
  Math.max(1, Math.ceil(totalImages.value / pageSize))
)

const visiblePhotos = computed(() => photos.value)

const confirmTitle = computed(() =>
  confirmation.value?.type === 'all'
    ? 'Clear all history?'
    : 'Delete this photo?'
)

const confirmButtonText = computed(() =>
  confirmation.value?.type === 'all'
    ? 'Clear History'
    : 'Delete Photo'
)

function formatDate(value) {
  if (!value) return 'Time unavailable'
  return String(value).replace('T', ' ').slice(0, 19)
}

function detectPortrait(event, photoId) {
  const { naturalWidth, naturalHeight } = event.target
  if (!naturalWidth || !naturalHeight) return

  portraitImages.value[photoId] =
    naturalWidth / naturalHeight <= 0.87
}

async function loadPage(page = 1) {
  const requestedPage = Math.max(1, Number(page) || 1)
  const requestId = ++latestRequest

  loading.value = true
  loadError.value = ''

  try {
    const response = await searchByUserApi(requestedPage)

    // 如果用户快速切换页面，忽略较早请求的返回结果。
    if (requestId !== latestRequest) return false

    if (
      response?.code !== 1 ||
      !Array.isArray(response.data?.galleries)
    ) {
      throw new Error(response?.msg || 'Could not load your photos')
    }

    const count = Number(response.data.totImage)
    if (!Number.isFinite(count) || count < 0) {
      throw new Error('Invalid photo count')
    }

    totalImages.value = count

    const lastPage = Math.max(1, Math.ceil(count / pageSize))

    // 删除了最后一页的最后一张时，回到前一页。
    if (requestedPage > lastPage) {
      return await loadPage(lastPage)
    }

    photos.value = response.data.galleries
      .filter(photo =>
        Number.isInteger(Number(photo?.id)) &&
        Number(photo.id) > 0
      )
      .map(photo => ({
        ...photo,
        id: Number(photo.id),
        archName: photo.archName || 'Unknown building'
      }))

    currentPage.value = requestedPage
    return true
  } catch (error) {
    if (requestId !== latestRequest) return false

    console.error('Loading my photos failed:', error)

    loadError.value =
      error?.response?.data?.msg ||
      error?.message ||
      'Could not load your photos'

    photos.value = []
    return false
  } finally {
    if (requestId === latestRequest) {
      loading.value = false
    }
  }
}

onMounted(() => {
  loadPage(1)
})

onActivated(() => {
  // KeepAlive 首次激活时，onMounted 已经发起请求。
  if (hasActivated) {
    loadPage(currentPage.value)
  }
  hasActivated = true
})

async function openConfirmation(type, photo = null) {
  if (loading.value || confirming.value) return

  confirmation.value = { type, photo }
  confirmError.value = ''

  await nextTick()
  cancelButton.value?.focus()
}

function closeConfirmation() {
  if (confirming.value) return

  confirmation.value = null
  confirmError.value = ''
}

async function confirmDeletion() {
  const action = confirmation.value
  if (!action || confirming.value) return

  confirming.value = true
  confirmError.value = ''

  try {
    const response = action.type === 'all'
      ? await deleteAllApi()
      : await deleteGalleryApi(action.photo.id)

    if (response?.code !== 1) {
      throw new Error(
        response?.msg || 'Could not delete the photo'
      )
    }

    confirmation.value = null

    if (action.type === 'all') {
      ++latestRequest
      photos.value = []
      portraitImages.value = {}
      totalImages.value = 0
      currentPage.value = 1
      loading.value = false
      loadError.value = ''

      ElMessage.success('Your photos have been cleared')
      return
    }

    delete portraitImages.value[action.photo.id]

    // 先移除已删除的照片，再向后端重新读取这一页。
    photos.value = photos.value.filter(
      photo => photo.id !== action.photo.id
    )
    totalImages.value = Math.max(0, totalImages.value - 1)

    const nextPage = Math.min(
      currentPage.value,
      totalPages.value
    )

    ElMessage.success('Photo deleted')
    await loadPage(nextPage)
  } catch (error) {
    console.error('Deleting my photo failed:', error)

    confirmError.value =
      error?.response?.data?.msg ||
      error?.message ||
      'Could not complete this action'
  } finally {
    confirming.value = false
  }
}
</script>

<template>
  <section class="my-photos" :aria-busy="loading">
    <p class="description">
      Your uploads ({{ totalImages }} items)
    </p>

    <div class="photo-grid-area">
      <p v-if="loading" class="empty-state">
        Loading your photos...
      </p>

      <p v-else-if="loadError" class="load-error">
        {{ loadError }}
        <button type="button" @click="loadPage(currentPage)">
          Retry
        </button>
      </p>

      <div v-else-if="visiblePhotos.length" class="photo-grid">
        <article
          v-for="photo in visiblePhotos"
          :key="photo.id"
          class="photo-card"
        >
          <div
            class="photo-preview"
            :style="{
              '--photo-image': photo.image
                ? `url('${photo.image}')`
                : 'none'
            }"
          >
            <img
              v-if="photo.image"
              :src="photo.image"
              :alt="`${photo.archName}: ${photo.caption || 'photo'}`"
              :class="{ 'portrait-image': portraitImages[photo.id] }"
              @load="detectPortrait($event, photo.id)"
              @error="photo.image = ''"
            >

            <div class="photo-info">
              <span
                class="architecture-name"
                :title="photo.archName"
              >
                {{ photo.archName }}
              </span>

              <time
                class="upload-time"
                :datetime="photo.uploadTime || undefined"
              >
                Uploaded · {{ formatDate(photo.uploadTime) }}
              </time>
            </div>

            <button
              type="button"
              class="delete-photo"
              :aria-label="`Delete photo: ${photo.caption || photo.archName}`"
              title="Delete photo"
              :disabled="confirming"
              @click="openConfirmation('one', photo)"
            >
              <el-icon><Delete /></el-icon>
            </button>
          </div>
        </article>
      </div>

      <p v-else class="empty-state">
        No photos uploaded yet.
      </p>
    </div>

    <div class="pagination">
      <button
        type="button"
        aria-label="Previous page"
        :disabled="currentPage === 1 || loading || confirming"
        @click="loadPage(currentPage - 1)"
      >
        <el-icon><ArrowLeft /></el-icon>
      </button>

      <span>{{ currentPage }}/{{ totalPages }}</span>

      <button
        type="button"
        aria-label="Next page"
        :disabled="currentPage === totalPages || loading || confirming"
        @click="loadPage(currentPage + 1)"
      >
        <el-icon><ArrowRight /></el-icon>
      </button>
    </div>

    <div class="footer">
      <button
        type="button"
        :disabled="totalImages === 0 || loading || confirming"
        @click="openConfirmation('all')"
      >
        Clear All History
      </button>
    </div>

    <Teleport to="body">
      <div
        v-if="confirmation"
        class="confirm-overlay"
        @click.self="closeConfirmation"
      >
        <section
          class="confirm-card"
          role="alertdialog"
          aria-modal="true"
          aria-labelledby="photo-confirm-title"
          @keydown.esc="closeConfirmation"
        >
          <div class="confirm-icon" aria-hidden="true">
            <el-icon><Delete /></el-icon>
          </div>

          <h2 id="photo-confirm-title" class="confirm-title">
            {{ confirmTitle }}
          </h2>

          <p v-if="confirmError" class="confirm-error">
            {{ confirmError }}
          </p>

          <div class="confirm-actions">
            <button
              ref="cancelButton"
              type="button"
              class="cancel-button"
              :disabled="confirming"
              @click="closeConfirmation"
            >
              Cancel
            </button>

            <button
              type="button"
              class="confirm-button"
              :disabled="confirming"
              @click="confirmDeletion"
            >
              {{ confirming ? 'Please wait...' : confirmButtonText }}
            </button>
          </div>
        </section>
      </div>
    </Teleport>
  </section>
</template>

<style scoped>
.my-photos {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
  min-height: 0;
  padding-top: 8px;
}

.description {
  margin: 0 0 10px;
  color: #7a6a54;
  font-size: 13px;
}

.photo-grid-area {
  flex: 1;
  min-width: 0;
  min-height: 0;
  overflow-y: auto;
  scrollbar-color: #c8bba8 transparent;
}

.photo-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px 16px;
  padding: 2px 4px 8px 0;
}

.photo-card {
  min-width: 0;
}

.photo-preview {
  position: relative;
  width: 100%;
  height: 152px;
  overflow: hidden;
  border: 1.5px solid #e0d5c3;
  border-radius: 10px;
  background: #829eae;
}

.photo-preview::before {
  content: "";
  position: absolute;
  z-index: 0;
  inset: -12px;
  background-image: var(--photo-image);
  background-position: center;
  background-size: cover;
  filter: blur(14px) brightness(0.7);
}

.photo-preview img {
  position: relative;
  z-index: 1;
  display: block;
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.photo-preview img.portrait-image {
  transform: scale(1.25);
}

.photo-preview::after {
  content: "";
  position: absolute;
  z-index: 2;
  inset: 35% 0 0;
  background: linear-gradient(
    to bottom,
    transparent,
    rgb(18 23 28 / 82%)
  );
  pointer-events: none;
}

.photo-info {
  position: absolute;
  z-index: 3;
  right: 12px;
  bottom: 10px;
  left: 12px;
  min-width: 0;
  text-shadow: 0 1px 3px rgb(0 0 0 / 80%);
}

.my-photos .photo-info .architecture-name {
  display: block;
  overflow: hidden;
  color: #fff;
  font-size: 14px;
  font-weight: 700;
  line-height: 1.3;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.my-photos .photo-info .upload-time {
  display: block;
  overflow: hidden;
  margin-top: 3px;
  color: #fff;
  font-size: 10px;
  line-height: 1.25;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.delete-photo {
  position: absolute;
  z-index: 4;
  top: 8px;
  right: 8px;
  display: grid;
  place-items: center;
  width: 27px;
  height: 27px;
  padding: 0;
  border: 0;
  border-radius: 50%;
  background: rgb(255 253 249 / 88%);
  color: #2b2620;
  font-size: 16px;
  cursor: pointer;
}

.delete-photo:hover:not(:disabled) {
  background: #fffdf9;
  color: #c2382b;
}

.delete-photo:disabled {
  opacity: 0.5;
  cursor: default;
}

.empty-state {
  padding: 35px 0;
  color: #9d8b77;
  text-align: center;
}

.my-photos .load-error {
  padding: 20px 0;
  color: #c2382b;
  font-size: 12px;
}

.load-error button {
  margin-left: 8px;
  border: 0;
  background: transparent;
  color: #c2382b;
  font: inherit;
  font-weight: 700;
  text-decoration: underline;
  cursor: pointer;
}

.pagination {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 5px 0;
}

.pagination button,
.pagination span {
  display: grid;
  place-items: center;
  width: 36px;
  height: 36px;
  border: 1.5px solid #e0d5c3;
  border-radius: 9px;
  background: #fffdf8;
  color: #2b2620;
  font: inherit;
  font-size: 14px;
}

.pagination button {
  cursor: pointer;
}

.pagination button:disabled {
  opacity: 0.4;
  cursor: default;
}

.pagination span {
  border-color: #b8922a;
  background: #b8922a;
  color: white;
  font-weight: 700;
}

.footer {
  display: flex;
  flex-shrink: 0;
  justify-content: flex-end;
  margin-top: 10px;
  padding-top: 15px;
  border-top: 1px solid #e0d5c3;
}

.footer button {
  padding: 10px 20px;
  border: 1.5px solid #edaaa1;
  border-radius: 9px;
  background: #fffdf8;
  color: #c73d2c;
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.footer button:disabled {
  opacity: 0.45;
  cursor: default;
}

.confirm-overlay {
  position: fixed;
  z-index: 10000;
  inset: 0;
  display: grid;
  place-items: center;
  padding: 12px;
  background: rgb(43 35 27 / 28%);
}

.confirm-card {
  width: min(400px, 100%);
  min-height: 180px;
  padding: 18px 20px 13px;
  border: 1px solid #e0d5c3;
  border-radius: 16px;
  background: #fffdf9;
  box-shadow: 0 18px 45px rgb(43 35 27 / 13%);
  text-align: center;
  font: inherit;
}

.confirm-icon {
  display: grid;
  place-items: center;
  width: 52px;
  height: 52px;
  margin: 0 auto 13px;
  border-radius: 50%;
  background: #fbf0ee;
  color: #2b2620;
  font-size: 24px;
}

.confirm-title {
  margin: 0 0 22px;
  color: #2b2620;
  font-size: 18px;
  font-weight: 700;
}

.confirm-error {
  margin: -15px 0 12px;
  color: #c0382b;
  font-size: 12px;
}

.confirm-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.confirm-actions button {
  min-height: 40px;
  padding: 5px 8px;
  border-radius: 9px;
  font: inherit;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
}

.cancel-button {
  border: 1.5px solid #e0d5c3;
  background: #fffdf9;
  color: #2b2620;
}

.confirm-button {
  border: 1.5px solid #c2382b;
  background: #c2382b;
  color: white;
}

.confirm-actions button:disabled {
  opacity: 0.55;
  cursor: default;
}

@media (max-width: 600px) {
  .photo-grid {
    grid-template-columns: 1fr;
  }
}
</style>