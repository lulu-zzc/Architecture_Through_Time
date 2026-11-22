<script setup>
import {computed,nextTick,onActivated,onMounted,ref} from 'vue'
import { ElMessage } from 'element-plus'
import { deleteApi, searchByUserApi } from '@/api/comment.js'

const pageSize = 15
const tones = ['blue', 'slate', 'sand', 'olive']

const comments = ref([])
const totalComments = ref(0)
const currentPage = ref(1)
const loading = ref(true)
const loadError = ref('')

const listArea = ref(null)
const deletingComment = ref(null)
const deleting = ref(false)
const deleteError = ref('')
const cancelButton = ref(null)

let latestRequest = 0
let hasActivated = false

const totalPages = computed(() =>
  Math.max(1, Math.ceil(totalComments.value / pageSize))
)

const visibleComments = computed(() => comments.value)

function formatDate(value) {
  if (!value) return 'Time unavailable'
  return String(value).replace('T', ' ').slice(0, 19)
}

async function loadPage(page = 1) {
  const requestedPage = Math.max(1, Math.floor(Number(page) || 1))
  const requestId = ++latestRequest

  loading.value = true
  loadError.value = ''

  try {
    const response = await searchByUserApi(requestedPage)

    if (requestId !== latestRequest) return false

    if (
      response?.code !== 1 ||
      !Array.isArray(response.data?.comments)
    ) {
      throw new Error(response?.msg || 'Could not load your comments')
    }

    const count = Number(response.data.totComment)

    if (!Number.isFinite(count) || count < 0) {
      throw new Error('Invalid comment count')
    }

    totalComments.value = count

    const lastPage = Math.max(1, Math.ceil(count / pageSize))

    if (requestedPage > lastPage) {
      return await loadPage(lastPage)
    }

    comments.value = response.data.comments
      .filter(item =>
        Number.isInteger(Number(item?.id)) &&
        Number(item.id) > 0
      )
      .map(item => ({
        id: Number(item.id),
        building: item.architecture?.name || 'Unknown building',
        text: String(item.comment ?? ''),
        at: item.createTime || '',
        image: item.architecture?.mainImage || '',
        imageFailed: false,
        tone: tones[Number(item.id) % tones.length]
      }))

    currentPage.value = requestedPage

    await nextTick()
    listArea.value?.scrollTo({ top: 0 })

    return true
  } catch (error) {
    if (requestId !== latestRequest) return false

    console.error('Loading my comments failed:', error)

    loadError.value =
      error?.response?.data?.msg ||
      error?.message ||
      'Could not load your comments'

    comments.value = []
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

async function openDeleteDialog(comment) {
  if (loading.value || deleting.value) return

  deletingComment.value = comment
  deleteError.value = ''

  await nextTick()
  cancelButton.value?.focus()
}

function closeDeleteDialog() {
  if (deleting.value) return

  deletingComment.value = null
  deleteError.value = ''
}

async function confirmDelete() {
  const target = deletingComment.value
  if (!target || deleting.value) return

  deleting.value = true
  deleteError.value = ''

  try {
    const response = await deleteApi(target.id)

    if (response?.code !== 1) {
      throw new Error(response?.msg || 'Could not delete comment')
    }

    deletingComment.value = null

    comments.value = comments.value.filter(
      item => item.id !== target.id
    )
    totalComments.value = Math.max(0, totalComments.value - 1)

    const nextPage = Math.min(
      currentPage.value,
      totalPages.value
    )

    ElMessage.success('Comment deleted')
    await loadPage(nextPage)
  } catch (error) {
    console.error('Deleting comment failed:', error)

    deleteError.value =
      error?.response?.data?.msg ||
      error?.message ||
      'Could not delete comment'
  } finally {
    deleting.value = false
  }
}
</script>

<template>
  <section class="my-comments" :aria-busy="loading">
    <p
      v-if="loading || (!loadError && totalComments > 0)"
      class="description"
    >
      Your comments ({{ totalComments }} items)
    </p>

    <div
      ref="listArea"
      class="comment-list-area"
      :class="{ 'comment-list-area--empty': !loading && !loadError && totalComments === 0 }"
    >
      <p v-if="loading" class="empty-state">
        Loading your comments...
      </p>

      <p v-else-if="loadError" class="load-error" role="alert">
        {{ loadError }}
        <button type="button" @click="loadPage(currentPage)">
          Retry
        </button>
      </p>

      <div v-else-if="visibleComments.length" class="comment-list">
        <article
          v-for="item in visibleComments"
          :key="item.id"
          class="comment-card"
        >
          <div
            class="comment-thumbnail"
            :class="`tone-${item.tone}`"
          >
            <img
              v-if="item.image && !item.imageFailed"
              :src="item.image"
              :alt="`Photo of ${item.building}`"
              @error="item.imageFailed = true"
            >
          </div>

          <div class="comment-content">
            <strong class="building-name" :title="item.building">
              {{ item.building }}
            </strong>

            <p class="comment-text">
              {{ item.text }}
            </p>
          </div>

          <div class="comment-side">
            <time
              class="comment-time"
              :datetime="item.at || undefined"
            >
              {{ formatDate(item.at) }}
            </time>

            <button
              type="button"
              class="delete-button"
              :aria-label="`Delete comment on ${item.building}`"
              title="Delete comment"
              :disabled="deleting"
              @click="openDeleteDialog(item)"
            >
              <el-icon><Delete /></el-icon>
            </button>
          </div>
        </article>
      </div>

      <div v-else-if="totalComments === 0" class="comments-empty">
        <div class="comments-empty-icon" aria-hidden="true">
          <svg viewBox="0 0 24 24">
            <path
              d="M4 4h16a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H9
                 l-5 4v-4a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2Z"
            />
          </svg>
        </div>

        <h3>No comments yet</h3>

        <div class="comments-empty-copy">
          Join the conversation on any<br />
          building page.
        </div>

        <RouterLink to="/home" class="comments-empty-link">
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <path d="M3 5.5 9 3l6 2.5L21 3v15.5L15 21l-6-2.5L3 21V5.5Z" />
            <path d="M9 3v15.5M15 5.5V21" />
          </svg>
          Explore the map
        </RouterLink>
      </div>

      <p v-else class="empty-state">
        No comments to show on this page.
      </p>
    </div>

    <div v-if="totalComments > 0 && !loadError" class="pagination">
      <button
        type="button"
        aria-label="Previous page"
        :disabled="currentPage === 1 || loading || deleting"
        @click="loadPage(currentPage - 1)"
      >
        <el-icon><ArrowLeft /></el-icon>
      </button>

      <span>{{ currentPage }}/{{ totalPages }}</span>

      <button
        type="button"
        aria-label="Next page"
        :disabled="currentPage === totalPages || loading || deleting"
        @click="loadPage(currentPage + 1)"
      >
        <el-icon><ArrowRight /></el-icon>
      </button>
    </div>

    <Teleport to="body">
      <div
        v-if="deletingComment"
        class="dialog-overlay"
        @click.self="closeDeleteDialog"
      >
        <section
          class="dialog-card"
          role="alertdialog"
          aria-modal="true"
          aria-labelledby="delete-comment-title"
          @keydown.esc="closeDeleteDialog"
        >
          <div class="dialog-icon" aria-hidden="true">
            <el-icon><Delete /></el-icon>
          </div>

          <h2 id="delete-comment-title" class="dialog-title">
            Delete this comment?
          </h2>

          <p v-if="deleteError" class="delete-error">
            {{ deleteError }}
          </p>

          <div class="dialog-actions">
            <button
              ref="cancelButton"
              type="button"
              class="cancel-button"
              :disabled="deleting"
              @click="closeDeleteDialog"
            >
              Cancel
            </button>

            <button
              type="button"
              class="confirm-button"
              :disabled="deleting"
              @click="confirmDelete"
            >
              {{ deleting ? 'Please wait...' : 'Delete Comment' }}
            </button>
          </div>
        </section>
      </div>
    </Teleport>
  </section>
</template>

<style scoped>
.my-comments {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
  min-height: 0;
  padding-top: 8px;
}

.description {
  margin: 0 0 8px;
  color: #7a6a54;
  font-size: 13px;
}

.comment-list-area {
  flex: 1;
  min-width: 0;
  min-height: 0;
  overflow-y: auto;
  scrollbar-color: #c8bba8 transparent;
}

.comment-list-area--empty {
  display: grid;
  place-items: center;
}

.comments-empty {
  box-sizing: border-box;
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 18px 12px 32px;
  text-align: center;
}

.comments-empty-icon {
  width: 92px;
  height: 92px;
  display: grid;
  place-items: center;
  border: 2px solid #e1d5bc;
  border-radius: 50%;
  background: #f3eddf;
  color: #b8922a;
}

.comments-empty-icon svg {
  width: 50px;
  height: 50px;
  fill: none;
  stroke: currentColor;
  stroke-width: 1.2;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.comments-empty h3 {
  margin: 15px 0 10px;
  color: #302b25;
  font-size: 22px;
  font-weight: 700;
}

.comments-empty-copy {
  color: #7a6a54;
  font-size: 14px;
  line-height: 1.3;
}

.comments-empty-link {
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

.comments-empty-link:hover {
  background: #a78312;
}

.comments-empty-link:focus-visible {
  outline: 3px solid #6f5210;
  outline-offset: 3px;
}

.comments-empty-link svg {
  width: 27px;
  height: 27px;
  fill: none;
  stroke: currentColor;
  stroke-width: 1.8;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 7px;
  padding: 2px 4px 8px 0;
}

.comment-card {
  display: grid;
  grid-template-columns: 48px minmax(0, 1fr) auto;
  align-items: start;
  gap: 10px;
  min-width: 0;
  min-height: 65px;
  padding: 7px 10px;
  border: 1px solid #e0d5c3;
  border-radius: 9px;
  background: #faf7f1;
}

.comment-thumbnail {
  width: 48px;
  height: 48px;
  overflow: hidden;
  border-radius: 8px;
  background: linear-gradient(135deg, #a7c4d4, #6e95ad);
}

.comment-thumbnail img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.tone-slate {
  background: linear-gradient(135deg, #b0b9c1, #738392);
}

.tone-sand {
  background: linear-gradient(135deg, #d4bda1, #a88462);
}

.tone-olive {
  background: linear-gradient(135deg, #b6bf9e, #7b8a67);
}

.comment-content {
  min-width: 0;
  padding-top: 2px;
}

.building-name {
  display: block;
  overflow: hidden;
  color: #2b2620;
  font-size: 13px;
  font-weight: 700;
  line-height: 1.25;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.my-comments .comment-content .comment-text {
  margin: 3px 0 0;
  color: #332d26;
  font-size: 12px;
  line-height: 1.4;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.comment-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: space-between;
  align-self: stretch;
  min-height: 48px;
  gap: 6px;
}

.comment-time {
  color: #7a6a54;
  font-size: 10px;
  white-space: nowrap;
}

.delete-button {
  display: grid;
  place-items: center;
  width: 24px;
  height: 24px;
  padding: 0;
  border: 0;
  background: transparent;
  color: #2b2620;
  font-size: 18px;
  cursor: pointer;
}

.delete-button:hover:not(:disabled) {
  color: #c2382b;
}

.delete-button:disabled {
  opacity: 0.45;
  cursor: default;
}

.empty-state {
  padding: 35px 0;
  color: #9d8b77;
  text-align: center;
}

.my-comments .load-error {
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
  padding: 10px 0 0;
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

.dialog-overlay {
  position: fixed;
  z-index: 10000;
  inset: 0;
  display: grid;
  place-items: center;
  padding: 12px;
  background: rgb(43 35 27 / 28%);
}

.dialog-card {
  width: min(400px, 100%);
  padding: 18px 20px 16px;
  border: 1px solid #e0d5c3;
  border-radius: 16px;
  background: #fffdf9;
  box-shadow: 0 18px 45px rgb(43 35 27 / 13%);
  text-align: center;
  font: inherit;
}

.dialog-icon {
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

.dialog-title {
  margin: 0 0 22px;
  color: #2b2620;
  font-size: 18px;
  font-weight: 700;
}

.delete-error {
  margin: -12px 0 14px;
  color: #c2382b;
  font-size: 12px;
}

.dialog-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.dialog-actions button {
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

.dialog-actions button:disabled {
  opacity: 0.55;
  cursor: default;
}

@media (max-width: 600px) {
  .comment-card {
    grid-template-columns: 42px minmax(0, 1fr);
    gap: 8px;
  }

  .comment-thumbnail {
    width: 42px;
    height: 42px;
  }

  .comment-side {
    grid-column: 2;
    flex-direction: row;
    align-items: center;
  }
}
</style>