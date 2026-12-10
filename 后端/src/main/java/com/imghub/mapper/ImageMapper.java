package com.imghub.mapper;

import com.imghub.entity.Image;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ImageMapper {

    @Select("<script>" +
            "SELECT * FROM t_image WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (title LIKE CONCAT('%',#{keyword},'%') OR photographer LIKE CONCAT('%',#{keyword},'%') OR tags LIKE CONCAT('%',#{keyword},'%')) " +
            "</if>" +
            "<if test='categoryId != null'>AND category_id = #{categoryId} </if>" +
            "<if test='status != null'>AND status = #{status} </if>" +
            "<choose>" +
            "<when test='sort == \"popular\"'>ORDER BY download_count DESC, id DESC </when>" +
            "<otherwise>ORDER BY created_at DESC, id DESC </otherwise>" +
            "</choose>" +
            "LIMIT #{offset}, #{size}" +
            "</script>")
    List<Image> queryList(@Param("keyword") String keyword,
                          @Param("categoryId") Long categoryId,
                          @Param("status") Integer status,
                          @Param("sort") String sort,
                          @Param("offset") int offset,
                          @Param("size") int size);

    @Select("<script>" +
            "SELECT COUNT(*) FROM t_image WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (title LIKE CONCAT('%',#{keyword},'%') OR photographer LIKE CONCAT('%',#{keyword},'%') OR tags LIKE CONCAT('%',#{keyword},'%')) " +
            "</if>" +
            "<if test='categoryId != null'>AND category_id = #{categoryId} </if>" +
            "<if test='status != null'>AND status = #{status} </if>" +
            "</script>")
    long countList(@Param("keyword") String keyword,
                   @Param("categoryId") Long categoryId,
                   @Param("status") Integer status);

    @Select("SELECT * FROM t_image WHERE id = #{id}")
    Image findById(Long id);

    @Select("SELECT * FROM t_image WHERE status = 1 AND id >= " +
            "(SELECT FLOOR(RAND() * (SELECT IFNULL(MAX(id), 1) FROM t_image))) ORDER BY id LIMIT #{size}")
    List<Image> findRandom(int size);

    @Select("SELECT * FROM t_image WHERE category_id = #{categoryId} AND status = 1 AND id != #{excludeId} ORDER BY RAND() LIMIT 6")
    List<Image> findRelated(@Param("categoryId") Long categoryId, @Param("excludeId") Long excludeId);

    @Update("UPDATE t_image SET view_count = view_count + 1 WHERE id = #{id}")
    void incrementViewCount(Long id);

    @Update("UPDATE t_image SET download_count = download_count + 1 WHERE id = #{id}")
    void incrementDownloadCount(Long id);

    @Update("UPDATE t_image SET status = #{status} WHERE id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Delete("DELETE FROM t_image WHERE id = #{id}")
    void deleteById(Long id);

    @Insert("INSERT IGNORE INTO t_image(pexels_id, title, photographer, photographer_url, width, height, " +
            "url_original, url_large, url_medium, url_small, avg_color, category_id, tags, source) " +
            "VALUES(#{pexelsId}, #{title}, #{photographer}, #{photographerUrl}, #{width}, #{height}, " +
            "#{urlOriginal}, #{urlLarge}, #{urlMedium}, #{urlSmall}, #{avgColor}, #{categoryId}, #{tags}, 1)")
    /** 返回实际插入行数：重复图片（pexels_id 唯一索引）忽略时返回 0 */
    int insertIgnore(Image image);

    @Select("SELECT COUNT(*) FROM t_image")
    long countAll();

    @Select("SELECT COUNT(*) FROM t_image WHERE DATE(created_at) = CURDATE()")
    long countToday();

    @Select("SELECT COUNT(*) FROM t_image WHERE category_id = #{categoryId}")
    long countByCategoryId(Long categoryId);
}
