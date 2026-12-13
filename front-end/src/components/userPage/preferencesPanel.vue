<script setup>
import { computed, nextTick, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useMapRingPreferenceStore } from '@/stores/mapRingPreferenceStore'
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore'
import { deleteUserApi } from '@/api/user'

const router = useRouter()
const ringPreference = useMapRingPreferenceStore()
const loginStore = useLogInAndSignUpStore()

const dialogOpen = ref(false)
const deleting = ref(false)
const confirmationText = ref('')
const deleteError = ref('')

const deleteTrigger = ref(null)
const dialogRef = ref(null)
const confirmationInput = ref(null)

const canDelete = computed(
  () => confirmationText.value.trim() === 'DELETE',
)

async function openDeleteDialog() {
  dialogOpen.value = true
  confirmationText.value = ''
  deleteError.value = ''

  await nextTick()
  confirmationInput.value?.focus()
}

async function closeDeleteDialog() {
  if (deleting.value) return

  dialogOpen.value = false
  confirmationText.value = ''
  deleteError.value = ''

  await nextTick()
  deleteTrigger.value?.focus()
}

function keepFocusInDialog(event) {
  if (event.key !== 'Tab' || !dialogRef.value) return

  const focusable = Array.from(
    dialogRef.value.querySelectorAll(
      'input:not([disabled]), button:not([disabled])',
    ),
  )

  if (!focusable.length) return

  const first = focusable[0]
  const last = focusable[focusable.length - 1]

  if (event.shiftKey && document.activeElement === first) {
    event.preventDefault()
    last.focus()
  } else if (!event.shiftKey && document.activeElement === last) {
    event.preventDefault()
    first.focus()
  }
}

async function confirmDelete() {
  if (!dialogOpen.value || !canDelete.value || deleting.value) return

  deleting.value = true
  deleteError.value = ''

  try {
    const response = await deleteUserApi()

    if (response?.code !== 1) {
      throw new Error(response?.msg || 'Could not delete your account.')
    }
  } catch (error) {
    deleteError.value =
      error?.response?.data?.msg ||
      error?.message ||
      'Could not delete your account. Please try again.'

    deleting.value = false
    return
  }

  dialogOpen.value = false
  loginStore.signOut()
  ElMessage.success('Your account has been deleted.')
  await router.replace('/home')
}
</script>

<template>
  <section
    class="section-panel preferences-panel"
    aria-labelledby="preferences-title"
  >
    <header class="preferences-heading">
      <h2 id="preferences-title">Preferences</h2>
      <p>Personalise your exploration experience</p>
    </header>

    <h3 class="settings-title">Settings</h3>

    <div class="preference-row preference-row--rings">
      <div class="preference-copy">
        <h4>Map Rings</h4>
        <p>Show ring overlays on the map</p>
      </div>

      <button
        type="button"
        role="switch"
        class="ring-switch"
        :class="{ 'ring-switch--on': ringPreference.showRings }"
        :aria-checked="ringPreference.showRings"
        aria-label="Map Rings"
        @click="ringPreference.toggleRings()"
      >
        <span class="ring-switch__thumb" aria-hidden="true"></span>
      </button>
    </div>

    <div class="preference-row preference-row--delete">
      <div class="preference-copy">
        <h4>Delete Account</h4>
        <p>Permanently delete your account</p>
      </div>

      <button
        ref="deleteTrigger"
        type="button"
        class="delete-account-button"
        @click="openDeleteDialog"
      >
        Delete Account
      </button>
    </div>

    <Teleport to="body">
      <div
        v-if="dialogOpen"
        class="delete-overlay"
        @click.self="closeDeleteDialog"
      >
        <section
          ref="dialogRef"
          class="delete-dialog"
          role="alertdialog"
          aria-modal="true"
          aria-labelledby="delete-dialog-title"
          aria-describedby="delete-dialog-warning"
          @keydown="keepFocusInDialog"
          @keydown.esc.stop.prevent="closeDeleteDialog"
        >
          <div class="delete-dialog__icon" aria-hidden="true">
            <el-icon><WarningFilled /></el-icon>
          </div>

          <h2 id="delete-dialog-title">
            Delete your account?
          </h2>

          <p
            id="delete-dialog-warning"
            class="delete-dialog__warning"
          >
            This action is permanent and cannot be undone.
            Your account will be deleted.
          </p>

          <label
            class="delete-dialog__label"
            for="delete-confirmation"
          >
            Type <strong>DELETE</strong> to confirm
          </label>

          <input
            id="delete-confirmation"
            ref="confirmationInput"
            v-model="confirmationText"
            type="text"
            autocomplete="off"
            spellcheck="false"
            :disabled="deleting"
          >

          <p
            v-if="deleteError"
            class="delete-dialog__error"
            role="alert"
          >
            {{ deleteError }}
          </p>

          <div class="delete-dialog__actions">
            <button
              type="button"
              class="cancel-button"
              :disabled="deleting"
              @click="closeDeleteDialog"
            >
              Cancel
            </button>

            <button
              type="button"
              class="confirm-delete-button"
              :disabled="!canDelete || deleting"
              @click="confirmDelete"
            >
              {{ deleting ? 'Deleting...' : 'Delete permanently' }}
            </button>
          </div>
        </section>
      </div>
    </Teleport>
  </section>
