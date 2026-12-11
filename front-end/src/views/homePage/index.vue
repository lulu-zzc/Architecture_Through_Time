<script setup>
import { computed, ref, shallowRef, watch } from 'vue'
import HeaderWithUser from '@/components/headers/headerWithUser.vue'
import Timeline from '@/components/homepageComponents/timeline.vue'
import StyleSelector from '@/components/homepageComponents/styleSelector.vue'
import ThreeDEarthMap from '@/components/homepageComponents/threeDEarthMap.vue'
import { searchAllApi } from '@/api/architecture'
import { usedetailedArchInfoListStore } from '@/stores/detailedArchInfoListStore'

const MIN_YEAR = 1100
const currentYear = new Date().getFullYear()

const styleStore = usedetailedArchInfoListStore()

const selectedStyles = ref([])
const startYear = ref(MIN_YEAR)
const endYear = ref(currentYear)

const allBuildings = shallowRef([])
const buildingsLoading = ref(false)

function handleSelect(styleIds) {
  selectedStyles.value = styleIds
}

function handleYearChange(years) {
  startYear.value = years.startYear
  endYear.value = years.endYear
}

let latestLoadId = 0

async function loadAllBuildings(styles) {
  const loadId = ++latestLoadId
  buildingsLoading.value = true

  try {
    const allStyleIds = styles.map((style) => style.id)
    const result = await searchAllApi(MIN_YEAR, currentYear, allStyleIds)

    if (loadId !== latestLoadId) return

    allBuildings.value =
      result.code && Array.isArray(result.data) ? result.data : []
  } catch (error) {
    if (loadId !== latestLoadId) return

    console.error('Loading architectures failed:', error)
    allBuildings.value = []
  } finally {
    if (loadId === latestLoadId) {
      buildingsLoading.value = false
    }
  }
}

watch(
  () => styleStore.styleList,
  (styles) => {
    if (Array.isArray(styles) && styles.length > 0) {
      loadAllBuildings(styles)
    }
  },
  { immediate: true },
)

function validCoordinate(value, min, max) {
  if (
    typeof value !== 'number' &&
    (typeof value !== 'string' || value.trim() === '')
  ) {
    return false
  }

  const number = Number(value)
  return Number.isFinite(number) && number >= min && number <= max
}

const archList = computed(() => {
  const selectedIds = new Set(selectedStyles.value.map(Number))
  if (selectedIds.size === 0) return []

  return allBuildings.value.filter((building) => {
    const year = Number(building.year)
    const longitude = building.longitude ?? building.longtitude

    return (
      Number.isFinite(year) &&
      year >= startYear.value &&
      year <= endYear.value &&
      selectedIds.has(Number(building.style)) &&
      validCoordinate(building.latitude, -90, 90) &&
      validCoordinate(longitude, -180, 180)
    )
  })
})

const introTitleVisible = ref(true)
let pointerStart = null
const TITLE_DISMISS_DISTANCE = 24

function handlePagePointerMove(event) {
  if (event.pointerType !== 'mouse' || !introTitleVisible.value) return

  if (!pointerStart) {
    pointerStart = { x: event.clientX, y: event.clientY }
    return
  }

  const dx = event.clientX - pointerStart.x
  const dy = event.clientY - pointerStart.y

  if (Math.hypot(dx, dy) >= TITLE_DISMISS_DISTANCE) {
    introTitleVisible.value = false
  }
}
</script>

<template>
  <div class="home-page" @pointermove="handlePagePointerMove">
    <div class="header-layer">
      <HeaderWithUser />
    </div>

    <div class="mainArea">
      <Transition name="intro-title">
        <h1 v-if="introTitleVisible" class="home-title">
          Architecture<br />
          Through Time
          <span class="home-title__ornament" aria-hidden="true"></span>
        </h1>
      </Transition>

      <div class="map-controls">
        <div class="timeline-layer">
          <Timeline :minYear="MIN_YEAR" @change="handleYearChange" />
        </div>

        <div class="style-selector-layer">
          <StyleSelector @change="handleSelect" />
        </div>
      </div>

      <ThreeDEarthMap
        class="earth-layer"
        :buildings="archList"
        :startYear="startYear"
        :endYear="endYear"
        :selected-style-ids="selectedStyles"
      />

    </div>
  </div>
</template>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  position: relative;
  width: 100%;
  height: 100dvh;
  overflow: hidden;

  background-image: url('@/assets/homePageBackground.png');
  background-position: center;
  background-repeat: no-repeat;
  background-size: cover;
}

.mainArea {
  position: relative;
  flex: 1;
  min-height: 0;
  width: 100%;
}

.mainArea > .earth-layer {
  position: relative;
  z-index: 2000;
  height: 100dvh;
}


.header-layer {
  z-index: 3003;
  top: 0;
  left: 0;
  width: 100%;
}

.earth-layer {
  position: relative;
  z-index: 2000;
}

.map-controls {
  position: absolute;
  inset: clamp(36px, 6dvh, 60px) 12px
       clamp(28px, 4.5dvh, 44px) clamp(12px, 4vw, 45px);
  z-index: 3002;
  display: grid;
  grid-template-rows: minmax(0, 1fr) auto;
  row-gap: 24px;
  pointer-events: none;
  top: calc(clamp(36px, 6dvh, 60px) - 4px);
  bottom: calc(clamp(28px, 4.5dvh, 44px) + 4px);
}

.timeline-layer {
  width: 100px;
  min-height: 0;
  margin-inline-start: clamp(0px, calc(7vw - 36px), 35px);
  container: timeline / size;
  height: min(100%, 67dvh, 670px);
  align-self: start;
}

.timeline-layer :deep(.year-timeline__handle),
.style-selector-layer {
  pointer-events: auto;
}

.style-selector-layer {
  width: min(536px, 100%);
}

@media (max-width: 760px) {
  .map-controls {
    bottom: 88px;
  }
}

.home-title {
  position: absolute;
  z-index: 2001;
  top: clamp(28px, 5vh, 70px);
  left: clamp(190px, 17vw, 330px);
  width: max-content;
  margin: 0;
  color: rgba(66, 48, 33, 0.7);
  font-family: "Cormorant Garamond", "Inria Serif", Georgia, serif;
  font-size: clamp(38px, 3.2vw, 56px);
  font-weight: 400;
  line-height: 1.1;
  letter-spacing: -0.025em;
  pointer-events: none;
}

.home-title__ornament {
  position: relative;
  display: block;
  width: min(240px, 90%);
  height: 12px;
  margin-top: 8px;
}

.home-title__ornament::before {
  content: "";
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(
    to right,
    rgba(90, 67, 45, 0.55),
    rgba(90, 67, 45, 0.1)
  );
}

.home-title__ornament::after {
  content: "";
  position: absolute;
  top: 50%;
  left: 18px;
  width: 6px;
  height: 6px;
  background: #80684a;
  transform: translateY(-50%) rotate(45deg);
}

.intro-title-leave-active {
  transition:
    opacity 1200ms cubic-bezier(0.22, 0.61, 0.36, 1),
    transform 1200ms cubic-bezier(0.22, 0.61, 0.36, 1);
}

.intro-title-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

@keyframes count-pop {
  from {
    transform: scale(1.18);
  }

  to {
    transform: scale(1);
  }
}

@media (prefers-reduced-motion: reduce) {
  .building-count__number {
    animation: none;
  }
}
</style>