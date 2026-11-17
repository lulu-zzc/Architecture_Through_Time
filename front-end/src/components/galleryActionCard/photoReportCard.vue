<script setup>
import { ref } from 'vue'

const emit = defineEmits(['close', 'submit'])
const props = defineProps({
    imageInfo:{
        type: Object,
        required: true
    },
    nameArch:{
        type: String,
        required: true
    }
});

const reasons = [
  {
    value: 'incorrect',
    title: 'Incorrect information',
    description: 'The caption or details are factually wrong.'
  },
  {
    value: 'unrelated',
    title: 'Not related to this building',
    description: 'This photo belongs to a different structure.'
  },
  {
    value: 'inappropriate',
    title: 'Inappropriate content',
    description: 'The image is offensive or violates guidelines.'
  },
  {
    value: 'copyright',
    title: 'Copyright violation',
    description: 'This image is used without proper rights.'
  },
  {
    value: 'quality',
    title: 'Low quality / duplicate',
    description: 'Blurry, corrupt, or already exists in gallery.'
  }
]

const selectedReason = ref('incorrect')
const notes = ref('')

function submitReport() {
  emit('submit', {
    reason: selectedReason.value,
    notes: notes.value.trim()
  })
}

//dragging
const photoReportCard = ref(null)

const photoReportCardStyle = ref({})

const startDrag = (event) => {
  if (event.button !== 0) return

  if (
    event.target.closest(
      'button, input, textarea, label, a'
    )
  ) {
    return
  }

  event.preventDefault()

  const card = photoReportCard.value
  if (!card) return

  const rect = card.getBoundingClientRect()

  const startX = event.clientX
  const startY = event.clientY
  const startLeft = rect.left
  const startTop = rect.top

  let isDragging = false

  const onMouseMove = (moveEvent) => {
    const dx = moveEvent.clientX - startX
    const dy = moveEvent.clientY - startY

    if (!isDragging) {
      if (Math.abs(dx) < 3 && Math.abs(dy) < 3) {
        return
      }

      isDragging = true
    }

    moveEvent.preventDefault()

    photoReportCardStyle.value = {
      position: 'fixed',
      left: `${startLeft + dx}px`,
      top: `${startTop + dy}px`,
      right: 'auto',
      bottom: 'auto',
      transform: 'none'
    }
  }

  const onMouseUp = () => {
    document.removeEventListener('mousemove', onMouseMove)
    document.removeEventListener('mouseup', onMouseUp)

    document.body.style.userSelect = ''
  }

  document.body.style.userSelect = 'none'

  document.addEventListener('mousemove', onMouseMove)
  document.addEventListener('mouseup', onMouseUp)
}
</script>

<template>
  <div 
    class="page"
    :style="photoReportCardStyle"
  >
    <section
      class="report-dialog"
      role="dialog"
      aria-modal="true"
      aria-labelledby="report-title"
    >
      <header 
        class="dialog-header"
        ref="photoReportCard"
        @mousedown="startDrag"
      >
        <div>
          <h1 id="report-title">Report Photo</h1>
          <p>Help us keep the gallery accurate and respectful</p>
        </div>

        <button
          class="close-button"
          type="button"
          aria-label="Close"
          @click="emit('close')"
        >
          <span aria-hidden="true"></span>
        </button>
      </header>

      <div class="dialog-content">
        <div class="photo-summary">
          <div class="photo-thumbnail" aria-hidden="true">
            <img :src="props.imageInfo.image" :alt="props.imageInfo.caption">
          </div>
          <div class="photo-details">
            <h2>{{props.imageInfo.caption?.length>0?props.imageInfo.caption:props.nameArch}}</h2>
            <p><span>Uploaded by </span>
                <img src="https://d2nnykqiaju69u.cloudfront.net/pslife_photos/Maricel_temp/Sunday%20Life/1-2026-May-3/Zhang%20Linghe-1.png" alt="">
                <span>Willu</span>
            </p>
            <p>Uploaded time: <span>{{ props.imageInfo.uploadTime }}</span></p>
          </div>
        </div>

        <fieldset class="reasons">
          <legend>Select a reason:</legend>

          <label
            v-for="reason in reasons"
            :key="reason.value"
            class="reason-option"
          >
            <input
              v-model="selectedReason"
              type="radio"
              name="report-reason"
              :value="reason.value"
            />
            <span class="radio-visual" aria-hidden="true"></span>
            <span class="reason-copy">
              <strong>{{ reason.title }}</strong>
              <span>{{ reason.description }}</span>
            </span>
          </label>
        </fieldset>

        <label class="notes-label" for="report-notes">
          Additional notes (optional)
        </label>
        <textarea
          id="report-notes"
          v-model="notes"
          placeholder="Add more context..."
          rows="2"
        ></textarea>

        <div class="actions">
          <button class="cancel-button" type="button" @click="emit('close')">
            Cancel
          </button>
          <button class="submit-button" type="button" @click="submitReport">
            Submit Report
          </button>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.page {
  width: 282px;
  height: 463px;
  font-family: 'Inter', sans-serif;
  position: fixed;

/* delete!!!!! */
  margin-left: 100px;
}

