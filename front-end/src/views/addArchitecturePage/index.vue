<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import HeaderWithoutUser from '@/components/headers/headerWithoutUser.vue'
import { countryOptions } from '@/constants/country'
import { usedetailedArchInfoListStore } from '@/stores/detailedArchInfoListStore'
import { uploadApi } from '@/api/otherApi'
import { insertTemporaryArchApi } from '@/api/temporaryArchitecture'

const router = useRouter()
const styleStore = usedetailedArchInfoListStore()

const fileInput = ref(null)
const photo = ref(null)
const uploadedPhotoUrl = ref('')
const dragging = ref(false)
const submitting = ref(false)
const errorMessage = ref('')
const statusMessage = ref('')

const form = reactive({
  name: '',
  city: '',
  country: null,
  style: null,
  yearBuilt: '',
  description: '',
  confirmed: false,
})

const styleOptions = computed(() =>
  Array.isArray(styleStore.styleList) ? styleStore.styleList : []
)

watch(
  styleOptions,
  options => {
    if (form.style != null) return
    const other = options.find(option => String(option.name).trim().toLowerCase() === 'other')
    if (other) form.style = other.id
  },
  { immediate: true }
)

onMounted(() => {
  styleStore.searchAllStyle()
})

function backToMyBuildings() {
  return router.push({
    name: 'userpage',
    query: { section: 'history', tab: 'buildings' },
  })
}

function choosePhoto() {
  if (!submitting.value) fileInput.value?.click()
}

function setPhoto(files) {
  if (submitting.value) return
  errorMessage.value = ''
  statusMessage.value = ''
  if (!files?.length) return
  if (files.length !== 1) {
    errorMessage.value = 'Please choose only one photo.'
    return
  }

  const file = files[0]

  if (!['image/jpeg', 'image/png'].includes(file.type)) {
    errorMessage.value = 'Please choose a JPG or PNG photo.'
    return
  }

  if (file.size > 8 * 1024 * 1024) {
    errorMessage.value = `${file.name} is larger than 8MB.`
    return
  }

  const previewUrl = URL.createObjectURL(file)
  if (photo.value) URL.revokeObjectURL(photo.value.previewUrl)

  photo.value = { file, previewUrl }
  uploadedPhotoUrl.value = ''
}

function onFileChange(event) {
  setPhoto(event.target.files)
  event.target.value = ''
}

function onDrop(event) {
  dragging.value = false
  setPhoto(event.dataTransfer?.files)
}

function removePhoto() {
  if (!photo.value || submitting.value) return

  URL.revokeObjectURL(photo.value.previewUrl)
  photo.value = null
  uploadedPhotoUrl.value = ''
  errorMessage.value = ''
  statusMessage.value = ''
}

async function checkForm() {
  if (submitting.value) return

  errorMessage.value = ''
  statusMessage.value = ''

  const name = form.name.trim()
  const city = form.city.trim()
  const yearText = form.yearBuilt.trim()
  const comment = form.description.trim()

  if (!name || !city || !Number.isInteger(form.country)) {
    errorMessage.value ='Please enter the building name and city, then select a country.'
    return
  }

  if (name.length > 150 || city.length > 100) {
    errorMessage.value ='Building name must be at most 150 characters; city at most 100.'
    return
  }

  if (yearText && !/^-?\d{1,9}$/.test(yearText)) {
    errorMessage.value = 'Year Built must be a whole number.'
    return
  }

  if (comment.length > 1000) {
    errorMessage.value = 'Description must be 1000 characters or fewer.'
    return
  }

  if (!photo.value) {
    errorMessage.value = 'Please add one photo.'
    return
  }

  if (!form.confirmed) {
    errorMessage.value = 'Please confirm that the information is accurate.'
    return
  }

  submitting.value = true

  try {
    if (!uploadedPhotoUrl.value) {
      statusMessage.value = 'Uploading photo...'
      const uploadResult = await uploadApi(photo.value.file)

      if (
        uploadResult?.code !== 1 ||
        typeof uploadResult.data !== 'string' ||
        !uploadResult.data.trim()
      ) {
        throw new Error(uploadResult?.msg || 'Could not upload the photo.')
      }

      uploadedPhotoUrl.value = uploadResult.data.trim()
    }

    statusMessage.value = 'Submitting building...'

    const response = await insertTemporaryArchApi({
      name,
      city,
      country: form.country,
      time: yearText ? Number(yearText) : null,
      style: form.style,
      image: uploadedPhotoUrl.value,
      comment: comment || null,
    })

    if (response?.code !== 1) {
      throw new Error(response?.msg || 'Could not submit the building.')
    }
    await backToMyBuildings()
  } catch (error) {
    statusMessage.value = ''
    errorMessage.value =error?.response?.data?.msg ||error?.response?.data?.detail ||error?.message ||'Could not submit the building.'
  } finally {
    submitting.value = false
  }
}

