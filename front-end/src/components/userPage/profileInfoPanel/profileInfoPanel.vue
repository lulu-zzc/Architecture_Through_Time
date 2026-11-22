<script setup>
import { nextTick, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { updateUserApi } from '@/api/user'
import ChangeEmailDialog from '@/components/userPage/profileInfoPanel/changeEmailDialog.vue'

const props = defineProps({
  user: {
    type: Object,
    required: true,
  },
  countries: {
    type: Array,
    default: () => [],
  },
})

const emit = defineEmits(['save', 'email-updated'])

const savedProfile = reactive({
  username: '',
  email: '',
  bio: '',
  city: '',
  country: null,
})

const form = reactive({
  username: '',
  email: '',
  bio: '',
  city: '',
  country: null,
})

function syncFromUser() {
  const profile = {
    username: props.user.username ?? '',
    email: props.user.email ?? '',
    bio: props.user.bio ?? '',
    city: props.user.city ?? '',
    country: props.user.country ?? null,
  }

  Object.assign(savedProfile, profile)
  Object.assign(form, profile)
}

watch(() => props.user, syncFromUser, { immediate: true })

function resetForm() {
  Object.assign(form, savedProfile)
}

const emailDialogOpen = ref(false)
const changeEmailTrigger = ref(null)

function openEmailDialog() {
  if (saveConfirmation.value || isSaving.value) return
  emailDialogOpen.value = true
}

async function closeEmailDialog() {
  emailDialogOpen.value = false
  await nextTick()
  changeEmailTrigger.value?.focus()
}

async function handleEmailUpdated(email) {
  form.email = email
  savedProfile.email = email
  emit('email-updated', email)
  await closeEmailDialog()
}

const saveConfirmation = ref(false)
const pendingChanges = ref(null)
const isSaving = ref(false)

const saveTrigger = ref(null)
const cancelConfirmButton = ref(null)
const confirmSaveButton = ref(null)

async function submitForm() {
  if (saveConfirmation.value || isSaving.value) return
  const username = form.username.trim()
  if (!username) {
    ElMessage.warning('Please enter a username.')
    return
  }
  pendingChanges.value = {
    username,
    bio: form.bio.trim(),
    city: form.city.trim(),
    country: form.country,
  }
  saveConfirmation.value = true
  await nextTick()
  cancelConfirmButton.value?.focus()
}

async function closeSaveConfirmation() {
  if (isSaving.value) return
  saveConfirmation.value = false
  pendingChanges.value = null
  await nextTick()
  saveTrigger.value?.focus()
}

function keepFocusInSaveDialog(event) {
  if (event.key !== 'Tab') return
  const first = cancelConfirmButton.value
  const last = confirmSaveButton.value
  if (!first || !last) return
  if (event.shiftKey && document.activeElement === first) {
    event.preventDefault()
    last.focus()
  } else if (!event.shiftKey && document.activeElement === last) {
    event.preventDefault()
    first.focus()
  }
}

async function confirmSave() {
  if (!saveConfirmation.value || !pendingChanges.value || isSaving.value) return
  const changes = { ...pendingChanges.value }
  isSaving.value = true
  let saved = false
  try {
    const response = await updateUserApi(changes)
    if (response?.code !== 1) 
      throw new Error(response?.msg || 'Could not save your profile.')
    saved = true
  } catch (error) {
    console.error('Updating profile failed:', error)
    if (!error?.isAxiosError) {
      ElMessage.error(error?.message || 'Could not save your profile.')
    }
  } finally {
    isSaving.value = false
  }

  if (!saved) return
  Object.assign(savedProfile, {
    ...changes,
    email: props.user.email ?? '',
  })
  Object.assign(form, savedProfile)

  saveConfirmation.value = false
  pendingChanges.value = null
  emit('save', changes)

  await nextTick()
  saveTrigger.value?.focus()
}
</script>

<template>
  <section class="editor-card" aria-labelledby="profile-title">
    <div class="card-heading">
      <h2 id="profile-title">Profile Info</h2>
      <p>Manage your personal profile information</p>
    </div>

    <form @submit.prevent="submitForm">
      <div class="field">
        <label for="profile-username">Username</label>
        <input
          id="profile-username"
          v-model="form.username"
          type="text"
          autocomplete="username"
          required
        >
      </div>

      <div class="field email-field">
        <div class="email-label-row">
          <label for="profile-email">Email</label>

          <button
            ref="changeEmailTrigger"
            class="change-email-button"
            type="button"
            aria-haspopup="dialog"
            @click="openEmailDialog"
          >
            Change email
          </button>
        </div>

        <div class="email-input-wrap">
          <input
            id="profile-email"
            :value="form.email"
            type="email"
            autocomplete="email"
            aria-describedby="profile-email-help"
            readonly
          >
          <el-icon aria-hidden="true"><Lock /></el-icon>
        </div>

        <small id="profile-email-help" class="email-help">
          For your security, email can't be edited directly. Use “Change email” to update it.
        </small>
      </div>

      <div class="field">
        <label for="profile-bio">Bio</label>
        <textarea
          id="profile-bio"
          v-model="form.bio"
          rows="1"
          placeholder="Tell us a little about yourself"
        ></textarea>
      </div>

      <div class="field-row">
        <div class="field">
          <label for="profile-city">City</label>
          <input
            id="profile-city"
            v-model="form.city"
            type="text"
            autocomplete="address-level2"
          >
        </div>

        <div class="field">
          <label for="profile-country">Country</label>
          <el-select
            id="profile-country"
            v-model="form.country"
            class="country-select"
            placeholder="Select a country"
            popper-class="profile-country-dropdown"
            :disabled="countries.length === 0"
            aria-label="Country"
          >
            <el-option
              v-for="country in countries"
              :key="country.id"
              :label="country.name"
              :value="country.id"
            />
          </el-select>
        </div>
      </div>

      <div class="form-actions">
        <button
          class="cancel-button"
          type="button"
          :disabled="isSaving"
          @click="resetForm"
        >
          Cancel
        </button>

        <button
          ref="saveTrigger"
          class="save-button"
          type="submit"
          aria-haspopup="dialog"
          :disabled="isSaving"
        >
          Save Changes
        </button>
      </div>
    </form>

    <Teleport to="body">
      <div
        v-if="saveConfirmation"
        class="save-confirmation-overlay"
        @click.self="closeSaveConfirmation"
      >
        <section
          class="save-confirmation-card"
          role="alertdialog"
          aria-modal="true"
          aria-labelledby="save-confirmation-title"
          aria-describedby="save-confirmation-description"
          :aria-busy="isSaving"
          @keydown="keepFocusInSaveDialog"
          @keydown.esc.stop.prevent="closeSaveConfirmation"
        >
          <div class="save-confirmation-icon" aria-hidden="true">
            <el-icon><EditPen /></el-icon>
          </div>

          <h2 id="save-confirmation-title" class="save-confirmation-title">
            Save changes?
          </h2>

          <p
            id="save-confirmation-description"
            class="save-confirmation-description"
          >
            Are you sure you want to save these changes to your profile?
          </p>

          <div class="save-confirmation-actions">
            <button
              ref="cancelConfirmButton"
              class="save-confirmation-cancel"
              type="button"
              :disabled="isSaving"
              @click="closeSaveConfirmation"
            >
              Cancel
            </button>

            <button
              ref="confirmSaveButton"
              class="save-confirmation-confirm"
              type="button"
              :disabled="isSaving"
              @click="confirmSave"
            >
              {{ isSaving ? 'Saving...' : 'Save Changes' }}
            </button>
          </div>
        </section>
      </div>
    </Teleport>

    <ChangeEmailDialog
      :open="emailDialogOpen"
      :current-email="form.email"
      @close="closeEmailDialog"
      @updated="handleEmailUpdated"
    />
  </section>
</template>

<style scoped>
.editor-card {
  width: 100%;
  max-width: 100%;
  margin-top: 0;
  padding: 22px 24px 26px;
  border: 1.5px solid #e4d8c5;
  border-radius: 22px;
  background: #fffdf9;
}

.card-heading {
  margin-bottom: 18px;
}

.card-heading h2 {
  font-size: 20px;
  font-weight: 700;
  color: #2b2620;
}

.card-heading p {
  margin-top: 4px;
  color: #7a6a54;
  font-size: 13px;
}

.field {
  min-width: 0;
  margin-bottom: 14px;
}

.field label {
  display: block;
  margin-bottom: 7px;
  font-size: 13px;
  color: #7a6a54;
  font-weight: 700;
}

.field > input,
.field > textarea,
.email-input-wrap > input {
  display: block;
  width: 100%;
  min-width: 0;
  padding: 0 15px;
  border: 1.5px solid #e0d5c3;
  border-radius: 10px;
  outline: none;
  background: #fff;
  color: #2b2620;
  font: inherit;
  font-size: 14.5px;
}

.field > input,
.email-input-wrap > input {
  height: 44px;
}

.field > textarea {
  height: 44px;
  min-height: 44px;
  padding: 10px 15px;
  line-height: 1.5;
  resize: vertical;
  overflow-wrap: anywhere;
}

.field > input:focus,
.field > textarea:focus,
.email-input-wrap > input:focus {
  border-color: #bd9426;
}

.field small {
  display: block;
  margin-top: 6px;
  color: #8d8170;
  font-size: 12px;
}

.email-label-row {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 7px;
}

.email-label-row label {
  margin-bottom: 0;
}

.change-email-button {
  padding: 0;
  border: 0;
  background: transparent;
  color: #b8922a;
  font: inherit;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
}

.change-email-button:focus-visible {
  outline: 2px solid #b8922a;
  outline-offset: 3px;
}

.email-input-wrap {
  position: relative;
}

.email-input-wrap input[readonly] {
  padding-right: 44px;
  background: #f2ede3;
}

.email-input-wrap .el-icon {
  position: absolute;
  top: 50%;
  right: 16px;
  transform: translateY(-50%);
  color: #211e19;
  font-size: 21px;
  pointer-events: none;
}

.field .email-help {
  margin-top: 4px;
  padding-left: 8px;
  color: #7a6a54;
}

.field-row {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.country-select {
  width: 100%;
}

.country-select :deep(.el-select__wrapper) {
  min-height: 44px;
  padding: 0 15px;
  border-radius: 10px;
  background: #fff;
  box-shadow: 0 0 0 1.5px #e0d5c3 inset;
  font-size: 14.5px;
}

.country-select :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 1.5px #bd9426 inset;
}

.country-select :deep(.el-select__selected-item) {
  color: #2b2620;
  font-family: 'Inter', sans-serif;
}

.country-select :deep(.el-select__suffix) {
  margin-right: 12px;
}

:global(.profile-country-dropdown) {
  font-family: 'Inter', sans-serif;
  --el-color-primary: #b8922a;
  --el-text-color-regular: #2b2620;
  --el-fill-color-light: #f4eee3;
}

:global(.profile-country-dropdown .el-select-dropdown__wrap) {
  max-height: 240px;
}

:global(.profile-country-dropdown .el-select-dropdown__item) {
  font-family: 'Inter', sans-serif;
  font-size: 14.5px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 14px;
  margin-top: auto;
}

.form-actions button {
  min-height: 42px;
  padding: 0 21px;
  border-radius: 11px;
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.cancel-button {
  border: 1.5px solid #e4d8c5;
  background: #fffdf9;
  color: #302b25;
}

.save-button {
  border: 2px solid #b8922a;
  background: #b8922a;
  color: #fff;
}

.form-actions button:disabled,
.save-confirmation-actions button:disabled {
  opacity: 0.6;
  cursor: wait;
}

.editor-card,
.editor-card form {
  display: flex;
  flex-direction: column;
}

.editor-card form {
  flex: 1;
}

.save-confirmation-overlay {
  position: fixed;
  z-index: 10000;
  inset: 0;
  display: grid;
  place-items: center;
  padding: 12px;
  background: rgb(43 35 27 / 28%);
}

.save-confirmation-card {
  box-sizing: border-box;
  width: min(400px, 100%);
  padding: 18px 20px 16px;
  border: 1px solid #e0d5c3;
  border-radius: 16px;
  background: #fffdf9;
  box-shadow: 0 18px 45px rgb(43 35 27 / 13%);
  text-align: center;
  font: inherit;
}

.save-confirmation-icon {
  display: grid;
  place-items: center;
  width: 52px;
  height: 52px;
  margin: 0 auto 13px;
  border-radius: 50%;
  background: #f4eee3;
  color: #2b2620;
  font-size: 24px;
}

.save-confirmation-title {
  margin: 0 0 5px;
  color: #2b2620;
  font-size: 18px;
  font-weight: 700;
}

.save-confirmation-description {
  margin: 0 0 22px;
  color: #7a6a54;
  font-size: 14px;
  line-height: 1.4;
}

.save-confirmation-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.save-confirmation-actions button {
  min-height: 40px;
  padding: 5px 8px;
  border-radius: 9px;
  font: inherit;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
}

.save-confirmation-cancel {
  border: 1.5px solid #e0d5c3;
  background: #fffdf9;
  color: #2b2620;
}

.save-confirmation-confirm {
 border: 1.5px solid #c2382b;
  background: #c2382b;
  color: white;
}

.save-confirmation-actions button:focus-visible {
  outline: 2px solid #b8922a;
  outline-offset: 2px;
}

@media (max-width: 760px) {
  .editor-card {
    margin-top: 0;
  }
}

@media (max-width: 600px) {
  .editor-card {
    padding: 20px 16px;
  }

  .field-row {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>