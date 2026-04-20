package com.example.movie.service;

import com.example.movie.entity.Movie;
import com.example.movie.entity.Rating;
import com.example.movie.entity.dto.RecommendResult;
import com.example.movie.mapper.MovieMapper;
import com.example.movie.mapper.RatingMapper;
import com.example.movie.mapper.SysConfigMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    @Autowired
    private RatingMapper ratingMapper;

    @Autowired
    private MovieMapper movieMapper;

    @Autowired
    private SysConfigMapper sysConfigMapper;

    // ==================== 内存缓存 ====================
    // 用户-电影评分矩阵: userId -> {movieId -> score}
    private Map<Long, Map<Long, Double>> userRatings = new ConcurrentHashMap<>();
    // 电影-用户评分矩阵（转置）: movieId -> {userId -> score}
    private Map<Long, Map<Long, Double>> movieRatings = new ConcurrentHashMap<>();
    // 电影信息缓存: movieId -> Movie
    private Map<Long, Movie> movieCache = new ConcurrentHashMap<>();
    // 物品相似度矩阵: movieA -> {movieB -> similarity}
    private Map<Long, Map<Long, Double>> similarityMatrix = new ConcurrentHashMap<>();

    /**
     * 应用启动时预热全部数据到内存
     */
    @PostConstruct
    public void init() {
        System.out.println("=== 推荐系统启动预热开始 ===");
        long start = System.currentTimeMillis();

        // 1. 加载所有评分记录
        loadRatings();
        // 2. 加载所有电影信息
        loadMovies();
        // 3. 计算物品相似度矩阵
        buildSimilarityMatrix();

        long cost = System.currentTimeMillis() - start;
        System.out.println("=== 推荐系统启动预热完成，耗时 " + cost + " ms ===");
        System.out.println("用户数: " + userRatings.size() + ", 电影数: " + movieRatings.size());
    }

    private void loadRatings() {
        List<Rating> all = ratingMapper.findAll();
        for (Rating r : all) {
            userRatings.computeIfAbsent(r.getUserId(), k -> new HashMap<>()).put(r.getMovieId(), r.getScore());
            movieRatings.computeIfAbsent(r.getMovieId(), k -> new HashMap<>()).put(r.getUserId(), r.getScore());
        }
    }

    /**
     * 用户新增/更新评分后实时同步到内存缓存
     * 这样下次请求推荐时就能基于最新评分计算
     */
    public void onNewRating(Long userId, Long movieId, Double score) {
        userRatings.computeIfAbsent(userId, k -> new HashMap<>()).put(movieId, score);
        movieRatings.computeIfAbsent(movieId, k -> new HashMap<>()).put(userId, score);
    }

    private void loadMovies() {
        int offset = 0, batch = 1000;
        while (true) {
            List<Movie> movies = movieMapper.findAll(offset, batch);
            if (movies.isEmpty()) break;
            for (Movie m : movies) {
                movieCache.put(m.getId(), m);
            }
            offset += batch;
        }
    }

    // ==================== 相似度计算 ====================

    private void buildSimilarityMatrix() {
        String method = "cosine";
        try {
            method = sysConfigMapper.findByKey("SIMILARITY_METHOD").getConfigValue();
        } catch (Exception ignored) {}

        List<Long> movieIds = new ArrayList<>(movieRatings.keySet());
        System.out.println("正在使用 [" + method + "] 方法计算 " + movieIds.size() + " 部电影的相似度矩阵...");

        // 只对有足够评分（>=5个用户评过）的电影计算相似度，减少噪声
        List<Long> validMovies = movieIds.stream()
                .filter(id -> movieRatings.get(id).size() >= 5)
                .collect(Collectors.toList());

        for (int i = 0; i < validMovies.size(); i++) {
            Long movieA = validMovies.get(i);
            Map<Long, Double> sims = new HashMap<>();
            Map<Long, Double> ratingsA = movieRatings.get(movieA);

            for (int j = 0; j < validMovies.size(); j++) {
                if (i == j) continue;
                Long movieB = validMovies.get(j);
                Map<Long, Double> ratingsB = movieRatings.get(movieB);

                double sim;
                if ("pearson".equalsIgnoreCase(method)) {
                    sim = pearsonSimilarity(ratingsA, ratingsB);
                } else {
                    sim = cosineSimilarity(ratingsA, ratingsB);
                }
                if (sim > 0.1) { // 只保留正相关且有意义的相似度
                    sims.put(movieB, sim);
                }
            }
            similarityMatrix.put(movieA, sims);
        }
        System.out.println("相似度矩阵构建完成，有效电影: " + validMovies.size());
    }

    /**
     * 余弦相似度
     */
    private double cosineSimilarity(Map<Long, Double> a, Map<Long, Double> b) {
        Set<Long> common = new HashSet<>(a.keySet());
        common.retainAll(b.keySet());
        if (common.size() < 3) return 0; // 共同评分用户太少则不可信

        double dotProduct = 0, normA = 0, normB = 0;
        for (Long userId : common) {
            double sa = a.get(userId), sb = b.get(userId);
            dotProduct += sa * sb;
            normA += sa * sa;
            normB += sb * sb;
        }
        if (normA == 0 || normB == 0) return 0;
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    /**
     * 皮尔逊相关系数
     */
    private double pearsonSimilarity(Map<Long, Double> a, Map<Long, Double> b) {
        Set<Long> common = new HashSet<>(a.keySet());
        common.retainAll(b.keySet());
        if (common.size() < 3) return 0;

        double avgA = common.stream().mapToDouble(a::get).average().orElse(0);
        double avgB = common.stream().mapToDouble(b::get).average().orElse(0);

        double num = 0, denA = 0, denB = 0;
        for (Long userId : common) {
            double da = a.get(userId) - avgA;
            double db = b.get(userId) - avgB;
            num += da * db;
            denA += da * da;
            denB += db * db;
        }
        if (denA == 0 || denB == 0) return 0;
        return num / (Math.sqrt(denA) * Math.sqrt(denB));
    }

    // ==================== 推荐核心逻辑 ====================

    /**
     * 为指定用户生成个性化推荐（Item-Based CF）
     */
    public List<RecommendResult> recommendForUser(Long userId) {
        int count = 12;
        try {
            count = Integer.parseInt(sysConfigMapper.findByKey("RECOMMEND_COUNT").getConfigValue());
        } catch (Exception ignored) {}

        Map<Long, Double> myRatings = userRatings.get(userId);

        // 冷启动：该用户评分太少，走基于类型的兜底推荐
        if (myRatings == null || myRatings.size() < 3) {
            return coldStartRecommend(userId, count);
        }

        // 找出用户评分 >= 3.5 的"喜欢"的电影
        List<Map.Entry<Long, Double>> likedMovies = myRatings.entrySet().stream()
                .filter(e -> e.getValue() >= 3.5)
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(20) // 取评分最高的前20部作为种子
                .collect(Collectors.toList());

        if (likedMovies.isEmpty()) {
            return coldStartRecommend(userId, count);
        }

        // 对每部候选电影，基于和种子电影的加权相似度计算预测分数
        Map<Long, Double> candidates = new HashMap<>();
        Map<Long, String> reasonMap = new HashMap<>(); // 推荐理由

        for (Map.Entry<Long, Double> liked : likedMovies) {
            Long likedId = liked.getKey();
            Double likedScore = liked.getValue();
            Map<Long, Double> sims = similarityMatrix.getOrDefault(likedId, Collections.emptyMap());

            // 取与这部喜欢电影最相似的前50部
            sims.entrySet().stream()
                    .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                    .limit(50)
                    .forEach(entry -> {
                        Long candidateId = entry.getKey();
                        if (myRatings.containsKey(candidateId)) return; // 已看过则跳过

                        double weightedScore = entry.getValue() * likedScore;
                        candidates.merge(candidateId, weightedScore, (a, b) -> a + b);

                        // 记录推荐理由：取相似度最高的那部种子电影
                        if (!reasonMap.containsKey(candidateId) || entry.getValue() > 0.5) {
                            Movie source = movieCache.get(likedId);
                            if (source != null) {
                                reasonMap.put(candidateId, "因为你喜欢《" + cleanTitle(source.getTitle()) + "》");
                            }
                        }
                    });
        }

        // 按加权得分排序取前 N 个
        return candidates.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(count)
                .map(e -> {
                    Movie movie = movieCache.get(e.getKey());
                    String reason = reasonMap.getOrDefault(e.getKey(), "根据你的观影品味推荐");
                    return new RecommendResult(movie, Math.round(e.getValue() * 100.0) / 100.0, reason);
                })
                .filter(r -> r.getMovie() != null)
                .collect(Collectors.toList());
    }

    /**
     * 相似电影推荐（公共接口：看了这部电影的人还喜欢）
     */
    public List<RecommendResult> similarMovies(Long movieId) {
        int count = 12;
        try {
            count = Integer.parseInt(sysConfigMapper.findByKey("RECOMMEND_COUNT").getConfigValue());
        } catch (Exception ignored) {}

        Map<Long, Double> sims = similarityMatrix.getOrDefault(movieId, Collections.emptyMap());
        Movie sourceMovie = movieCache.get(movieId);
        String sourceTitle = sourceMovie != null ? cleanTitle(sourceMovie.getTitle()) : "该电影";

        return sims.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(count)
                .map(e -> {
                    Movie movie = movieCache.get(e.getKey());
                    String reason = "与《" + sourceTitle + "》的观众重合度高达 " + Math.round(e.getValue() * 100) + "%";
                    return new RecommendResult(movie, e.getValue(), reason);
                })
                .filter(r -> r.getMovie() != null)
                .collect(Collectors.toList());
    }

    /**
     * 冷启动兜底：基于收藏/类型偏好 + 全站热门
     */
    private List<RecommendResult> coldStartRecommend(Long userId, int count) {
        // 获取热门高分电影作为推荐
        List<Movie> hotMovies = movieMapper.findTopRatedMovies(count);
        return hotMovies.stream()
                .map(movie -> new RecommendResult(movie, 0.0, "全站用户高分推荐"))
                .collect(Collectors.toList());
    }

    /**
     * 清理电影标题中的年份括号，让推荐理由更好看
     */
    private String cleanTitle(String title) {
        if (title == null) return "";
        return title.replaceAll("\\s*\\(\\d{4}\\)\\s*$", "").trim();
    }
}
