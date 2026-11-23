<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import DetailedArchInfoCard from '@/components/detailedArchInfoCard/detailedArchInfoCard.vue'
import fallbackImage from '@/assets/noSearchingResult.jpg'
import { countryOptions } from '@/constants/country'

const props = defineProps({
  temporaryArch: {
    type: Object,
    required: true,
  },
  openInParent: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['open-detail'])
const isVisibleDetailedArchCard = ref(false)
const imageFailed = ref(false)

const detailId = computed(() => Number(props.temporaryArch?.idArch))

const canOpenDetail = computed(() =>
  Number(props.temporaryArch?.state) === 1 &&
  Number.isInteger(detailId.value) &&
  detailId.value > 0
)

const buildingName = computed(() =>
  props.temporaryArch?.name ||
  props.temporaryArch?.architecture?.name ||
  'Unnamed building'
)

const buildingImage = computed(() =>
  props.temporaryArch?.image ||
  props.temporaryArch?.architecture?.mainImage ||
  fallbackImage
)

const buildingYear = computed(() => {
  const year =props.temporaryArch?.time ??props.temporaryArch?.architecture?.year
  return year == null ? '' : String(year)
})

const buildingLocation = computed(() => {
  const city = String(props.temporaryArch?.city ?? '').trim()
  const countryId = Number(props.temporaryArch?.country)
  const countryName =countryOptions.find(country => country.id === countryId)?.name ?? ''
  return (
    [city, countryName].filter(Boolean).join(', ') ||
    props.temporaryArch?.architecture?.location ||
    'Location not provided'
  )
})

const buildingComment = computed(() =>
  String(props.temporaryArch?.comment ?? '').trim() || 'No comment added'
)

watch(buildingImage, () => {
  imageFailed.value = false
})

watch(detailId, () => {
  isVisibleDetailedArchCard.value = false
})

function showDetailedArchCard() {
  if (!canOpenDetail.value) return

  if (props.openInParent) {
    emit('open-detail', detailId.value)
    return
  }

  isVisibleDetailedArchCard.value = true
}

//comment show fully
const commentRef = ref(null)
const commentTruncated = ref(false)
let commentResizeObserver = null

function updateCommentOverflow() {
  const element = commentRef.value
  if (!element) return

  const container = element.parentElement
  const clippedByLineLimit = element.scrollHeight > element.clientHeight + 1
  const clippedByContainer =
    container &&
    element.getBoundingClientRect().bottom >
      container.getBoundingClientRect().bottom + 1

  commentTruncated.value =
    Boolean(clippedByLineLimit || clippedByContainer)
}

onMounted(async () => {
  await nextTick()
  updateCommentOverflow()

  if (typeof ResizeObserver !== 'undefined' && commentRef.value) {
    commentResizeObserver = new ResizeObserver(updateCommentOverflow)
    commentResizeObserver.observe(commentRef.value)

    if (commentRef.value.parentElement) {
      commentResizeObserver.observe(commentRef.value.parentElement)
    }
  }
})

onBeforeUnmount(() => {
  commentResizeObserver?.disconnect()
})

watch(buildingComment, async () => {
  await nextTick()
  updateCommentOverflow()
})
</script>

<template>
  <div class="bigArchCard">
    <div class="bigArchCard__content">
      <img
        class="bigArchCard__photo"
        :src="imageFailed ? fallbackImage : buildingImage"
        :alt="`${buildingName} image`"
        @error="imageFailed = true"
      >

      <div class="bigArchCard__rightSide">
        <h2 class="bigArchCard__title" :title="buildingName">
          <span class="bigArchCard__titleText">{{ buildingName }}</span>
        </h2>

        <div class="bigArchCard__meta">
          <div class="bigArchCard__row">
            <el-icon aria-hidden="true"><Location /></el-icon>
            <span
              class="bigArchCard__rowText"
              :title="buildingLocation"
            >
              {{ buildingLocation }}
            </span>
          </div>

          <el-tooltip
            :disabled="!commentTruncated"
            :trigger="['hover', 'focus']"
            :show-after="150"
            :show-arrow="false"
            :enterable="false"
            :teleported="true"
            effect="light"
            placement="top-start"
            popper-class="building-comment-tooltip"
          >
            <template #content>
              <div class="building-comment-tooltip__text">
                {{ buildingComment }}
              </div>
            </template>

            <p
              ref="commentRef"
              class="bigArchCard__comment"
              :class="{ 'bigArchCard__comment--truncated': commentTruncated }"
              :tabindex="commentTruncated ? 0 : undefined"
            >
              {{ buildingComment }}
            </p>
          </el-tooltip>
        </div>

        <button
          type="button"
          class="bigArchCard__detail"
          :class="{ 'bigArchCard__detail--locked': !canOpenDetail }"
          :disabled="!canOpenDetail"
          :title="canOpenDetail ? 'View building details' : 'Details are available after approval'"
          @click="showDetailedArchCard"
        >
          <el-icon v-if="!canOpenDetail" aria-hidden="true">
            <Lock />
          </el-icon>
          <span>Detail</span>
          <el-icon v-if="canOpenDetail" aria-hidden="true"><Right /></el-icon>
        </button>
      </div>
    </div>
  </div>

  <DetailedArchInfoCard
    v-if="isVisibleDetailedArchCard && canOpenDetail && !openInParent"
    :idArch="detailId"
    @close="isVisibleDetailedArchCard = false"
  />
</template>

<style scoped>
.bigArchCard {
  box-sizing: border-box;
  width: 235px;
  height: 130px;
  overflow: hidden;
  border: 2px solid #e0d5c3;
  border-radius: 10px;
  background: #fffdf9;
  font-family: 'Inter', sans-serif;
}

.bigArchCard__content {
  box-sizing: border-box;
  display: grid;
  grid-template-columns: 98px minmax(0, 1fr);
  width: 100%;
  height: 100%;
  padding: 5px;
}

.bigArchCard__photo {
  width: 90px;
  height: 100%;
  min-height: 0;
  border-radius: 9px;
  background: linear-gradient(135deg, #a8bfcd, #729bb3);
  object-fit: cover;
}

.bigArchCard__rightSide {
  display: flex;
  flex-direction: column;
  min-width: 0;
  min-height: 0;
  padding: 4px 2px 1px 0;
}

.bigArchCard__title {
  display: flex;
  align-items: center;
  flex: 0 0 36px;
  min-width: 0;
  height: 36px;
  margin: 0 0 4px;
  color: #7A6A54;
  font-size: 15px;
  font-weight: 400;
  line-height: 18px;
}

.bigArchCard__titleText {
  display: -webkit-box;
  width: 100%;
  line-height:1.1;
  min-width: 0;
  overflow: hidden;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow-wrap: anywhere;
}


.bigArchCard__meta {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-height: 0;
  overflow: hidden;
}

.bigArchCard__row {
  display: flex;
  align-items: center;
  gap: 2px;
  min-width: 0;
  color: #a09080;
  font-size: 12px;
  line-height: 1.2;
}

.bigArchCard__row .el-icon {
  font-size: 14px;
}

.bigArchCard__rowText {
  overflow: hidden;
  color: #7a6a54;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.bigArchCard__comment {
  display: -webkit-box;
  overflow: hidden;
  color: #7a6a54;
  font-size: 10px;
  line-height: 1.2;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3;
}

.bigArchCard__comment--truncated {
  cursor: help;
}

:global(.building-comment-tooltip.el-popper.is-light) {
  max-width: min(170px, calc(100vw - 24px));
  padding: 6px 7px;
  border: 1px solid rgb(224 213 195 / 80%);
  border-radius: 10px;
  background: rgb(255 253 249 / 16%);
  box-shadow: 0 8px 24px rgb(48 43 37 / 12%);
  backdrop-filter: blur(8px);
  color: #6a5848;
  font-family: 'Inter', sans-serif;
  font-size: 10px;
  line-height: 1.1;
}

:global(.building-comment-tooltip__text) {
  max-height: min(240px, 50vh);
  overflow-y: auto;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.bigArchCard__detail {
  display: inline-flex;
  align-items: center;
  align-self: flex-end;
  gap: 3px;
  margin-top: auto;
  padding: 0px 2px;
  border: 0;
  background: transparent;
  color: #b8922a;
  font: inherit;
  font-size: 11px;
  cursor: pointer;
  transition: transform 180ms ease, color 180ms ease;
}

.bigArchCard__detail:not(:disabled):hover {
  transform: translateX(3px);
  color: #9c7519;
}

.bigArchCard__detail:focus-visible {
  outline: 2px solid #b8922a;
  outline-offset: 2px;
}

.bigArchCard__detail--locked {
  color: #958879;
  cursor: default;
}

@media (prefers-reduced-motion: reduce) {
  .bigArchCard__detail {
    transition: none;
  }
}
</style>