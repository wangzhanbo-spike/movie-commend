package com.example.movie.controller;

import com.example.movie.common.Result;
import com.example.movie.entity.Comment;
import com.example.movie.entity.dto.CommentVO;
import com.example.movie.service.CommentService;
import com.example.movie.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @Data
    public static class CommentRequest {
        @NotNull(message = "电影 ID 不能为空")
        private Long movieId;

        @NotBlank(message = "评论内容不能为空")
        private String content;
    }

    @PostMapping
    public Result<Comment> addComment(@RequestHeader("Authorization") String authorization,
                                      @Valid @RequestBody CommentRequest request) {
        Long userId = getCurrentUserId(authorization);
        Comment comment = commentService.addComment(userId, request.getMovieId(), request.getContent());
        return Result.success(comment);
    }

    @GetMapping("/movie/{movieId}")
    public Result<List<CommentVO>> listComments(@PathVariable Long movieId) {
        return Result.success(commentService.listCommentsByMovieId(movieId));
    }

    @GetMapping("/my")
    public Result<List<Comment>> listMyComments(@RequestHeader("Authorization") String authorization) {
        Long userId = getCurrentUserId(authorization);
        return Result.success(commentService.listCommentsByUserId(userId));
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