onBeforeUnmount(() => {
  if (photo.value) URL.revokeObjectURL(photo.value.previewUrl)
})
</script>

<template>
  <div class="add-architecture-page">
    <div class="page-header">
      <HeaderWithoutUser />
    </div>

    <main class="page-main">
      <button
        class="back-button"
        type="button"
        @click="backToMyBuildings"
      >
        <svg viewBox="0 0 24 24" aria-hidden="true">
          <path d="m15 4-8 8 8 8" />
        </svg>
        Back to My Buildings
      </button>

      <section class="submission-card">
        <header class="form-heading">
          <h1>Submit a Building</h1>
          <p>
            Share a building with the community — our team will review it
            before it goes live.
          </p>
        </header>

        <form novalidate @submit.prevent="checkForm">
          <div class="field">
            <label for="building-name">Building Name</label>
            <input
              id="building-name"
              v-model="form.name"
              type="text"
              placeholder="e.g. Notre-Dame Cathedral"
            />
          </div>

          <div class="field-grid">
            <div class="field">
              <label for="building-city">City</label>
              <input
                id="building-city"
                v-model="form.city"
                type="text"
                placeholder="e.g. Paris"
              />
            </div>

            <div class="field">
                <label for="building-country">Country</label>
                <el-select
                    id="building-country"
                    v-model="form.country"
                    class="form-select"
                    placeholder="Select a country"
                    popper-class="building-select-dropdown"
                    filterable
                >
                    <el-option
                    v-for="country in countryOptions"
                    :key="country.id"
                    :label="country.name"
                    :value="country.id"
                    />
                </el-select>
            </div>

            <div class="field">
                <label for="building-style">Architectural Style (optional)</label>
                <el-select
                    id="building-style"
                    v-model="form.style"
                    class="form-select"
                    placeholder="Select a style"
                    popper-class="building-select-dropdown"
                    :loading="styleStore.styleLoading"
                >
                    <el-option
                    v-for="style in styleOptions"
                    :key="style.id"
                    :label="style.name"
                    :value="style.id"
                    />
                </el-select>
            </div>

            <div class="field">
              <label for="building-year">Year Built (optional)</label>
              <input
                id="building-year"
                v-model="form.yearBuilt"
                type="text"
                inputmode="numeric"
                placeholder="e.g. 1345"
              />
            </div>
          </div>

          <div class="field">
            <label for="building-description">Description (optional)</label>
            <textarea
              id="building-description"
              v-model="form.description"
              rows="4"
              placeholder="Tell us about this building's history, design, and significance..."
            />
          </div>

          <div class="field">
            <label for="building-photos">Photo</label>

            <input
                id="building-photos"
                ref="fileInput"
                class="visually-hidden"
                type="file"
                accept="image/jpeg,image/png"
                @change="onFileChange"
            />

            <div class="photo-upload">
                <button
                type="button"
                class="upload-zone"
                :class="{
                    'upload-zone--dragging': dragging,
                    'upload-zone--filled': photo,
                }"
                @click="choosePhoto"
                @dragenter.prevent="dragging = true"
                @dragover.prevent="dragging = true"
                @dragleave.prevent="dragging = false"
                @drop.prevent="onDrop"
                >
                <template v-if="photo">
                    <img
                    class="upload-preview"
                    :src="photo.previewUrl"
                    :alt="`Selected photo: ${photo.file.name}`"
                    />
                    <span>Click or drop to replace photo</span>
                    <small class="photo-filename">{{ photo.file.name }}</small>
                </template>

                <template v-else>
                    <span class="icon" aria-hidden="true">
                    <el-icon><UploadFilled /></el-icon>
                    </span>
                    <span>Drag and drop one photo here, or click to browse</span>
                    <small>JPG or PNG, up to 8MB</small>
                </template>
                </button>

                <button
                v-if="photo"
                type="button"
                class="remove-photo"
                :aria-label="`Remove ${photo.file.name}`"
                @click="removePhoto"
                >
                ×
                </button>
            </div>
          </div>

          <label class="confirmation">
            <input v-model="form.confirmed" type="checkbox" />
            <span>
              I confirm this information is accurate to the best of my knowledge
            </span>
          </label>

          <p v-if="errorMessage" class="form-message form-message--error" role="alert">
            {{ errorMessage }}
          </p>
          <p v-if="statusMessage" class="form-message" role="status">
            {{ statusMessage }}
          </p>

          <footer class="form-actions">
            <button
              type="button"
              class="cancel-button"
              @click="backToMyBuildings"
            >
              Cancel
            </button>
            <button type="submit" class="submit-button" :disabled="submitting">
              {{ submitting ? 'Submitting...' : 'Submit for Review' }}
            </button>
          </footer>
        </form>
      </section>
    </main>
  </div>
