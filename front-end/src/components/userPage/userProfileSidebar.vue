<script setup>
import { nextTick, onBeforeUnmount, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore'
import { ElMessage } from 'element-plus'
import { updateAvatarApi } from '@/api/user'
import { uploadApi } from '@/api/otherApi'

defineProps({
  user: {
    type: Object,
    default: null,
  },
  activeSection: {
    type: String,
    default: 'profile',
  },
})

const emit = defineEmits(['select', 'avatar-updated'])
const router = useRouter()
const loginStore = useLogInAndSignUpStore()

const signOutConfirmation = ref(false)
const signOutTrigger = ref(null)
const cancelButton = ref(null)
const confirmButton = ref(null)

const sectionIndex = {
  profile: 0,
  history: 1,
  password: 2,
  preferences: 3,
}

//sign out
async function openSignOutConfirmation() {
  if (signOutConfirmation.value) return

  signOutConfirmation.value = true
  await nextTick()
  cancelButton.value?.focus()
}

async function closeSignOutConfirmation() {
  signOutConfirmation.value = false
  await nextTick()
  signOutTrigger.value?.focus()
}

function keepFocusInDialog(event) {
  if (event.key !== 'Tab') return

  const first = cancelButton.value
  const last = confirmButton.value
  if (!first || !last) return

  if (event.shiftKey && document.activeElement === first) {
    event.preventDefault()
    last.focus()
  } else if (!event.shiftKey && document.activeElement === last) {
    event.preventDefault()
    first.focus()
  }
}

function confirmSignOut() {
  if (!signOutConfirmation.value) return
  signOutConfirmation.value = false
  loginStore.signOut()
  router.replace('/home')
}

//avatar dialog
const avatarDialogOpen = ref(false)
const avatarEditTrigger = ref(null)
const avatarUploadButton = ref(null)
const avatarSaveButton = ref(null)
const avatarFileInput = ref(null)
const selectedAvatar = ref(null)
const avatarPreviewUrl = ref('')
const savingAvatar = ref(false)
const uploadedAvatarUrl = ref('')

async function openAvatarDialog() {
  avatarDialogOpen.value = true
  await nextTick()
  avatarUploadButton.value?.focus()
}

async function closeAvatarDialog() {
  if (savingAvatar.value) return
  avatarDialogOpen.value = false
  selectedAvatar.value = null
  uploadedAvatarUrl.value = ''
  if (avatarPreviewUrl.value) {
    URL.revokeObjectURL(avatarPreviewUrl.value)
    avatarPreviewUrl.value = ''
  }
  if (avatarFileInput.value) avatarFileInput.value.value = ''
  await nextTick()
  avatarEditTrigger.value?.focus()
}

function chooseAvatar() {
  if (!savingAvatar.value) avatarFileInput.value?.click()
}

function onAvatarFileChange(event) {
  const file = event.target.files?.[0]
  if (!file || savingAvatar.value) return

  if (!['image/jpeg', 'image/png', 'image/gif'].includes(file.type)) {
    ElMessage.warning('Please choose a JPG, PNG, or GIF image.')
    event.target.value = ''
    return
  }

  if (file.size > 8 * 1024 * 1024) {
    ElMessage.warning('The image must be 8MB or smaller.')
    event.target.value = ''
    return
  }

  if (avatarPreviewUrl.value) {
    URL.revokeObjectURL(avatarPreviewUrl.value)
  }

  selectedAvatar.value = file
  uploadedAvatarUrl.value = ''
  avatarPreviewUrl.value = URL.createObjectURL(file)
}

function keepAvatarFocusInDialog(event) {
  if (event.key !== 'Tab') return
  const first = avatarUploadButton.value
  const last = avatarSaveButton.value
  if (!first || !last) return
  if (event.shiftKey && document.activeElement === first) {
    event.preventDefault()
    last.focus()
  } else if (!event.shiftKey && document.activeElement === last) {
    event.preventDefault()
    first.focus()
  }
}

async function saveAvatar() {
  if (savingAvatar.value) return
  if (!selectedAvatar.value) {
    ElMessage.warning('Please choose an image first.')
    return
  }
  savingAvatar.value = true
  let savedUrl = ''
  try {
    let avatarUrl = uploadedAvatarUrl.value
    if (!avatarUrl) {
      const uploadResult = await uploadApi(selectedAvatar.value)
      if (uploadResult?.code !== 1 ||typeof uploadResult.data !== 'string' ||!uploadResult.data.trim()) 
        throw new Error(uploadResult?.msg || 'Could not upload the image.')
      avatarUrl = uploadResult.data
      uploadedAvatarUrl.value = avatarUrl
    }
    const updateResult = await updateAvatarApi({ avatar: avatarUrl })
    if (updateResult?.code !== 1) {
      throw new Error(updateResult?.msg || 'Could not save your avatar.')
    }
    savedUrl = avatarUrl
  } catch (error) {
    console.error('Updating avatar failed:', error)
    if (!error?.isAxiosError) ElMessage.error(error?.message || 'Could not save your avatar.')
  } finally {
    savingAvatar.value = false
  }

  if (!savedUrl) return
  loginStore.userMe.avatar = savedUrl

  try {
    const savedUser = JSON.parse(localStorage.getItem('loginUser') || 'null')
    if (savedUser?.token) {
      localStorage.setItem('loginUser',JSON.stringify({ ...savedUser, avatar: savedUrl }),)
    }
  } catch (error) {
    console.warn('Could not update the cached avatar:', error)
  }
  emit('avatar-updated', savedUrl)
  ElMessage.success('Avatar updated.')
  await closeAvatarDialog()
}

onBeforeUnmount(() => {
  if (avatarPreviewUrl.value) URL.revokeObjectURL(avatarPreviewUrl.value)
})

</script>

<template>
  <aside class="sidebar">
    <section class="identity-card">
      <div class="avatar-wrap">
        <img
          v-if="user?.avatar"
          class="avatar"
          :src="user.avatar"
          alt="Your avatar"
        >
        <div v-else class="avatar avatar-placeholder">
          <el-icon><User /></el-icon>
        </div>

       <button
        ref="avatarEditTrigger"
        type="button"
        class="avatar-edit"
        aria-label="Change avatar"
        title="Change avatar"
        aria-haspopup="dialog"
        @click="openAvatarDialog"
      >
        <el-icon><EditPen /></el-icon>
      </button>
      </div>

      <h1>{{ user?.username || 'Your profile' }}</h1>
      <p class="email">{{ user?.email || '' }}</p>

      <button
        ref="signOutTrigger"
        type="button"
        class="badge"
        aria-haspopup="dialog"
        @click="openSignOutConfirmation"
      >
        <el-icon><Promotion /></el-icon>
        <span>Sign Out</span>
      </button>
    </section>

    <nav
      class="profile-nav"
      aria-label="Profile sections"
      :style="{
        '--active-offset': `${(sectionIndex[activeSection] ?? 0) * 46}px`
      }"
    >
      <button
        class="nav-item"
        :class="{ active: activeSection === 'profile' }"
        :aria-current="activeSection === 'profile' ? 'page' : undefined"
        type="button"
        @click="emit('select', 'profile')"
      >
        <el-icon><User /></el-icon>
        <span>Profile Info</span>
      </button>

      <button
        class="nav-item"
        :class="{ active: activeSection === 'history' }"
        :aria-current="activeSection === 'history' ? 'page' : undefined"
        type="button"
        @click="emit('select', 'history')"
      >
        <el-icon><Clock /></el-icon>
        <span>History</span>
      </button>

      <button
        class="nav-item"
        :class="{ active: activeSection === 'password' }"
        :aria-current="activeSection === 'password' ? 'page' : undefined"
        type="button"
        @click="emit('select', 'password')"
      >
        <el-icon><Lock /></el-icon>
        <span>Change Password</span>
      </button>

      <button
        class="nav-item"
        :class="{ active: activeSection === 'preferences' }"
        :aria-current="activeSection === 'preferences' ? 'page' : undefined"
        type="button"
        @click="emit('select', 'preferences')"
      >
        <el-icon><Sunny /></el-icon>
        <span>Preferences</span>
      </button>
    </nav>
  </aside>

  <Teleport to="body">
    <div
      v-if="signOutConfirmation"
      class="signout-overlay"
      @click.self="closeSignOutConfirmation"
    >
      <section
        class="signout-card"
        role="alertdialog"
        aria-modal="true"
        aria-labelledby="signout-title"
        aria-describedby="signout-description"
        @keydown="keepFocusInDialog"
        @keydown.esc.stop.prevent="closeSignOutConfirmation"
      >
        <div class="signout-icon" aria-hidden="true">
          <el-icon><Promotion /></el-icon>
        </div>

        <h2 id="signout-title" class="signout-title">
          Sign out?
        </h2>

        <p id="signout-description" class="signout-description">
          Are you sure you want to sign out of your account?
        </p>

        <div class="signout-actions">
          <button
            ref="cancelButton"
            type="button"
            class="signout-cancel"
            @click="closeSignOutConfirmation"
          >
            Cancel
          </button>

          <button
            ref="confirmButton"
            type="button"
            class="signout-confirm"
            @click="confirmSignOut"
          >
            Sign Out
          </button>
        </div>
      </section>
    </div>
  </Teleport>

  <Teleport to="body">
    <div
      v-if="avatarDialogOpen"
      class="avatar-dialog-overlay"
      @click.self="closeAvatarDialog"
    >
      <section
        class="avatar-dialog"
        role="dialog"
        aria-modal="true"
        aria-labelledby="avatar-dialog-title"
        aria-describedby="avatar-dialog-description"
        @keydown="keepAvatarFocusInDialog"
        @keydown.esc.stop.prevent="closeAvatarDialog"
      >
        <h2 id="avatar-dialog-title">Change Avatar</h2>
        <p id="avatar-dialog-description">
          Supports JPG, PNG, GIF — max 8MB
        </p>

        <input
          ref="avatarFileInput"
          class="avatar-file-input"
          type="file"
          accept="image/jpeg,image/png,image/gif"
          @change="onAvatarFileChange"
        >

        <button
          ref="avatarUploadButton"
          type="button"
          class="avatar-upload-area"
          :disabled="savingAvatar"
          @click="chooseAvatar"
        >
          <span class="avatar-upload-icon">
            <img
              v-if="avatarPreviewUrl"
              :src="avatarPreviewUrl"
              alt="Selected avatar preview"
            >
            <el-icon v-else><Camera /></el-icon>
          </span>

          <span class="avatar-upload-text">
            {{ selectedAvatar ? selectedAvatar.name : 'Click to upload a new avatar' }}
          </span>
        </button>

        <div class="avatar-dialog-actions">
          <button
            ref="avatarSaveButton"
            type="button"
            class="avatar-save-button"
            :disabled="savingAvatar"
            @click="saveAvatar"
          >
            {{ savingAvatar ? 'Saving...' : 'Save Avatar' }}
          </button>
        </div>
      </section>
    </div>
  </Teleport>
