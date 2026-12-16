<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import { searchByIdsApi } from '@/api/user.js'
import {likeImageApi,dislikeImageApi,getMyLikedImagesPageApi} from '@/api/likedImage'
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore.js'
import { ElMessage } from 'element-plus'
import ReportPhotoCard from './reportPhotoCard.vue'
import AddPhotoCard from './addPhotoCard.vue'
import { Delete } from '@element-plus/icons-vue'
import { deleteGalleryApi } from '@/api/gallery'

const props = defineProps({
    arch: {
        type: Object,
        required: true
    }
})

const emit = defineEmits([
    'gallery-like-changed',
    'gallery-photo-added',
    'gallery-photo-deleted'
])

const loginStore = useLogInAndSignUpStore()

const photos = computed(() => {
    const list = props.arch?.galleryList
    return Array.isArray(list)
        ? list.filter(photo => photo?.image)
        : []
})

const usersById = ref({})
const orientations = ref({})
const avatarErrors = ref({})

watch(
    photos,
    async (list, previousList = [], onCleanup) => {
        let cancelled = false
        onCleanup(() => {cancelled = true})
        usersById.value = {}
        const previousSources = new Map(previousList.map(photo => [photo.id, photo.image]))
        orientations.value = Object.fromEntries(
            list
                .filter(photo =>
                    previousSources.get(photo.id) === photo.image &&
                    orientations.value[photo.id]
                )
                .map(photo => [photo.id, orientations.value[photo.id]])
        )
        avatarErrors.value = {}
        const ids = [...new Set( list.map(photo => Number(photo.uploaderId)).filter(id => Number.isInteger(id) && id > 0))]
        if (ids.length === 0) return
        try {
            const requests = []
            for (let i = 0; i < ids.length; i += 100) {
                requests.push(searchByIdsApi(ids.slice(i, i + 100)))
            }
            const results = await Promise.all(requests)
            if (cancelled) return
            if ( results.some(result => result.code !== 1 ||!Array.isArray(result.data))) {
                throw new Error('Failed to load gallery uploaders')
            }
            const users = results.flatMap(result => result.data)
            usersById.value = Object.fromEntries( users .filter(user => user?.id != null).map(user => [user.id, user]))
        } catch (error) {
            if (!cancelled) console.error('Failed to load gallery uploaders:', error)
        }
    },
    { immediate: true }
)

const images = computed(() =>
    photos.value.map(photo => ({
        ...photo,
        uploadUser:photo.uploaderId == null ? null: ( usersById.value[photo.uploaderId] ??photo.uploader ??null)
    }))
)

const DISCOVER_RANDOM_CHANCE = 0.25

function likeCount(photo) {
    const count = Number(photo.likes)
    return Number.isFinite(count) ? Math.max(0, count) : 0
}

function compareNewest(a, b) {
    const timeA = Date.parse(a.uploadTime ?? '') || 0
    const timeB = Date.parse(b.uploadTime ?? '') || 0
    return timeB - timeA || Number(b.id) - Number(a.id)
}

function compareMostLiked(a, b) {
    return likeCount(b) - likeCount(a) || compareNewest(a, b)
}

function pickWeightedIndex(pool, random) {
    const totalWeight = pool.reduce((sum, item) => sum + item.weight, 0)
    let ticket = random() * totalWeight

    for (let index = 0; index < pool.length; index += 1) {
        ticket -= pool[index].weight
        if (ticket < 0) return index
    }

    return pool.length - 1
}

function sortGalleryPhotos(photos, mode, random = Math.random) {
    const ordered = [...photos]
    if (mode === 'newest') return ordered.sort(compareNewest)

    ordered.sort(compareMostLiked)
    if (mode === 'most-liked' || ordered.length < 2) return ordered

    const [topPhoto, ...remaining] = ordered
    const result = [topPhoto]
    const pool = remaining.map(photo => ({
        photo,
        weight: Math.sqrt(likeCount(photo) + 1),
    }))

    while (pool.length > 0) {
        const index = random() < DISCOVER_RANDOM_CHANCE
            ? Math.floor(random() * pool.length)
            : pickWeightedIndex(pool, random)

        const [picked] = pool.splice(index, 1)
        result.push(picked.photo)
    }

    return result
}

