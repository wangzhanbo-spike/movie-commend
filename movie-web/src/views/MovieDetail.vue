<template>
  <div class="detail-page" v-if="movie">
    <div class="container">
      <div class="detail-header">
        <img :src="movie.posterUrl" class="detail-poster" :alt="movie.title" />
        <div class="detail-info">
          <h1>{{ movie.title }}</h1>
          <div class="genre-tags">
            <span class="tag" v-for="g in genreList" :key="g">{{ g }}</span>
          </div>
          <div class="stats">
            <div class="stat-item">
              <span class="stat-label">均分</span>
              <span class="stat-value accent">⭐ {{ avgScore }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">评价人数</span>
              <span class="stat-value">{{ ratingCount }} 人</span>
            </div>
          </div>

          <!-- 用户打分 -->
          <div class="my-rating" v-if="userStore.isLoggedIn">
            <span class="rate-label">我的评分：</span>
            <div class="stars">
              <span v-for="i in 5" :key="i" class="star"
                    :class="{ active: i <= myScore }"
                    @click="rate(i)">★</span>
            </div>
            <span v-if="myScore" class="my-score-text">{{ myScore }} 分</span>
          </div>

          <!-- 收藏按钮 -->
          <button v-if="userStore.isLoggedIn" class="fav-btn" :class="{ faved: isFav }" @click="toggleFav">
            {{ isFav ? '♥ 已收藏' : '♡ 收藏' }}
          </button>
        </div>
      </div>

      <!-- 评论区 -->
      <section class="comment-section">
        <div class="section-title">💬 评论区</div>
        <div class="comment-input" v-if="userStore.isLoggedIn">
          <textarea v-model="commentText" placeholder="说说你对这部电影的看法..." rows="3"></textarea>
          <button class="btn-primary" @click="submitComment">发表评论</button>
        </div>
        <div class="comment-list">
          <div v-for="c in comments" :key="c.id" class="comment-item">
            <img :src="getAvatar(c.avatar)" class="comment-avatar" />
            <div class="comment-body">
              <div class="comment-header">
                <span class="comment-name">{{ c.nickname || '匿名用户' }}</span>
                <div class="stars small" v-if="c.score">
                  <span v-for="i in 5" :key="i" class="star" :class="{ active: i <= c.score }">★</span>
                </div>
              </div>
              <p class="comment-content">{{ c.content }}</p>
              <span class="comment-time">{{ formatTime(c.createdAt) }}</span>
            </div>
          </div>
          <div v-if="comments.length === 0" class="empty">暂无评论，来做第一个评价的人吧！</div>
        </div>
      </section>

      <!-- 相似电影推荐 -->
      <section class="similar-section" v-if="similar.length">
        <div class="section-title">🎬 看了这部的人还喜欢</div>
        <div class="scroll-row">
          <MovieCard v-for="item in similar" :key="item.movie.id" :movie="item.movie" />
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import api from '../utils/api'
import { translateGenres } from '../utils/genre'
import { useUserStore } from '../stores/user'
import MovieCard from '../components/MovieCard.vue'

const route = useRoute()
const userStore = useUserStore()

const movie = ref(null)
const avgScore = ref('0.0')
const ratingCount = ref(0)
const myScore = ref(0)
const isFav = ref(false)
const comments = ref([])
const commentText = ref('')
const similar = ref([])

const genreList = computed(() => {
  const translated = translateGenres(movie.value?.genres)
  return translated.split(' / ')
})

onMounted(() => loadAll())
watch(() => route.params.id, () => loadAll())

async function loadAll() {
  const id = route.params.id
  // 切换电影时重置状态
  myScore.value = 0
  isFav.value = false
  commentText.value = ''
  // 加载详情
  const detailRes = await api.get(`/movie/detail/${id}`)
  const data = detailRes.data
  movie.value = data.movie || data
  avgScore.value = data.avgScore != null ? Number(data.avgScore).toFixed(1) : '暂无'
  ratingCount.value = data.ratingCount || 0

  // 加载评论
  const commentRes = await api.get(`/comments/movie/${id}`)
  comments.value = commentRes.data || []

  // 加载相似电影
  try {
    const simRes = await api.get(`/recommend/similar/${id}`)
    similar.value = (simRes.data || []).filter(r => r.movie?.posterUrl)
  } catch (e) { /* 静默 */ }

  // 登录后加载本人的评分和收藏状态
  if (userStore.isLoggedIn) {
    try {
      const favRes = await api.get(`/favorite/check/${id}`)
      isFav.value = favRes.data === true
    } catch (e) { /* 静默 */ }
    try {
      const ratingRes = await api.get(`/ratings/movie/${id}/me`)
      if (ratingRes.data) myScore.value = ratingRes.data.score
    } catch (e) { /* 静默 */ }
  }
}

async function rate(score) {
  try {
    await api.post('/ratings', { movieId: Number(route.params.id), score })
    myScore.value = score
    // 刷新均分
    const res = await api.get(`/movie/detail/${route.params.id}`)
    avgScore.value = res.data.avgScore != null ? Number(res.data.avgScore).toFixed(1) : avgScore.value
    ratingCount.value = res.data.ratingCount || ratingCount.value
  } catch (e) { alert(e.message) }
}

async function toggleFav() {
  try {
    await api.post(`/favorite/${route.params.id}`)
    isFav.value = !isFav.value
  } catch (e) { alert(e.message) }
}

async function submitComment() {
  if (!commentText.value.trim()) return
  try {
    await api.post('/comments', { movieId: Number(route.params.id), content: commentText.value })
    commentText.value = ''
    const res = await api.get(`/comments/movie/${route.params.id}`)
    comments.value = res.data || []
  } catch (e) { alert(e.message) }
}

function getAvatar(a) {
  if (!a) return ''
  return a.startsWith('http') ? a : 'http://localhost:8080' + a
}

function formatTime(t) {
  if (!t) return ''
  return new Date(t).toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.detail-page { padding: 32px 0 60px; }
.container { max-width: 1000px; margin: 0 auto; padding: 0 24px; }

.detail-header {
  display: flex;
  gap: 36px;
  margin-bottom: 48px;
}
.detail-poster {
  width: 260px;
  border-radius: var(--radius);
  box-shadow: var(--shadow-lg);
  object-fit: cover;
}
.detail-info { flex: 1; }
.detail-info h1 { font-size: 1.8rem; margin-bottom: 12px; }
.genre-tags { display: flex; gap: 8px; flex-wrap: wrap; margin-bottom: 20px; }
.stats { display: flex; gap: 32px; margin-bottom: 24px; }
.stat-item { display: flex; flex-direction: column; gap: 4px; }
.stat-label { font-size: 0.8rem; color: var(--text-light); }
.stat-value { font-size: 1.2rem; font-weight: 600; }
.stat-value.accent { color: var(--accent); }

.my-rating { display: flex; align-items: center; gap: 8px; margin-bottom: 16px; }
.rate-label { font-size: 0.9rem; color: var(--text-light); }
.my-score-text { font-size: 0.85rem; color: var(--accent); font-weight: 600; }

.fav-btn {
  padding: 10px 28px;
  border-radius: 99px;
  background: var(--primary-bg);
  color: var(--primary);
  font-weight: 500;
  transition: var(--transition);
}
.fav-btn:hover { background: var(--primary-light); }
.fav-btn.faved { background: #fef2f2; color: #ef4444; }

.comment-section { margin-bottom: 48px; }
.comment-input {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  align-items: flex-end;
}
.comment-input textarea {
  flex: 1;
  padding: 12px;
  border: 1px solid var(--border);
  border-radius: var(--radius-xs);
  resize: none;
  font-family: inherit;
  font-size: 0.9rem;
  outline: none;
  transition: var(--transition);
}
.comment-input textarea:focus { border-color: var(--primary); }

.comment-list { display: flex; flex-direction: column; gap: 16px; }
.comment-item {
  display: flex;
  gap: 12px;
  padding: 16px;
  background: var(--card-bg);
  border-radius: var(--radius-sm);
  box-shadow: var(--shadow);
}
.comment-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}
.comment-body { flex: 1; }
.comment-header { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; }
.comment-name { font-weight: 600; font-size: 0.9rem; }
.stars.small .star { font-size: 14px; }
.comment-content { font-size: 0.9rem; line-height: 1.6; margin-bottom: 6px; }
.comment-time { font-size: 0.75rem; color: var(--text-light); }
.empty { text-align: center; padding: 40px; color: var(--text-light); }

.similar-section { margin-bottom: 40px; }
</style>
