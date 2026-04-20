<template>
  <div class="profile-page">
    <div class="container">
      <!-- 用户信息头 -->
      <div class="profile-header">
        <img :src="avatarUrl" class="profile-avatar" />
        <div>
          <h2>{{ userStore.user?.nickname }}</h2>
          <p class="email">{{ userStore.user?.email }}</p>
        </div>
      </div>

      <!-- Tab 切换 -->
      <div class="tabs">
        <button v-for="t in tabs" :key="t.key" :class="['tab', { active: activeTab === t.key }]"
                @click="switchTab(t.key)">{{ t.label }}</button>
      </div>

      <!-- 我的收藏 -->
      <div v-if="activeTab === 'fav'" class="tab-content">
        <div class="movie-grid" v-if="favorites.length">
          <MovieCard v-for="m in favorites" :key="m.id" :movie="m" />
        </div>
        <div v-else class="empty">还没有收藏任何电影</div>
      </div>

      <!-- 我的评分 -->
      <div v-if="activeTab === 'rating'" class="tab-content">
        <div class="rating-list" v-if="myRatings.length">
          <div v-for="r in myRatings" :key="r.id" class="rating-item"
               @click="$router.push(`/movie/${r.movieId}`)">
            <span class="movie-name">{{ r.movieTitle || ('电影 #' + r.movieId) }}</span>
            <div class="stars small">
              <span v-for="i in 5" :key="i" class="star" :class="{ active: i <= r.score }">★</span>
            </div>
          </div>
        </div>
        <div v-else class="empty">还没有评分过任何电影</div>
      </div>

      <!-- 我的评论 -->
      <div v-if="activeTab === 'comment'" class="tab-content">
        <div class="comment-list" v-if="myComments.length">
          <div v-for="c in myComments" :key="c.id" class="comment-item">
            <p>{{ c.content }}</p>
            <span class="comment-time">{{ formatTime(c.createdAt) }}</span>
          </div>
        </div>
        <div v-else class="empty">还没有发表过任何评论</div>
      </div>

      <!-- 个人设置 -->
      <div v-if="activeTab === 'settings'" class="tab-content">
        <div class="settings-form">
          <div class="form-group">
            <label>头像</label>
            <div class="avatar-upload">
              <img :src="avatarPreview || avatarUrl || '/default-avatar.png'" class="avatar-preview" />
              <label class="upload-label">
                <input type="file" accept="image/*" @change="onAvatarChange" hidden />
                选择图片
              </label>
              <button v-if="avatarFile" class="btn-primary btn-sm" @click="uploadAvatar">上传头像</button>
            </div>
          </div>
          <div class="form-group">
            <label>昵称</label>
            <input v-model="settingsForm.nickname" placeholder="请输入昵称" />
          </div>
          <button class="btn-primary" @click="saveSettings">保存昵称</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import api from '../utils/api'
import { useUserStore } from '../stores/user'
import MovieCard from '../components/MovieCard.vue'

const userStore = useUserStore()
const tabs = [
  { key: 'fav', label: '我的收藏' },
  { key: 'rating', label: '我的评分' },
  { key: 'comment', label: '我的评论' },
  { key: 'settings', label: '个人设置' },
]
const activeTab = ref('fav')
const favorites = ref([])
const myRatings = ref([])
const myComments = ref([])
const settingsForm = reactive({ nickname: '' })
const avatarFile = ref(null)
const avatarPreview = ref('')

const avatarUrl = computed(() => {
  const avatar = userStore.user?.avatar
  if (!avatar) return ''
  return avatar.startsWith('http') ? avatar : 'http://localhost:8080' + avatar
})

onMounted(() => {
  settingsForm.nickname = userStore.user?.nickname || ''
  loadFavorites()
})

function switchTab(key) {
  activeTab.value = key
  if (key === 'fav') loadFavorites()
  else if (key === 'rating') loadRatings()
  else if (key === 'comment') loadComments()
}

async function loadFavorites() {
  try {
    const res = await api.get('/favorite/my')
    favorites.value = (res.data || []).filter(m => m.posterUrl)
  } catch (e) { /* 静默 */ }
}

