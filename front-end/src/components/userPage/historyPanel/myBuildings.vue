<script setup>
import { computed, onActivated, onMounted, ref } from 'vue'
import BigArchCard from '@/components/basicArchCard/bigArchCard.vue'
import TemporaryArchCard from '@/components/basicArchCard/temporaryBigArchCard.vue'
import { searchTemporaryArchByUserApi } from '@/api/temporaryArchitecture'
import { usedetailedArchInfoListStore } from '@/stores/detailedArchInfoListStore'

const styleStore = usedetailedArchInfoListStore()

const buildings = ref([])
const totalBuildings = ref(0)
const backendTotalPages = ref(0)
const currentPage = ref(1)
const loading = ref(true)
const loadError = ref('')
const cardArea = ref(null)

let latestRequest = 0
let hasActivated = false

const totalPages = computed(() =>
  Math.max(1, backendTotalPages.value)
)

function statusInfo(state) {
  if (Number(state) === 1) {
    return { label: 'Approved', className: 'status-approved' }
  }

  if (state != null && Number(state) === 0) {
    return { label: 'Pending review', className: 'status-pending' }
  }

  if (Number(state) === -1) {
    return { label: 'Rejected', className: 'status-rejected' }
  }

  return { label: 'Status unknown', className: 'status-unknown' }
}

function canShowBigArchCard(building) {
  const idArch = Number(building.idArch)
  const linkedId = Number(building.architecture?.id)

  return (
    Number(building.state) === 1 &&
    Number.isInteger(idArch) &&
    idArch > 0 &&
    linkedId === idArch &&
    styleStore.styleLoaded
  )
}

function formatDate(value) {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(0, 19)
}

async function loadBuildings(page = 1) {
  const requestedPage = Math.max(1, Number(page) || 1)
  const requestId = ++latestRequest

  loading.value = true
  loadError.value = ''

  try {
    const response = await searchTemporaryArchByUserApi(requestedPage)

    if (requestId !== latestRequest) return

    const data = response?.data

    if (
      response?.code !== 1 ||
      !Array.isArray(data?.temporaryArchitectures)
    ) {
      throw new Error(response?.msg || 'Could not load your submissions')
    }

    const count = Number(data.totTempArch)
    const pages = Number(data.totPage)

    if (
      !Number.isInteger(count) ||
      count < 0 ||
      !Number.isInteger(pages) ||
      pages < 0
    ) {
      throw new Error('Invalid submission pagination data')
    }

    const lastPage = Math.max(1, pages)

    if (requestedPage > lastPage) {
      await loadBuildings(lastPage)
      return
    }

    buildings.value = data.temporaryArchitectures
      .filter(building =>
        Number.isInteger(Number(building?.id)) &&
        Number(building.id) > 0
      )
      .map(building => ({
        ...building,
        id: Number(building.id)
      }))

    totalBuildings.value = count
    backendTotalPages.value = pages
    currentPage.value = requestedPage

    cardArea.value?.scrollTo({ top: 0 })
  } catch (error) {
    if (requestId !== latestRequest) return

    console.error('Loading my building submissions failed:', error)

    buildings.value = []
    loadError.value =
      error?.response?.data?.msg ||
      error?.message ||
      'Could not load your submissions'
  } finally {
    if (requestId === latestRequest) {
      loading.value = false
    }
  }
}

function changePage(page) {
  if (
    loading.value ||
    page < 1 ||
    page > totalPages.value ||
    page === currentPage.value
  ) {
    return
  }

  loadBuildings(page)
}

function retry() {
  if (!styleStore.styleLoaded) {
    styleStore.searchAllStyle()
  }

  loadBuildings(currentPage.value)
}

onMounted(() => {
  styleStore.searchAllStyle()
  loadBuildings(1)
})

onActivated(() => {
  if (hasActivated) {
    loadBuildings(currentPage.value)
  }

  hasActivated = true
})
</script>

