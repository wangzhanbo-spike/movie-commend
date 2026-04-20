package com.example.movie.mapper;

import com.example.movie.entity.Comment;
import com.example.movie.entity.dto.CommentVO;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

@Mapper
public interface CommentMapper {
    @Insert("INSERT INTO comment (user_id, movie_id, content, created_at) VALUES (#{userId}, #{movieId}, #{content}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Comment comment);

    @Select("SELECT * FROM comment WHERE movie_id = #{movieId} ORDER BY created_at DESC")
    List<Comment> findByMovieId(Long movieId);

    @Select("""
            SELECT c.id,
                   c.user_id AS userId,
                   c.movie_id AS movieId,
                   c.content,
                   c.created_at AS createdAt,
                   u.nickname,
                   u.avatar,
                   r.score
            FROM comment c
            LEFT JOIN user u ON c.user_id = u.id
            LEFT JOIN rating r ON c.user_id = r.user_id AND c.movie_id = r.movie_id
            WHERE c.movie_id = #{movieId}
            ORDER BY c.created_at DESC
            """)
    List<CommentVO> findCommentDetailsByMovieId(Long movieId);

    @Select("""
            SELECT c.id, c.user_id AS userId, c.movie_id AS movieId, c.content,
                   c.created_at AS createdAt, u.nickname, u.avatar, m.title AS movieTitle
            FROM comment c
            LEFT JOIN user u ON c.user_id = u.id
            LEFT JOIN movie m ON c.movie_id = m.id
            ORDER BY c.created_at DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<Map<String, Object>> findAllPage(@Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM comment")
    int countAll();

    @Select("SELECT * FROM comment WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<Comment> findByUserId(Long userId);

    @Delete("DELETE FROM comment WHERE id = #{id}")
    int deleteById(Long id);
}
