package com.example.movie.service;

import com.example.movie.entity.Rating;
import com.example.movie.mapper.RatingMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 推荐算法离线评估服务
 * 使用留出法(Hold-Out)：将数据集按 80/20 比例分为训练集和测试集
 * 计算 MAE、RMSE、Precision@K、Recall@K 四大指标
 */
@Service
public class AlgorithmEvaluationService {

    @Autowired
    private RatingMapper ratingMapper;

    public Map<String, Object> evaluate() {
        List<Rating> all = ratingMapper.findAll();

        // 按用户分组
        Map<Long, List<Rating>> byUser = all.stream().collect(Collectors.groupingBy(Rating::getUserId));

        // 只取评分 >= 10 条的活跃用户进行评估（否则训练集太小不具代表性）
        List<Long> activeUsers = byUser.entrySet().stream()
                .filter(e -> e.getValue().size() >= 10)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // 分别用两种相似度方法跑评估
        Map<String, Object> cosineResult = runEvaluation(byUser, activeUsers, "cosine");
        Map<String, Object> pearsonResult = runEvaluation(byUser, activeUsers, "pearson");

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("评估用户数", activeUsers.size());
        result.put("总评分记录数", all.size());
        result.put("cosine", cosineResult);
        result.put("pearson", pearsonResult);
        return result;
    }

    private Map<String, Object> runEvaluation(Map<Long, List<Rating>> byUser,
                                               List<Long> activeUsers, String method) {
        // 1. 划分训练集和测试集
        Map<Long, Map<Long, Double>> trainSet = new HashMap<>();
        Map<Long, Map<Long, Double>> testSet = new HashMap<>();

        Random random = new Random(42); // 固定种子保证可复现
        for (Long userId : activeUsers) {
            List<Rating> ratings = byUser.get(userId);
            Collections.shuffle(ratings, random);
            int split = (int) (ratings.size() * 0.8);
            Map<Long, Double> train = new HashMap<>(), test = new HashMap<>();
            for (int i = 0; i < ratings.size(); i++) {
                Rating r = ratings.get(i);
                if (i < split) train.put(r.getMovieId(), r.getScore());
                else test.put(r.getMovieId(), r.getScore());
            }
            trainSet.put(userId, train);
            testSet.put(userId, test);
        }

        // 2. 基于训练集构建物品-用户评分矩阵
        Map<Long, Map<Long, Double>> movieUsers = new HashMap<>();
        for (var entry : trainSet.entrySet()) {
            Long uid = entry.getKey();
            for (var r : entry.getValue().entrySet()) {
                movieUsers.computeIfAbsent(r.getKey(), k -> new HashMap<>()).put(uid, r.getValue());
            }
        }

        // 3. 计算物品相似度矩阵（仅限有效电影）
        List<Long> validMovies = movieUsers.entrySet().stream()
                .filter(e -> e.getValue().size() >= 3)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        Map<Long, Map<Long, Double>> simMatrix = new HashMap<>();
        for (int i = 0; i < validMovies.size(); i++) {
            Long mA = validMovies.get(i);
            Map<Long, Double> sims = new HashMap<>();
            for (int j = 0; j < validMovies.size(); j++) {
                if (i == j) continue;
                Long mB = validMovies.get(j);
                double sim = "pearson".equals(method)
                        ? pearson(movieUsers.get(mA), movieUsers.get(mB))
                        : cosine(movieUsers.get(mA), movieUsers.get(mB));
                if (sim > 0.1) sims.put(mB, sim);
            }
            simMatrix.put(mA, sims);
        }

        // 4. 对每个测试用户做预测并计算指标
        double maeSum = 0, rmseSum = 0;
        int predCount = 0;
        int totalPrecisionHit = 0, totalPrecisionDen = 0;
        int totalRecallHit = 0, totalRecallDen = 0;
        int K = 12;

        for (Long userId : activeUsers) {
            Map<Long, Double> train = trainSet.get(userId);
            Map<Long, Double> test = testSet.get(userId);

            // 预测评分
            Map<Long, Double> predictions = new HashMap<>();
            for (Long testMovieId : test.keySet()) {
                double numSum = 0, denSum = 0;
                for (var trainEntry : train.entrySet()) {
                    Long trainMovieId = trainEntry.getKey();
                    Double trainScore = trainEntry.getValue();
                    Map<Long, Double> sims = simMatrix.getOrDefault(trainMovieId, Collections.emptyMap());
                    Double sim = sims.get(testMovieId);
                    if (sim != null && sim > 0) {
                        numSum += sim * trainScore;
                        denSum += Math.abs(sim);
                    }
                }
                if (denSum > 0) {
                    predictions.put(testMovieId, numSum / denSum);
                }
            }

            // MAE 和 RMSE
            for (var p : predictions.entrySet()) {
                double actual = test.get(p.getKey());
                double predicted = p.getValue();
                double diff = Math.abs(actual - predicted);
                maeSum += diff;
                rmseSum += diff * diff;
                predCount++;
            }

            // Precision@K / Recall@K（定义"喜欢"为评分 >= 3.5）
            Set<Long> relevantItems = test.entrySet().stream()
                    .filter(e -> e.getValue() >= 3.5)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toSet());

            List<Long> topK = predictions.entrySet().stream()
                    .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                    .limit(K)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            int hits = (int) topK.stream().filter(relevantItems::contains).count();
            totalPrecisionHit += hits;
            totalPrecisionDen += topK.size();
            totalRecallHit += hits;
            totalRecallDen += relevantItems.size();
        }

