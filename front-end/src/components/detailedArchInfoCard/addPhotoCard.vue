<script setup>
import { onBeforeUnmount, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Close } from '@element-plus/icons-vue'
import { uploadApi } from '@/api/otherApi'
import { insertGalleryApi } from '@/api/gallery'
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore.js'

const props = defineProps({
    idArch: {
        type: Number,
        required: true
    },
    architectureName: {
        type: String,
        default: ''
    },
    architectureLocation: {
        type: String,
        default: ''
    }
})

const emit = defineEmits(['close', 'uploaded'])
const loginStore = useLogInAndSignUpStore()

const visible = ref(true)
const fileInput = ref(null)
const selectedFile = ref(null)
const previewUrl = ref('')
const caption = ref('')
const isDragging = ref(false)
const isUploading = ref(false)

const allowedPhotoTypes = new Set([
    'image/jpeg',
    'image/png',
    'image/webp'
])

function openFilePicker() {
    if (!isUploading.value) fileInput.value?.click()
}

function clearPreview() {
    if (previewUrl.value) {
        URL.revokeObjectURL(previewUrl.value)
        previewUrl.value = ''
    }
}

function setFile(file) {
    if (!file || isUploading.value) return

    if (!allowedPhotoTypes.has(file.type)) {
        ElMessage.warning('Please choose a JPG, PNG or WebP photo')
        return
    }

    clearPreview()
    selectedFile.value = file
    previewUrl.value = URL.createObjectURL(file)
}

function handleFileChange(event) {
    const files = event.target.files
    if (!files?.length) return
    setFile(files[0])
}

function handleDrop(event) {
    isDragging.value = false
    if (isUploading.value) return

    const files = event.dataTransfer?.files
    if (!files?.length) return

    if (files.length > 1) {
        ElMessage.warning('Please add one photo at a time')
        return
    }

    setFile(files[0])
}

function removeFile() {
    if (isUploading.value) return

    clearPreview()
    selectedFile.value = null

    if (fileInput.value) {
        fileInput.value.value = ''
    }
}

function resetForm() {
    removeFile()
    caption.value = ''
    isDragging.value = false
}

function closeCard() {
    if (isUploading.value) return

    resetForm()
    visible.value = false
    emit('close')
}

async function uploadPhoto() {
    if (isUploading.value) return

    if (!selectedFile.value) {
        ElMessage.warning('Please choose a photo first')
        return
    }

    const uploaderId = Number(loginStore.userMe.id)
    if (!Number.isInteger(uploaderId) || uploaderId <= 0) {
        ElMessage.warning('Please log in to upload a photo')
        return
    }

    if (!Number.isInteger(props.idArch) || props.idArch <= 0) {
        ElMessage.error('Building information is missing')
        return
    }

    isUploading.value = true
    let uploadedToOss = false
    let succeeded = false

    try {
        const file = selectedFile.value
        const photoCaption = caption.value.trim() || null
        const uploadResult = await uploadApi(file)
        if (
            uploadResult?.code !== 1 ||
            typeof uploadResult.data !== 'string' ||
            !uploadResult.data
        ) {
            throw new Error(uploadResult?.msg || 'Could not upload photo')
        }

        const imageUrl = uploadResult.data
        uploadedToOss = true

        const galleryResult = await insertGalleryApi(
            props.idArch,
            imageUrl,
            photoCaption,
            uploaderId,
            null
        )

        if (galleryResult?.code !== 1) {
            throw new Error(galleryResult?.msg || 'Could not save photo')
        }

        succeeded = true
    } catch (error) {
        console.error('Photo upload failed:', error)

        if (uploadedToOss) {
            ElMessage.error(
                'Photo reached storage, but could not be saved to the gallery'
            )
        } else {
            ElMessage.error('Could not upload photo')
        }
    } finally {
        isUploading.value = false
    }

    if (succeeded) {
        ElMessage.success('Photo uploaded')
        emit('uploaded', props.idArch)
        closeCard()
    }
}

onBeforeUnmount(clearPreview)
</script>