</template>

<style scoped>
.sidebar {
  width: 100%;
  min-width: 0;
}

.identity-card,
.profile-nav {
  border: 1.5px solid #E0D5C3;
  border-radius: 15px;
  background: #FFFDF8;
  width: 100%;
}

.identity-card {
  height: auto;
  min-height: 240px;
  width: 236px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 15px ;
  text-align: center;
}

.avatar {
  width: 80px;
  height: 80px;
  border: 3px solid #E0D5C3;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.avatar-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #E0D5C3;

}

.avatar-placeholder .el-icon {
  font-size: 68px;
}

.avatar-wrap {
  position: relative;
  flex-shrink: 0;
  width: 86px;
  height: 86px;
}

.avatar-wrap .avatar {
  display: block;
}

.avatar-edit {
  all: unset;
  box-sizing: border-box;
  position: absolute;
  z-index: 2;
  right: 5px;
  bottom: 2px;
  width: 25px;
  height: 25px;
  display: grid;
  place-items: center;
  border: 1.5px solid #fffdf8;
  border-radius: 50%;
  background: #b8922a;
  color: #fff;
  box-shadow: 0 1px 4px rgb(0 0 0 / 18%);
  cursor: pointer;
}

.avatar-edit .el-icon {
  font-size: 13.5px;
}