const gallerySortMode = ref('discover')
const discoverOrder = ref([])
const galleryPhotoSetKey = computed(() =>
    JSON.stringify(photos.value.map(photo => photo.id).sort())
)

watch(
    [() => props.arch?.id, galleryPhotoSetKey],
    () => {
        discoverOrder.value = sortGalleryPhotos(photos.value, 'discover')
            .map(photo => photo.id)
    },
    { immediate: true }
)

const sortedImages = computed(() => {
    if (gallerySortMode.value !== 'discover') {
        return sortGalleryPhotos(images.value, gallerySortMode.value)
    }

    const imagesById = new Map(images.value.map(image => [image.id, image]))
    const rows = []
    let openRow = null

    for (const id of discoverOrder.value) {
        const image = imagesById.get(id)
        if (!image) continue

        const orientation = orientations.value[id]
        const halfWidth = orientation === 'portrait' || orientation === 'square'

        if (!halfWidth) {
            rows.push([image])
        } else if (openRow) {
            openRow.push(image)
            openRow = null
        } else {
            openRow = [image]
            rows.push(openRow)
        }
    }

    return rows.flat()
})

const galleryListRef = ref(null)
const pendingScrollAfterUpload = ref(false)
const photoIdsBeforeUpload = ref(new Set())
const newPhotoId = ref(null)

function scrollGalleryToNewPhoto() {
    const list = galleryListRef.value
    if (!list || newPhotoId.value == null) return

    const id = CSS.escape(String(newPhotoId.value))
    const card = list.querySelector(`[data-photo-id="${id}"]`)
    if (!card) return

    list.scrollTop += card.getBoundingClientRect().top
        - list.getBoundingClientRect().top
}

watch(
    photos,
    async (list) => {
        if (!pendingScrollAfterUpload.value) return
        const addedPhoto = list.find(photo => !photoIdsBeforeUpload.value.has(photo.id) )
        if (!addedPhoto) return
        newPhotoId.value = addedPhoto.id
        await nextTick()
        scrollGalleryToNewPhoto()
    },
    { flush: 'post' }
)

function finishScrollAfterUpload(imageId) {
    if (newPhotoId.value !== imageId) return
    nextTick(() => {
        scrollGalleryToNewPhoto()
        pendingScrollAfterUpload.value = false
        newPhotoId.value = null
    })
}

function handleImageLoad(event, imageId) {
    const { naturalWidth, naturalHeight } = event.target
    if (naturalHeight) {
        const ratio = naturalWidth / naturalHeight
        orientations.value[imageId] =
            ratio >= 1.15
                ? 'landscape'
                : ratio <= 0.87
                    ? 'portrait'
                    : 'square'
    }

    finishScrollAfterUpload(imageId)
}

function handleAvatarError(imageId) {
    avatarErrors.value[imageId] = true
}

// Like image
const justLiked = ref({})
const likedByMe = ref({})
const likePending = ref({})
const likeStatusReady = ref(false)

watch(
    [photos, () => loginStore.userMe.id],
    async ([list, userId], _oldValue, onCleanup) => {
        let cancelled = false
        onCleanup(() => {cancelled = true})

        likedByMe.value = {}
        justLiked.value = {}
        likeStatusReady.value = false
        if (!userId || list.length === 0) {
            likeStatusReady.value = true
            return
        }
        try {
            const remainingIds = new Set(list.map(photo => Number(photo.id)))
            const liked = {}
            let page = 1
            let totalPages = 1
            do {
                const result =await getMyLikedImagesPageApi(page)
                if (cancelled) return
                if ( result?.code !== 1 ||!Array.isArray(result.data?.galleries)) 
                    throw new Error('Could not load liked photos' )
                for (const gallery of result.data.galleries) {
                    const id = Number(gallery.id)
                    if (remainingIds.has(id)) {
                        liked[id] = true
                        remainingIds.delete(id)
                    }
                }
                totalPages = Math.max(1, Number(result.data.totPage) || 1)
                page += 1
            } while (
                page <= totalPages &&
                remainingIds.size > 0
            )
            if (!cancelled) {
                likedByMe.value = liked
                likeStatusReady.value = true
            }
        } catch (error) {
            if (!cancelled) {
                console.error('Could not load liked photos:', error)
                likeStatusReady.value = false
            }
        }
    },
    { immediate: true }
)

