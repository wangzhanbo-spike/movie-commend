package com.example.movie.service;

import com.example.movie.entity.Favorite;
import com.example.movie.entity.Movie;
import com.example.movie.mapper.FavoriteMapper;
import com.example.movie.mapper.MovieMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private MovieMapper movieMapper;

    /**
     * Toggle 切换收藏：有就取消，没有就添加
     * @return true=已收藏, false=已取消
     */
    public boolean toggleFavorite(Long userId, Long movieId) {
        if (movieMapper.findById(movieId) == null) {
            throw new RuntimeException("电影不存在");
        }
        Favorite existing = favoriteMapper.findByUserIdAndMovieId(userId, movieId);
        if (existing != null) {
            favoriteMapper.delete(userId, movieId);
            return false;
        } else {
            Favorite fav = new Favorite();
            fav.setUserId(userId);
            fav.setMovieId(movieId);
            fav.setCreatedAt(LocalDateTime.now());
            favoriteMapper.insert(fav);
            return true;
        }
    }

    /**
     * 查询用户是否收藏了指定电影
     */
    public boolean isFavorite(Long userId, Long movieId) {
        return favoriteMapper.findByUserIdAndMovieId(userId, movieId) != null;
    }

    /**
     * 获取用户收藏的电影列表（带电影详情）
     */
    public List<Movie> getMyFavorites(Long userId) {
        return favoriteMapper.findFavoriteMovies(userId);
    }
}
