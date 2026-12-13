<script setup>
import { computed, ref, watch, onMounted } from 'vue'

const props = defineProps({
  /** The first year shown at the top of the timeline. */
  minYear: {
    type: Number,
    required: true,
  },
  /** The selected range's first year. Supports v-model:startYear. */
  startYear: {
    type: Number,
    default: undefined,
  },
  /** The selected range's last year. Supports v-model:endYear. */
  endYear: {
    type: Number,
    default: undefined,
  },
})

const emit = defineEmits([
  'update:startYear',
  'update:endYear',
  'change',
])

const currentYear = new Date().getFullYear()
const lastFiftyYear = Math.floor(currentYear / 100) * 100
const recentYearsScale = 1.35
const recentSegmentStart = computed(() => Math.max(props.minYear, lastFiftyYear))
const yearSpan = computed(() => (
  recentSegmentStart.value - props.minYear
  + (currentYear - recentSegmentStart.value) * recentYearsScale
))

// limit year range
function clampYear(year) {
  return Math.min(currentYear, Math.max(props.minYear, Math.round(year)))
}

const selectedStart = ref(
  clampYear(props.startYear ?? props.minYear),
)
const selectedEnd = ref(
  Math.max(selectedStart.value, clampYear(props.endYear ?? currentYear)),
  clampYear(props.endYear ?? currentYear),
)

watch(
  () => props.startYear,
  (year) => {
    if (year === undefined) return
    selectedStart.value = Math.min(clampYear(year), selectedEnd.value)
  },
)

watch(
  () => props.endYear,
  (year) => {
    if (year === undefined) return
    selectedEnd.value = Math.max(clampYear(year), selectedStart.value)
  },
)

const decadeTicks = computed(() => {
  const years = new Set([props.minYear, currentYear])
  const firstFullDecade = Math.ceil(props.minYear / 100) * 100

  for (let year = firstFullDecade; year < currentYear; year += 100) {
    years.add(year)
  }

  return [...years].sort((a, b) => a - b)
})

function yearToPercent(year) {
  const position = year <= recentSegmentStart.value
    ? year - props.minYear
    : recentSegmentStart.value - props.minYear
      + (year - recentSegmentStart.value) * recentYearsScale

  return (position / yearSpan.value) * 100
}

const startPosition = computed(() => yearToPercent(selectedStart.value))
const endPosition = computed(() => yearToPercent(selectedEnd.value))
const rangeLabelPosition = computed(() => {
  const middle = (startPosition.value + endPosition.value) / 2
  return Math.min(92, Math.max(8, middle))
})

const scaleElement = ref(null)
const activeHandle = ref(null)
const pointerOffset = ref(0)

function yearFromPointer(clientY) {
  const bounds = scaleElement.value?.getBoundingClientRect()
  if (!bounds) return props.minYear

  const offset = Math.min(bounds.height, Math.max(0, clientY - bounds.top))
  const position = (offset / bounds.height) * yearSpan.value
  const regularYearsSpan = recentSegmentStart.value - props.minYear
  const year = position <= regularYearsSpan
    ? props.minYear + position
    : recentSegmentStart.value + (position - regularYearsSpan) / recentYearsScale

  return clampYear(year)
}

function commitYear(handle, requestedYear) {
  if (handle === 'start') {
    const year = Math.min(clampYear(requestedYear), selectedEnd.value)
    if (year === selectedStart.value) return

    selectedStart.value = year
    emit('update:startYear', year)
  } else {
    const year = Math.max(clampYear(requestedYear), selectedStart.value)
    if (year === selectedEnd.value) return

    selectedEnd.value = year
    emit('update:endYear', year)
  }

  emit('change', {
    startYear: selectedStart.value,
    endYear: selectedEnd.value,
  })
}

function beginDrag(handle, event) {
  const bounds = scaleElement.value?.getBoundingClientRect()
  const handlePosition = handle === 'start' ? startPosition.value : endPosition.value
  const handleElement = event.currentTarget

  if (bounds) {
    const handleCenter = bounds.top + (handlePosition / 100) * bounds.height
    pointerOffset.value = event.clientY - handleCenter
  }

  activeHandle.value = handle
  handleElement.setPointerCapture(event.pointerId)
}

