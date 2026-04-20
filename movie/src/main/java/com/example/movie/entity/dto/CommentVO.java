package com.example.movie.entity.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentVO {
    private Long id;
    private Long userId;
    private Long movieId;
    private String content;
    private LocalDateTime createdAt;
    private String nickname;
    private String avatar;
    private Double score;
}