<template>
  <section class="my-buildings" :aria-busy="loading">
    <p
      v-if="loading || (!loadError && totalBuildings > 0)"
      class="description"
    >
      Your buildings ({{ totalBuildings }} items)
    </p>

    <div
      ref="cardArea"
      class="card-area"
      :class="{
        'card-area--empty':
          !loading && !loadError && totalBuildings === 0
      }"
    >
      <p v-if="loading" class="empty-state">
        Loading your buildings...
      </p>

      <div v-else-if="loadError" class="empty-state" role="alert">
        <p>{{ loadError }}</p>
        <button type="button" @click="retry">
          Try Again
        </button>
      </div>

      <div v-else-if="buildings.length" class="building-grid">
        <article
          v-for="building in buildings"
          :key="building.id"
          class="building-slot"
        >
          <div class="card-shell">
            <TemporaryArchCard
              v-if="canShowBigArchCard(building)"
              :idArch="Number(building.idArch)"
            />

            <TemporaryArchCard
              v-else
              :temporaryArch="building"
            />

            <span
              class="status-badge"
              :class="statusInfo(building.state).className"
            >
              {{ statusInfo(building.state).label }}
            </span>

            <button
              type="button"
              class="delete-building"
              aria-label="Building deletion unavailable"
              title="Building deletion is not available yet"
              disabled
            >
              <el-icon><Delete /></el-icon>
            </button>
          </div>

          <time
            v-if="building.createTime"
            class="submitted-time"
            :datetime="building.createTime"
          >
            Submitted · {{ formatDate(building.createTime) }}
          </time>
        </article>
      </div>

      <div v-else-if="totalBuildings === 0" class="buildings-empty">
        <div class="buildings-empty-icon" aria-hidden="true">
          <svg viewBox="0 0 24 24">
            <path d="m3 8 9-5 9 5-9 5Z" />
            <path d="m3 13 9 5 9-5" />
            <path d="m3 18 9 5 9-5" />
          </svg>
        </div>

        <h3>You haven’t submitted any building yet</h3>

        <div class="buildings-empty-copy">
          Know a building that's missing?<br />
          Add it for everyone to discover.
        </div>

        <button
          type="button"
          class="buildings-empty-button"
          disabled
        >
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <path d="M3 5.5 9 3l6 2.5L21 3v15.5L15 21l-6-2.5L3 21V5.5Z" />
            <path d="M9 3v15.5M15 5.5V21" />
          </svg>
          Submit a building
        </button>
      </div>

      <p v-else class="empty-state">
        No buildings to show on this page.
      </p>
    </div>

    <div
      v-if="totalBuildings > 0 && !loadError"
      class="bottom-actions"
    >
      <button
        type="button"
        class="submit-button"
        title="Building submission is not connected yet"
        disabled
      >
        <span class="plus-circle" aria-hidden="true">
          <el-icon><CirclePlus /></el-icon>
        </span>
        Submit a Building
      </button>

      <div class="pagination">
        <button
          type="button"
          aria-label="Previous page"
          :disabled="loading || currentPage === 1"
          @click="changePage(currentPage - 1)"
        >
          <el-icon><ArrowLeft /></el-icon>
        </button>

        <span>{{ currentPage }}/{{ totalPages }}</span>

        <button
          type="button"
          aria-label="Next page"
          :disabled="loading || currentPage === totalPages"
          @click="changePage(currentPage + 1)"
        >
          <el-icon><ArrowRight /></el-icon>
        </button>
      </div>

      <div aria-hidden="true"></div>
    </div>
  </section>
</template>

