<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Close } from '@element-plus/icons-vue'
import { reportApi } from '@/api/reportedImage'

const props = defineProps({
    idGallery: {
        type: Number,
        required: true
    },
    uploaderName: {
        type: String,
        default: 'Nonexistent User'
    },
    architectureName: {
        type: String,
        default: ''
    },
    imageUrl: {
        type: String,
        default: ''
    },
    uploadTime: {
        type: String,
        default: ''
    },
    caption: {
        type: String,
        default: ''
    }
})

const emit = defineEmits(['close', 'submitted'])

const visible = ref(true)
const selectedReason = ref(1)
const notes = ref('')
const submitting = ref(false)

const reasons = [
    {
        value: 1,
        title: 'Incorrect information',
        description: 'The caption or details are factually wrong.'
    },
    {
        value: 2,
        title: 'Not related to this building',
        description: 'This photo belongs to a different structure.'
    },
    {
        value: 3,
        title: 'Inappropriate content',
        description: 'The image is offensive or violates guidelines.'
    },
    {
        value: 4,
        title: 'Copyright violation',
        description: 'This image is used without proper rights.'
    },
    {
        value: 5,
        title: 'Low quality / duplicate',
        description: 'Blurry, corrupt, or already exists in gallery.'
    }
]

function resetForm() {
    selectedReason.value = 1
    notes.value = ''
}

function closeCard() {
    if (submitting.value) return
    resetForm()
    visible.value = false
    emit('close')
}

async function submitReport() {
    if (submitting.value) return
    submitting.value = true
    try {
        const result = await reportApi(
            props.idGallery,
            selectedReason.value,
            notes.value.trim()
        )
        if (result?.code !== 1) {
            ElMessage.error(result?.msg || 'Could not submit report')
            return
        }
        emit('submitted', { idGallery: props.idGallery })
        ElMessage.success('Report submitted')
        submitting.value = false
        closeCard()
    } catch (error) {
        console.error('Could not submit report:', error)
    } finally {
        submitting.value = false
    }
}
</script>

<template>
    <Teleport to="body">
        <div
            v-if="visible"
            class="reportBackdrop"
            @click.self="closeCard"
        >
            <section
                class="reportCard"
                role="dialog"
                aria-modal="true"
                aria-labelledby="reportTitle"
                aria-describedby="reportDescription"
            >
                <header class="reportHeader">
                    <button
                        type="button"
                        class="closeButton"
                        aria-label="Close report form"
                        @click="closeCard"
                    >
                        <el-icon><Close /></el-icon>
                    </button>

                    <h1 id="reportTitle">Report Photo</h1>
                    <p id="reportDescription">
                        Help us keep the gallery accurate and respectful
                    </p>
                </header>

                <form class="reportForm" @submit.prevent="submitReport">
                    <div class="photoSummary">
                        <img
                            class="photoPreview"
                            :src="imageUrl"
                            :alt="caption || `Gallery photo ${idGallery}`"
                        >

                        <div class="photoDetails">
                            <h2>{{ architectureName }}</h2>
                            <p>Uploaded by · {{ uploaderName }}</p>
                            <p>{{ uploadTime }}</p>
                        </div>
                    </div>

                    <fieldset class="reasonFieldset">
                        <legend>Select a reason:</legend>

                        <label
                            v-for="reason in reasons"
                            :key="reason.value"
                            class="reasonOption"
                        >
                            <input
                                v-model="selectedReason"
                                type="radio"
                                name="reportReason"
                                :value="reason.value"
                                :disabled="submitting"
                            >

                            <span class="radioVisual" aria-hidden="true"></span>

                            <span class="reasonText">
                                <strong>{{ reason.title }}</strong>
                                <span>{{ reason.description }}</span>
                            </span>
                        </label>
                    </fieldset>

                    <div class="notesField">
                        <label for="reportNotes">
                            Additional notes (optional)
                        </label>

                        <textarea
                            id="reportNotes"
                            v-model="notes"
                            maxlength="500"
                            rows="2"
                            placeholder="Add more context..."
                        ></textarea>
                    </div>

                    <div class="formActions">
                        <button
                            type="button"
                            class="cancelButton"
                            :disabled="submitting"
                            @click="closeCard"
                        >
                            Cancel
                        </button>

                        <button
                            type="submit"
                            class="submitButton"
                            :disabled="submitting"
                        >
                            {{ submitting ? 'Submitting...' : 'Submit Report' }}
                        </button>
                    </div>
                </form>
            </section>
        </div>
    </Teleport>
</template>

<style scoped>
.reportBackdrop {
    position: fixed;
    inset: 0;
    z-index: 5000;
    display: grid;
    place-items: center;
    padding: 12px;
    box-sizing: border-box;
    background: rgb(35 28 22 / 42%);
}