</template>

<style scoped>
.add-architecture-page {
  min-height: 100dvh;
  background: #fbf7f2;
  color: #302b25;
  font-family: 'Inter', sans-serif;
}

.page-header {
  height: 50px;
  background: #f4efe7;
}

.page-main {
  padding: 38px 24px 40px;
}

.back-button {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 0;
  border: 0;
  background: transparent;
  color: #7a6a54;
  font: inherit;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
}

.back-button svg {
  width: 20px;
  height: 20px;
  fill: none;
  stroke: currentColor;
  stroke-width: 2;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.submission-card {
  box-sizing: border-box;
  width: min(800px, 100%);
  margin: 16px auto 0;
  padding: 50px 50px 60px;
  border: 1.5px solid #e0d5c3;
  border-radius: 26px;
  background: #fffdf9;
}

.form-heading {
  margin-bottom: 24px;
  text-align: center;
}

.form-heading h1 {
  margin: 0 0 4px;
  color: #2b2620;
  font-size: 22px;
  line-height: 1.2;
}

.form-heading p {
  margin: 0;
  color: #7a6a54;
  font-size: 12.5px;
}

.field {
  min-width: 0;
  margin-bottom: 10px;
}

.field label {
  display: block;
  margin-bottom: 8px;
  color: #7a6a54;
  font-size: 13px;
  font-weight: 700;
}

.field input,
.field select,
.field textarea {
  box-sizing: border-box;
  width: 100%;
  border: 1.5px solid #e0d5c3;
  border-radius: 12px;
  background: #fff;
  color: #7a6a54;
  font: inherit;
  font-size: 16px;
}

.field input,
.field select {
  height: 42px;
  padding: 0 20px;
}

.field textarea {
  min-height: 124px;
  padding: 12px 15px;
  resize: vertical;
}

.field input::placeholder,
.field textarea::placeholder {
  color: #c8b8a1;
  font-size: 14.5px;
  font-weight: 400;
}

.field input:focus,
.field select:focus,
.field textarea:focus {
  border-color: #b8922a;
  outline: none;
}

.field-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  column-gap: 18px;
}

.form-select {
  width: 100%;
}

