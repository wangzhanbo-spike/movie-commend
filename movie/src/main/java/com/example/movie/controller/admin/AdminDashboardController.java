package com.example.movie.controller.admin;

import com.example.movie.common.Result;
import com.example.movie.mapper.CommentMapper;
import com.example.movie.mapper.MovieMapper;
import com.example.movie.mapper.RatingMapper;
import com.example.movie.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private MovieMapper movieMapper;
    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private RatingMapper ratingMapper;

    @GetMapping
    public Result<Map<String, Object>> stats() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalUsers", userMapper.countUsers(null));
        data.put("totalMovies", movieMapper.countAll());
        data.put("totalComments", commentMapper.countAll());
        data.put("totalRatings", ratingMapper.findAll().size());
        return Result.success(data);
    }
}
