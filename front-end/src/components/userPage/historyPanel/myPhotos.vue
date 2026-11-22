<script setup>
import {computed, nextTick, onActivated, onMounted, ref} from 'vue'
import { deleteGalleryApi, searchByUserApi } from '@/api/gallery'
import { ElMessage } from 'element-plus'

const pageSize = 15

const photos = ref([])
const totalImages = ref(0)
const currentPage = ref(1)
const loading = ref(true)
const loadError = ref('')
const photoGridArea = ref(null)

const imageKinds = ref({})

const confirmation = ref(null)
const confirming = ref(false)
const confirmError = ref('')
const cancelButton = ref(null)

let latestRequest = 0
let hasActivated = false

const totalPages = computed(() =>
  Math.max(1, Math.ceil(totalImages.value / pageSize))
)

const confirmTitle = computed(() => 'Delete this photo?')
const confirmButtonText = computed(() => 'Delete Photo')


const photoRows = computed(() => {
  const rows = []

  const openRows = {
    landscape: null,
    compact: null
  }

  for (const photo of photos.value) {
    const kind = imageKinds.value[photo.id]
    const layout =
      kind === 'portrait' || kind === 'square'
        ? 'compact'
        : 'landscape'

    const capacity = layout === 'landscape' ? 2 : 3
    let row = openRows[layout]

    if (!row) {
      row = {
        key: `${layout}-${photo.id}`,
        layout,
        photos: []
      }

      rows.push(row)
      openRows[layout] = row
    }

    row.photos.push(photo)

    if (row.photos.length === capacity) {
      openRows[layout] = null
    }
  }

  return rows
})

function formatDate(value) {
  if (!value) return 'Time unavailable'
  return String(value).replace('T', ' ').slice(0, 19)
}

function detectImageKind(event, photoId) {
  const { naturalWidth, naturalHeight } = event.target
  if (!naturalWidth || !naturalHeight) return

  const ratio = naturalWidth / naturalHeight

  imageKinds.value[photoId] =
    ratio >= 1.15
      ? 'landscape'
      : ratio <= 0.87
        ? 'portrait'
        : 'square'
}

