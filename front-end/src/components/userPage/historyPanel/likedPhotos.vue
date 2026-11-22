<script setup>
import { computed, nextTick, onActivated, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {dislikeImageApi,getMyLikedImagesPageApi,deleteAllApi} from '@/api/likedImage'

const pageSize = 12

const backendPhotos = ref([])
const currentPage = ref(1)
const totalImages = ref(0)
const loading = ref(true)
const loadError = ref('')

const confirmation = ref(null)
const confirming = ref(false)
const confirmError = ref('')
const cancelButton = ref(null)

let latestRequest = 0
let hasActivated = false

const totalPages = computed(() =>
  Math.max(1, Math.ceil(totalImages.value / pageSize))
)

const visiblePhotos = computed(() => backendPhotos.value)

const confirmTitle = computed(() =>
  confirmation.value?.type === 'all'
    ? 'Clear all history?'
    : 'Unlike this photo?'
)

const confirmButtonText = computed(() =>
  confirmation.value?.type === 'all'
    ? 'Clear History'
    : 'Unlike Photo'
)

function formatDate(value) {
  if (!value) return 'Time unavailable'
  return String(value).replace('T', ' ').slice(0, 19)
}

async function loadPage(page = 1) {
  const requestedPage = Math.max(1, Number(page) || 1)
  const requestId = ++latestRequest

  loading.value = true
  loadError.value = ''

  try {
    const response = await getMyLikedImagesPageApi(requestedPage)

    if (requestId !== latestRequest) return false

    if ( response?.code !== 1 || !Array.isArray(response.data?.galleries)) {
      throw new Error(response?.msg || 'Could not load liked photos')
    }

    const count = Number(response.data.totImage)
    if (!Number.isFinite(count) || count < 0) {
      throw new Error('Invalid liked photo count')
    }

    const lastPage = Math.max(1, Math.ceil(count / pageSize))
    totalImages.value = count

    if (requestedPage > lastPage) {
      return await loadPage(lastPage)
    }

    backendPhotos.value = response.data.galleries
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
    console.error('Loading liked photos failed:', error)
    loadError.value = error?.response?.data?.msg ||error?.message ||'Could not load liked photos'
    backendPhotos.value = []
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

async function confirmAction() {
  const action = confirmation.value
  if (!action || confirming.value) return

  confirming.value = true
  confirmError.value = ''

  try {
    const response = action.type === 'all'
      ? await deleteAllApi()
      : await dislikeImageApi(action.photo.id)

    if (response?.code !== 1) {
      throw new Error(response?.msg || 'Could not complete this action')
    }

    confirmation.value = null

    if (action.type === 'all') {
      ++latestRequest
      backendPhotos.value = []
      totalImages.value = 0
      currentPage.value = 1
      loadError.value = ''

      ElMessage.success('Liked photos cleared')
    } else {
      backendPhotos.value = backendPhotos.value.filter(
        photo => photo.id !== action.photo.id
      )
      totalImages.value = Math.max(0, totalImages.value - 1)

      const nextPage = Math.min(
        currentPage.value,
        totalPages.value
      )

      ElMessage.success('Photo unliked')
      await loadPage(nextPage)
    }
  } catch (error) {
    console.error('Updating liked photos failed:', error)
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
  <section class="liked-photos" :aria-busy="loading">
    <p v-if="loading || (!loadError && totalImages > 0)" class="description" >
      Your liked photos ({{ totalImages }} items)
    </p>

    <div class="photo-grid-area" :class="{ 'photo-grid-area--empty': !loading && !loadError && totalImages === 0 }">
      <p v-if="loadError" class="load-error" role="alert">
        {{ loadError }}
        <button type="button" @click="loadPage(currentPage)">
          Retry
        </button>
      </p>

      <p
        v-else-if="loading && backendPhotos.length === 0"
        class="empty-state"
      >
        Loading liked photos...
      </p>

      <div v-else-if="visiblePhotos.length" class="photo-grid">
        <article
          v-for="photo in visiblePhotos"
          :key="photo.id"
          class="photo-card"
        >
          <div class="photo-preview">
            <img
              v-if="photo.image"
              :src="photo.image"
              :alt="`Photo of ${photo.archName}`"
            >

            <button
              type="button"
              class="heart-button"
              :aria-label="`Unlike photo of ${photo.archName}`"
              title="Unlike photo"
              :disabled="loading || confirming"
              @click="openConfirmation('one', photo)"
            >
              <svg viewBox="0 0 24 24" aria-hidden="true">
                <path
                  d="M12 21.1 10.55 19.78C5.4 15.1 2 12.02 2 8.25
                     2 5.17 4.42 2.75 7.5 2.75c1.74 0 3.41.81
                     4.5 2.09 1.09-1.28 2.76-2.09 4.5-2.09
                     3.08 0 5.5 2.42 5.5 5.5 0 3.77-3.4
                     -8.55 11.54L12 21.1Z"
                />
              </svg>
            </button>

            <div class="photo-overlay">
              <span
                class="architecture-name"
                :title="photo.archName"
              >
                {{ photo.archName }}
              </span>

              <time
                class="liked-time"
                :datetime="photo.likeTime || undefined"
              >
                Liked · {{ formatDate(photo.likeTime) }}
              </time>
            </div>
          </div>
        </article>
      </div>

      <div v-else-if="totalImages === 0" class="liked-empty">
        <div class="liked-empty-icon" aria-hidden="true">
          <svg viewBox="0 0 24 24">
            <path
              d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67
                 l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78
                 L12 21l8.84-8.61a5.5 5.5 0 0 0 0-7.78Z"
            />
          </svg>
        </div>

        <h3>No liked photos yet</h3>

        <div class="liked-empty-copy">
          Tap the heart on the gallery photo<br />
          to keep it here
        </div>

        <RouterLink to="/home" class="liked-empty-link">
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <path d="M3 5.5 9 3l6 2.5L21 3v15.5L15 21l-6-2.5L3 21V5.5Z" />
            <path d="M9 3v15.5M15 5.5V21" />
          </svg>
          Explore the map
        </RouterLink>
      </div>

      <p v-else class="empty-state">
        No liked photos to show on this page.
      </p>
    </div>

    <div v-if="totalImages > 0 && !loadError" class="pagination">
      <button
        type="button"
        aria-label="Previous page"
        :disabled="currentPage === 1 || loading"
        @click="loadPage(currentPage - 1)"
      >
        <el-icon><ArrowLeft /></el-icon>
      </button>

      <span>{{ currentPage }}/{{ totalPages }}</span>

      <button
        type="button"
        aria-label="Next page"
        :disabled="currentPage === totalPages || loading"
        @click="loadPage(currentPage + 1)"
      >
        <el-icon><ArrowRight /></el-icon>
      </button>
    </div>

    <div v-if="totalImages > 0 && !loadError" class="footer">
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
          aria-labelledby="liked-confirm-title"
          @keydown.esc="closeConfirmation"
        >
          <div class="confirm-icon" aria-hidden="true">
            <el-icon><Delete /></el-icon>
          </div>

          <h2 id="liked-confirm-title" class="confirm-title">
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
              @click="confirmAction"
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
.liked-photos {
  min-width: 0;
  min-height: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  padding-top: 8px;
}

.description {
  margin: 0 0 9px;
  color: #7a6a54;
  font-size: 13px;
}

.photo-grid-area {
  min-width: 0;
  min-height: 0;
  flex: 1;
  overflow-y: auto;
  scrollbar-color: #c8bba8 transparent;
}

.photo-grid-area--empty {
  display: grid;
  place-items: center;
}

.liked-empty {
  box-sizing: border-box;
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 18px 12px 32px;
  text-align: center;
}

.liked-empty-icon {
  width: 92px;
  height: 92px;
  display: grid;
  place-items: center;
  border: 2px solid #e1d5bc;
  border-radius: 50%;
  background: #f3eddf;
  color: #b8922a;
}

.liked-empty-icon svg {
  width: 50px;
  height: 50px;
  fill: none;
  stroke: currentColor;
  stroke-width: 1.7;
  stroke-linecap: round;
  stroke-linejoin: round;
  margin-top: 6px;
}

.liked-empty h3 {
  margin: 15px 0 10px;
  color: #302b25;
  font-size: 22px;
  font-weight: 700;
}

.liked-empty-copy {
  color: #7a6a54;
  font-size: 14px;
  line-height: 1.3;
}

.liked-empty-link {
  min-height: 46px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-top: 28px;
  padding: 0 30px;
  border-radius: 18px;
  background: #b89217;
  color: white;
  font-size: 14px;
  font-weight: 700;
  text-decoration: none;
}

.liked-empty-link:hover {
  background: #a78312;
}

.liked-empty-link:focus-visible {
  outline: 3px solid #6f5210;
  outline-offset: 3px;
}

.liked-empty-link svg {
  width: 27px;
  height: 27px;
  fill: none;
  stroke: currentColor;
  stroke-width: 1.8;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.photo-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 230px));
  justify-content: space-between;
  gap: 12px 14px;
  padding: 2px 4px 8px 0;
}

.photo-card {
  min-width: 0;
}

.photo-preview {
  position: relative;
  width: 100%;
  height: 156px;
  overflow: hidden;
  border-radius: 9px;
  background: linear-gradient(135deg, #a9c6d6, #6e94ac);
}

.photo-preview img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.photo-preview::after {
  content: "";
  position: absolute;
  z-index: 0;
  inset: 30% 0 0;
  background: linear-gradient(
    to bottom,
    transparent,
    rgb(18 23 28 / 86%)
  );
  pointer-events: none;
}

.heart-button {
  position: absolute;
  z-index: 2;
  top: 7px;
  right: 7px;
  display: grid;
  place-items: center;
  width: 25px;
  height: 25px;
  padding: 3px;
  border: 0;
  border-radius: 50%;
  background: rgb(255 253 249 / 85%);
  color: #c43b2c;
  cursor: pointer;
}

.heart-button svg {
  width: 17px;
  height: 17px;
  fill: currentColor;
}

.heart-button:hover:not(:disabled) {
  background: #fffdf9;
  transform: scale(1.08);
}

.heart-button:disabled {
  opacity: 0.5;
  cursor: default;
}

.photo-overlay {
  position: absolute;
  z-index: 1;
  right: 10px;
  bottom: 10px;
  left: 10px;
  text-shadow: 0 1px 3px rgb(0 0 0 / 75%);
}

.liked-photos .photo-overlay .architecture-name {
  display: block;
  overflow: hidden;
  margin: 0;
  color: #fff;
  font-size: 14px;
  font-weight: 700;
  line-height: 1.3;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.liked-photos .photo-overlay .liked-time {
  display: block;
  margin-top: 2px;
  color: #fff;
  font-size: 10px;
  font-weight: 400;
  line-height: 1.25;
}

.load-error {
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

.empty-state {
  padding: 35px 0;
  color: #9d8b77;
  text-align: center;
}

.pagination {
  display: flex;
  flex-shrink: 0;
  justify-content: center;
  align-items: center;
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

@media (max-width: 760px) {
  .photo-grid {
    grid-template-columns: repeat(2, minmax(0, 230px));
    justify-content: start;
  }
}

@media (max-width: 520px) {
  .photo-grid {
    grid-template-columns: minmax(0, 230px);
  }
}
</style>