<template>
    <Teleport to="body">
        <div
            v-if="visible"
            class="addPhotoBackdrop"
            @click.self="closeCard"
        >
            <section
                class="addPhotoCard"
                role="dialog"
                aria-modal="true"
                aria-labelledby="addPhotoTitle"
            >
                <header class="cardHeader">
                    <h1 id="addPhotoTitle">Add Photo</h1>

                    <button
                        type="button"
                        class="closeButton"
                        aria-label="Close add photo form"
                        @click="closeCard"
                    >
                        <el-icon><Close /></el-icon>
                    </button>
                </header>

                <form @submit.prevent="uploadPhoto">
                    <div class="architectureInfo">
                        <svg
                            class="architectureIcon"
                            viewBox="0 0 40 40"
                            fill="none"
                            aria-hidden="true"
                        >
                            <path d="M4 13 20 5l16 8-16 8L4 13Z" />
                            <path d="m4 20 16 8 16-8" />
                            <path d="m4 27 16 8 16-8" />
                        </svg>

                        <div class="architectureText">
                            <strong>{{ architectureName }}</strong>
                            <span>{{ architectureLocation }}</span>
                        </div>
                    </div>

                    <div class="uploadField">
                        <h2>UPLOAD PHOTO</h2>

                        <input
                            ref="fileInput"
                            class="fileInput"
                            type="file"
                            accept="image/jpeg,image/png,image/webp"
                            @change="handleFileChange"
                        >

                        <div
                            class="dropZone"
                            :class="{ dragging: isDragging }"
                            role="button"
                            tabindex="0"
                            aria-label="Choose or drop a photo"
                            @click="openFilePicker"
                            @keydown.enter.prevent="openFilePicker"
                            @keydown.space.prevent="openFilePicker"
                            @dragenter.prevent="isDragging = true"
                            @dragover.prevent="isDragging = true"
                            @dragleave.prevent="isDragging = false"
                            @drop.prevent="handleDrop"
                        >
                            <template v-if="previewUrl">
                                <button
                                    type="button"
                                    class="removePhotoButton"
                                    aria-label="Remove selected photo"
                                    title="Remove photo"
                                    @click.stop="removeFile"
                                    @keydown.stop
                                >
                                    <el-icon><Close /></el-icon>
                                </button>
                                <img
                                    class="photoPreview"
                                    :src="previewUrl"
                                    alt="Selected photo preview"
                                >
                                <span class="replaceHint">
                                    Click or drag to replace photo
                                </span>
                            </template>

                            <template v-else>
                                <div class="uploadIconCircle">
                                    <svg
                                        viewBox="0 0 80 80"
                                        fill="none"
                                        aria-hidden="true"
                                    >
                                        <path
                                            d="M23 55h-3c-10 0-16-7-16-16
                                               0-9 6-16 15-17
                                               2-11 11-18 22-17
                                               7-6 20-3 24 7
                                               8 0 13 6 13 14
                                               0 9-6 15-15 15"
                                        />
                                        <path d="M40 65V31" />
                                        <path d="M26 45 40 31l14 14" />
                                    </svg>
                                </div>

                                <span class="dropHint">
                                    Click or drag photo here
                                </span>

                                <button
                                    type="button"
                                    class="browseButton"
                                    @click.stop="openFilePicker"
                                >
                                    Browse Files
                                </button>
                            </template>
                        </div>
                    </div>

                    <div class="captionField">
                        <label for="photoCaption">
                            CAPTION <span>(optional)</span>
                        </label>

                        <div class="captionInputWrap">
                            <textarea
                                id="photoCaption"
                                v-model="caption"
                                maxlength="150"
                                rows="2"
                                placeholder="Describe what this photo shows..."
                            ></textarea>

                            <span class="characterCount">
                                {{ caption.length }} / 150
                            </span>
                        </div>
                    </div>

                    <div class="formActions">
                        <button
                            type="button"
                            class="cancelButton"
                            @click="closeCard"
                        >
                            Cancel
                        </button>

                        <button
                            type="submit"
                            class="uploadButton"
                            :disabled="!selectedFile || isUploading"
                        >
                            {{ isUploading ? 'Uploading...' : 'Upload Photo' }}
                        </button>
                    </div>
                </form>
            </section>
        </div>
    </Teleport>
</template>

<style scoped>
.addPhotoBackdrop {
    position: fixed;
    inset: 0;
    z-index: 5000;
    display: grid;
    place-items: center;
    padding: 12px;
    box-sizing: border-box;
    background: rgb(35 28 22 / 42%);
}

.addPhotoCard {
    width: 281px;
    max-width: calc(100vw - 24px);
    height: 413px;
    max-height: calc(100dvh - 24px);
    overflow-x: hidden;
    overflow-y: auto;
    box-sizing: border-box;
    padding: 11px 15px 13px;
    border-radius: 18px;
    background: #f0e6d6;
    color: #2c241e;
    font-family: Arial, sans-serif;
    box-shadow: 0 12px 35px rgb(24 19 14 / 22%);
}

.cardHeader {
    position: relative;
    padding: 3px 0;
    text-align: center;
}

.cardHeader h1 {
    margin: 0;
    font-size: 16px;
    line-height: 1.2;
    font-weight: 700;
}

.closeButton {
    position: absolute;
    top: -5px;
    right: -8px;
    display: grid;
    place-items: center;
    width: 20px;
    height: 20px;
    padding: 0;
    border: 0;
    border-radius: 50%;
    background: #e3d8c7;
    color: #897d70;
    font-size: 14px;
    cursor: pointer;
}

