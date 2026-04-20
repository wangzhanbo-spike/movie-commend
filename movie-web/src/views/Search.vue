<template>
  <div class="search-page">
    <div class="container">
      <div class="search-layout">
        <!-- 左侧类型筛选 -->
        <aside class="sidebar">
          <h3>电影类型</h3>
          <div class="genre-list">
            <div
              v-for="g in genres"
              :key="g.value"
              :class="['genre-item', { active: selectedGenre === g.value }]"
              @click="toggleGenre(g.value)"
            >
              {{ g.label }}
            </div>
          </div>
        </aside>

        <!-- 右侧结果 -->
        <main class="results">
          <div class="results-header">
            <h2>
              <template v-if="keyword">搜索"{{ keyword }}"</template>
              <template v-else-if="selectedGenre">{{ genreLabel }}</template>
              <template v-else>全部电影</template>
              <span class="total">共 {{ total }} 部</span>
            </h2>
          </div>
          <div class="movie-grid">
            <MovieCard v-for="m in movies" :key="m.id" :movie="m" />
          </div>
          <div v-if="movies.length === 0 && !loading" class="empty">没有找到相关电影</div>
          <!-- 分页 -->
          <div class="pagination" v-if="totalPages > 1">
            <button :disabled="pageNum <= 1" @click="changePage(pageNum - 1)">上一页</button>
            <span>{{ pageNum }} / {{ totalPages }}</span>
            <button :disabled="pageNum >= totalPages" @click="changePage(pageNum + 1)">下一页</button>
          </div>
        </main>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../utils/api'
import { getAllGenres, genreMap } from '../utils/genre'
import MovieCard from '../components/MovieCard.vue'

const route = useRoute()
const router = useRouter()

const genres = getAllGenres()
const selectedGenre = ref('')
const keyword = ref('')
const movies = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 12
const loading = ref(false)

const totalPages = computed(() => Math.ceil(total.value / pageSize))
const genreLabel = computed(() => genreMap[selectedGenre.value] || selectedGenre.value)

onMounted(() => {
  keyword.value = route.query.keyword || ''
  selectedGenre.value = route.query.genre || ''
  fetchMovies()
})

watch(() => route.query, (q) => {
  keyword.value = q.keyword || ''
  selectedGenre.value = q.genre || ''
  pageNum.value = 1
  fetchMovies()
})

function toggleGenre(g) {
  selectedGenre.value = selectedGenre.value === g ? '' : g
  pageNum.value = 1
  router.push({ path: '/search', query: { keyword: keyword.value, genre: selectedGenre.value } })
}

function changePage(n) {
  pageNum.value = n
  fetchMovies()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function fetchMovies() {
  loading.value = true
  try {
    const res = await api.get('/movie/list', {
      params: { keyword: keyword.value, genre: selectedGenre.value, pageNum: pageNum.value, pageSize }
    })
    movies.value = (res.data.records || []).filter(m => m.posterUrl)
    total.value = res.data.total || 0
  } catch (e) { /* 静默 */ }
  finally { loading.value = false }
}
</script>

<style scoped>
.search-page { padding: 32px 0 60px; }
.container { max-width: 1200px; margin: 0 auto; padding: 0 24px; }
.search-layout { display: flex; gap: 32px; }

.sidebar {
  flex-shrink: 0;
  width: 160px;
}
.sidebar h3 {
  font-size: 1rem;
  margin-bottom: 16px;
  color: var(--text);
}
.genre-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.genre-item {
  padding: 8px 14px;
  border-radius: var(--radius-xs);
  cursor: pointer;
  font-size: 0.85rem;
  transition: var(--transition);
  color: var(--text-light);
}
.genre-item:hover { background: var(--primary-bg); color: var(--primary); }
.genre-item.active {
  background: var(--primary);
  color: white;
  font-weight: 500;
}

.results { flex: 1; }
.results-header h2 { font-size: 1.2rem; margin-bottom: 20px; }
.total { font-size: 0.85rem; color: var(--text-light); font-weight: 400; margin-left: 8px; }

.movie-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 20px;
}
.movie-grid :deep(.movie-card) { width: 100%; }

.empty {
  text-align: center;
  padding: 60px 0;
  color: var(--text-light);
  font-size: 1rem;
}

.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  margin-top: 32px;
}
.pagination button {
  padding: 8px 20px;
  border-radius: var(--radius-xs);
  background: var(--primary-bg);
  color: var(--primary);
  font-weight: 500;
  transition: var(--transition);
}
.pagination button:hover:not(:disabled) { background: var(--primary-light); }
.pagination button:disabled { opacity: 0.4; cursor: not-allowed; }
.pagination span { font-size: 0.9rem; color: var(--text-light); }
</style>
