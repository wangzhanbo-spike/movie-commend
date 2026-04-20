package com.example.movie.mapper;

import com.example.movie.entity.Rating;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

@Mapper
public interface RatingMapper {
    @Insert("INSERT INTO rating (user_id, movie_id, score, timestamp) VALUES (#{userId}, #{movieId}, #{score}, #{timestamp})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Rating rating);

    @Select("SELECT * FROM rating WHERE user_id = #{userId}")
    List<Rating> findByUserId(Long userId);

    @Select("SELECT * FROM rating WHERE movie_id = #{movieId}")
    List<Rating> findByMovieId(Long movieId);

    @Select("SELECT * FROM rating WHERE user_id = #{userId} AND movie_id = #{movieId} LIMIT 1")
    Rating findByUserIdAndMovieId(Long userId, Long movieId);

    @Update("UPDATE rating SET score = #{score}, timestamp = #{timestamp} WHERE id = #{id}")
    int update(Rating rating);

    @Select("""
            SELECT r.id, r.movie_id AS movieId, r.score, r.timestamp,
                   m.title AS movieTitle, m.poster_url AS posterUrl
            FROM rating r LEFT JOIN movie m ON r.movie_id = m.id
            WHERE r.user_id = #{userId}
            ORDER BY r.timestamp DESC
            """)
    List<java.util.Map<String, Object>> findByUserIdWithMovie(Long userId);

    @Select("SELECT * FROM rating")
    List<Rating> findAll();
}
