<script setup>
import { computed, nextTick, ref , watch} from 'vue'
import NotGlowDot from '../notGlowDot/notGlowDot.vue'
import { usedetailedArchInfoListStore } from '@/stores/detailedArchInfoListStore'

const emit = defineEmits(['select', 'change'])

const detailedArchInfoListStore=usedetailedArchInfoListStore();

const styles = computed(() => {
  return detailedArchInfoListStore.styleList ?? []
})

const ITEM_WIDTH = 96
const VISIBLE_COUNT = 5
const DRAG_THRESHOLD = 28

const cloneCount = computed(() => (
  styles.value.length === 0 ? 0 : VISIBLE_COUNT + 1
))

const loopStyles = computed(() => {
  const styleList = styles.value
  const count = cloneCount.value
  if (count === 0) return []

  const getStyle = (index) => styleList[
    (index % styleList.length + styleList.length) % styleList.length
  ]

  return [
    ...Array.from(
      { length: count },
      (_, index) => getStyle(styleList.length - count + index),
    ),
    ...styleList,
    ...Array.from(
      { length: count },
      (_, index) => getStyle(index),
    ),
  ]
})

const selectedStyleIds = ref(new Set())
let selectionInitialized = false

watch(
    styles,
    (styleList) => {
        if (selectionInitialized || styleList.length === 0) return

        const ids = styleList.map(style => style.id)

        selectedStyleIds.value = new Set(ids)
        selectionInitialized = true

        emit('change', ids)
    },
    { immediate: true }
)

const currentIndex = ref(cloneCount.value)
const transitionEnabled = ref(true)
const transitionLocked = ref(false)
const dragging = ref(false)
const dragOffset = ref(0)

let dragStartX = 0
let suppressClick = false

watch(
  () => styles.value.length,
  () => {
    transitionEnabled.value = false
    transitionLocked.value = false
    dragOffset.value = 0
    currentIndex.value = cloneCount.value

    nextTick(() => {
      requestAnimationFrame(() => {
        requestAnimationFrame(() => {
          transitionEnabled.value = true
        })
      })
    })
  },
)

const trackStyle = computed(() => ({
  transform: `translate3d(${
    -currentIndex.value * ITEM_WIDTH + dragOffset.value
  }px, 0, 0)`,
}))

function selectStyle(style) {
  if (suppressClick) return

  const nextSelectedIds = new Set(selectedStyleIds.value)
  const wasSelected = nextSelectedIds.has(style.id)

  if (wasSelected) {
    nextSelectedIds.delete(style.id)
  } else {
    nextSelectedIds.add(style.id)
  }

  selectedStyleIds.value = nextSelectedIds

  emit('select', style.id)

  emit(
    'change',
    styles.value
      .filter((item) => nextSelectedIds.has(item.id))
      .map((item) => item.id),
  )
}

function move(direction) {
  if (
    styles.value.length < 2
    || transitionLocked.value
    || dragging.value
  ) return

  transitionEnabled.value = true
  transitionLocked.value = true
  currentIndex.value += direction
}

function normalizeLoop(event) {
  if (event.target !== event.currentTarget) return

  transitionLocked.value = false

  if (styles.value.length === 0) return

  let normalizedIndex = null

  if (
    currentIndex.value >= cloneCount.value + styles.value.length
  ) {
    normalizedIndex = currentIndex.value - styles.value.length
  } else if (currentIndex.value < cloneCount.value) {
    normalizedIndex = currentIndex.value + styles.value.length
  }

  if (normalizedIndex === null) return

  transitionEnabled.value = false
  currentIndex.value = normalizedIndex

  nextTick(() => {
    requestAnimationFrame(() => {
      requestAnimationFrame(() => {
        transitionEnabled.value = true
      })
    })
  })
}

function onWheel(event) {
  const distance = Math.abs(event.deltaX) > Math.abs(event.deltaY)
    ? event.deltaX
    : event.deltaY

  if (Math.abs(distance) < 3) return
  move(distance > 0 ? 1 : -1)
}