async function loadPage(page = 1) {
  const requestedPage = Math.max(1, Number(page) || 1)
  const previousPage = currentPage.value
  const requestId = ++latestRequest

  loading.value = true
  loadError.value = ''

  try {
    const response = await searchByUserApi(requestedPage)

    if (requestId !== latestRequest) return false

    if (
      response?.code !== 1 ||
      !Array.isArray(response.data?.galleries)
    ) {
      throw new Error(
        response?.msg || 'Could not load your photos'
      )
    }

    const count = Number(response.data.totImage)

    if (!Number.isFinite(count) || count < 0) {
      throw new Error('Invalid photo count')
    }

    totalImages.value = count

    const lastPage = Math.max(
      1,
      Math.ceil(count / pageSize)
    )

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

    // 翻页时从照片列表顶部开始看。
    if (requestedPage !== previousPage && photoGridArea.value) {
      photoGridArea.value.scrollTop = 0
    }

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
    const response = await deleteGalleryApi(action.photo.id)

    if (response?.code !== 1) {
      throw new Error(
        response?.msg || 'Could not delete the photo'
      )
    }

    confirmation.value = null
    delete imageKinds.value[action.photo.id]

    photos.value = photos.value.filter(
      photo => photo.id !== action.photo.id
    )
    totalImages.value = Math.max(
      0,
      totalImages.value - 1
    )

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
    <p
      v-if="loading || (!loadError && totalImages > 0)"
      class="description"
    >
      Your uploads ({{ totalImages }} items)
    </p>

    <div
      ref="photoGridArea"
      class="photo-grid-area"
      :class="{
        'photo-grid-area--empty':
          !loading && !loadError && totalImages === 0
      }"
    >
      <p v-if="loading" class="empty-state">
        Loading your photos...
      </p>

      <p v-else-if="loadError" class="load-error" role="alert">
        {{ loadError }}

        <button
          type="button"
          @click="loadPage(currentPage)"
        >
          Retry
        </button>
      </p>

      <div v-else-if="photoRows.length" class="photo-list">
        <div
          v-for="row in photoRows"
          :key="row.key"
          class="photo-row"
          :class="row.layout"
        >
          <article
            v-for="photo in row.photos"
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
                :class="{
                  'portrait-image':
                    imageKinds[photo.id] === 'portrait'
                }"
                @load="detectImageKind($event, photo.id)"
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
                :disabled="loading || confirming"
                @click="openConfirmation('one', photo)"
              >
                <el-icon><Delete /></el-icon>
              </button>
            </div>
          </article>
        </div>
      </div>

      <div v-else-if="totalImages === 0" class="my-photos-empty">
        <div class="my-photos-empty-icon" aria-hidden="true">
          <svg viewBox="0 0 24 24">
            <rect x="3" y="3" width="18" height="18" rx="2" />
            <circle cx="9" cy="9" r="1.5" />
            <path d="m3 18 6-6 3 3 3-3 6 6" />
          </svg>
        </div>

        <h3>You haven’t uploaded any photos yet</h3>

        <div class="my-photos-empty-copy">
          Share your own photos of<br />
          buildings with the community.
        </div>

        <RouterLink to="/home" class="my-photos-empty-link">
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <path d="M3 5.5 9 3l6 2.5L21 3v15.5L15 21l-6-2.5L3 21V5.5Z" />
            <path d="M9 3v15.5M15 5.5V21" />
          </svg>
          Explore the map
        </RouterLink>
      </div>

      <p v-else class="empty-state">
        No photos to show on this page.
      </p>
    </div>

    <div
      v-if="totalImages > 0 && !loadError"
      class="pagination"
    >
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

.photo-grid-area--empty {
  display: grid;
  place-items: center;
}

.my-photos-empty {
  box-sizing: border-box;
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 18px 12px 32px;
  text-align: center;
}

.my-photos-empty-icon {
  width: 92px;
  height: 92px;
  display: grid;
  place-items: center;
  border: 2px solid #e1d5bc;
  border-radius: 50%;
  background: #f3eddf;
  color: #b8922a;
}

.my-photos-empty-icon svg {
  width: 50px;
  height: 50px;
  fill: none;
  stroke: currentColor;
  stroke-width: 1.7;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.my-photos-empty h3 {
  margin: 15px 0 10px;
  color: #302b25;
  font-size: 22px;
  font-weight: 700;
}

.my-photos-empty-copy {
  color: #7a6a54;
  font-size: 14px;
  line-height: 1.3;
}

.my-photos-empty-link {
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

.my-photos-empty-link:hover {
  background: #a78312;
}

.my-photos-empty-link:focus-visible {
  outline: 3px solid #6f5210;
  outline-offset: 3px;
}

.my-photos-empty-link svg {
  width: 27px;
  height: 27px;
  fill: none;
  stroke: currentColor;
  stroke-width: 1.8;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.photo-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 2px 4px 8px 0;
}

.photo-row {
  display: grid;
  gap: 14px;
}

.photo-row.landscape {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.photo-row.compact {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.photo-card {
  min-width: 0;
}

.photo-preview {
  position: relative;
  width: 100%;
  height: 192px;
  width:340px;
  overflow: hidden;
  border: 1.5px solid #e0d5c3;
  border-radius: 10px;
  background: #829eae;
}

.photo-row.compact .photo-preview {
  height: 258px;
  width:212px;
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

@media (max-width: 720px) {
  .photo-row.compact {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 520px) {
  .photo-row.landscape,
  .photo-row.compact {
    grid-template-columns: 1fr;
  }

  .photo-row.compact .photo-preview {
    height: 200px;
  }
}
</style>