package com.example.movie.service;

import com.example.movie.entity.Rating;
import com.example.movie.mapper.MovieMapper;
import com.example.movie.mapper.RatingMapper;
import com.example.movie.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RatingService {

    @Autowired
    private RatingMapper ratingMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MovieMapper movieMapper;

    @Autowired
    private RecommendationService recommendationService;

    public Rating saveRating(Long userId, Long movieId, Double score) {
        if (movieId == null) {
            throw new RuntimeException("电影 ID 不能为空");
        }
        if (score == null || score < 0 || score > 5) {
            throw new RuntimeException("评分必须在 0 到 5 之间");
        }
        if (userMapper.findById(userId) == null) {
            throw new RuntimeException("用户不存在");
        }
        if (movieMapper.findById(movieId) == null) {
            throw new RuntimeException("电影不存在");
        }

        Rating rating = ratingMapper.findByUserIdAndMovieId(userId, movieId);
        long now = System.currentTimeMillis();
        if (rating == null) {
            rating = new Rating();
            rating.setUserId(userId);
            rating.setMovieId(movieId);
            rating.setScore(score);
            rating.setTimestamp(now);
            ratingMapper.insert(rating);
        } else {
            rating.setScore(score);
            rating.setTimestamp(now);
            ratingMapper.update(rating);
        }

        // 实时同步到推荐引擎的内存缓存
        recommendationService.onNewRating(userId, movieId, score);

        return rating;
    }

    public Rating getUserRating(Long userId, Long movieId) {
        return ratingMapper.findByUserIdAndMovieId(userId, movieId);
    }

    public List<Rating> listRatingsByMovieId(Long movieId) {
        if (movieMapper.findById(movieId) == null) {
            throw new RuntimeException("电影不存在");
        }
        return ratingMapper.findByMovieId(movieId);
    }
}
