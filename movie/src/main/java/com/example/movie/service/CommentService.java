package com.example.movie.service;

import com.example.movie.entity.Comment;
import com.example.movie.entity.User;
import com.example.movie.entity.dto.CommentVO;
import com.example.movie.mapper.CommentMapper;
import com.example.movie.mapper.MovieMapper;
import com.example.movie.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MovieMapper movieMapper;

    public Comment addComment(Long userId, Long movieId, String content) {
        if (movieId == null) {
            throw new RuntimeException("电影 ID 不能为空");
        }
        if (!StringUtils.hasText(content)) {
            throw new RuntimeException("评论内容不能为空");
        }
        if (movieMapper.findById(movieId) == null) {
            throw new RuntimeException("电影不存在");
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setMovieId(movieId);
        comment.setContent(content.trim());
        comment.setCreatedAt(LocalDateTime.now());
        commentMapper.insert(comment);
        return comment;
    }

    public List<CommentVO> listCommentsByMovieId(Long movieId) {
        if (movieMapper.findById(movieId) == null) {
            throw new RuntimeException("电影不存在");
        }
        return commentMapper.findCommentDetailsByMovieId(movieId);
    }

    public List<Comment> listCommentsByUserId(Long userId) {
        return commentMapper.findByUserId(userId);
    }
}