.reportCard {
    width: 282px;
    max-width: 100%;
    height: 470px;
    max-height: calc(100dvh - 24px);
    box-sizing: border-box;
    overflow-y: auto;
    overflow-x: hidden;

    border-radius: 18px;
    background: #F0E6D6;
    color: #2c241e;
    font-family: Arial, sans-serif;
    box-shadow: 0 12px 35px rgb(24 19 14 / 22%);
}

.reportHeader {
    position: relative;
    padding: 15px 17px 6px;
}

.reportHeader h1 {
    margin: 0;
    padding-right: 27px;
    font-size: 16px;
    line-height: 1.15;
    font-weight: 700;
}

.reportHeader p {
    margin: 2px 0 0;
    color: #8A7D70;
    font-size: 10px;
    line-height: 1.25;
}

.closeButton {
    position: absolute;
    top: 7px;
    right: 8px;
    width: 20px;
    height: 20px;
    display: grid;
    place-items: center;
    padding: 0;
    border: 0;
    border-radius: 50%;
    background: #e5daca;
    color: #8d8174;
    font-size: 14px;
    cursor: pointer;
}

.closeButton:hover {
    background: #dcd0bd;
}

.reportForm {
    padding: 8px 16px 12px;
}

.photoSummary {
    display: grid;
    grid-template-columns: 60px minmax(0, 1fr);
    align-items: center;
    gap: 9px;
    margin-bottom: 4px;
}

.photoPreview {
    object-fit: cover;
    width: 60px;
    height: 48px;
    border-radius: 8px;
    background: linear-gradient(135deg, #7899b4, #9b9487);
}

.photoDetails {
    min-width: 0;
}

.photoDetails h2 {
    margin: 0 0 3px;
    font-size: 12px;
    line-height: 1.15;
    font-weight: 700;
    overflow-wrap: anywhere;
}

.photoDetails p {
    margin: 1px 0;
    color: #8A7D70;
    font-size: 10px;
    line-height: 1.2;
    overflow-wrap: anywhere;
}

.reasonFieldset {
    min-width: 0;
    margin: 0;
    padding: 0;
    border: 0;
}

.reasonFieldset legend {
    margin-bottom: 5px;
    padding: 2px 0 0;
    font-size: 12px;
    line-height: 1.2;
    font-weight: 700;
}

.reasonOption {
    min-height: 41px;
    display: flex;
    align-items: flex-start;
    gap: 8px;
    padding: 6px 0;
    box-sizing: border-box;
    cursor: pointer;
}

.reasonOption input {
    position: absolute;
    width: 1px;
    height: 1px;
    opacity: 0;
}

.radioVisual {
    width: 16px;
    height: 16px;
    flex: 0 0 16px;
    margin-top: 1px;
    box-sizing: border-box;
    border: 2px solid #e6e6e6;
    border-radius: 50%;
    background: #fff;
}

.reasonOption input:checked + .radioVisual {
    border-color: #c5a625;
    background: #c5a625;
    box-shadow: inset 0 0 0 3px #fff;
}

.reasonOption input:focus-visible + .radioVisual {
    outline: 2px solid #5c83aa;
    outline-offset: 2px;
}

.reasonText {
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 2px;
}

.reasonText strong {
    font-size: 12px;
    line-height: 1.15;
}

.reasonText > span {
    color: #8A7D70;
    font-size: 10px;
    line-height: 1.15;
}

.notesField {
    padding-top: 6px;
    border-top: 1px solid #eadfce;
}

.notesField label {
    display: block;
    margin-bottom: 8px;
    color: #918577;
    font-size: 11px;
}

.notesField textarea {
    width: 100%;
    min-height: 37px;
    resize: vertical;
    box-sizing: border-box;
    padding: 9px 10px;
    border: 1px solid transparent;
    border-radius: 7px;
    outline: 0;
    background: #fff;
    color: #2c241e;
    font: inherit;
    font-size: 11px;
    line-height: 1.2;
}

.notesField textarea::placeholder {
    color: #C8BBA8;
}

.notesField textarea:focus {
    border-color: #c5a625;
}

.formActions {
    display: flex;
    justify-content: center;
    gap: 25px;
    margin-top: 8px;
}

.formActions button {  
    width: 100px;
    height: 28px;
    padding: 0 5px;
    border: 0;
    border-radius: 10px;
    font: inherit;
    font-size: 11px;
    cursor: pointer;
}

.formActions button:disabled {
    opacity: 0.6;
    cursor: not-allowed;
}

.cancelButton {
    background: #fff;
    color: #2c241e;
}

.cancelButton:hover {
    background: #f9f7f3;
}

.submitButton {
    background: #c73a2c;
    color: #fff;
    font-weight: 700;
}

.submitButton:hover {
    background: #ae3025;
}

@media (prefers-reduced-motion: reduce) {
    .reportCard {
        scroll-behavior: auto;
    }
}
</style>