package com.example.movie.mapper;

import com.example.movie.entity.User;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface UserMapper {
    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(String username);

    @Select("SELECT * FROM user WHERE email = #{email}")
    User findByEmail(String email);

    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(Long id);

    @Insert("INSERT INTO user (email, username, password, nickname, avatar, role, created_at) " +
            "VALUES (#{email}, #{username}, #{password}, #{nickname}, #{avatar}, #{role}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Select("""
            <script>
            SELECT * FROM user
            <where>
                <if test="keyword != null and keyword != ''">
                    AND (username LIKE CONCAT('%',#{keyword},'%') OR email LIKE CONCAT('%',#{keyword},'%'))
                </if>
            </where>
            ORDER BY created_at DESC LIMIT #{limit} OFFSET #{offset}
            </script>
            """)
    List<User> findPage(@Param("keyword") String keyword, @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            <script>
            SELECT COUNT(*) FROM user
            <where>
                <if test="keyword != null and keyword != ''">
                    AND (username LIKE CONCAT('%',#{keyword},'%') OR email LIKE CONCAT('%',#{keyword},'%'))
                </if>
            </where>
            </script>
            """)
    int countUsers(@Param("keyword") String keyword);

    @Update("UPDATE user SET role = #{role} WHERE id = #{id}")
    int updateRole(@Param("id") Long id, @Param("role") String role);

    @Update("UPDATE user SET password = #{password} WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    @Update("""
            <script>
            UPDATE user
            <set>
                <if test="nickname != null">nickname = #{nickname},</if>
                <if test="avatar != null">avatar = #{avatar},</if>
            </set>
            WHERE id = #{id}
            </script>
            """)
    int updateProfile(User user);
}
