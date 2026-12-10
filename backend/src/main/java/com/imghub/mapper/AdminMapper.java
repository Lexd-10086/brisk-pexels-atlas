package com.imghub.mapper;

import com.imghub.entity.Admin;
import org.apache.ibatis.annotations.*;

@Mapper
public interface AdminMapper {

    @Select("SELECT * FROM t_admin WHERE username = #{username}")
    Admin findByUsername(String username);

    @Select("SELECT * FROM t_admin WHERE id = #{id}")
    Admin findById(Long id);

    /** 用每日密钥登录时，取第一个管理员 */
    @Select("SELECT * FROM t_admin ORDER BY id LIMIT 1")
    Admin findFirst();

    @Update("UPDATE t_admin SET password = #{password} WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);
}
