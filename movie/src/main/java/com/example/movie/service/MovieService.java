package com.example.movie.service;

import com.example.movie.entity.Movie;
import com.example.movie.mapper.MovieMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class MovieService {

    @Autowired
    private MovieMapper movieMapper;

    public Movie getById(Long id) {
        Movie movie = movieMapper.findById(id);
        if (movie == null) {
            throw new RuntimeException("电影不存在");
        }
        return movie;
    }

    public Map<String, Object> getMovieDetail(Long id) {
        Movie movie = movieMapper.findById(id);
        if (movie == null) {
            throw new RuntimeException("电影不存在");
        }
        Double avgScore = movieMapper.getAvgScore(id);
        Integer ratingCount = movieMapper.getRatingCount(id);
        return Map.of(
                "movie", movie,
                "avgScore", avgScore != null ? avgScore : 0.0,
                "ratingCount", ratingCount != null ? ratingCount : 0
        );
    }

    public List<Movie> searchMovies(String keyword, String genre, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        return movieMapper.searchMovies(keyword, genre, offset, pageSize);
    }

    public int countMovies(String keyword, String genre) {
        return movieMapper.countMovies(keyword, genre);
    }

    public List<Movie> getHotMovies(int limit) {
        return movieMapper.findHotMovies(limit);
    }

    public List<Movie> getTopRatedMovies(int limit) {
        return movieMapper.findTopRatedMovies(limit);
    }
}
