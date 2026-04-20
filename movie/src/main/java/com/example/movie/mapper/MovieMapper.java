package com.example.movie.mapper;

import com.example.movie.entity.Movie;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

@Mapper
public interface MovieMapper {
    @org.apache.ibatis.annotations.Insert("INSERT INTO movie (id, title, genres, imdb_id, tmdb_id, poster_url) VALUES (#{id}, #{title}, #{genres}, #{imdbId}, #{tmdbId}, #{posterUrl})")
    int insert(Movie movie);

    @org.apache.ibatis.annotations.Update("UPDATE movie SET imdb_id = #{imdbId}, tmdb_id = #{tmdbId} WHERE id = #{id}")
    int updateLinks(Movie movie);

    @org.apache.ibatis.annotations.Update("UPDATE movie SET poster_url = #{posterUrl} WHERE id = #{id}")
    int updatePosterUrl(@org.apache.ibatis.annotations.Param("id") Long id, @org.apache.ibatis.annotations.Param("posterUrl") String posterUrl);

    @Select("SELECT * FROM movie WHERE poster_url IS NULL AND tmdb_id IS NOT NULL")
    List<Movie> findMoviesWithoutPoster();

    @Select("SELECT * FROM movie WHERE id = #{id}")
    Movie findById(Long id);

    @Select("SELECT * FROM movie LIMIT #{limit} OFFSET #{offset}")
    List<Movie> findAll(@org.apache.ibatis.annotations.Param("offset") int offset, @org.apache.ibatis.annotations.Param("limit") int limit);

    @Select("SELECT AVG(score) FROM rating WHERE movie_id = #{movieId}")
    Double getAvgScore(Long movieId);

    @Select("SELECT COUNT(*) FROM rating WHERE movie_id = #{movieId}")
    Integer getRatingCount(Long movieId);

    @Select("""
            <script>
            SELECT * FROM movie
            <where>
                <if test="keyword != null and keyword != ''">
                    AND title LIKE CONCAT('%', #{keyword}, '%')
                </if>
                <if test="genre != null and genre != ''">
                    AND genres LIKE CONCAT('%', #{genre}, '%')
                </if>
            </where>
            LIMIT #{limit} OFFSET #{offset}
            </script>
            """)
    List<Movie> searchMovies(@org.apache.ibatis.annotations.Param("keyword") String keyword,
                             @org.apache.ibatis.annotations.Param("genre") String genre,
                             @org.apache.ibatis.annotations.Param("offset") int offset,
                             @org.apache.ibatis.annotations.Param("limit") int limit);

    @Select("""
            <script>
            SELECT COUNT(*) FROM movie
            <where>
                <if test="keyword != null and keyword != ''">
                    AND title LIKE CONCAT('%', #{keyword}, '%')
                </if>
                <if test="genre != null and genre != ''">
                    AND genres LIKE CONCAT('%', #{genre}, '%')
                </if>
            </where>
            </script>
            """)
    int countMovies(@org.apache.ibatis.annotations.Param("keyword") String keyword,
                    @org.apache.ibatis.annotations.Param("genre") String genre);

    @Select("""
            SELECT m.*
            FROM movie m LEFT JOIN rating r ON m.id = r.movie_id
            WHERE m.poster_url IS NOT NULL AND m.poster_url != ''
            GROUP BY m.id
            ORDER BY COUNT(r.id) DESC
            LIMIT #{limit}
            """)
    List<Movie> findHotMovies(int limit);

    @Select("""
            SELECT m.*
            FROM movie m INNER JOIN rating r ON m.id = r.movie_id
            WHERE m.poster_url IS NOT NULL AND m.poster_url != ''
            GROUP BY m.id
            HAVING COUNT(r.id) >= 10
            ORDER BY AVG(r.score) DESC
            LIMIT #{limit}
            """)
    List<Movie> findTopRatedMovies(int limit);

    @Update("""
            <script>
            UPDATE movie
            <set>
                <if test="title != null">title = #{title},</if>
                <if test="genres != null">genres = #{genres},</if>
                <if test="posterUrl != null">poster_url = #{posterUrl},</if>
            </set>
            WHERE id = #{id}
            </script>
            """)
    int updateMovie(Movie movie);

    @Delete("DELETE FROM movie WHERE id = #{id}")
    int deleteMovie(Long id);

    @Select("SELECT COUNT(*) FROM movie")
    int countAll();
}
