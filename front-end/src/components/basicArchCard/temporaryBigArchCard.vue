<script setup>
import { computed, ref, watch } from 'vue'
import GlowDot from '../glowDot/glowDot.vue'
import { searchByIdsApi } from '@/api/architecture'
import { usedetailedArchInfoListStore } from '@/stores/detailedArchInfoListStore'
import DetailedArchInfoCard from '@/components/detailedArchInfoCard/detailedArchInfoCard.vue'
import fallbackImage from '@/assets/noSearchingResult.jpg'

const props = defineProps({
  idArch: {
    type: Number,
    default: null
  },
  temporaryArch: {
    type: Object,
    default: null
  },
  openInParent: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['open-detail'])

const detailedArchInfoListStore = usedetailedArchInfoListStore()
const fetchedArch = ref(null)
const loading = ref(false)
const isVisibleDetailedArchCard = ref(false)

const isTemporary = computed(() => props.temporaryArch != null)

const archResult = computed(() => {
  if (!isTemporary.value) return fetchedArch.value

  const submission = props.temporaryArch

  return {
    name: submission.name,
    mainImage: submission.image,
    location: submission.location,
    style: submission.architecture?.style ?? null,
    constructionPeriod:
      submission.architecture?.constructionPeriod ?? '—'
  }
})

const styleInfo = computed(() => {
  const styles = detailedArchInfoListStore.styleList
  const styleId = archResult.value?.style

  if (!Array.isArray(styles) || styleId == null) return null

  return styles.find(style => Number(style.id) === Number(styleId)) ?? null
})

// 临时投稿没有 style 时，借用一张已有边框，仅用于保持卡片外观。
const frameStyle = computed(() => {
  if (styleInfo.value) return styleInfo.value

  const styles = detailedArchInfoListStore.styleList
  return Array.isArray(styles) ? styles[0] ?? null : null
})

function handleCloseDetailedArchCard() {
  isVisibleDetailedArchCard.value = false
}

function showDetailedArchCard() {
  // 临时投稿尚无正式建筑详情。
  if (isTemporary.value) return

  if (props.openInParent) {
    emit('open-detail', props.idArch)
    return
  }

  isVisibleDetailedArchCard.value = true
}

watch(
  [() => props.idArch, () => props.temporaryArch],
  async ([idArch, temporaryArch], _oldValue, onCleanup) => {
    let cancelled = false
    onCleanup(() => {
      cancelled = true
    })

    isVisibleDetailedArchCard.value = false
    fetchedArch.value = null

    if (temporaryArch) {
      loading.value = false
      return
    }

    if (!Number.isInteger(idArch) || idArch < 1) {
      loading.value = false
      return
    }

    loading.value = true

    try {
      const response = await searchByIdsApi(idArch)

      if (cancelled) return

      fetchedArch.value =
        response?.code === 1 && Array.isArray(response.data)
          ? response.data[0] ?? null
          : null
    } catch (error) {
      if (cancelled) return

      console.error('Loading architecture card failed:', error)
      fetchedArch.value = null
    } finally {
      if (!cancelled) loading.value = false
    }
  },
  { immediate: true }
)
</script>

<template>
  <div
    v-if="!loading && archResult"
    class="bigArchCard"
  >
    <img
      v-if="frameStyle?.borderImage"
      class="bigArchCard__frame"
      :src="frameStyle.borderImage"
      alt=""
      aria-hidden="true"
    >

    <div class="bigArchCard__content">
      <img
        class="bigArchCard__photo"
        :src="archResult.mainImage || fallbackImage"
        :alt="`${archResult.name || 'Architecture'} image`"
      >

      <div class="bigArchCard__rightSide">
        <section class="bigArchCard__info">
          <h2 class="bigArchCard__title">
            {{ archResult.name || 'Unnamed building' }}
          </h2>

          <div class="bigArchCard__meta">
            <div class="bigArchCard__row">
              <span class="bigArchCard__dotSlot">
                <GlowDot
                  v-if="styleInfo"
                  :type="styleInfo.id"
                />
              </span>

              <span class="bigArchCard__row__text">
                {{ styleInfo?.name || 'Style not specified' }}
              </span>
            </div>

            <div class="bigArchCard__row">
              <el-icon><Calendar /></el-icon>
              <span class="bigArchCard__row__text">
                {{ archResult.constructionPeriod || '—' }}
              </span>
            </div>

            <div class="bigArchCard__row">
              <el-icon><Location /></el-icon>
              <span class="bigArchCard__row__text">
                {{ archResult.location || 'Location not provided' }}
              </span>
            </div>
          </div>
        </section>

        <button
          type="button"
          class="bigArchCard__detail"
          :disabled="isTemporary"
          :title="isTemporary ? 'Details are available after publication' : 'View details'"
          @click="showDetailedArchCard"
        >
          <span>Detail</span>
          <el-icon
            :style="{ color: frameStyle?.color || '#C03858' }"
          >
            <Right />
          </el-icon>
        </button>
      </div>
    </div>
  </div>

  <DetailedArchInfoCard
    v-if="isVisibleDetailedArchCard && !isTemporary && !openInParent"
    :idArch="props.idArch"
    @close="handleCloseDetailedArchCard"
  />
</template>

<style scoped>
    .bigArchCard {
        position: relative;
        width: 252px;
        height: 135px;
        font-family: "Inria Serif", serif;
        filter: drop-shadow(3px 3px 0 rgb(76 58 42 / 13%));
        display: flex;

        overflow: hidden;
        flex: 0 0 135px;
        flex-shrink: 0;
    }

    .bigArchCard__frame {
        justify-self: center;
        align-self: center;
        width: 100%;
        height: 100%;
        object-fit: cover;
        z-index: 0;
    }

    .bigArchCard__content {
        position: absolute;
        z-index: 1;
        display: flex;
        width: 100%;
        height: 100%;
    }

    .bigArchCard__photo {
        display: block;
        width: 79px;
        height: 73%;
        border-radius: 2px;
        object-fit: cover;
        margin-left: 15px;
        margin-bottom: 3px;
        align-self: center;
    }

    .bigArchCard__rightSide{
        padding: 5px 3px 10px 5px;
        width: 61%;
        position: relative;
    }

    .bigArchCard__close {
        all:unset;
        position: absolute;
        z-index: 2;
        top:0;
        right:0;
        font-size: 16px;
        margin: 8px 8px 0 0; 
    }

    .bigArchCard__info {
        display: flex;
        flex-direction: column;
        height: 74%;
        margin-top: 18px;
        margin-right: 3px;
    }

    .bigArchCard__title {
        color:#2A2018;
        font-size: 14px;
        font-weight: 400;
        margin-left: 6px;

        overflow: hidden;
        line-height: 18px; 
        text-overflow: ellipsis;
        white-space: nowrap;

        width: calc(100% -3px);
        max-width: calc(100% -3px);
        min-width: 0;
        box-sizing: border-box;
        flex-shrink: 0;
    }

    .bigArchCard__meta {
        width: auto;
        padding-bottom: 4px;
        border-bottom: 0.8px solid #E0D8C8;
        overflow: hidden;
        padding-top: 5px;
    }

    .bigArchCard__row {
        display: flex;
        align-items: center;
        line-height: 1.08;
        margin-bottom: 3px;
    }

    .bigArchCard__row__text{
        color:#6A5848;
        font-size: 11px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        text-align: left; 
    }

    .bigArchCard__dotSlot {
        position: relative;

        display: inline-block;
        flex: 0 0 20px;

        width: 28px;
        height: 15px;

        overflow: visible;
        margin-right: 3px;
    }

    .bigArchCard__dotSlot :deep(.glow-dot) {
        position: absolute;
        top: 50%;
        left: 55%;

        width: 20px;
        height: 20px;

        transform: translate(-50%, -50%);
    }

    .bigArchCard__row .el-icon{
        color:#A09080;
        font-size: 10px;
        margin-left:6px;
        margin-right: 7.5px;
    }
    
    .bigArchCard__icon {
        width: 44px;
        height: 44px;
        flex: 0 0 44px;
        color: var(--card-icon);
    }

/* detail button animation */
    .bigArchCard__detail {
        all: unset;

        position: absolute;
        right: 15px;
        bottom: 14px;
        z-index: 1;

        display: inline-flex;
        align-items: center;
        gap: 3px;

        padding: 3px 5px;
        border-radius: 999px;

        color: #5a4838;
        font-family: inherit;
        font-size: 11px;
        line-height: 1;

        cursor: pointer;
        user-select: none;
        isolation: isolate;

        transition:
            color 0.2s ease,
            transform 0.2s ease;
    }

    .bigArchCard__detail::before {
        content: "";

        position: absolute;
        z-index: -1;
        inset: 0;

        border-radius: inherit;

        background: color-mix(
            in srgb,
            var(--detail-color) 12%,
            transparent
        );

        opacity: 0;
        transform: scale(0.65);

        transition:
            opacity 0.22s ease,   
            transform 0.25s cubic-bezier(
            0.34,
            1.56,
            0.64,
            1
            );
        }
        .bigArchCard__detail span {
        display: inline-block;

        transition:
            color 0.2s ease,
            transform 0.2s ease;
    }

    .bigArchCard__detail .el-icon {
        color: var(--detail-color);
        transform-origin: center;

        transition:
            color 0.2s ease,
            transform 0.2s ease;
    }


    .bigArchCard__detail:hover {
        color: var(--detail-color);
        transform: translateY(-1px);
    }

    .bigArchCard__detail:hover::before {
        opacity: 1;
        transform: scale(1);
    }


    .bigArchCard__detail:hover span {
        transform: translateX(-1px);
    }

    .bigArchCard__detail:hover .el-icon {
        animation: detail-arrow-bounce 0.65s
            cubic-bezier(0.34, 1.56, 0.64, 1);
    }

    .bigArchCard__detail:active {
        transform:
            translateY(1px)
            scale(0.92);
    }

    .bigArchCard__detail:focus-visible {
        outline: 1.5px solid var(--detail-color);
        outline-offset: 2px;
    }

    @keyframes detail-arrow-bounce {
        0% {
            transform: translateX(0);
        }

        35% {
            transform:
            translateX(4px)
            rotate(-6deg);
        }

        60% {
            transform:
            translateX(1px)
            rotate(3deg);
        }

        80% {
            transform:
            translateX(3px)
            rotate(-2deg);
        }

        100% {
            transform:
            translateX(0)
            rotate(0);
        }
    }

    @media (prefers-reduced-motion: reduce) {
        .bigArchCard__detail,
        .bigArchCard__detail::before,
        .bigArchCard__detail span,
        .bigArchCard__detail .el-icon {
            transition: none;
            animation: none;
        }
    }

</style>