async function toggleLike(imageId) {
    if (!loginStore.userMe.id) {
        ElMessage.warning('Please log in to like photos')
        return
    }
    if ( !likeStatusReady.value || likePending.value[imageId] ) return
    const alreadyLiked = Boolean(likedByMe.value[imageId])
    likePending.value[imageId] = true
    try {
        const result = alreadyLiked? await dislikeImageApi(imageId): await likeImageApi(imageId)
        if (result?.code !== 1) {
            ElMessage.error(result?.msg || 'Could not update like')
            return
        }
        likedByMe.value[imageId] = !alreadyLiked
        justLiked.value[imageId] = !alreadyLiked
        emit('gallery-like-changed', {
            imageId,
            delta: alreadyLiked ? -1 : 1
        })
    } catch (error) {
        console.error('Could not update photo like:', error)
    } finally {
        likePending.value[imageId] = false
    }
}

// Report image
const selectedReportPhoto = ref(null)

function openReport(image) {
    selectedReportPhoto.value = image
}

function closeReport() {
    selectedReportPhoto.value = null
}

// Add photo
const showAddPhoto = ref(false)

function openAddPhoto() {
    showAddPhoto.value = true
}

function closeAddPhoto() {
    showAddPhoto.value = false
}

function handlePhotoUploaded(idArch) {
    photoIdsBeforeUpload.value = new Set(photos.value.map(photo => photo.id))
    pendingScrollAfterUpload.value = true
    emit('gallery-photo-added', idArch)
}

//delete
const deletingPhotoIds = ref({})

function isOwnPhoto(image) {
    const myId = Number(loginStore.userMe.id)
    const uploaderId = Number(image.uploaderId)
    return Number.isInteger(myId)&& myId > 0 && uploaderId === myId
}

async function deletePhoto(image) {
    if (!isOwnPhoto(image) || deletingPhotoIds.value[image.id]) return
    deletingPhotoIds.value[image.id] = true
    try {
        const result = await deleteGalleryApi(image.id)
        if (result?.code !== 1) {
            ElMessage.error(result?.msg || 'Could not delete photo' )
            return
        }
        emit('gallery-photo-deleted', {
            idArch: props.arch.id,
            imageId: image.id
        })

        if (result.data?.ossDeletionPending) {
            ElMessage.warning('Photo removed. Storage cleanup is still pending.')
        } else {
            ElMessage.success('Photo deleted')
        }
    } catch (error) {
        console.error('Could not delete photo:', error)
    } finally {
        deletingPhotoIds.value[image.id] = false
    }
}
</script>

