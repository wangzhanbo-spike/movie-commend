package com.example.movie.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Comment {
    private Long id;
    private Long userId;
    private Long movieId;
    private String content;
    private LocalDateTime createdAt;
}
