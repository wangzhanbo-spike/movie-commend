package com.example.movie.controller;

import com.example.movie.common.Result;
import com.example.movie.entity.Movie;
import com.example.movie.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/movie")
public class MovieController {

    @Autowired
    private MovieService movieService;

    /**
     * 电影详情（含聚合评分）
     */
    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.success(movieService.getMovieDetail(id));
    }

    /**
     * 电影搜索与分页列表
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String genre,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "12") int pageSize) {
        List<Movie> movies = movieService.searchMovies(keyword, genre, pageNum, pageSize);
        int total = movieService.countMovies(keyword, genre);
        Map<String, Object> res = new HashMap<>();
        res.put("records", movies);
        res.put("total", total);
        res.put("pageNum", pageNum);
        res.put("pageSize", pageSize);
        return Result.success(res);
    }

    /**
     * 热门电影（按评价人数排行）
     */
    @GetMapping("/hot")
    public Result<List<Movie>> hot(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(movieService.getHotMovies(limit));
    }

    /**
     * 高分电影（按均分排行，至少10个人评分过）
     */
    @GetMapping("/top")
    public Result<List<Movie>> top(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(movieService.getTopRatedMovies(limit));
    }
}
