package com.imghub.mapper;

import com.imghub.entity.SyncConfig;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface SyncConfigMapper {

    @Select("SELECT * FROM t_sync_config")
    List<SyncConfig> findAll();

    @Select("SELECT * FROM t_sync_config WHERE enabled = 1")
    List<SyncConfig> findAllEnabled();

    @Select("SELECT * FROM t_sync_config WHERE id = #{id}")
    SyncConfig findById(Long id);

    @Update("UPDATE t_sync_config SET query=#{query}, per_page=#{perPage}, enabled=#{enabled} WHERE id=#{id}")
    void update(SyncConfig config);

    @Update("UPDATE t_sync_config SET last_sync_at = NOW() WHERE id = #{id}")
    void updateLastSyncAt(Long id);

    /** 每抓完一页就记下页码，下次同步从下一页继续，抓到的就是新图 */
    @Update("UPDATE t_sync_config SET last_page = #{page}, last_sync_at = NOW() WHERE id = #{id}")
    void updateProgress(@Param("id") Long id, @Param("page") int page);

    /** 页码归零：这个搜索词已经翻到底了，下次从头再来（重复的由 INSERT IGNORE 挡掉） */
    @Update("UPDATE t_sync_config SET last_page = 0 WHERE id = #{id}")
    void resetPage(Long id);
}