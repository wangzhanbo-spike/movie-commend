package com.example.movie.entity;

import lombok.Data;

@Data
public class Movie {
    private Long id;
    private String title;
    private String genres;
    private String imdbId;
    private String tmdbId;
    private String posterUrl;
}
