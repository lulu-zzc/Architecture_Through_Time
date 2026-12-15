<script setup>
import { computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore'

import SavedBuildings from './savedBuildings.vue'
import LikedPhotos from './likedPhotos.vue'
import MyPhotos from './myPhotos.vue'
import MyComments from './myComments.vue'
import MyBuildings from './myBuildings.vue'

const tabs = [
  { id: 'saved', label: 'Saved Buildings' },
  { id: 'liked', label: 'Liked Photos' },
  { id: 'photos', label: 'My Photos' },
  { id: 'comments', label: 'My Comments' },
  { id: 'buildings', label: 'My Buildings' },
]

const components = {
  saved: SavedBuildings,
  liked: LikedPhotos,
  photos: MyPhotos,
  comments: MyComments,
  buildings: MyBuildings,
}

const route = useRoute()
const router = useRouter()
const loginStore = useLogInAndSignUpStore()

const tabStorageKey = computed(() =>
  loginStore.userMe.id ? `userPageHistoryTab:${loginStore.userMe.id}`: null
)

const activeTab = computed(() => {
  const tab = route.query.tab
  if (tabs.some(item => item.id === tab)) return tab
  try {
    const key = tabStorageKey.value
    const savedTab = key ? sessionStorage.getItem(key) : null
    if (tabs.some(item => item.id === savedTab)) return savedTab
  } catch {
    // The URL still restores the tab when storage is unavailable.
  }

  return 'saved'
})

const activeComponent = computed(() => components[activeTab.value])

watch(
  [() => route.name, () => route.query.section, () => route.query.tab, tabStorageKey],
  ([page, section, tab, key]) => {
    if (
      page !== 'userpage' ||
      section !== 'history' ||
      !key ||
      !tabs.some(item => item.id === tab)
    ) return

    try {
      sessionStorage.setItem(key, tab)
    } catch {
      // The URL still restores the tab when storage is unavailable.
    }
  },
  { immediate: true }
)

function selectTab(id) {
  if (route.query.section === 'history' && route.query.tab === id) return

  return router.replace({
    query: { ...route.query, section: 'history', tab: id },
  })
}

</script>

<template>
  <section class="section-panel history-panel">
    <header class="history-heading">
      <h2>History</h2>
      <p>Everything you have saved, liked, and contributed</p>
    </header>

    <nav class="history-tabs" aria-label="History categories">
      <button
        v-for="tab in tabs"
        :key="tab.id"
        type="button"
        :class="{ active: activeTab === tab.id }"
        :aria-current="activeTab === tab.id ? 'page' : undefined"
        @click="selectTab(tab.id)"
      >
        {{ tab.label }}
      </button>
    </nav>

    <div class="history-content">
      <Transition name="history-switch" mode="out-in">
        <KeepAlive>
          <component
            :is="activeComponent"
            :key="activeTab"
          />
        </KeepAlive>
      </Transition>
    </div>
  </section>
</template>

<style scoped>
.history-panel {
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.history-heading {
  margin-bottom: 22px;
}

.history-heading h2 {
  color: #2b2620;
  font-size: 20px;
}

.history-heading p {
  margin-top: 4px;
  color: #7a6a54;
  font-size: 13px;
}

.history-tabs {
  display: flex;
  gap: 24px;
  overflow-x: auto;
  border-bottom: 1px solid #e0d5c3;
}

.history-tabs button {
  flex: 0 0 auto;
  padding: 8px 0;
  border: 0;
  border-bottom: 2px solid transparent;
  background: transparent;
  color: #7a6a54;
  font: inherit;
  font-size: 13px;
  white-space: nowrap;
  cursor: pointer;
}

.history-tabs button.active {
  border-bottom-color: #b8922a;
  color: #b8922a;
  font-weight: 700;
}

.history-content {
  min-width: 0;
  min-height: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.history-switch-enter-active,
.history-switch-leave-active {
  transition: opacity 180ms ease, transform 180ms ease;
}

.history-switch-enter-from {
  opacity: 0;
  transform: translateY(8px);
}

.history-switch-leave-to {
  opacity: 0;
  transform: translateY(-5px);
}

@media (prefers-reduced-motion: reduce) {
  .history-switch-enter-active,
  .history-switch-leave-active {
    transition: none;
  }
}
</style>