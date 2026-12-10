package com.imghub.mapper;

import com.imghub.entity.Category;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CategoryMapper {

    @Select("SELECT * FROM t_category WHERE status = 1 ORDER BY sort ASC")
    List<Category> findAllEnabled();

    @Select("SELECT * FROM t_category ORDER BY sort ASC")
    List<Category> findAll();

    @Select("SELECT * FROM t_category WHERE id = #{id}")
    Category findById(Long id);

    @Insert("INSERT INTO t_category(name, name_en, icon, sort, status) VALUES(#{name}, #{nameEn}, #{icon}, #{sort}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Category category);

    @Update("UPDATE t_category SET name=#{name}, name_en=#{nameEn}, icon=#{icon}, sort=#{sort}, status=#{status} WHERE id=#{id}")
    void update(Category category);

    @Delete("DELETE FROM t_category WHERE id = #{id}")
    void deleteById(Long id);

    @Select("SELECT COUNT(*) FROM t_category")
    long countAll();
}