.report-dialog {
  width: 100%;
  height: 100%;
  border-radius: 20px;
  background: #FAF7F2;
}

.dialog-header {
  position: relative;
  padding:0 0px 15px 15px;
  margin-right: 15px;
  height: 63px;
  padding-top: 16px;
  border-bottom: 1px solid #EDE8E0;
  cursor: grab;
}

.dialog-header h1 {
  margin: 0 35px 4px 0;
  font-size: 14px;
  font-weight: 700;
}

.dialog-header p {
  margin: 0;
  color: #8A7D70;
  font-size: 10px;
}

.close-button {
  position: absolute;
  top: 7px;
  right: -8px;
  width: 20px;
  height: 20px;
  border: 0;
  border-radius: 50%;
  background: #2A201214;
  cursor: pointer;
}

.close-button span::before,
.close-button span::after {
  content: '';
  position: absolute;
  top: 10px;
  left: 5px;
  width: 11px;
  height: 1px;
  background: #8A7D70
}

.close-button span::before {
  transform: rotate(45deg);
}

.close-button span::after {
  transform: rotate(-45deg);
}

.dialog-content{
    padding: 0 15px 10px;
}

.photo-summary {
  display: flex;
  align-items: center;
  gap: 9px;
  height: 50px;
  margin: 5px 0 6px;
  align-content: space-between;
}

.photo-thumbnail {
  height: 48px;
}

.photo-thumbnail img{
    width: 100%;
    height: 100%;
    object-fit: cover;
    border-radius: 6px;
}

.photo-details {
  min-width: 0;
  flex: 1;
}

.photo-details h2 {
    color: #2A2018;
    font-size: 11px;
    line-height: 1.15;
    margin-bottom: 2px;
}

.photo-details p {
    display: flex;
    align-items: center;
    gap: 3px;
    margin: 0px 0 0px;
    color: #8A7D70;
    font-size: 9px;
    line-height: 1.2;
}

.photo-details h2,
.photo-details p {
  width: 100%;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.photo-details p span{
    display:block;
}
.photo-details p img{
    display: block;
    width: 15px;
    height: 15px;
    object-fit: cover;
    border-radius: 50%;
}

.reasons {
  min-width: 0;
  margin: 0;
  padding: 0;
  border: 0;
}

.reasons legend {
    color:#2A2018;
    margin-bottom: 2px;
    padding: 0;
    font-size: 10px;
    font-weight: 700;
    margin-bottom: 4px;
}

.reason-option {
  position: relative;
  display: flex;
  align-items: flex-start;
  gap: 8px;
  min-height: 40px;
  padding: 8px 0 4px;
  border-bottom: 0.6px solid #EDE8E0;
  cursor: pointer;
}

.reason-option input {
  position: absolute;
  width: 1px;
  height: 1px;
  opacity: 0;
}

.radio-visual {
  flex: 0 0 16px;
  width: 16px;
  height: 16px;
  border: 1.5px solid #EDE8E0;
  border-radius: 50%;
  background: #fff;
}

.reason-option input:checked + .radio-visual {
    border: 1.8px solid #C8A830;
}

.reason-option input:checked + .radio-visual::after {
  content: '';
  display: block;
  width: 7px;
  height: 7px;
  margin: 3px;
  border-radius: 50%;
  background: #C8A830;
}

.reason-option input:focus-visible + .radio-visual {
  outline: 2px solid #2b221c;
  outline-offset: 2px;
}

.reason-copy {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.reason-copy strong {
    color:#2A2018;
    font-size: 11px;
    line-height: 1;
}

.reason-copy > span {
  color: #8A7D70;
  font-size: 9px;
  line-height: 1.15;
}

.notes-label {
  display: block;
  margin: 9px 0 9px;
  color: #8A7D70;
  font-size: 10px;
}

textarea {
  display: block;
  width: 100%;
  height: 37px;
  min-height: 32px;
  padding: 8px 10px;
  resize: none;
  border: 1.2px solid #EDE8E0;
  border-radius: 7px;
  outline: none;
  background: #fff;
  color: #2b221c;
  font: inherit;
  font-size: 12px;
}

textarea::placeholder {
  color: #C8BBA8;
  line-height: 18px;
  font-size: 11px;
}

textarea:focus {
  border: 1.5px solid #C8A830;
}

.actions {
  display: flex;
  justify-content: space-between;
  margin: 10px 12px 0;
}

.actions button {
  width: 100px;
  height: 30px;
  border-radius: 8px;
  font: inherit;
  font-size: 11px;
  cursor: pointer;
}

.cancel-button {
  border: 1.2px solid #EDE8E0;
  background: #fff;
  color: #2A2018;
}

.submit-button {
  border: 0;
  background: #C0392B;
  color: #fff;
  font-weight: 700;
}
</style>