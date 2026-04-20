<template>
  <div class="movie-card" @click="$router.push(`/movie/${movie.id}`)">
    <div class="poster-wrap">
      <img :src="movie.posterUrl" :alt="movie.title" class="poster" loading="lazy" />
      <div class="hover-overlay">
        <span>查看详情</span>
      </div>
    </div>
    <div class="card-info">
      <h3 class="title" :title="movie.title">{{ movie.title }}</h3>
      <div class="meta">
        <span class="genre">{{ translatedGenres }}</span>
      </div>
      <div v-if="movie.avgScore" class="score">
        <span class="star-icon">⭐</span>
        <span>{{ Number(movie.avgScore).toFixed(1) }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { translateGenres } from '../utils/genre'

const props = defineProps({ movie: Object })

const translatedGenres = computed(() => translateGenres(props.movie?.genres))
</script>

<style scoped>
.movie-card {
  flex-shrink: 0;
  width: 180px;
  cursor: pointer;
  border-radius: var(--radius-sm);
  overflow: hidden;
  background: var(--card-bg);
  box-shadow: var(--shadow);
  transition: var(--transition);
}
.movie-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-lg);
}
.poster-wrap {
  position: relative;
  aspect-ratio: 2/3;
  overflow: hidden;
}
.poster {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}
.movie-card:hover .poster {
  transform: scale(1.05);
}
.hover-overlay {
  position: absolute;
  inset: 0;
  background: rgba(99, 102, 241, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.25s;
}
.hover-overlay span {
  color: white;
  font-weight: 600;
  font-size: 0.9rem;
}
.movie-card:hover .hover-overlay {
  opacity: 1;
}
.card-info {
  padding: 10px 12px 14px;
}
.title {
  font-size: 0.85rem;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 4px;
}
.meta {
  margin-bottom: 4px;
}
.genre {
  font-size: 0.72rem;
  color: var(--text-light);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  display: block;
}
.score {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 0.82rem;
  font-weight: 600;
  color: var(--accent);
}
.star-icon {
  font-size: 0.75rem;
}
</style>