.avatar-edit:hover {
  background: #a47f20;
}

.avatar-edit:focus-visible {
  outline: 2px solid #b8922a;
  outline-offset: 3px;
}


.identity-card h1 {
  margin-top: 5px;
  font-size: 14px;
  font-weight: 700;
  color:#2B2620;
}

.email {
  margin-top: 4px;
  color: #7A6A54;
  font-size: 11.5px;
}

.identity-card h1,
.email {
  width: 100%;
  max-width: 100%;
  white-space: normal;
  overflow-wrap: anywhere;
  line-height: 1.4;
}

.badge {
  padding: 0;
  font-family: inherit;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 90px;
  height: 26px;
  gap: 5px;
  margin-top: 13px;
  border: 1px solid #E0D5C3;
  border-radius: 22px;
  background: #f5efe4;
  color: #B8922A;
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
}

.badge:focus-visible {
  outline: 2px solid #b8922a;
  outline-offset: 2px;
}

.badge .el-icon {
  font-size: 14px;
}

.profile-nav {
  position: relative;
  isolation: isolate;
  overflow: hidden;
  width: 240px;
  height: auto;
  margin-top: 30px;
}

.profile-nav::before {
  content: '';
  position: absolute;
  z-index: 0;
  top: 0px;
  left: 4px;
  width: calc(100% - 4px);
  height: 46px;
  border-radius: 11px 0 0 11px;
  background: #f4eee3;
  transform: translateY(var(--active-offset));
  transition: transform 420ms cubic-bezier(0.22, 1.3, 0.36, 1);
  pointer-events: none;
}