function beginDrag(event) {
  if (event.button !== 0 || transitionLocked.value) return

  dragging.value = true
  transitionEnabled.value = false
  dragStartX = event.clientX
  dragOffset.value = 0
}

function continueDrag(event) {
  if (!dragging.value) return
  dragOffset.value = event.clientX - dragStartX

  if (
    Math.abs(dragOffset.value) > 5
    && !event.currentTarget.hasPointerCapture(event.pointerId)
  ) {
    event.currentTarget.setPointerCapture(event.pointerId)
  }
}

function finishDrag(event) {
  if (!dragging.value) return

  const distance = dragOffset.value
  const viewport = event.currentTarget

  if (viewport.hasPointerCapture(event.pointerId)) {
    viewport.releasePointerCapture(event.pointerId)
  }

  dragging.value = false
  dragOffset.value = 0
  transitionEnabled.value = true

  if (Math.abs(distance) > 5) {
    suppressClick = true
    setTimeout(() => {
      suppressClick = false
    }, 0)
  }

  if (Math.abs(distance) >= DRAG_THRESHOLD) {
    move(distance < 0 ? 1 : -1)
  }
}
</script>

<template>
  <section class="architecture-styles" aria-label="Architectural styles">
    <h2 class="architecture-styles__title">SELECT ARCHITECTURAL STYLES</h2>

    <div class="architecture-styles__carousel">
      <button
        class="architecture-styles__arrow"
        type="button"
        aria-label="Show previous architectural style"
        @click="move(-1)"
      >
        <svg viewBox="0 0 16 24" aria-hidden="true">
          <path d="M13 2 3 12l10 10" />
        </svg>
      </button>

      <div
        class="architecture-styles__viewport"
        :class="{ 'architecture-styles__viewport--dragging': dragging }"
        @wheel.prevent="onWheel"
        @pointerdown="beginDrag"
        @pointermove="continueDrag"
        @pointerup="finishDrag"
        @pointercancel="finishDrag"
        @dragstart.prevent
      >
        <div
          class="architecture-styles__track"
          :class="{
            'architecture-styles__track--animated': transitionEnabled,
          }"
          :style="trackStyle"
          @transitionend="normalizeLoop"
        >
          <div
            v-for="(style, index) in loopStyles"
            :key="`${style.id}-${index}`"
            class="architecture-styles__item"
          >
            <button
              class="architecture-styles__style"
              :class="{
                'architecture-styles__style--selected':
                  selectedStyleIds.has(style.id),
              }"
              type="button"
              :aria-pressed="selectedStyleIds.has(style.id)"
              :title="style.name"
              @click="selectStyle(style)"
            >
              <span class="architecture-styles__label">
                {{ style.name }}
              </span>
              <NotGlowDot 
                :type="style.id" 
                v-show="selectedStyleIds.has(style.id)"
                class="architecture-styles__glow-dot"
              />
            </button>
          </div>
        </div>
      </div>

      <button
        class="architecture-styles__arrow"
        type="button"
        aria-label="Show next architectural style"
        @click="move(1)"
      >
        <svg viewBox="0 0 16 24" aria-hidden="true">
          <path d="m3 2 10 10L3 22" />
        </svg>
      </button>
    </div>

    <div class="architecture-styles__gear" aria-hidden="true" />
  </section>
</template>

<style scoped>
.architecture-styles {
  --styles-ink: #3a332c;
  --styles-muted: #c8bba8;
  --styles-metal: #8b6737;
  --styles-paper: #f5efe5;

  position: fixed;
  top: min(785px, calc(100dvh - 139px));
  box-sizing: border-box;
  width: 536px;
  height: 115px;
  padding: 13px 0 10px;
  color: var(--styles-ink);
  font-family: 'Inria Serif', Georgia, serif;
  margin-left: 45px;
}

.architecture-styles *,
.architecture-styles *::before,
.architecture-styles *::after {
  box-sizing: border-box;
}

.architecture-styles__title {
  height: 20px;
  margin: 0 40px 8px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.1em;
  line-height: 20px;
}