</template>

<style scoped>
.preferences-panel {
  font-family: 'Inter', sans-serif;
}

.preferences-heading h2 {
  margin: 0;
  color: #302b25;
  font-size: 20px;
  font-weight: 700;
}

.preferences-heading p {
  margin: 3px 0 0;
  color: #7a6a54;
  font-size: 13px;
}

.settings-title {
  margin: 28px 0 2px;
  color: #7a6a54;
  font-size: 13px;
  font-weight: 700;
}

.preference-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.preference-row--rings {
  min-height: 66px;
  border-bottom: 1px solid #e4d8c5;
}

.preference-row--delete {
  min-height: 82px;
  padding-top: 4px;
}

.preference-copy {
  min-width: 0;
}

.preference-copy h4 {
  margin: 0 0 3px;
  color: #302b25;
  font-size: 14px;
  font-weight: 700;
}

.preference-copy p {
  margin: 0;
  color: #7a6a54;
  font-size: 12px;
  line-height: 1.35;
}

.preference-row--delete h4 {
  color: #c73528;
}

.ring-switch {
  flex: 0 0 46px;
  width: 46px;
  height: 27px;
  padding: 3px;
  border: 0;
  border-radius: 999px;
  background: #c8bba8;
  cursor: pointer;
  transition: background 180ms ease;
}

.ring-switch--on {
  background: #b8922a;
}

.ring-switch__thumb {
  display: block;
  width: 21px;
  height: 21px;
  border-radius: 50%;
  background: white;
  box-shadow: 0 1px 3px rgb(0 0 0 / 14%);
  transition: transform 180ms ease;
}

.ring-switch--on .ring-switch__thumb {
  transform: translateX(19px);
}

.ring-switch:focus-visible,
.delete-account-button:focus-visible,
.delete-dialog button:focus-visible,
.delete-dialog input:focus-visible {
  outline: 2px solid #b8922a;
  outline-offset: 3px;
}

.delete-account-button {
  flex-shrink: 0;
  min-height: 44px;
  padding: 0 14px;
  border: 1.5px solid #efb9b1;
  border-radius: 9px;
  background: #fffdf9;
  color: #c73528;
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.delete-account-button:hover {
  background: #fff2ef;
}

.delete-overlay {
  position: fixed;
  z-index: 10000;
  inset: 0;
  display: grid;
  place-items: center;
  padding: 16px;
  background: rgb(43 35 27 / 30%);
}

.delete-dialog {
  box-sizing: border-box;
  width: min(440px, 100%);
  padding: 25px;
  border: 1px solid #e4d8c5;
  border-radius: 16px;
  background: #fffdf9;
  box-shadow: 0 20px 50px rgb(43 35 27 / 16%);
  color: #302b25;
  font-family: 'Inter', sans-serif;
}

.delete-dialog__icon {
  display: grid;
  place-items: center;
  width: 48px;
  height: 48px;
  margin-bottom: 14px;
  border-radius: 50%;
  background: #fff0ec;
  color: #c73528;
  font-size: 25px;
}

.delete-dialog h2 {
  margin: 0 0 8px;
  font-size: 20px;
}

.delete-dialog__warning {
  margin: 0 0 18px;
  color: #7a6a54;
  font-size: 13px;
  line-height: 1.5;
}

.delete-dialog__label {
  display: block;
  margin-bottom: 7px;
  color: #6a5848;
  font-size: 12px;
}

.delete-dialog input {
  box-sizing: border-box;
  width: 100%;
  height: 42px;
  padding: 0 12px;
  border: 1.5px solid #e0d5c3;
  border-radius: 9px;
  background: white;
  color: #302b25;
  font: inherit;
  font-size: 14px;
}

.delete-dialog__error {
  margin: 10px 0 0;
  color: #c73528;
  font-size: 12px;
}

.delete-dialog__actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 22px;
}

.delete-dialog__actions button {
  min-height: 40px;
  padding: 0 14px;
  border-radius: 9px;
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.cancel-button {
  border: 1px solid #e0d5c3;
  background: white;
  color: #302b25;
}

.confirm-delete-button {
  border: 1px solid #c73528;
  background: #c73528;
  color: white;
}

.delete-dialog__actions button:disabled {
  opacity: 0.5;
  cursor: default;
}

@media (max-width: 540px) {
  .preference-row {
    align-items: flex-start;
  }

  .preference-row--delete {
    flex-wrap: wrap;
  }
}

@media (prefers-reduced-motion: reduce) {
  .ring-switch,
  .ring-switch__thumb {
    transition: none;
  }
}
</style>