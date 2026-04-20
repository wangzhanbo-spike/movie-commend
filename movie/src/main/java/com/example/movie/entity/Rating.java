package com.example.movie.entity;

import lombok.Data;

@Data
public class Rating {
    private Long id;
    private Long userId;
    private Long movieId;
    private Double score;
    private Long timestamp;
}
