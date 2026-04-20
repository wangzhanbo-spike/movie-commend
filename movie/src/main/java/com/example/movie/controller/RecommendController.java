package com.example.movie.controller;

import com.example.movie.common.Result;
import com.example.movie.entity.dto.RecommendResult;
import com.example.movie.service.RecommendationService;
import com.example.movie.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    @Autowired
    private RecommendationService recommendationService;

    /**
     * 个性化推荐（需要登录）
     * 根据当前用户历史评分，基于物品协同过滤算法生成推荐列表
     */
    @GetMapping("/personal")
    public Result<List<RecommendResult>> personal(@RequestHeader("Authorization") String authorization) {
        Long userId = getCurrentUserId(authorization);
        return Result.success(recommendationService.recommendForUser(userId));
    }

    /**
     * 相似电影推荐（公开接口）
     * "看了这部电影的人还喜欢..."
     */
    @GetMapping("/similar/{movieId}")
    public Result<List<RecommendResult>> similar(@PathVariable Long movieId) {
        return Result.success(recommendationService.similarMovies(movieId));
    }

    private Long getCurrentUserId(String authorization) {
        String token = authorization.substring(7);
        Claims claims = JwtUtils.parseToken(token);
        if (claims == null || claims.get("id") == null) {
            throw new RuntimeException("登录状态已失效");
        }
        return Long.valueOf(claims.get("id").toString());
    }
}