<template>
    <div class="gallery">
        <div class="galleryToolbar">
            <select
                v-model="gallerySortMode"
                class="gallerySortSelect"
                aria-label="Sort gallery photos"
            >
                <option value="discover">Discover</option>
                <option value="newest">Newest</option>
                <option value="most-liked">Most liked</option>
            </select>
            <button
                type="button"
                class="addPhotoButton"
                @click="openAddPhoto"
            >
                <span class="plusIcon" aria-hidden="true">＋</span>
                Add Photo
            </button>
        </div>

        <div ref="galleryListRef" class="galleryList">
            <article
                v-for="image in sortedImages"
                :key="image.id"
                :data-photo-id="image.id"
                class="photoCard"
                :class="orientations[image.id]"
            >
                <div class="photoMedia">
                    <img 
                        :src="image.image" 
                        :alt=" image.caption || `Gallery photo ${image.id}`"
                        @load=" handleImageLoad($event, image.id)"
                        @error="finishScrollAfterUpload( image.id)"
                    >

                    <div class="photoHeader">
                        <div class="uploaderInfo">
                            <span class="avatar" aria-hidden="true">
                                <img
                                    v-if=" image.uploadUser?.avatar && !avatarErrors[image.id]"
                                    :src=" image.uploadUser.avatar"
                                    alt=""
                                    @error="handleAvatarError( image.id)"
                                >
                                <svg v-else-if="image.uploadUser " viewBox="0 0 40 40" fill="none" >
                                    <circle cx="20" cy="14" r="6"/>
                                    <path d="M8 33c1-8 5-12 12-12s11 4 12 12"/>
                                </svg>
                                <svg v-else viewBox="0 0 40 40" fill="none">
                                    <circle cx="20" cy="20" r="15"/>
                                    <path d="M9 31 31 9" />
                                </svg>
                            </span>

                            <div class="uploaderText">
                                <span class="uploaderName">{{ image.uploadUser?.username ||'Nonexistent User'}}</span>
                                <span class="uploadTime"> {{ image.uploadTime ||''}}</span>
                            </div>
                        </div>

                        <div class="photoActions">
                            <button
                                type="button"
                                class="actionButton"
                                aria-label=" Report photo"
                                @click="openReport(image)"
                            >
                                <svg viewBox="0 0 40 40" fill="none" aria-hidden="true" >
                                    <circle cx="20" cy="20" r="15"/>
                                    <path d="M20 11v12"/>
                                    <circle cx="20"  cy="29" r="1" fill="currentColor" stroke="none"/>
                                </svg>
                            </button>
                        </div>
                    </div>

                    <div class="photoFooter">
                        <button
                            v-if="isOwnPhoto(image)"
                            type="button"
                            class="deletePhotoButton"
                            :disabled="Boolean(deletingPhotoIds[image.id])"
                            :aria-label="`Delete photo ${image.id}`"
                            title="Delete photo"
                            @click.stop="deletePhoto(image)"
                        >
                            <el-icon><Delete /></el-icon>
                        </button>

                        <button
                            type="button"
                            class="likeCount"
                            :aria-label="`Like photo (${image.likes ?? 0} total)`"
                            :aria-pressed="Boolean(likedByMe[image.id])"
                            :disabled="!likeStatusReady || Boolean(likePending[image.id])"
                            @click="toggleLike(image.id)"
                        >
                            <span
                                class="likeButton"
                                :class="{ liked: likedByMe[image.id], justLiked: justLiked[image.id] }"
                                aria-hidden="true"
                            >
                                <svg viewBox="0 0 24 24">
                                    <path d="M12 21 3.5 12.8C-1 8.4 5.3 2.2 9.7 6.4L12 8.6l2.3-2.2c4.4-4.2 10.7 2 6.2 6.4L12 21Z" />
                                </svg>
                            </span>
                            <span>{{ image.likes ?? 0 }}</span>
                        </button>
                    </div>
                </div>
            </article>
        </div>

        <ReportPhotoCard
            v-if="selectedReportPhoto"
            :id-gallery="selectedReportPhoto.id"
            :uploader-name="selectedReportPhoto .uploadUser?.username ||'Nonexistent User'"
            :architecture-name="arch.name || ''"
            :image-url="selectedReportPhoto.image ||''"
            :upload-time="selectedReportPhoto.uploadTime ||''"
            :caption="selectedReportPhoto.caption ||''"
            @close="closeReport"
        />

        <AddPhotoCard
            v-if="showAddPhoto"
            :id-arch="arch.id"
            :architecture-name="arch.name || ''"
            :architecture-location=" arch.location || ''"
            @close="closeAddPhoto"
            @uploaded="handlePhotoUploaded"
        />
    </div>
</template>

<style scoped>
.gallery {
    width: 316px;
    height: 461px;
    padding: 12px;
    box-sizing: border-box;
    display: flex;
    flex-direction: column;
}

.galleryToolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 10px;
}

