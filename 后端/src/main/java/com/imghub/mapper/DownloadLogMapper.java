package com.imghub.mapper;

import com.imghub.dto.DownloadRecord;
import com.imghub.entity.DownloadLog;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DownloadLogMapper {

    @Insert("INSERT INTO t_download_log(image_id, user_id, ip, quality) " +
            "VALUES(#{imageId}, #{userId}, #{ip}, #{quality})")
    void insert(DownloadLog log);

    @Select("SELECT COUNT(*) FROM t_download_log WHERE DATE(created_at) = CURDATE()")
    long countToday();

    @Select("SELECT COUNT(*) FROM t_download_log")
    long countAll();

    @Select("<script>" +
            "SELECT dl.id, dl.image_id, i.title, i.url_small, dl.user_id, u.username, " +
            "       dl.quality, dl.created_at " +
            "FROM t_download_log dl " +
            "LEFT JOIN t_image i ON i.id = dl.image_id " +
            "LEFT JOIN t_user u ON u.id = dl.user_id " +
            "<where>" +
            "  <if test='imageId != null'> AND dl.image_id = #{imageId} </if>" +
            "  <if test='today != null and today == 1'> AND DATE(dl.created_at) = CURDATE() </if>" +
            "  <if test='keyword != null and keyword != \"\"'>" +
            "    AND (i.title LIKE CONCAT('%', #{keyword}, '%') " +
            "         OR u.username LIKE CONCAT('%', #{keyword}, '%'))" +
            "  </if>" +
            "</where>" +
            " ORDER BY dl.id DESC LIMIT #{offset}, #{size}" +
            "</script>")
    List<DownloadRecord> queryList(@Param("imageId") Long imageId,
                                   @Param("keyword") String keyword,
                                   @Param("today") Integer today,
                                   @Param("offset") int offset,
                                   @Param("size") int size);

    @Select("<script>" +
            "SELECT COUNT(*) FROM t_download_log dl " +
            "LEFT JOIN t_image i ON i.id = dl.image_id " +
            "LEFT JOIN t_user u ON u.id = dl.user_id " +
            "<where>" +
            "  <if test='imageId != null'> AND dl.image_id = #{imageId} </if>" +
            "  <if test='today != null and today == 1'> AND DATE(dl.created_at) = CURDATE() </if>" +
            "  <if test='keyword != null and keyword != \"\"'>" +
            "    AND (i.title LIKE CONCAT('%', #{keyword}, '%') " +
            "         OR u.username LIKE CONCAT('%', #{keyword}, '%'))" +
            "  </if>" +
            "</where>" +
            "</script>")
    long countList(@Param("imageId") Long imageId,
                   @Param("keyword") String keyword,
                   @Param("today") Integer today);
}