.closeButton:hover {
    background: #d9ccb9;
}

.architectureInfo {
    display: flex;
    align-items: center;
    gap: 8px;
    min-width: 0;
    margin: 7px 0 8px;
    padding: 5px 7px;
    border: 1px solid #ebe7dd;
    border-radius: 10px;
    background: #f5eee4;
}

.architectureIcon {
    flex: 0 0 25px;
    width: 25px;
    height: 25px;
    stroke: #8A7D70;
    stroke-width: 2.5;
    stroke-linecap: round;
    stroke-linejoin: round;
}

.architectureText {
    min-width: 0;
    display: flex;
    flex-direction: column;
}

.architectureText strong {
    font-size: 12px;
    line-height: 1.15;
    font-weight: 400;
    overflow-wrap: anywhere;
}

.architectureText span {
    margin-top: 1px;
    color: #8A7D70;
    font-size: 10px;
}

.uploadField h2,
.captionField label {
    display: block;
    margin: 0 0 4px;
    color: #5A4838;
    font-size: 11px;
    line-height: 1.2;
    font-weight: 700;
}

.fileInput {
    position: absolute;
    width: 1px;
    height: 1px;
    opacity: 0;
}

.dropZone {
    position: relative;
    height: 174px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 5px;
    overflow: hidden;
    box-sizing: border-box;
    border: 2px dashed #e1d5c1;
    border-radius: 10px;
    background: #f7f3ed;
    cursor: pointer;
    transition:
        border-color 0.2s ease,
        background-color 0.2s ease;
}

.removePhotoButton {
    position: absolute;
    top: 7px;
    right: 7px;
    z-index: 1;

    display: grid;
    place-items: center;
    width: 22px;
    height: 22px;
    padding: 0;
    border: 0;
    border-radius: 50%;

    background: rgb(44 36 30 / 75%);
    color: #fff;
    font-size: 14px;
    cursor: pointer;
}

.removePhotoButton:hover {
    background: #2c241e;
}

.dropZone.dragging,
.dropZone:focus-visible {
    border-color: #b99326;
    background: #faf5e8;
    outline: none;
}

.uploadIconCircle {
    display: grid;
    place-items: center;
    width: 58px;
    height: 58px;
    border-radius: 50%;
    background: #f0ebe2;
}

.uploadIconCircle svg {
    width: 39px;
    height: 39px;
    stroke: #e0d4c0;
    stroke-width: 3;
    stroke-linecap: round;
    stroke-linejoin: round;
}

.dropHint {
    font-size: 11px;
    text-align: center;
}

.browseButton {
    padding: 5px 9px;
    border: 0;
    border-radius: 6px;
    background: #bb9827;
    color: #fff;
    font: inherit;
    font-size: 11px;
    font-weight: 700;
    cursor: pointer;
}

.browseButton:hover {
    background: #a88621;
}

.photoPreview {
    width: calc(100% - 16px);
    height: 135px;
    border-radius: 8px;
    object-fit: contain;
}

.replaceHint {
    color: #2A2018;
    font-size: 10px;
}

.captionField {
    margin-top: 8px;
}

.captionField label span {
    color: #a99b89;
    font-weight: 400;
}

.captionInputWrap {
    position: relative;
}

.captionInputWrap textarea {
    width: 100%;
    min-height: 36px;
    resize: vertical;
    box-sizing: border-box;
    padding: 7px 9px 16px;
    border: 2px solid #e1d7c9;
    border-radius: 10px;
    outline: 0;
    background: #fff;
    color: #2c241e;
    font: inherit;
    font-size: 11px;
}

.captionInputWrap textarea:focus {
    border-color: #bb9827;
}

.captionInputWrap textarea::placeholder {
    color: #c5b7a4;
}

.characterCount {
    position: absolute;
    right: 13px;
    bottom: 6px;
    color: #c5b7a4;
    font-size: 9px;
}

/* 底部按钮 */
.formActions {
    display: flex;
    justify-content: center;
    gap: 24px;
    margin-top: 4px;
}

.formActions button {
    width:105px;
    height: 30px;
    border-radius: 9px;
    font: inherit;
    font-size: 12px;
    cursor: pointer;
}

.cancelButton {
    border: 1.5px solid #e1d7c9;
    background: #fff;
    color: #594b3d;
}

.cancelButton:hover {
    background: #f9f7f3;
}

.uploadButton {
    border: 0;
    background: #bb9827;
    color: #fff;
    font-weight: 700;
}

.uploadButton:hover:not(:disabled) {
    background: #a88621;
}

.uploadButton:disabled {
    opacity: 0.55;
    cursor: not-allowed;
}

@media (prefers-reduced-motion: reduce) {
    .dropZone {
        transition: none;
    }
}
</style>