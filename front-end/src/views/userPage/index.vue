<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore'

import HeaderWithoutUser from '@/components/headers/headerWithoutUser.vue'
import UserProfileSidebar from '@/components/userPage/userProfileSidebar.vue'
import ProfileInfoPanel from '@/components/userPage/profileInfoPanel/profileInfoPanel.vue'
import HistoryPanel from '@/components/userPage/historyPanel/historyPanel.vue'
import ChangePasswordPanel from '@/components/userPage/changePasswordPanel.vue'
import PreferencesPanel from '@/components/userPage/preferencesPanel.vue'

import { searchSelfApi } from '@/api/user'
import { countryOptions } from '@/constants/country'

const router = useRouter()
const route = useRoute()
const loginStore = useLogInAndSignUpStore()
const sections = ['profile', 'history', 'password', 'preferences']

const sectionStorageKey = computed(() =>
  loginStore.userMe.id ? `userPageSection:${loginStore.userMe.id}` : null
)

const activeSection = computed(() => {
  const section = route.query.section
  if (sections.includes(section)) return section
  try {
    const key = sectionStorageKey.value
    const savedSection = key ? sessionStorage.getItem(key) : null
    if (sections.includes(savedSection)) return savedSection
  } catch {
  }
  return 'profile'
})

watch(activeSection, section => {
  try {
    const key = sectionStorageKey.value
    if (key) sessionStorage.setItem(key, section)
  } catch {
  }
}, { immediate: true })

function selectSection(section) {
  if (!sections.includes(section) || route.query.section === section) return
  const query = { ...route.query, section }
  if (section !== 'history') delete query.tab
  if (section !== 'password') delete query.method
  return router.replace({ query })
}

const user = ref(null)
const loadingUser = ref(true)
const userError = ref('')

const countries = computed(() => {
  const currentCountry = user.value?.country
  if (currentCountry == null ||countryOptions.some(option => option.id === currentCountry)) 
    return countryOptions

  return [
    {
      id: currentCountry,
      name: `Country ID ${currentCountry}`,
    },
    ...countryOptions,
  ]
})

async function loadUser() {
  loadingUser.value = true
  userError.value = ''
  try {
    const response = await searchSelfApi()
    if (response?.code !== 1 ||!response.data ||typeof response.data !== 'object') {
      throw new Error(response?.msg || 'Could not load your profile')
    }
    const data = response.data
    user.value = {
      id: data.id,
      username: data.username ?? '',
      email: data.email ?? '',
      avatar: data.avatar ?? '',
      bio: data.bio ?? '',
      city: data.city ?? '',
      country: data.country ?? null,
    }
  } catch (error) {
    console.error('Loading profile failed:', error)
    user.value = null
    userError.value =error?.response?.data?.msg || error?.message ||'Could not load your profile'
  } finally {
    loadingUser.value = false
  }
}

//save profile
function saveProfile(changes) {
  if (!user.value) return
  user.value = { ...user.value, ...changes }
  loginStore.userMe.username = changes.username
  try {
    const savedUser = JSON.parse(localStorage.getItem('loginUser') || 'null')
    if (savedUser?.token) {
      localStorage.setItem(
        'loginUser',
        JSON.stringify({ ...savedUser, username: changes.username }),
      )
    }
  } catch (error) {
    console.warn('Could not update the cached username:', error)
  }
  ElMessage.success('Profile updated.')
}

onMounted(loadUser)

//update email
function handleEmailUpdated(email) {
  if (!user.value) return
  user.value.email = email
  try {
    const savedUser = JSON.parse(localStorage.getItem('loginUser') || 'null')
    if (savedUser?.token) {
      localStorage.setItem(
        'loginUser',
        JSON.stringify({ ...savedUser, email }),
      )
    }
  } catch (error) {
    console.warn('Could not update the cached email:', error)
  }
  ElMessage.success('Email updated.')
}
</script>