        double mae = predCount > 0 ? maeSum / predCount : 0;
        double rmse = predCount > 0 ? Math.sqrt(rmseSum / predCount) : 0;
        double precision = totalPrecisionDen > 0 ? (double) totalPrecisionHit / totalPrecisionDen : 0;
        double recall = totalRecallDen > 0 ? (double) totalRecallHit / totalRecallDen : 0;
        double f1 = (precision + recall) > 0 ? 2 * precision * recall / (precision + recall) : 0;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("MAE", Math.round(mae * 10000.0) / 10000.0);
        result.put("RMSE", Math.round(rmse * 10000.0) / 10000.0);
        result.put("Precision@" + K, Math.round(precision * 10000.0) / 100.0 + "%");
        result.put("Recall@" + K, Math.round(recall * 10000.0) / 100.0 + "%");
        result.put("F1-Score", Math.round(f1 * 10000.0) / 100.0 + "%");
        result.put("有效预测次数", predCount);
        return result;
    }

    private double cosine(Map<Long, Double> a, Map<Long, Double> b) {
        Set<Long> common = new HashSet<>(a.keySet());
        common.retainAll(b.keySet());
        if (common.size() < 3) return 0;
        double dot = 0, nA = 0, nB = 0;
        for (Long u : common) {
            double sa = a.get(u), sb = b.get(u);
            dot += sa * sb;
            nA += sa * sa;
            nB += sb * sb;
        }
        return (nA == 0 || nB == 0) ? 0 : dot / (Math.sqrt(nA) * Math.sqrt(nB));
    }

    private double pearson(Map<Long, Double> a, Map<Long, Double> b) {
        Set<Long> common = new HashSet<>(a.keySet());
        common.retainAll(b.keySet());
        if (common.size() < 3) return 0;
        double avgA = common.stream().mapToDouble(a::get).average().orElse(0);
        double avgB = common.stream().mapToDouble(b::get).average().orElse(0);
        double num = 0, dA = 0, dB = 0;
        for (Long u : common) {
            double da = a.get(u) - avgA, db = b.get(u) - avgB;
            num += da * db;
            dA += da * da;
            dB += db * db;
        }
        return (dA == 0 || dB == 0) ? 0 : num / (Math.sqrt(dA) * Math.sqrt(dB));
    }
}