.gallerySortSelect {
    appearance: none;
    box-sizing: border-box;
    min-width: 100px;
    height: 20px;
    padding: 0 23px 0 9px;
    border: 1px solid #d8c291;
    border-radius: 6px;
    background-color: #f6efdf;
    background-image:
        linear-gradient(45deg, transparent 50%, #8b673a 50%),
        linear-gradient(135deg, #8b673a 50%, transparent 50%);
    background-position: right 13px center, right 9px center;
    background-size: 4px 4px;
    background-repeat: no-repeat;
    color: #6e522d;
    font: inherit;
    font-size: 10px;
    cursor: pointer;
    transition: background-color 150ms ease, border-color 150ms ease;
}

.gallerySortSelect:focus-visible {
    outline: none;
}

.addPhotoButton {
    height: 20px;
    width: 74px;
    border: 1px dashed #d2a521;
    border-radius: 6px;
    background: transparent;
    color: #c8a830;
    font-size: 10px;
    font-family: inherit;
}

.plusIcon {
    font-size: 10px;
    vertical-align: -1px;
}

.galleryList {
    flex: 1;
    min-height: 0;
    overflow-y: auto;
    display: flex;
    flex-direction: row;
    flex-wrap: wrap;
    align-content: flex-start;
    align-items: flex-start;
    column-gap: 12px;
    row-gap: 20px;
    scrollbar-color: #c8bba8 transparent;
}

.photoCard {
    flex: 0 0 100%;
    min-width: 0;
    overflow: hidden;
    border-radius: 12px;
}

.photoCard.portrait,
.photoCard.square {
    flex-basis: calc(
        (100% - 12px) / 2
    );
}

.photoMedia {
    position: relative;
    aspect-ratio: 16 / 9;
    overflow: hidden;
}

.photoCard.portrait .photoMedia {
    aspect-ratio: 3 / 4;
}

.photoCard.square .photoMedia {
    aspect-ratio: 1 / 1;
}

.photoMedia > img {
    display: block;
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.photoHeader {
    position: absolute;
    z-index: 1;
    top: 0;
    left: 0;
    right: 0;
    min-height: 40px;
    padding: 4px 8px;
    box-sizing: border-box;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 6px;
    background: linear-gradient(
        to bottom,
        rgb(0 0 0 / 30%),
        transparent
    );
}

.uploaderInfo {
    flex: 1;
    min-width: 0;
    display: flex;
    align-items: center;
    gap: 7px;
}

.avatar {
    width: 22px;
    height: 22px;
    flex: none;
    border-radius: 50%;
    background: #f7f3eb;
    color: #171511;
}

.avatar img {
    display: block;
    width: 100%;
    height: 100%;
    border-radius: 50%;
    object-fit: cover;
}

.avatar svg {
    width: 100%;
    height: 100%;
    stroke: currentColor;
    stroke-width: 2.5;
    stroke-linecap: round;
    stroke-linejoin: round;
}

.uploaderText {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    color: #fff;
    text-shadow:
        0 1px 3px
        rgb(0 0 0 / 70%);
}

.uploaderName {
    display: block;
    overflow: hidden;
    font-size: 10px;
    font-weight: 400;
    white-space: nowrap;
    text-overflow: ellipsis;
}

.uploadTime {
    display: block;
    overflow: hidden;
    font-size: 7px;
    white-space: nowrap;
    text-overflow: ellipsis;
}

.photoActions {
    flex: none;
    display: flex;
    gap: 5px;
}

.actionButton {
    width: 28px;
    height: 32px;
    border: 0;
    border-radius: 10px;
    background: rgb(255 255 255 / 20%);
    color: #fff;
    display: grid;
    place-items: center;
}

.actionButton svg {
    width: 23px;
    height: 25px;
    stroke: currentColor;
    stroke-width: 1.8;
    stroke-linecap: round;
    stroke-linejoin: round;
}

.photoFooter {
    position: absolute;
    z-index: 1;
    right: 12px;
    bottom: 6px;
    display: flex;
    align-items: center;
    gap: 7px;
    color: #fff;
    text-shadow:
        0 1px 4px
        rgb(0 0 0 / 70%);
}

.likeCount {
    display: inline-flex;
    align-items: center;
    gap: 3px;
    padding: 4px;
    margin: -4px;
    border: 0;
    border-radius: 6px;
    background: transparent;
    color: inherit;
    font: inherit;
    font-size: 14px;
    text-shadow: inherit;
    cursor: pointer;
}

.likeCount:focus-visible {
    outline: 2px solid #ffe27a;
    outline-offset: 1px;
}

.likeCount:disabled {
    cursor: default;
}

.likeCount svg {
    display: block;
    width: 20px;
    height: 22px;
    filter: drop-shadow(0 1px 2px rgb(0 0 0 / 65%));
}

.deletePhotoButton {
    display: grid;
    place-items: center;
    width: 20px;
    height: 20px;
    padding: 0;
    border: 0;
    background: transparent;
    color: #fff;
    font-size: 16px;
    cursor: pointer;
    filter:
        drop-shadow(
            0 1px 3px
            rgb(0 0 0 / 70%)
        );
}

.deletePhotoButton:hover {
    color: #ffb8a8;
}

.deletePhotoButton:disabled {
    opacity: 0.5;
    cursor: not-allowed;
}

.photoCard.portrait .photoHeader,
.photoCard.square .photoHeader {
    min-height: 36px;
    padding: 5px 6px;
    flex-direction: row;
    align-items: center;
    gap: 4px;
}

.photoCard.portrait .uploaderInfo,
.photoCard.square .uploaderInfo {
    gap: 4px;
}

.photoCard.portrait .avatar,
.photoCard.square .avatar {
    width: 18px;
    height: 18px;
}

.photoCard.portrait .uploaderName,
.photoCard.square .uploaderName {
    font-size: 8px;
    line-height: 1.15;
}

.photoCard.portrait .uploadTime,
.photoCard.square .uploadTime {
    font-size: 6px;
    line-height: 1.15;
}

.photoCard.portrait .photoActions,
.photoCard.square .photoActions {
    gap: 3px;
}

.photoCard.portrait .actionButton,
.photoCard.square .actionButton {
    width: 20px;
    height: 23px;
    padding: 0;
    border-radius: 6px;
}

.photoCard.portrait .actionButton svg,
.photoCard.square .actionButton svg {
    width: 16px;
    height: 16px;
}

.photoCard.portrait .photoFooter,
.photoCard.square .photoFooter {
    right: 6px;
    bottom: 5px;
    gap: 4px;
}

.photoCard.portrait .likeCount,
.photoCard.square .likeCount {
    gap: 2px;
    font-size: 11px;
}

.photoCard.portrait .likeCount svg,
.photoCard.square .likeCount svg {
    width: 13px;
    height: 13px;
}

.photoCard.portrait .deletePhotoButton,
.photoCard.square .deletePhotoButton {
    width: 16px;
    height: 16px;
    font-size: 13px;
}

.likeButton {
    position: relative;
    display: inline-flex;
    flex: none;
}

.likeButton svg {
    fill: currentColor;
    transform-origin: center;
}

.likeButton.liked svg {
    fill: #d4af37;
}

.likeButton::after {
    content: '';
    position: absolute;
    top: 50%;
    left: 50%;
    width: 3px;
    height: 3px;
    border-radius: 50%;
    background: #ffe27a;
    opacity: 0;
    pointer-events: none;
    box-shadow:
        0 -11px #ffe27a,
        8px -8px #ffe27a,
        11px 0 #ffe27a,
        8px 8px #ffe27a,
        0 11px #ffe27a,
        -8px 8px #ffe27a,
        -11px 0 #ffe27a,
        -8px -8px #ffe27a;
}

.likeButton.liked.justLiked svg {
    animation:
        heartPop 0.48s ease-out;
}

.likeButton.liked.justLiked::after {
    animation:
        heartSparkle 0.48s ease-out;
}

@media (prefers-reduced-motion: reduce) {
    .likeButton.liked.justLiked svg,
    .likeButton.liked.justLiked::after {
        animation: none;
    }
}

@keyframes heartPop {
    0% {
        transform:
            scale(0.75)
            rotate(-8deg);
    }

    45% {
        transform:
            scale(1.3)
            rotate(6deg);
    }

    72% {
        transform:
            scale(0.92)
            rotate(-2deg);
    }

    100% {
        transform:
            scale(1)
            rotate(0);
    }
}

@keyframes heartSparkle {
    0% {
        opacity: 0;
        transform:
            translate(-50%, -50%)
            scale(0.35);
    }

    35% {
        opacity: 1;
    }

    100% {
        opacity: 0;
        transform:
            translate(-50%, -50%)
            scale(1);
    }
}

@media (prefers-reduced-motion: reduce) {
    .likeButton.liked svg,
    .likeButton.liked::after {
        animation: none;
    }
}
</style>