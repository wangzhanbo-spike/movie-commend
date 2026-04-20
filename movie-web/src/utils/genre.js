/** 电影类型英中对照表 */
export const genreMap = {
  'Action': '动作',
  'Adventure': '冒险',
  'Animation': '动画',
  'Children': '儿童',
  'Comedy': '喜剧',
  'Crime': '犯罪',
  'Documentary': '纪录片',
  'Drama': '剧情',
  'Fantasy': '奇幻',
  'Film-Noir': '黑色电影',
  'Horror': '恐怖',
  'IMAX': 'IMAX',
  'Musical': '音乐',
  'Mystery': '悬疑',
  'Romance': '爱情',
  'Sci-Fi': '科幻',
  'Thriller': '惊悚',
  'War': '战争',
  'Western': '西部',
  '(no genres listed)': '未分类',
}

/** 将 "Action|Comedy|Drama" 翻译为 "动作 / 喜剧 / 剧情" */
export function translateGenres(genres) {
  if (!genres) return '未分类'
  return genres.split('|').map(g => genreMap[g] || g).join(' / ')
}

/** 获取所有类型列表（用于筛选侧边栏） */
export function getAllGenres() {
  return Object.entries(genreMap)
    .filter(([key]) => key !== '(no genres listed)')
    .map(([en, zh]) => ({ value: en, label: zh }))
}