<template>
  <div class="user-page">
    <div class="topbar">
      <HeaderWithoutUser />
    </div>

    <div class="back-row">
      <button
        class="back-button"
        type="button"
        @click="router.push('/home')"
      >
        <el-icon><ArrowLeft /></el-icon>
        <span>Back to Home</span>
      </button>
    </div>

    <main class="page-content">
      <p v-if="loadingUser" class="profile-message" role="status">Loading your profile...</p>

      <div v-else-if="userError" class="profile-message" role="alert">
        <p>{{ userError }}</p>
        <button type="button" @click="loadUser">Try again </button>
      </div>

      <div v-else-if="user" class="profile-layout">
        <UserProfileSidebar
          :user="user"
          :active-section="activeSection"
          @select="selectSection"
          @avatar-updated="user.avatar = $event"
        />

        <div class="panel-host">
          <Transition name="drawer-panel" mode="out-in">
            <KeepAlive>
              <ProfileInfoPanel
                v-if="activeSection === 'profile'"
                :user="user"
                :countries="countries"
                @save="saveProfile"
                @email-updated="handleEmailUpdated"
              />

              <HistoryPanel 
                v-else-if="activeSection === 'history'"
              />

              <ChangePasswordPanel
                v-else-if="activeSection === 'password'"
                :user="user"
              />
              
              <PreferencesPanel v-else/>
            </KeepAlive>
          </Transition>
        </div>
      </div>
    </main>
  </div>
</template>

<style scoped>
.user-page {
  min-height: 100dvh;
  display: flex;
  flex-direction: column;
  background: #fbf7f2;
  color: #302b25;
  font-family: 'Inter', sans-serif;
}

.topbar {
  height: 50px;
  flex: 0 0 50px;
  display: flex;
  align-items: center;
  background: #f4efe7;
}

.back-row,
.page-content {
  width: min(1100px, calc(100% - 48px));
  margin-left: auto;
  margin-right: auto;
}

.back-row {
  margin-top: 16px;
}

.back-button {
  all: unset;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #7a6a54;
  font: inherit;
  font-weight: 700;
  cursor: pointer;
}

.back-button .el-icon {
  font-size: 20px;
}

.back-button span {
  font-size: 14px;
}

.page-content {
  flex: 1;
  display: flex;
  align-items: center;
  padding: 24px 0 48px;
}

.profile-layout {
  width: 100%;
  display: grid;
  grid-template-columns: 240px minmax(0, 1fr);
  align-items: center;
  gap: 50px;
}

.panel-host {
  width: 810px;
  max-width: 100%;
  height: 620px;
}

.panel-host :deep(.editor-card),
.panel-host :deep(.section-panel) {
  width: 100%;
  height: 620px;
}

.panel-host :deep(.section-panel) {
  padding: 22px 24px 20px;
  border: 1.5px solid #e4d8c5;
  border-radius: 22px;
  background: #fffdf9;
}

.panel-host :deep(.empty-state) {
  margin-top: 32px;
  padding: 28px;
  border: 1px dashed #e0d5c3;
  border-radius: 12px;
  background: #faf6ef;
  color: #7a6a54;
  font-size: 14px;
  text-align: center;
}

.drawer-panel-enter-active {
  transition:
    opacity 260ms ease,
    transform 320ms cubic-bezier(0.2, 1.25, 0.35, 1);
}

.drawer-panel-leave-active {
  transition:
    opacity 150ms ease,
    transform 150ms ease;
}

.drawer-panel-enter-from {
  opacity: 0;
  transform: translateX(18px) scale(0.985) rotate(0.4deg);
}

.drawer-panel-leave-to {
  opacity: 0;
  transform: translateX(-10px) scale(0.99);
}

@media (max-width: 900px) {
  .profile-layout {
    grid-template-columns: 220px minmax(0, 1fr);
    gap: 20px;
  }
}

@media (max-width: 760px) {
  .profile-layout {
    grid-template-columns: minmax(0, 1fr);
    gap: 24px;
  }
}

@media (max-width: 480px) {
  .back-row,
  .page-content {
    width: calc(100% - 32px);
  }
}

@media (prefers-reduced-motion: reduce) {
  .drawer-panel-enter-active,
  .drawer-panel-leave-active {
    transition: none;
  }
}
</style>