.profile-nav::after {
  content: '';
  position: absolute;
  z-index: 2;
  top: 10px;
  left: 0;
  width: 4px;
  height: 26px;
  border-radius: 0 4px 4px 0;
  background: #b8922a;
  transform: translateY(var(--active-offset));
  transition: transform 420ms cubic-bezier(0.22, 1.3, 0.36, 1);
  pointer-events: none;
}

.nav-item {
  position: relative;
  z-index: 1;
  width: 100%;
  height: 46px;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 0 24px;
  border: 0;
  border-bottom: 1px solid #e0d5c3;
  background: transparent;
  color: #7a6a54;
  font: inherit;
  font-size: 13px;
  text-align: left;
  cursor: pointer;
  transition: color 180ms ease;
}

.nav-item:first-child {
  padding-top: 5px;
}

.nav-item:last-child {
  border-bottom: 0;
  padding-bottom: 3px;
}

.nav-item .el-icon {
  flex-shrink: 0;
  color: #211e19;
  font-size: 20px;
  transition: transform 200ms ease, color 200ms ease;
}

.nav-item:hover:not(.active) .el-icon {
  transform: translateY(-2px) rotate(-12deg) scale(1.12);
}

.nav-item.active {
  color: #b8922a;
  font-weight: 700;
}

.nav-item.active .el-icon {
  color: #b8922a;
  animation: icon-wiggle 480ms ease;
}

.nav-item.active span::after {
  content: '✦';
  display: inline-block;
  margin-left: 7px;
  color: #b8922a;
  font-size: 11px;
  animation: star-pop 450ms ease both;
}

.nav-item:focus-visible {
  outline: 2px solid #b8922a;
  outline-offset: -3px;
}

@keyframes icon-wiggle {
  0%   { transform: rotate(0) scale(0.9); }
  35%  { transform: rotate(-13deg) scale(1.15); }
  70%  { transform: rotate(7deg) scale(1.04); }
  100% { transform: rotate(0) scale(1); }
}

@keyframes star-pop {
  0%   { opacity: 0; transform: scale(0.2) rotate(-35deg); }
  65%  { opacity: 1; transform: scale(1.35) rotate(12deg); }
  100% { opacity: 1; transform: scale(1) rotate(0); }
}

