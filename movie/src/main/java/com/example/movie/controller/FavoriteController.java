package com.example.movie.controller;

import com.example.movie.common.Result;
import com.example.movie.entity.Movie;
import com.example.movie.service.FavoriteService;
import com.example.movie.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    /**
     * Toggle 切换收藏
     */
    @PostMapping("/{movieId}")
    public Result<Map<String, Object>> toggle(@RequestHeader("Authorization") String authorization,
                                               @PathVariable Long movieId) {
        Long userId = getCurrentUserId(authorization);
        boolean isFavorited = favoriteService.toggleFavorite(userId, movieId);
        Map<String, Object> res = new HashMap<>();
        res.put("favorited", isFavorited);
        res.put("message", isFavorited ? "收藏成功" : "已取消收藏");
        return Result.success(res);
    }

    /**
     * 查看当前用户是否收藏了某电影
     */
    @GetMapping("/check/{movieId}")
    public Result<Boolean> check(@RequestHeader("Authorization") String authorization,
                                  @PathVariable Long movieId) {
        Long userId = getCurrentUserId(authorization);
        return Result.success(favoriteService.isFavorite(userId, movieId));
    }

    /**
     * 获取我的收藏列表
     */
    @GetMapping("/my")
    public Result<List<Movie>> myFavorites(@RequestHeader("Authorization") String authorization) {
        Long userId = getCurrentUserId(authorization);
        return Result.success(favoriteService.getMyFavorites(userId));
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