function continueDrag(event) {
  if (!activeHandle.value) return
  commitYear(
    activeHandle.value,
    yearFromPointer(event.clientY - pointerOffset.value),
  )
}

function finishDrag(event) {
  const target = event.currentTarget
  if (target.hasPointerCapture(event.pointerId)) {
    target.releasePointerCapture(event.pointerId)
  }
  activeHandle.value = null
  pointerOffset.value = 0
}

function onHandleKeydown(handle, event) {
  let nextYear

  switch (event.key) {
    case 'ArrowUp':
    case 'ArrowLeft':
      nextYear = (handle === 'start' ? selectedStart.value : selectedEnd.value) - 1
      break
    case 'ArrowDown':
    case 'ArrowRight':
      nextYear = (handle === 'start' ? selectedStart.value : selectedEnd.value) + 1
      break
    case 'Home':
      nextYear = props.minYear
      break
    case 'End':
      nextYear = currentYear
      break
  }

  if (nextYear === undefined) return
  event.preventDefault()
  commitYear(handle, nextYear)
}

onMounted(()=>{
  emit('change', {
    startYear: selectedStart.value,
    endYear: selectedEnd.value,
  })
})
</script>

<template>
  <section
    class="year-timeline"
    aria-label="Year range"
  >
    <div ref="scaleElement" class="year-timeline__scale">
      <div class="year-timeline__rail" aria-hidden="true" />
      <div
        class="year-timeline__selection"
        :style="{
          top: `${startPosition}%`,
          height: `${endPosition - startPosition}%`,
        }"
        aria-hidden="true"
      />

      <div
        v-for="year in decadeTicks"
        :key="year"
        class="year-timeline__tick"
        :class="{
          'year-timeline__tick--edge':
            year === props.minYear || year === currentYear,
        }"
        :style="{ top: `${yearToPercent(year)}%` }"
        aria-hidden="true"
      >
        <span class="year-timeline__year">{{ year }}</span>
        <span class="year-timeline__mark" />
      </div>

      <button
        class="year-timeline__handle"
        :class="{
          'year-timeline__handle--dragging': activeHandle === 'start',
        }"
        :style="{ top: `${startPosition}%` }"
        type="button"
        role="slider"
        aria-label="Start year"
        aria-orientation="vertical"
        :aria-valuemin="props.minYear"
        :aria-valuemax="selectedEnd"
        :aria-valuenow="selectedStart"
        @pointerdown.prevent="beginDrag('start', $event)"
        @pointermove.prevent="continueDrag"
        @pointerup="finishDrag"
        @pointercancel="finishDrag"
        @keydown="onHandleKeydown('start', $event)"
      >
        <span class="year-timeline__handle-core" />
      </button>

      <button
        class="year-timeline__handle"
        :class="{
          'year-timeline__handle--dragging': activeHandle === 'end',
        }"
        :style="{ top: `${endPosition}%` }"
        type="button"
        role="slider"
        aria-label="End year"
        aria-orientation="vertical"
        :aria-valuemin="selectedStart"
        :aria-valuemax="currentYear"
        :aria-valuenow="selectedEnd"
        @pointerdown.prevent="beginDrag('end', $event)"
        @pointermove.prevent="continueDrag"
        @pointerup="finishDrag"
        @pointercancel="finishDrag"
        @keydown="onHandleKeydown('end', $event)"
      >
        <span class="year-timeline__handle-core" />
      </button>

      <output
        class="year-timeline__range"
        :style="{ top: `${rangeLabelPosition}%` }"
        aria-live="polite"
      >
        {{ selectedStart }} <span aria-hidden="true">—</span>
        <span class="sr-only">to</span> {{ selectedEnd }}
      </output>
    </div>
  </section>
</template>

<style scoped>
.year-timeline {
  --timeline-ink: #3a332c;
  --timeline-muted: #c8bba8;
  --timeline-accent: #8b6737;
  --timeline-paper: #f5efe5;
  height: 100%;
  box-sizing: border-box;
  font-family: 'Inria Serif', serif;
}

.year-timeline *,
.year-timeline *::before,
.year-timeline *::after {
  box-sizing: border-box;
}

.year-timeline__scale {
  position: relative;
  width: 100%;
  height: 100%;
  user-select: none;
}