<style scoped>
.my-buildings {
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

.card-area {
  flex: 1;
  min-width: 0;
  min-height: 0;
  overflow-y: auto;
  scrollbar-color: #c8bba8 transparent;
}

.card-area--empty {
  display: grid;
  place-items: center;
}

.buildings-empty {
  box-sizing: border-box;
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 18px 12px 32px;
  text-align: center;
}

.buildings-empty-icon {
  width: 92px;
  height: 92px;
  display: grid;
  place-items: center;
  border: 2px solid #e1d5bc;
  border-radius: 50%;
  background: #f3eddf;
  color: #b8922a;
}

.buildings-empty-icon svg {
  width: 50px;
  height: 50px;
  fill: none;
  stroke: currentColor;
  stroke-width: 1.5;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.buildings-empty h3 {
  margin: 15px 0 10px;
  color: #302b25;
  font-size: 22px;
  font-weight: 700;
}

.buildings-empty-copy {
  color: #7a6a54;
  font-size: 14px;
  line-height: 1.3;
}

.buildings-empty-button {
  min-height: 46px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-top: 28px;
  padding: 0 30px;
  border: 0;
  border-radius: 18px;
  background: #b89217;
  color: white;
  font: inherit;
  font-size: 14px;
  font-weight: 700;
  opacity: 1;
  cursor: default;
}

.buildings-empty-button svg {
  width: 27px;
  height: 27px;
  fill: none;
  stroke: currentColor;
  stroke-width: 1.8;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.building-grid {
  display: grid;
  grid-template-columns: repeat(3, 235px);
  justify-content: space-between;
  column-gap: 8px;
  row-gap: 23px;
  padding: 14px 0px 8px 8px;
}

.building-slot {
  width: 235px;
  min-width: 0;
}

.card-shell {
  position: relative;
  width: 235px;
  min-height: 126px;
}

.card-shell :deep(.bigArchCard) {
  zoom: 0.93;
}

.status-badge {
  position: absolute;
  z-index: 3;
  top: -10px;
  left: -8px;
  padding: 5px 10px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 700;
  white-space: nowrap;
}

.status-approved {
  background: #e9f1e6;
  color: #608964;
}

.status-pending {
  background: #f3eee5;
  color: #aa7a1c;
}

.status-rejected {
  background: #fbefef;
  color: #c2382b;
}

.delete-building {
  position: absolute;
  z-index: 3;
  top: 9px;
  right: 7px;
  display: grid;
  place-items: center;
  width: 22px;
  height: 22px;
  padding: 0;
  border: 0;
  background:transparent;
  color: #2b2620;
  font-size: 14px;
  cursor: pointer;
}

.delete-building:hover {
  color: #c2382b;
}

.submitted-time {
  display: block;
  overflow: hidden;
  margin-top: 0px;
  color: #c3b4a2;
  font-size: 11px;
  text-align: right;
  text-overflow: ellipsis;
  white-space: nowrap;
  
}

.empty-state {
  padding: 35px 0;
  color: #9d8b77;
  text-align: center;
}

.bottom-actions {
  display: grid;
  flex-shrink: 0;
  grid-template-columns: 1fr auto 1fr;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
}

.submit-button {
  display: inline-flex;
  justify-self: start;
  align-items: center;
  gap: 7px;
  padding: 8px 10px;
  border: 0;
  border-radius: 12px;
  background: #b8922a;
  color: white;
  font: inherit;
  font-size: 12px;
  font-weight: 700;
  white-space: nowrap;
  cursor: pointer;
}

.submit-button:hover {
  background: #a47f20;
}

.plus-circle {
  width: 18px;
  height: 18px;
  font-size: 19px;
  line-height: 1;
}


.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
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
  box-sizing: border-box;
  width: min(400px, 100%);
  padding: 18px 20px 16px;
  border: 1px solid #e0d5c3;
  border-radius: 16px;
  background: #fffdf9;
  box-shadow: 0 18px 45px rgb(43 35 27 / 13%);
  text-align: center;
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
  margin: 0 0 20px;
  color: #2b2620;
  font-size: 18px;
  font-weight: 700;
}

.submit-form {
  margin-bottom: 16px;
  text-align: left;
}

.preview-note {
  margin: 0 0 14px;
  color: #7a6a54;
  font-size: 12px;
  line-height: 1.4;
}

.submit-form label {
  display: block;
  margin: 10px 0 5px;
  color: #6a5848;
  font-size: 12px;
  font-weight: 700;
}

.submit-form input {
  box-sizing: border-box;
  width: 100%;
  padding: 9px 10px;
  border: 1.5px solid #e0d5c3;
  border-radius: 8px;
  background: white;
  color: #2b2620;
  font: inherit;
}

.form-error {
  margin: 8px 0 0;
  color: #c2382b;
  font-size: 12px;
}

.dialog-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.dialog-actions button {
  min-height: 39px;
  border-radius: 9px;
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.cancel-button {
  border: 1.5px solid #e0d5c3;
  background: #fffdf8;
  color: #2b2620;
}

.confirm-button {
  border: 1.5px solid #c2382b;
  background: #c2382b;
  color: white;
}

.submit-confirm-button {
  border: 1.5px solid #b8922a;
  background: #b8922a;
  color: white;
}

@media (max-width: 820px) {
  .building-grid {
    grid-template-columns: repeat(2, 235px);
    justify-content: space-around;
  }
}

@media (max-width: 540px) {
  .building-grid {
    grid-template-columns: 235px;
    justify-content: center;
  }
}
</style>