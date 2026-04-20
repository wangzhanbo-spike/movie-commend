<template>
  <div class="home">
    <!-- 轮播区 -->
    <div class="carousel" v-if="carousel.length">
      <div class="carousel-inner" :style="{ transform: `translateX(-${currentSlide * 100}%)` }">
        <div v-for="movie in carousel" :key="movie.id" class="carousel-slide"
             @click="$router.push(`/movie/${movie.id}`)">
          <!-- 模糊背景 -->
          <div class="carousel-blur" :style="{ backgroundImage: `url(${movie.posterUrl})` }"></div>
          <!-- 左侧海报 -->
          <div class="carousel-content">
            <img :src="movie.posterUrl" :alt="movie.title" class="carousel-poster" />
            <div class="carousel-info">
              <h2>{{ movie.title }}</h2>
              <p class="carousel-genre">{{ translateGenres(movie.genres) }}</p>
              <button class="btn-primary carousel-detail-btn">查看详情</button>
            </div>
          </div>
        </div>
      </div>
      <button class="carousel-btn prev" @click="prevSlide">‹</button>
      <button class="carousel-btn next" @click="nextSlide">›</button>
      <div class="dots">
        <span v-for="(_, i) in carousel" :key="i" :class="{ active: i === currentSlide }"
              @click="currentSlide = i"></span>
      </div>
    </div>

    <div class="container">
      <!-- 个性化推荐 -->
      <section v-if="userStore.isLoggedIn && recommend.length" class="section">
        <div class="section-title">🎯 为你推荐</div>
        <div class="scroll-row">
          <MovieCard v-for="item in recommend" :key="item.movie.id" :movie="item.movie" />
        </div>
      </section>

      <!-- 热门电影 -->
      <section class="section" v-if="hotMovies.length">
        <div class="section-title">🔥 热门电影</div>
        <div class="scroll-row">
          <MovieCard v-for="m in hotMovies" :key="m.id" :movie="m" />
        </div>
      </section>

      <!-- 高分佳片 -->
      <section class="section" v-if="topMovies.length">
        <div class="section-title">⭐ 高分佳片</div>
        <div class="scroll-row">
          <MovieCard v-for="m in topMovies" :key="m.id" :movie="m" />
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import api from '../utils/api'
import { translateGenres } from '../utils/genre'
import { useUserStore } from '../stores/user'
import MovieCard from '../components/MovieCard.vue'

const userStore = useUserStore()
const carousel = ref([])
const hotMovies = ref([])
const topMovies = ref([])
const recommend = ref([])
const currentSlide = ref(0)

onMounted(async () => {
  const [hotRes, topRes] = await Promise.all([
    api.get('/movie/hot', { params: { limit: 12 } }),
    api.get('/movie/top', { params: { limit: 12 } }),
  ])
  hotMovies.value = (hotRes.data || []).filter(m => m.posterUrl)
  topMovies.value = (topRes.data || []).filter(m => m.posterUrl)
  // 轮播取热门前5张
  carousel.value = hotMovies.value.slice(0, 5)

  if (userStore.isLoggedIn) loadRecommend()
})

watch(() => userStore.isLoggedIn, (v) => { if (v) loadRecommend() })

async function loadRecommend() {
  try {
    const res = await api.get('/recommend/personal')
    recommend.value = (res.data || []).filter(r => r.movie?.posterUrl)
  } catch (e) { /* 静默处理 */ }
}

// 轮播自动播放
let autoTimer = null
onMounted(() => {
  autoTimer = setInterval(() => {
    if (carousel.value.length) {
      currentSlide.value = (currentSlide.value + 1) % carousel.value.length
    }
  }, 4000)
})

function prevSlide() {
  currentSlide.value = (currentSlide.value - 1 + carousel.value.length) % carousel.value.length
}
function nextSlide() {
  currentSlide.value = (currentSlide.value + 1) % carousel.value.length
}
</script>

<style scoped>
.home { padding-bottom: 60px; }
.container { max-width: 1200px; margin: 0 auto; padding: 0 24px; }

/* 轮播 */
.carousel {
  position: relative;
  overflow: hidden;
  height: 380px;
  margin-bottom: 40px;
  border-radius: 0 0 var(--radius) var(--radius);
}
.carousel-inner {
  display: flex;
  height: 100%;
  transition: transform 0.5s ease;
}
.carousel-slide {
  min-width: 100%;
  position: relative;
  cursor: pointer;
  overflow: hidden;
}
.carousel-blur {
  position: absolute;
  inset: -20px;
  background-size: cover;
  background-position: center;
  filter: blur(25px) brightness(0.4);
  transform: scale(1.1);
}
.carousel-content {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 40px;
  height: 100%;
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 60px;
}
.carousel-poster {
  height: 300px;
  border-radius: var(--radius-sm);
  box-shadow: 0 8px 32px rgba(0,0,0,0.4);
  object-fit: cover;
  flex-shrink: 0;
}
.carousel-info {
  color: white;
}
.carousel-info h2 {
  font-size: 2rem;
  margin-bottom: 12px;
  text-shadow: 0 2px 8px rgba(0,0,0,0.3);
}
.carousel-genre {
  font-size: 1rem;
  opacity: 0.8;
  margin-bottom: 24px;
}
.carousel-detail-btn {
  padding: 10px 28px;
  font-size: 0.9rem;
}

.carousel-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(255,255,255,0.15);
  color: white;
  font-size: 2.5rem;
  padding: 4px 16px;
  border-radius: var(--radius-sm);
  backdrop-filter: blur(4px);
  transition: var(--transition);
  z-index: 2;
}
.carousel-btn:hover { background: rgba(255,255,255,0.35); }
.prev { left: 20px; }
.next { right: 20px; }

.dots {
  position: absolute;
  bottom: 16px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
  z-index: 2;
}
.dots span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(255,255,255,0.4);
  cursor: pointer;
  transition: var(--transition);
}
.dots span.active { background: white; width: 24px; border-radius: 4px; }

.section { margin-top: 40px; }
</style>