.architecture-styles__carousel {
  display: grid;
  grid-template-columns: 25px minmax(0, 1fr) 25px;
  gap: 3px;
  align-items: center;
  height: 52px;
}

.architecture-styles__arrow {
  display: grid;
  width: 25px;
  height: 48px;
  margin: 0;
  padding: 0;
  place-items: center;
  border: 0;
  background: transparent;
  color: var(--styles-metal);
  cursor: pointer;
}

.architecture-styles__arrow .el-icon{
    line-height: 20px;
    width: 20px;
}

.architecture-styles__arrow svg {
  width: 8px;
  height: 14px;
  overflow: visible;
  fill: none;
  stroke: currentColor;
  stroke-linecap: round;
  stroke-linejoin: round;
  stroke-width: 1.25;
  transition: transform 160ms ease;
}

.architecture-styles__arrow:hover svg {
  transform: scale(1.18);
}

.architecture-styles__arrow:focus-visible {
  outline: 1px solid var(--styles-metal);
  outline-offset: -5px;
}

.architecture-styles__viewport {
  position: relative;
  height: 52px;
  overflow: hidden;
  cursor: grab;
  touch-action: pan-y;
}

.architecture-styles__viewport--dragging {
  cursor: grabbing;
}

.architecture-styles__track {
  display: flex;
  width: max-content;
  height: 100%;
  will-change: transform;
}

.architecture-styles__track--animated {
  transition: transform 270ms cubic-bezier(0.22, 0.72, 0.25, 1);
}

.architecture-styles__item {
  flex: 0 0 96px;
  width: 96px;
  height: 52px;
}

.architecture-styles__style {
  position: relative;
  display: block;
  width: 100%;
  height: 52px;
  margin: 0;
  padding: 5px 5px 12px;
  overflow: visible;
  border: 0;
  background: transparent;
  color: var(--styles-ink);
  font: inherit;
  font-size: 14px;
  line-height: 1;
  text-align: center;
  white-space: nowrap;
  cursor: pointer;
}

.architecture-styles__label {
  display: -webkit-box;
  width: 100%;
  max-height: 32px;
  overflow: hidden;
  overflow-wrap: anywhere;
  white-space: normal;
  -webkit-box-orient: vertical;
}

.architecture-styles__style::after {
  content: '';
  position: absolute;
  left: 50%;
  bottom: 5px;
  width: 52px;
  height: 1px;
  transform: translateX(-50%) scaleX(0.35);
  background: var(--styles-metal);
  opacity: 0;
  transition:
    opacity 160ms ease,
    transform 160ms ease;
}

.architecture-styles__glow-dot {
  position: absolute;
  z-index: 1;
  left: 50%;
  bottom: 0px;
  transform: translateX(-50%);
  pointer-events: none;
}

.architecture-styles__style:hover {
  color: var(--styles-metal);
}

.architecture-styles__style--selected::after {
  opacity: 1;
}

.architecture-styles__style--selected::after {
  transform: translateX(-50%) scaleX(1);
}


.architecture-styles__style:focus-visible {
  outline: 1px solid var(--styles-metal);
  outline-offset: -4px;
}

.architecture-styles__gear {
  position: absolute;
  right: 40px;
  bottom: 2px;
  left: 40px;
  height: 8px;
  border-top: 1px solid rgb(139 103 55 / 32%);
  background-image:
    repeating-linear-gradient(
      90deg,
      transparent 0 4px,
      rgb(139 103 55 / 20%) 4px 5px
    ),
    repeating-linear-gradient(
      90deg,
      transparent 0 24px,
      rgb(139 103 55 / 38%) 24px 25px
    );
  background-position: left top;
  background-size: 100% 4px, 100% 7px;
  background-repeat: no-repeat;
  pointer-events: none;
}

@media (prefers-reduced-motion: reduce) {
  .architecture-styles__track--animated {
    transition-duration: 1ms;
  }

  .architecture-styles__arrow svg,
  .architecture-styles__style::after {
    transition: none;
  }
}
</style>