.form-select :deep(.el-select__wrapper) {
  min-height: 42px;
  padding: 0 15px;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 0 0 1.5px #e0d5c3 inset;
  font-family: 'Inter', sans-serif;
  font-size: 16px;
}

.form-select :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 1.5px #b8922a inset;
}

.form-select :deep(.el-select__selected-item) {
  color: #7a6a54;
  font-family: 'Inter', sans-serif;
}

:global(.building-select-dropdown) {
  font-family: 'Inter', sans-serif;
  --el-color-primary: #b8922a;
  --el-text-color-regular: #7a6a54;
  --el-fill-color-light: #f4eee3;
}

:global(.building-select-dropdown .el-select-dropdown__wrap) {
  max-height: 240px;
}

:global(.building-select-dropdown .el-select-dropdown__item) {
  font-family: 'Inter', sans-serif;
  font-size: 14px;
}

.submit-button:disabled {
  opacity: 0.65;
  cursor: wait;
}

.field input.visually-hidden {
  position: absolute;
  width: 1px;
  height: 1px;
  padding: 0;
  border: 0;
  overflow: hidden;
  clip-path: inset(50%);
  white-space: nowrap;
}

.photo-upload {
  position: relative;
}

.upload-zone {
  box-sizing: border-box;
  display: flex;
  width: 100%;
  min-height: 160px;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 5px;
  padding: 16px;
  border: 2px solid #e0d5c3;
  border-radius: 18px;
  background: #fbf7f2;
  color: #7a6a54;
  font: inherit;
  cursor: pointer;
}

.upload-zone--dragging,
.upload-zone:hover {
  border-color: #b8922a;
  background: #f7f0e3;
}

.upload-zone--filled {
  min-height: 190px;
}

.upload-zone .icon {
  display: flex;
  width: 35px;
  height: 35px;
  align-items: center;
  justify-content: center;
  margin-bottom: 10px;
  color: #302b25;
  font-size: 35px;
}

.upload-zone span:not(.icon) {
  font-size: 14px;
}

.upload-zone small {
  color: #c8b8a1;
  font-size: 12px;
}

.upload-preview {
  display: block;
  max-width: 100%;
  height: 115px;
  margin-bottom: 5px;
  border-radius: 10px;
  object-fit: contain;
}

.photo-filename {
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.remove-photo {
  position: absolute;
  top: 10px;
  right: 10px;
  display: grid;
  width: 28px;
  height: 28px;
  place-items: center;
  padding: 0;
  border: 0;
  border-radius: 50%;
  background: #4b4944;
  color: #fff;
  font-size: 23px;
  line-height: 1;
  cursor: pointer;
}

.confirmation {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 28px 0 22px;
  color: #7a6a54;
  font-size: 13px;
  cursor: pointer;
}

.confirmation input {
  width: 16px;
  height: 16px;
  margin: 0;
  accent-color: #b8922a;
}

.form-message {
  margin: 0 0 16px;
  color: #7a6a54;
  font-size: 14px;
}

.form-message--error {
  color: #c2382b;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 14px;
  padding-top: 24px;
  border-top: 1px solid #e0d5c3;
}

.form-actions button {
  min-height: 44px;
  padding: 0 34px;
  border-radius: 14px;
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.cancel-button {
  border: 1.5px solid #e0d5c3;
  background: #fffdf9;
  color: #302b25;
}

.submit-button {
  border: 2px solid #b8922a;
  background: #b8922a;
  color: #fff;
}

.submit-button:hover {
  background: #a47f20;
}

@media (max-width: 700px) {
  .page-main {
    padding: 24px 16px 60px;
  }

  .submission-card {
    padding: 30px 20px 38px;
  }

  .field-grid {
    grid-template-columns: 1fr;
  }

  .form-heading h1 {
    font-size: 24px;
  }

  .form-heading p {
    font-size: 14px;
  }

  .upload-zone {
    text-align: center;
  }

  .form-actions button {
    padding: 0 18px;
  }
}
</style>