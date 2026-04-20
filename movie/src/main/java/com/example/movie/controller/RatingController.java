package com.example.movie.controller;

import com.example.movie.common.Result;
import com.example.movie.entity.Rating;
import com.example.movie.service.RatingService;
import com.example.movie.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    @Autowired
    private RatingService ratingService;

    @Autowired
    private com.example.movie.mapper.RatingMapper ratingMapper;

    @Data
    public static class RatingRequest {
        @NotNull(message = "电影 ID 不能为空")
        private Long movieId;

        @NotNull(message = "评分不能为空")
        @Min(value = 0, message = "评分不能小于 0")
        @Max(value = 5, message = "评分不能大于 5")
        private Double score;
    }

    @PostMapping
    public Result<Rating> saveRating(@RequestHeader("Authorization") String authorization,
                                     @Valid @RequestBody RatingRequest request) {
        Long userId = getCurrentUserId(authorization);
        return Result.success(ratingService.saveRating(userId, request.getMovieId(), request.getScore()));
    }

    @GetMapping("/movie/{movieId}")
    public Result<List<Rating>> listRatingsByMovie(@PathVariable Long movieId) {
        return Result.success(ratingService.listRatingsByMovieId(movieId));
    }

    @GetMapping("/movie/{movieId}/me")
    public Result<Rating> getMyRating(@RequestHeader("Authorization") String authorization,
                                      @PathVariable Long movieId) {
        Long userId = getCurrentUserId(authorization);
        return Result.success(ratingService.getUserRating(userId, movieId));
    }

    @GetMapping("/my")
    public Result<List<java.util.Map<String, Object>>> listMyRatings(@RequestHeader("Authorization") String authorization) {
        Long userId = getCurrentUserId(authorization);
        return Result.success(ratingMapper.findByUserIdWithMovie(userId));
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
