<template>
  <nav class="navbar">
    <div class="nav-left">
      <router-link to="/" class="logo">🎬 电影推荐</router-link>
    </div>
    <div class="nav-center">
      <div class="search-box">
        <input
          v-model="keyword"
          type="text"
          placeholder="搜索电影名称..."
          @keyup.enter="doSearch"
        />
        <button class="search-btn" @click="doSearch">🔍</button>
      </div>
    </div>
    <div class="nav-right">
      <template v-if="userStore.isLoggedIn">
        <router-link to="/profile" class="avatar-link">
          <img :src="avatarUrl" class="avatar" alt="头像" />
          <span class="nickname">{{ userStore.user?.nickname }}</span>
        </router-link>
        <button class="btn-logout" @click="handleLogout">退出</button>
      </template>
      <template v-else>
        <button class="btn-primary" @click="$emit('showLogin')">登录</button>
      </template>
    </div>
  </nav>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const emit = defineEmits(['showLogin'])
const router = useRouter()
const userStore = useUserStore()
const keyword = ref('')

const avatarUrl = computed(() => {
  const avatar = userStore.user?.avatar
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return 'http://localhost:8080' + avatar
})

function doSearch() {
  if (keyword.value.trim()) {
    router.push({ path: '/search', query: { keyword: keyword.value.trim() } })
  }
}

function handleLogout() {
  userStore.logout()
  router.push('/')
}
</script>

<style scoped>
.navbar {
  position: sticky;
  top: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  height: 64px;
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--border);
}
.logo {
  font-size: 1.2rem;
  font-weight: 700;
  color: var(--primary);
  text-decoration: none;
}
.search-box {
  display: flex;
  align-items: center;
  background: var(--bg);
  border: 1px solid var(--border);
  border-radius: 99px;
  padding: 0 4px 0 16px;
  width: 360px;
  transition: var(--transition);
}
.search-box:focus-within {
  border-color: var(--primary);
  box-shadow: 0 0 0 3px var(--primary-bg);
}
.search-box input {
  border: none;
  background: none;
  outline: none;
  flex: 1;
  padding: 8px 0;
  font-size: 0.9rem;
}
.search-btn {
  background: none;
  font-size: 1rem;
  padding: 6px 10px;
}
.nav-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.avatar-link {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  color: var(--text);
}
.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}
.nickname {
  font-size: 0.9rem;
  font-weight: 500;
}
.btn-logout {
  background: none;
  color: var(--text-light);
  font-size: 0.85rem;
  padding: 6px 12px;
  border-radius: var(--radius-xs);
  transition: var(--transition);
}
.btn-logout:hover {
  background: #fef2f2;
  color: #ef4444;
}
</style>
