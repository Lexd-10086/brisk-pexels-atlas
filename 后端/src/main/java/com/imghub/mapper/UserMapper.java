package com.imghub.mapper;

import com.imghub.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM t_user WHERE username = #{username}")
    User findByUsername(String username);

    @Select("SELECT * FROM t_user WHERE id = #{id}")
    User findById(Long id);

    @Insert("INSERT INTO t_user(username, password, email, status) VALUES(#{username}, #{password}, #{email}, 1)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(User user);

    @Update("UPDATE t_user SET password = #{password} WHERE id = #{id}")
    void updatePassword(@Param("id") Long id, @Param("password") String password);

    @Update("UPDATE t_user SET status = #{status} WHERE id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("UPDATE t_user SET last_login_at = NOW() WHERE id = #{id}")
    void updateLastLogin(Long id);

    @Update("UPDATE t_user SET download_count = download_count + 1 WHERE id = #{id}")
    void incrementDownloadCount(Long id);

    @Delete("DELETE FROM t_user WHERE id = #{id}")
    void deleteById(Long id);

    @Select("<script>" +
            "SELECT * FROM t_user WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>AND username LIKE CONCAT('%',#{keyword},'%') </if>" +
            "<if test='status != null'>AND status = #{status} </if>" +
            "ORDER BY id DESC LIMIT #{offset}, #{size}" +
            "</script>")
    List<User> queryList(@Param("keyword") String keyword,
                         @Param("status") Integer status,
                         @Param("offset") int offset,
                         @Param("size") int size);

    @Select("<script>" +
            "SELECT COUNT(*) FROM t_user WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>AND username LIKE CONCAT('%',#{keyword},'%') </if>" +
            "<if test='status != null'>AND status = #{status} </if>" +
            "</script>")
    long countList(@Param("keyword") String keyword, @Param("status") Integer status);

    @Select("SELECT COUNT(*) FROM t_user")
    long countAll();

    @Select("SELECT COUNT(*) FROM t_user WHERE DATE(created_at) = CURDATE()")
    long countToday();
}