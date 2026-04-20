package com.example.movie.entity.dto;

import com.example.movie.entity.Movie;
import lombok.Data;

@Data
public class RecommendResult {
    private Movie movie;
    private Double predictedScore;
    private String reason;

    public RecommendResult(Movie movie, Double predictedScore, String reason) {
        this.movie = movie;
        this.predictedScore = predictedScore;
        this.reason = reason;
    }
}
