package com.example.movie.controller.admin;

import com.example.movie.common.Result;
import com.example.movie.entity.Movie;
import com.example.movie.mapper.MovieMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/movie")
public class AdminMovieController {

    @Autowired
    private MovieMapper movieMapper;

    @GetMapping("/list")
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "") String keyword,
                                             @RequestParam(defaultValue = "") String genre,
                                             @RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "10") int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Movie> movies = movieMapper.searchMovies(keyword, genre, offset, pageSize);
        int total = movieMapper.countMovies(keyword, genre);
        Map<String, Object> res = new HashMap<>();
        res.put("records", movies);
        res.put("total", total);
        return Result.success(res);
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Movie movie) {
        movie.setId(id);
        movieMapper.updateMovie(movie);
        return Result.success("修改成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        movieMapper.deleteMovie(id);
        return Result.success("删除成功");
    }
}
