<script setup>
import {computed, nextTick, onActivated, onMounted, ref, watch} from 'vue'
import { ElMessage } from 'element-plus'
import BigArchCard from '@/components/basicArchCard/bigArchCard.vue'
import {searchByUserApi, deleteApi, deleteAllApi} from '@/api/savedArchitecture'

const pageSize = 12

const savedRows = ref([])
const totalSaved = ref(0)
const currentPage = ref(1)
const loading = ref(true)
const loadError = ref('')

const confirmation = ref(null)
const confirming = ref(false)
const confirmError = ref('')
const cancelButton = ref(null)

let latestLoad = 0
let hasActivated = false

const totalPages = computed(() =>
  Math.max(1, Math.ceil(totalSaved.value / pageSize))
)

const visibleRows = computed(() => savedRows.value)

const confirmTitle = computed(() =>
  confirmation.value?.type === 'all'
    ? 'Clear all history?'
    : 'Remove this building?'
)

const confirmButtonText = computed(() =>
  confirmation.value?.type === 'all'
    ? 'Clear History'
    : 'Remove Building'
)

async function loadSavedBuildings(page = currentPage.value) {
  const requestedPage = Math.max(1, Number(page) || 1)
  const loadId = ++latestLoad

  loading.value = true
  loadError.value = ''
  savedRows.value = []

  try {
    const response = await searchByUserApi(requestedPage)

    if (loadId !== latestLoad) return false

    if (response?.code !== 1 ||!Array.isArray(response.data?.savedArchitectures)) {
      throw new Error(response?.msg || 'Could not load saved buildings')
    }

    const count = Number(response.data.totSavedArch)
    if (!Number.isFinite(count) || count < 0) {
      throw new Error('Invalid saved building count')
    }

    totalSaved.value = count
    const lastPage = Math.max(1, Math.ceil(count / pageSize))

    if (requestedPage > lastPage) {
      currentPage.value = lastPage
      return true
    }

    savedRows.value = response.data.savedArchitectures
      .filter(row =>
        Number.isInteger(Number(row?.id)) &&
        Number(row.id) > 0 &&
        Number.isInteger(Number(row?.idArch)) &&
        Number(row.idArch) > 0
      ) .map(row => ({...row,id: Number(row.id), idArch: Number(row.idArch)}))
    currentPage.value = requestedPage
    return true
  } catch (error) {
    if (loadId !== latestLoad) return false
    console.error('Loading saved buildings failed:', error)
    loadError.value =error?.response?.data?.msg ||error?.message ||'Could not load saved buildings'
    return false
  } finally {
    if (loadId === latestLoad) {
      loading.value = false
    }
  }
}

watch(currentPage, page => {
  if (totalSaved.value > 0) {
    loadSavedBuildings(page)
  }
})

onMounted(() => {
  loadSavedBuildings(1)
})

onActivated(() => {
  if (hasActivated) {
    loadSavedBuildings(currentPage.value)
  }
  hasActivated = true
})

