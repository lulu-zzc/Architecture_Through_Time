<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import HeaderWithoutUser from '@/components/headers/headerWithoutUser.vue'
import UserProfileSidebar from '@/components/userPage/userProfileSidebar.vue'
import ProfileInfoPanel from '@/components/userPage/profileInfoPanel.vue'
import ChangeAvatarPanel from '@/components/userPage/changeAvatarPanel.vue'
import HistoryPanel from '@/components/userPage/historyPanel/historyPanel.vue'
import ChangePasswordPanel from '@/components/userPage/changePasswordPanel.vue'
import PreferencesPanel from '@/components/userPage/preferencesPanel.vue'

const router = useRouter()
const activeSection = ref('profile')

const user = ref({
  username: 'Willu Zhong',
  email: 'willu.zhong@email.com',
  avatar: 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS_WuKsTdih33vTtPGYI_uHvjIV0Mu74-AiDjpOxC_Liw&s',
  bio: 'I GOT THE AURA',
  city: 'Seattle',
  country: 1,
})

const countries = [
  { id: 1, name: 'United States' },
  { id: 2, name: 'China' },
  { id: 3, name: 'United Kingdom' },
  { id: 4, name: 'Canada' },
]

function saveProfile(changes) {
  user.value = { ...user.value, ...changes }
  ElMessage.success('Preview updated')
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
      <div class="profile-layout">
        <UserProfileSidebar
          :user="user"
          :active-section="activeSection"
          @select="activeSection = $event"
        />

        <div class="panel-host">
          <Transition name="drawer-panel" mode="out-in">
            <KeepAlive>
              <ProfileInfoPanel
                v-if="activeSection === 'profile'"
                :user="user"
                :countries="countries"
                @save="saveProfile"
              />

              <ChangeAvatarPanel
                v-else-if="activeSection === 'avatar'"
                :user="user"
              />

              <HistoryPanel
                v-else-if="activeSection === 'history'"
              />

              <ChangePasswordPanel
                v-else-if="activeSection === 'password'"
              />

              <PreferencesPanel
                v-else
              />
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
  box-sizing: border-box;
  width: 100%;
  height: 620px;
  min-height: 620px;
  max-height: 620px;
}

.panel-host :deep(.section-panel) {
  padding: 22px 24px 20px;
  border: 1.5px solid #e4d8c5;
  border-radius: 22px;
  background: #fffdf9;
}

.panel-host :deep(.section-panel h2) {
  color: #2b2620;
  font-size: 20px;
}

.panel-host :deep(.section-panel p) {
  margin-top: 4px;
  color: #7a6a54;
  font-size: 13px;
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

  .panel-host :deep(.section-panel) {
    min-height: 300px;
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