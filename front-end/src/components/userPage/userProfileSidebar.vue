<script setup>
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

const emit = defineEmits(['select'])

const sectionIndex = {
  profile: 0,
  avatar: 1,
  history: 2,
  password: 3,
  preferences: 4,
}

</script>

<template>
  <aside class="sidebar">
    <section class="identity-card">
      <img
        v-if="user?.avatar"
        class="avatar"
        :src="user.avatar"
        alt="Your avatar"
      >
      <div v-else class="avatar avatar-placeholder">
        <el-icon><User /></el-icon>
      </div>

      <h1>{{ user?.username || 'Your profile' }}</h1>
      <p class="email">{{ user?.email || '' }}</p>

      <div class="badge">
        <el-icon><Star /></el-icon>
        <span>Explorer</span>
      </div>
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
        :class="{ active: activeSection === 'avatar' }"
        :aria-current="activeSection === 'avatar' ? 'page' : undefined"
        type="button"
        @click="emit('select', 'avatar')"
      >
        <el-icon><Picture /></el-icon>
        <span>Change Avatar</span>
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
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 84px;
  height: 22px;
  gap: 5px;
  margin-top: 15px;
  border: 1px solid #E0D5C3;
  border-radius: 22px;
  background: #f5efe4;
  color: #B8922A;
  font-size: 11px;
  font-weight: 700;
  flex-shrink: 0;
}

.badge .el-icon {
  color: #000000;
  font-size: 13px;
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
</style>