async function openConfirmation(type, row = null) {
  if (loading.value || confirming.value) return

  confirmation.value = { type, row }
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
      : await deleteApi(action.row.id)

    if (response?.code !== 1) {
      throw new Error(response?.msg || 'Could not remove saved building')
    }

    confirmation.value = null

    if (action.type === 'all') {
      ++latestLoad
      savedRows.value = []
      totalSaved.value = 0
      currentPage.value = 1
      loading.value = false
      loadError.value = ''

      ElMessage.success('Saved buildings cleared')
      return
    }

    savedRows.value = savedRows.value.filter(
      row => row.id !== action.row.id
    )
    totalSaved.value = Math.max(0, totalSaved.value - 1)

    const nextPage = Math.min(
      currentPage.value,
      totalPages.value
    )

    ElMessage.success('Building removed from saved buildings')

    if (totalSaved.value === 0) {
      currentPage.value = 1
    } else if (nextPage !== currentPage.value) {
      currentPage.value = nextPage
    } else {
      await loadSavedBuildings(nextPage)
    }
  } catch (error) {
    console.error('Removing saved building failed:', error)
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
  <section class="saved-buildings" :aria-busy="loading">
    <p v-if="loading || (!loadError && totalSaved > 0)" class="description">
      Your saved architectural works ({{ totalSaved }} items)
    </p>

    <div class="card-area" :class="{ 'card-area--empty': !loading && !loadError && totalSaved === 0 }">
      <p v-if="loading && savedRows.length === 0" class="empty-state">
        Loading saved buildings...
      </p>

      <div v-else-if="loadError" class="saved-feedback" role="alert">
        <p>{{ loadError }}</p>
        <button type="button" @click="loadSavedBuildings(currentPage)">
          Try again
        </button>
      </div>

      <div v-else-if="visibleRows.length" class="saved-grid">
        <div
          v-for="row in visibleRows"
          :key="row.id"
          class="card-slot"
        >
          <BigArchCard :idArch="row.idArch" />

          <div class="saved-meta">
            <span class="saved-label">Saved</span>

            <button
              type="button"
              class="remove-saved"
              :aria-label="`Remove building ${row.idArch} from saved buildings`"
              :disabled="loading || confirming"
              @click="openConfirmation('one', row)"
            >
              <el-icon><Delete /></el-icon>
            </button>
          </div>
        </div>
      </div>

      <div v-else-if="totalSaved === 0" class="saved-empty">
        <div class="saved-empty-icon" aria-hidden="true">
          <svg viewBox="0 0 24 24">
            <circle cx="12" cy="12" r="8" />
            <path d="M12 7v5l3 2" />
          </svg>
        </div>

        <h3>No saved buildings yet</h3>

        <div class="saved-empty-copy">
          Save the buildings you love and<br />
          they'll be collected here.
        </div>

        <RouterLink to="/home" class="saved-empty-link">
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <path d="M3 5.5 9 3l6 2.5L21 3v15.5L15 21l-6-2.5L3 21V5.5Z" />
            <path d="M9 3v15.5M15 5.5V21" />
          </svg>
          Explore the map
        </RouterLink>
      </div>

      <p v-else class="saved-feedback">
        No saved buildings to show on this page.
      </p>
    </div>

    <div v-if="totalSaved > 0 && !loadError" class="pagination">
      <button
        type="button"
        aria-label="Previous page"
        :disabled="currentPage === 1 || loading"
        @click="currentPage--"
      >
        <el-icon><ArrowLeft /></el-icon>
      </button>

      <span>{{ currentPage }}/{{ totalPages }}</span>

      <button
        type="button"
        aria-label="Next page"
        :disabled="currentPage === totalPages || loading"
        @click="currentPage++"
      >
        <el-icon><ArrowRight /></el-icon>
      </button>
    </div>

    <div v-if="totalSaved > 0 && !loadError" class="footer">
      <button
        type="button"
        :disabled="totalSaved === 0 || loading || confirming"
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
          aria-labelledby="saved-confirm-title"
          @keydown.esc="closeConfirmation"
        >
          <div class="confirm-icon" aria-hidden="true">
            <el-icon><Delete /></el-icon>
          </div>

          <h2 id="saved-confirm-title" class="confirm-title">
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
.saved-buildings {
  min-width: 0;
  min-height: 420px;
  flex: 1;
  display: flex;
  flex-direction: column;
  padding-top: 8px;
}

.description {
  margin: 0 0 10px;
  color: #7a6a54;
  font-size: 13px;
}

.card-area {
  min-width: 0;
  min-height: 0;
  flex: 1;
  overflow: auto;
}

.card-area--empty {
  display: grid;
  place-items: center;
}

.saved-empty {
  box-sizing: border-box;
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 18px 12px 32px;
  text-align: center;
}

.saved-empty-icon {
  width: 92px;
  height: 92px;
  display: grid;
  place-items: center;
  border: 2px solid #e1d5bc;
  border-radius: 50%;
  background: #f3eddf;
  color: #b8922a;
}

.saved-empty-icon svg {
  width: 55px;
  height: 55px;
  fill: none;
  stroke: currentColor;
  stroke-width: 1.7;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.saved-empty h3 {
  margin: 15px 0 10px;
  color: #302b25;
  font-size: 22px;
  font-weight: 700;
}

.saved-empty-copy {
  color: #7a6a54;
  font-size: 14px;
  line-height: 1.3;
}

.saved-empty-link {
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

.saved-empty-link:hover {
  background: #a78312;
}

.saved-empty-link:focus-visible {
  outline: 3px solid #6f5210;
  outline-offset: 3px;
}

.saved-empty-link svg {
  width: 27px;
  height: 27px;
  fill: none;
  stroke: currentColor;
  stroke-width: 1.8;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.saved-feedback {
  padding: 35px 0;
  color: #7a6a54;
  text-align: center;
}

.saved-feedback button {
  margin-top: 12px;
  padding: 8px 16px;
  border: 1px solid #b8922a;
  border-radius: 8px;
  background: #fffdf9;
  color: #7a5c17;
  font: inherit;
  cursor: pointer;
}

.saved-grid {
  display: grid;
  grid-template-columns: repeat(3, 235px);
  justify-content: space-between;
  margin-top: 12px;
  column-gap: 8px;
  row-gap: 16px;
}

.card-slot {
  width: 235px;
}

.card-slot :deep(.bigArchCard) {
  zoom: 0.93;
}

.saved-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 19px;
  margin-top: 2px;
}

.saved-label {
  color: #c3b4a2;
  font-size: 11px;
}

.remove-saved {
  display: grid;
  place-items: center;
  width: 21px;
  height: 21px;
  padding: 0;
  border: 0;
  background: transparent;
  color: #a99986;
  font-size: 14px;
  cursor: pointer;
}

.remove-saved:hover {
  color: #c0382b;
}

.remove-saved:disabled {
  opacity: 0.45;
  cursor: default;
}

.empty-state {
  padding: 35px 0;
  color: #9d8b77;
  text-align: center;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
  padding-bottom: 5px;
}

.pagination button,
.pagination span {
  width: 36px;
  height: 36px;
  display: grid;
  place-items: center;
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
  justify-content: flex-end;
  flex-shrink: 0;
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

@media (max-width: 1110px) {
  .saved-grid {
    grid-template-columns: repeat(2, 235px);
    justify-content: start;
  }
}

@media (max-width: 900px) {
  .saved-grid {
    grid-template-columns: 235px;
  }
}
</style>