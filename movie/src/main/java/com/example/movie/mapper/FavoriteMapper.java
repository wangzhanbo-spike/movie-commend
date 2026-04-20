package com.example.movie.mapper;

import com.example.movie.entity.Favorite;
import com.example.movie.entity.Movie;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface FavoriteMapper {
    @Insert("INSERT INTO favorite (user_id, movie_id, created_at) VALUES (#{userId}, #{movieId}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Favorite favorite);

    @Delete("DELETE FROM favorite WHERE user_id = #{userId} AND movie_id = #{movieId}")
    int delete(@Param("userId") Long userId, @Param("movieId") Long movieId);

    @Select("SELECT * FROM favorite WHERE user_id = #{userId} AND movie_id = #{movieId} LIMIT 1")
    Favorite findByUserIdAndMovieId(@Param("userId") Long userId, @Param("movieId") Long movieId);

    @Select("SELECT * FROM favorite WHERE user_id = #{userId}")
    List<Favorite> findByUserId(Long userId);

    @Select("""
            SELECT m.* FROM movie m
            INNER JOIN favorite f ON m.id = f.movie_id
            WHERE f.user_id = #{userId}
            ORDER BY f.created_at DESC
            """)
    List<Movie> findFavoriteMovies(Long userId);
}