@media (prefers-reduced-motion: reduce) {
  .profile-nav::before,
  .profile-nav::after,
  .nav-item,
  .nav-item .el-icon {
    transition: none;
  }

  .nav-item.active .el-icon,
  .nav-item.active span::after {
    animation: none;
  }
}
@media (max-width: 760px) {
  .sidebar {
    max-width: 480px;
    justify-self: center;
  }

  .profile-nav {
    margin-top: 20px;
  }
}

.signout-overlay {
  position: fixed;
  z-index: 10000;
  inset: 0;
  display: grid;
  place-items: center;
  padding: 12px;
  background: rgb(43 35 27 / 28%);
}

.signout-card {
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

.signout-icon {
  display: grid;
  place-items: center;
  width: 52px;
  height: 52px;
  margin: 0 auto 13px;
  border-radius: 50%;
  background: #fbf0ee;
  color: #2b2620;
  font-size: 24px;
}

.signout-title {
  margin: 0 0 5px;
  color: #2b2620;
  font-size: 18px;
  font-weight: 700;
}

.signout-description {
  margin: 0 0 22px;
  color: #7a6a54;
  font-size: 14px;
  line-height: 1.4;
}

.signout-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.signout-actions button {
  min-height: 40px;
  padding: 5px 8px;
  border-radius: 9px;
  font: inherit;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
}

.signout-cancel {
  border: 1.5px solid #e0d5c3;
  background: #fffdf9;
  color: #2b2620;
}

.signout-confirm {
  border: 1.5px solid #c2382b;
  background: #c2382b;
  color: white;
}

.signout-actions button:focus-visible {
  outline: 2px solid #b8922a;
  outline-offset: 2px;
}

.avatar-dialog-overlay {
  position: fixed;
  z-index: 10000;
  inset: 0;
  display: grid;
  place-items: center;
  padding: 16px;
  background: rgb(43 35 27 / 14%);
  font-family: 'Inter', sans-serif;
}

.avatar-dialog {
  box-sizing: border-box;
  width: min(612px, 100%);
  height: min(428px, calc(100dvh - 32px));
  overflow: auto;
  padding: 18px 20px;
  border: 1px solid #e0d5c3;
  border-radius: 12px;
  background: #fffdf9;
  box-shadow: 0 18px 45px rgb(43 35 27 / 12%);
  font: inherit;
  text-align: left;
}

.avatar-dialog h2 {
  margin: 0;
  color: #2b2620;
  font-size: 18px;
  font-weight: 700;
  line-height: 1.25;
}

.avatar-dialog p {
  margin: 3px 0 0;
  color: #7a6a54;
  font-size: 12.5px;
  line-height: 1.4;
}

.avatar-file-input {
  display: none;
}

.avatar-upload-area {
  box-sizing: border-box;
  width: 100%;
  height: 190px;
  margin-top: 28px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  border: 2px solid #e0d5c3;
  border-radius: 10px;
  background: #fbf7f2;
  color: #7a6a54;
  font: inherit;
  cursor: pointer;
}

.avatar-upload-icon {
  box-sizing: border-box;
  width: 90px;
  height: 90px;
  display: grid;
  place-items: center;
  overflow: hidden;
  border: 3px solid #E0D5C3;
  border-radius: 50%;
  background: #f4eee3;
  color: #211e19;
  margin-bottom: 4px;
}

.avatar-upload-icon .el-icon {
  font-size: 45px;
  margin-top: 2px;
}

.avatar-upload-icon img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-upload-text {
  max-width: 90%;
  overflow: hidden;
  color: #7a6a54;
  font-size: 14px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.avatar-dialog-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
  padding-right: 6px;
}

.avatar-save-button {
  width: 150px;
  height: 40px;
  border: 0;
  border-radius: 12px;
  background: #b8922a;
  color: #fff;
  font: inherit;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
}

.avatar-save-button:hover {
  background: #a47f20;
}

.avatar-upload-area:focus-visible,
.avatar-save-button:focus-visible {
  outline: 2px solid #b8922a;
  outline-offset: 3px;
}
</style>