.year-timeline__rail,
.year-timeline__selection {
  position: absolute;
  left: 84px;
  width: 2.5px;
  pointer-events: none;
}

.year-timeline__rail {
  top: 0;
  bottom: 0;
  background: color-mix(in srgb, var(--timeline-muted) 72%, transparent);
}

.year-timeline__selection {
  z-index: 1;
  background: var(--timeline-accent);
}

.year-timeline__tick {
  position: absolute;
  left: 0;
  width: 85px;
  height: 1px;
  transform: translateY(-50%);
  pointer-events: none;
}

.year-timeline__year {
  position: absolute;
  right: 25px;
  top: 50%;
  min-width: 48px;
  transform: translateY(-50%);
  color: var(--timeline-ink);
  font-size: 15px;
  font-variant-numeric: tabular-nums;
  line-height: 1;
  text-align: right;
}

.year-timeline__mark {
  position: absolute;
  right: 0;
  top: 0;
  width: 13px;
  height: 2px;
  background: color-mix(in srgb, var(--timeline-muted) 48%, transparent);
}

.year-timeline__tick--edge .year-timeline__year {
  font-size: 18px;
}

.year-timeline__tick--edge .year-timeline__mark {
  right: -3px;
  top: -3px;
  width: 7px;
  height: 7px;
  border: 1px solid var(--timeline-muted);
  border-radius: 50%;
  background: var(--timeline-paper);
}

.year-timeline__handle {
  position: absolute;
  z-index: 3;
  left: 84px;
  width: 26px;
  height: 26px;
  margin: 0;
  padding: 0;
  transform: translate(-50%, -50%);
  border: 1px solid var(--timeline-muted);
  border-radius: 50%;
  outline: none;
  background: rgb(245 239 229 / 58%);
  box-shadow: 0 1px 4px rgb(72 54 31 / 16%);
  cursor: ns-resize;
  touch-action: none;
  transition:
    box-shadow 150ms ease,
    transform 150ms ease;
}

.year-timeline__handle-core {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 10px;
  height: 10px;
  transform: translate(-50%, -50%);
  border-radius: 50%;
  background: radial-gradient(circle at 34% 30%, #fff 0 12%, #b18a55 38%, #6e4b23 100%);
  box-shadow: 0 1px 2px rgb(43 33 21 / 32%);
}

.year-timeline__handle:hover,
.year-timeline__handle--dragging {
  box-shadow: 0 2px 6px rgb(72 54 31 / 22%);
  transform: translate(-50%, -50%) scale(1.05);
}

.year-timeline__handle:focus-visible {
  outline: 2px solid var(--timeline-ink);
  outline-offset: 5px;
}

.year-timeline__range {
  position: absolute;
  z-index: 2;
  left: 100px;
  padding: 8px;
  transform: translateY(-50%);

  border: 1px solid rgb(255 255 255 / 68%);
  border-radius: 12px;
  background:
    radial-gradient(
      ellipse at 22% 0%,
      rgb(255 255 255 / 18%),
      transparent 67%
    ),
    linear-gradient(
      145deg,
      rgb(255 251 244 / 10%),
      rgb(231 218 199 / 5%)
    );
  -webkit-backdrop-filter: blur(4px) saturate(1.2);
  backdrop-filter: blur(4px) saturate(1.2);
  box-shadow:
    inset 0 1px 1px rgb(255 255 255 / 35%),
    inset 0 -1px 2px rgb(117 86 51 / 10%),
    0 2px 8px rgb(67 48 24 / 10%);

  color: var(--timeline-ink);
  font-size: 14px;
  font-variant-numeric: tabular-nums;
  line-height: 1;
  text-align: center;
  white-space: nowrap;
  pointer-events: none;
}

.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  padding: 0;
  margin: -1px;
  overflow: hidden;
  clip: rect(0, 0, 0, 0);
  white-space: nowrap;
  border: 0;
}

@media (prefers-reduced-motion: reduce) {
  .year-timeline__handle {
    transition: none;
  }
}

@container timeline (max-height: 440px) {
  .year-timeline__tick:not(.year-timeline__tick--edge):has(
    + .year-timeline__tick--edge
  ) .year-timeline__year {
    visibility: hidden;
  }
}
</style>
