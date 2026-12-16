<script setup>
import { computed, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { User } from '@element-plus/icons-vue'
import { useRoute } from 'vue-router'

const route = useRoute()
import Overview from './archCardOverview.vue'
import Influences from './archCardInfluences.vue'
import HistoricalContext from './archCardHistoricalContext.vue'
import Gallery from './archCardGallery.vue'
import RelatedBuildings from './archCardRelatedBuildings.vue'
import Comments from './archCardComments.vue'

import { searchDetailByIdApi } from '@/api/architecture.js'
import { searchByIdApi } from '@/api/user.js'
import { usedetailedArchInfoListStore } from '@/stores/detailedArchInfoListStore'
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore.js'
import { insertApi, deleteApi, haveSavedArchApi} from '@/api/savedArchitecture.js'

const detailedArchInfoListStore = usedetailedArchInfoListStore()
const loginStore = useLogInAndSignUpStore()
const emit = defineEmits(['close'])

const props = defineProps({
    idArch: {
        type: Number,
        required: true
    }
})

const archResult = ref(null)

watch(
    () => {
        const list = archResult.value?.influenceList
        if (!list || list.length < 3) return ''
        return list[list.length - 1]?.image?.trim() || ''
    },
    (url) => {
        if (!url) return

        const image = new Image()
        image.fetchPriority = 'low'
        image.src = url
    }
)

const uploader = ref(null)
const uploaderAvatarError = ref(false)

const styleName = computed(() => {
    const styleId = archResult.value?.style
    if (styleId == null) return ''

    return detailedArchInfoListStore.getStyleById(styleId)?.name ?? ''
})

watch(
    () => archResult.value?.uploaderId,
    async (uploaderId, _oldId, onCleanup) => {
        let cancelled = false

        onCleanup(() => {
            cancelled = true
        })

        uploader.value = null
        uploaderAvatarError.value = false

        const id = Number(uploaderId)
        if (!Number.isInteger(id) || id <= 0) return

        try {
            const result = await searchByIdApi(id)
            if (cancelled) return

            if (result?.code === 1 && result.data) {
                uploader.value = result.data
            }
        } catch (error) {
            if (!cancelled) {
                console.error(
                    'Could not load architecture uploader:',
                    error
                )
            }
        }
    },
    { immediate: true }
)

let latestDetailRequest = 0
async function searchDetailById(idArch = props.idArch) {
    const requestId = ++latestDetailRequest
    const id = Number(idArch)
    archResult.value = null
    if (!Number.isInteger(id) || id < 1) return
    try {
        const result = await searchDetailByIdApi(id)
        if (requestId !== latestDetailRequest) return
        archResult.value =result?.code === 1 ? result.data : null
        console.log(result.data)
    } catch (error) {
        if (requestId !== latestDetailRequest) return
        console.error('Searching architecture failed:', error)
        archResult.value = null
    }
}

searchDetailById()

// save architecture
const isSaved = ref(false)
const savedRecordId = ref(null)
const saveStatusReady = ref(false)
const savePending = ref(false)

watch(
    [() => archResult.value?.id, () => loginStore.userMe.id],
    async ([idArch, userId], _oldValue, onCleanup) => {
        let cancelled = false
        onCleanup(() => {cancelled = true})
        isSaved.value = false
        savedRecordId.value = null
        saveStatusReady.value = false
        if (!idArch) return
        if (!userId) {
            saveStatusReady.value = true
            return
        }
        try {
            const result = await haveSavedArchApi(idArch)
            if (cancelled) return
            if (result?.code !== 1) {
                throw new Error(result?.msg || 'Could not check saved status')
            }
            const id = result.data?.id ?? null
            if (id !== null && (!Number.isInteger(Number(id)) || Number(id) <= 0)) {
                throw new Error('Invalid saved architecture ID')
            }
            savedRecordId.value = id
            isSaved.value = id !== null
            saveStatusReady.value = true
        } catch (error) {
            if (!cancelled) {
                console.error('Could not check saved status:', error)
                ElMessage.error('Could not check saved status')
            }
        }
    },
    { immediate: true }
)

async function toggleSave() {
    if (!loginStore.userMe.id) {
        ElMessage.warning('Please log in to save buildings')
        return
    }
    const idArch = archResult.value?.id
    if (!idArch || !saveStatusReady.value || savePending.value) return
    savePending.value = true
    try {
        if (isSaved.value) {
            const result = await deleteApi(savedRecordId.value)
            if (result?.code !== 1) {
                ElMessage.error(result?.msg || 'Could not remove saved building')
                return
            }
            isSaved.value = false
            savedRecordId.value = null
        } else {
            const result = await insertApi(idArch)
            if (result?.code !== 1) {
                ElMessage.error(result?.msg || 'Could not save building')
                return
            }
            const status = await haveSavedArchApi(idArch)
            const newId = status?.code === 1 ? status.data?.id : null

            if (!Number.isInteger(Number(newId)) || Number(newId) <= 0) {
                saveStatusReady.value = false
                ElMessage.warning(
                    'Building saved, but its status could not be refreshed. Reopen this card to retry.'
                )
                return
            }

            savedRecordId.value = newId
            isSaved.value = true
        }
    } catch (error) {
        console.error('Could not update saved building:', error)
    } finally {
        savePending.value = false
    }
}

// Sidebar
const activeSection = ref('Overview')

function openRelatedArch(idArch) {
    const id = Number(idArch)
    if (!Number.isInteger(id) || id < 1) return
    if (Number(archResult.value?.id) === id) return
    activeSection.value = 'Overview'
    searchDetailById(id)
}

watch(
    () => props.idArch,
    idArch => {
        activeSection.value = 'Overview'
        searchDetailById(idArch)
    }
)

const sections = [
    'Overview',
    'Influences',
    'Historical Context',
    'Gallery',
    'Related Buildings',
    'Comments'
]

function changeSection(section) {
    activeSection.value = section
}

const sectionComponents = {
    Overview,
    Influences,
    'Historical Context': HistoricalContext,
    Gallery,
    'Related Buildings': RelatedBuildings,
    Comments
}

// dragging
const detailedArchCard = ref(null)

const detailedArchCardStyle = ref({
    left: '50%',
    top: '50%',
    transform: 'translate(-50%, -50%)'
})

function startDrag(event) {
    if (event.target.closest('input') || event.target.closest('button')) {
        return
    }

    const rect = detailedArchCard.value.getBoundingClientRect()
    const startX = event.clientX
    const startY = event.clientY
    const startLeft = rect.left
    const startTop = rect.top

    detailedArchCardStyle.value = {
        left: `${startLeft}px`,
        top: `${startTop}px`
    }

    const onMouseMove = moveEvent => {
        const dx = moveEvent.clientX - startX
        const dy = moveEvent.clientY - startY

        detailedArchCardStyle.value = {
            left: `${startLeft + dx}px`,
            top: `${startTop + dy}px`
        }
    }

    const onMouseUp = () => {
        document.removeEventListener('mousemove', onMouseMove)
        document.removeEventListener('mouseup', onMouseUp)
    }

    document.addEventListener('mousemove', onMouseMove)
    document.addEventListener('mouseup', onMouseUp)
}

// like photos 
function handleGalleryLikeChanged({ imageId, delta }) {
    const photo = archResult.value?.galleryList?.find(
        item => item.id === imageId
    )

    if (!photo) return

    photo.likes = Math.max(
        0,
        Number(photo.likes ?? 0) + delta
    )
}

// post comments
async function handleCommentAdded(idArch) {
    if (archResult.value?.id !== idArch) return

    try {
        const result = await searchDetailByIdApi(idArch)

        if (result?.code !== 1 || !result.data) {
            throw new Error('Could not reload comments')
        }

        if (archResult.value?.id !== idArch) return

        archResult.value.commentList =
            result.data.commentList ?? []
    } catch (error) {
        console.error(
            'Comment was posted, but comments could not be refreshed:',
            error
        )
        ElMessage.warning('Comment posted. Refresh to see it.')
    }
}

//delete comments
function handleCommentDeleted({ idArch, commentId }) {
    if (archResult.value?.id !== idArch) return
    archResult.value.commentList = ( archResult.value.commentList ?? []).filter(comment => comment.id !== commentId)
}

//upload photo
async function handleGalleryPhotoAdded(idArch) {
    if (archResult.value?.id !== idArch) return
    try {
        const result = await searchDetailByIdApi(idArch)
        if (result?.code !== 1 || !result.data) 
            throw new Error('Could not reload gallery')
        if (archResult.value?.id !== idArch) return
        archResult.value.galleryList = result.data.galleryList ?? []
    } catch (error) {
        console.error('Photo saved, but gallery refresh failed:', error)
        ElMessage.warning('Photo uploaded. Refresh to see it.')
    }
}

// delete uploaded image
async function handleGalleryPhotoDeleted({ idArch, imageId }) {
    if (archResult.value?.id !== idArch) return
    archResult.value.galleryList = (
        archResult.value.galleryList ?? []
    ).filter(photo => photo.id !== imageId)
    try {
        const result = await searchDetailByIdApi(idArch)
        if (result?.code !== 1 || !result.data) throw new Error('Could not reload building')
        if (archResult.value?.id !== idArch) return
        archResult.value = result.data
    } catch (error) {
        console.error('Photo deleted, but building refresh failed:', error)
        ElMessage.warning('Photo deleted. Refresh to update the building image.')
    }
}

</script>

<template>
    <Teleport to="body" >
        <div
            ref="detailedArchCard"
            class="detailedArchInfoCard"
            :style="detailedArchCardStyle"
            :class="{ 'detailedArchInfoCard--profile': route.name === 'userpage' }"
        >
            <div class="header" @mousedown="startDrag">
                <div class="savingButton">
                    <button
                        type="button"
                        :class="{ active: isSaved }"
                        :disabled="savePending || (Boolean(loginStore.userMe.id) && !saveStatusReady)"
                        :aria-pressed="isSaved"
                        :aria-label="isSaved ? 'Remove saved building' : 'Save building'"
                        @click="toggleSave"
                    >
                        <svg viewBox="0 0 100 100">
                            <polygon
                                points="50,5 61,35 95,35 68,55 78,90 50,70 22,90 32,55 5,35 39,35"
                            />
                        </svg>
                    </button>
                </div>

                <div class="titleAndBasicInfo">
                    <div class="firstRow">
                        <div
                            class="archName"
                            :title="archResult?.name || ''"
                        >
                            {{ archResult?.name || '' }}
                        </div>

                        <button
                            class="closeCardButton"
                            aria-label="Close architecture card"
                            @click="emit('close')"
                        >
                            <el-icon><Close /></el-icon>
                        </button>
                    </div>

                    <div class="location">
                        {{ archResult?.location || '' }}
                    </div>

                    <div class="style">
                        {{ styleName }}
                    </div>

                    <div class="constructionPeriod">
                        {{ archResult?.constructionPeriod || '' }}
                    </div>

                    <div class="uploaderArea">
                        <span class="uploaderLabel">
                            Uploaded By·
                        </span>

                        <span class="uploader">
                            <img
                                v-if="uploader?.avatar && !uploaderAvatarError"
                                :src="uploader.avatar"
                                alt=""
                                @error="uploaderAvatarError = true"
                            >

                            <span
                                v-else
                                class="uploaderFallback"
                                aria-hidden="true"
                            >
                                <el-icon><User /></el-icon>
                            </span>

                            <span
                                class="uploaderText"
                                :title="
                                    uploader?.username || 'Nonexistent User'
                                "
                            >
                                {{
                                    uploader?.username
                                    || 'Nonexistent User'
                                }}
                            </span>
                        </span>
                    </div>
                </div>
            </div>

            <div class="body">
                <div class="sideBar">
                    <button
                        v-for="section in sections"
                        :key="section"
                        class="sideBarButton"
                        :class="{ active: activeSection === section }"
                        @click="changeSection(section)"
                    >
                        {{ section }}
                    </button>
                </div>

                <div class="mainArea">
                    <KeepAlive
                        v-if="archResult"
                        :key="archResult.id"
                        include="archCardOverview,archCardInfluences,archCardHistoricalContext"
                    >
                        <component
                            :is="sectionComponents[activeSection]"
                            :key="activeSection"
                            :arch="archResult"
                            @gallery-like-changed="handleGalleryLikeChanged"
                            @comment-added="handleCommentAdded"
                            @comment-deleted="handleCommentDeleted"
                            @gallery-photo-added="handleGalleryPhotoAdded"
                            @gallery-photo-deleted="handleGalleryPhotoDeleted"
                            @open-related="openRelatedArch"
                        />
                    </KeepAlive>
                </div>
            </div>
        </div>
    </Teleport>
</template>

<style scoped>
.detailedArchInfoCard {
    position: fixed;
    z-index: 4000;

    width: min(380px, calc(100vw - 24px));
    height: auto;
    max-height: calc(100dvh - 24px);
    box-sizing: border-box;

    border: 0.5px solid #C8BBA8;
    border-radius: 16px;
    background-color: #F0E6D6;

    overflow-x: hidden;
    overflow-y: auto;
}

.detailedArchInfoCard .header {
    width: 100%;
    min-height: 87px;
    height: auto;
    box-sizing: border-box;
    display: flex;
    border-bottom: 1px solid #EDE8E0;
    padding-top: 5px;
    cursor: grab;
}

.detailedArchInfoCard .header .savingButton {
    width: 75px;
    flex: 0 0 75px;
    display: flex;
    justify-content: flex-end;
}

.detailedArchInfoCard .header .savingButton button {
    all: unset;
    width: 18px;
    height: 18px;
    margin-right: 15px;
    margin-top: 10px;
    cursor: pointer;
}

.detailedArchInfoCard .header .savingButton button polygon {
    fill: transparent;
    stroke: #000000;
    stroke-width: 3;
    transition: 0.2s;
}

.detailedArchInfoCard
.header
.savingButton
button.active polygon {
    fill: #E8C040;
    stroke: #2B2620;
    stroke-width: 5;
    animation: pop 0.2s;
}

@keyframes pop {
    50% {
        transform: scale(1.2);
    }
}

.detailedArchInfoCard .header .titleAndBasicInfo {
    min-width: 0;
    flex: 1;
    margin: 2px 10px 0px 0;
    display: flex;
    flex-direction: column;
}

.detailedArchInfoCard .header .titleAndBasicInfo .firstRow {
    min-width: 0;
    display: flex;
    align-items: flex-start;
    gap: 8px;
}

.detailedArchInfoCard
.header
.titleAndBasicInfo
.firstRow
.archName {
    min-width: 0;
    flex: 1;

    font-family: 'Inria Serif', serif;
    color: #2A2018;
    font-size: 20px;
    line-height: 1.05;

    overflow-wrap: anywhere;
}

.detailedArchInfoCard
.header
.titleAndBasicInfo
.firstRow
.closeCardButton {
    all: unset;
    flex: 0 0 15px;
    width: 15px;
    height: 15px;
    border-radius: 7.5px;
    background-color: #2A201214;
    color: #8A7D70;
    font-size: 15px;
    cursor: pointer;
}

.detailedArchInfoCard .header .titleAndBasicInfo .location,
.detailedArchInfoCard .header .titleAndBasicInfo .style,
.detailedArchInfoCard .header .titleAndBasicInfo .constructionPeriod {
    font-family: 'Inria Serif', serif;
    color: #A09080;
    font-size: 11px;
    font-weight: 400;
}

/* 上传者 */
.detailedArchInfoCard .header .titleAndBasicInfo .uploaderArea {
    align-self: flex-end;
    display: flex;
    align-items: center;
    min-width: 0;
    max-width: 100%;
    margin-top: 3px;

    font-family: 'Inria Serif', serif;
    color: #C8BBA8;
    font-size: 8px;
}

.detailedArchInfoCard
.header
.titleAndBasicInfo
.uploaderArea
.uploaderLabel {
    flex: none;
}

.detailedArchInfoCard
.header
.titleAndBasicInfo
.uploaderArea
.uploader {
    display: flex;
    align-items: center;
    min-width: 0;
}

.detailedArchInfoCard .header .titleAndBasicInfo .uploaderArea img {
    width: 20px;
    height: 20px;
    flex: none;
    object-fit: cover;
    border: 1px solid #E0D5C3;
    border-radius: 50%;
    margin: 0 3px;
}

.detailedArchInfoCard
.header
.titleAndBasicInfo
.uploaderArea
.uploaderFallback {
    width: 16px;
    height: 16px;
    flex: none;
    margin: 0 3px;
    display: grid;
    place-items: center;
    border: 1px solid #E0D5C3;
    border-radius: 50%;
    color: #7A6A54;
    font-size: 12px;
}

.detailedArchInfoCard
.header
.titleAndBasicInfo
.uploaderArea
.uploaderText {
    min-width: 0;
    max-width: 145px;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;

    font-family: 'Inria Serif', serif;
    color: #7A6A54;
    font-size: 8px;
}

.detailedArchInfoCard .body {
    width: 100%;
    height: 461px;
    flex: none;
    display: flex;
    justify-content: space-between;
}

.detailedArchInfoCard .body .sideBar {
    width: 59px;
    flex: 0 0 59px;
    border-right: 0.5px solid #EDE8E0;
    border-bottom: 0.5px solid #EDE8E0;
}

.detailedArchInfoCard .body .sideBar .sideBarButton {
    all: unset;
    width: 100%;
    height: 76.8px;
    background-color: #E8DCC9;

    font-family: 'Inria Serif', serif;
    color: #8A7D70;
    font-size: 10px;
    text-align: center;

    position: relative;
    transition:
        background-color 0.25s ease,
        color 0.25s ease,
        transform 0.25s ease;
    box-sizing: border-box;
    border-left: 1.5px solid transparent;
}

.detailedArchInfoCard
.body
.sideBar
.sideBarButton.active {
    border-left: 1.5px solid #C8A830;
    background-color: #E2D0B2A1;
    color: #2A2018;
    transform: translateX(3px);
}

.detailedArchInfoCard .body .mainArea {
    min-width: 0;
    flex: 1;
    height: 100%;
    border-bottom: 0.5px solid #EDE8E0;
}

.detailedArchInfoCard--profile {
    background-color: #FAF6F0;
    border-color: #DED5C6;
}

.detailedArchInfoCard--profile .body .sideBar .sideBarButton {
    background-color: #F5F0E8;
}

.detailedArchInfoCard--profile .body .sideBar .sideBarButton.active {
    background-color: #F1ECDF;
}

.detailedArchInfoCard--profile :deep(.overview .group1),
.detailedArchInfoCard--profile :deep(.influences .influenceCard),
.detailedArchInfoCard--profile :deep(.commentCard) {
    background-color: #F5F0E8;
}

.detailedArchInfoCard--profile :deep(.overview .group2),
.detailedArchInfoCard--profile :deep(.gallerySortSelect) {
    background-color: #FFFDF9;
    border:none;
}

.detailedArchInfoCard--profile :deep(.historicalContext .timeline::before) {
    background-color: #DED1BC;
}
</style>