async function loadRatings() {
  try {
    const res = await api.get('/ratings/my')
    myRatings.value = res.data || []
  } catch (e) { /* 静默 */ }
}

async function loadComments() {
  try {
    const res = await api.get('/comments/my')
    myComments.value = res.data || []
  } catch (e) { /* 静默 */ }
}

function onAvatarChange(e) {
  const file = e.target.files?.[0]
  if (!file) return
  if (file.size > 2 * 1024 * 1024) {
    alert('头像文件不能超过 2MB')
    return
  }
  avatarFile.value = file
  // 本地预览
  const reader = new FileReader()
  reader.onload = (ev) => { avatarPreview.value = ev.target.result }
  reader.readAsDataURL(file)
}

async function uploadAvatar() {
  if (!avatarFile.value) return
  try {
    const formData = new FormData()
    formData.append('file', avatarFile.value)
    const res = await api.post('/user/avatar', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    // 更新本地用户信息
    const updatedUser = { ...userStore.user, avatar: res.data.avatar }
    userStore.setLogin(userStore.token, updatedUser)
    avatarFile.value = null
    avatarPreview.value = ''
    alert('头像上传成功！')
  } catch (e) { alert(e.message) }
}

async function saveSettings() {
  try {
    const res = await api.put('/user/profile', { nickname: settingsForm.nickname })
    const updatedUser = { ...userStore.user, nickname: res.data.nickname }
    userStore.setLogin(userStore.token, updatedUser)
    alert('昵称修改成功！')
  } catch (e) { alert(e.message) }
}

function formatTime(t) {
  if (!t) return ''
  return new Date(t).toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.profile-page { padding: 32px 0 60px; }
.container { max-width: 900px; margin: 0 auto; padding: 0 24px; }

.profile-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 32px;
}
.profile-avatar {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: var(--shadow-md);
}
.profile-header h2 { font-size: 1.4rem; }
.email { font-size: 0.85rem; color: var(--text-light); }

.tabs {
  display: flex;
  gap: 4px;
  border-bottom: 1px solid var(--border);
  margin-bottom: 24px;
}
.tab {
  padding: 10px 20px;
  background: none;
  color: var(--text-light);
  font-weight: 500;
  border-bottom: 2px solid transparent;
  transition: var(--transition);
}
.tab.active {
  color: var(--primary);
  border-bottom-color: var(--primary);
}

.movie-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 20px;
}
.movie-grid :deep(.movie-card) { width: 100%; }

.rating-list { display: flex; flex-direction: column; gap: 8px; }
.rating-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: var(--card-bg);
  border-radius: var(--radius-xs);
  box-shadow: var(--shadow);
  cursor: pointer;
  transition: var(--transition);
}
.rating-item:hover { box-shadow: var(--shadow-md); }
.stars.small .star { font-size: 14px; }

.comment-list { display: flex; flex-direction: column; gap: 12px; }
.comment-item {
  padding: 16px;
  background: var(--card-bg);
  border-radius: var(--radius-xs);
  box-shadow: var(--shadow);
}
.comment-item p { margin-bottom: 6px; }
.comment-time { font-size: 0.75rem; color: var(--text-light); }

.settings-form { max-width: 400px; }
.settings-form .form-group { margin-bottom: 16px; }
.settings-form label {
  display: block;
  margin-bottom: 6px;
  font-size: 0.9rem;
  color: var(--text-light);
}
.settings-form input {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid var(--border);
  border-radius: var(--radius-xs);
  outline: none;
}

.avatar-upload {
  display: flex;
  align-items: center;
  gap: 16px;
}
.avatar-preview {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid var(--border);
  background: var(--bg);
}
.upload-label {
  padding: 8px 16px;
  background: var(--primary-bg);
  color: var(--primary);
  border-radius: var(--radius-xs);
  font-size: 0.85rem;
  font-weight: 500;
  cursor: pointer;
  transition: var(--transition);
}
.upload-label:hover { background: var(--primary-light); }
.btn-sm { padding: 8px 16px; font-size: 0.85rem; }

.empty { text-align: center; padding: 60px 0; color: var(--text-light); }
</style>
