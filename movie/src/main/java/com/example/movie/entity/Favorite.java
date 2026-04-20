package com.example.movie.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Favorite {
    private Long id;
    private Long userId;
    private Long movieId;
    private LocalDateTime createdAt;
}
