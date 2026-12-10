package com.imghub.service;

import com.imghub.entity.SyncConfig;

import java.util.List;

public interface SyncService {

    List<SyncConfig> getSyncConfigs();

    void updateSyncConfig(SyncConfig config);

    /**
     * 触发同步并立刻返回任务 id，真正的抓取在后台跑，前端拿 id 轮询进度。
     *
     * @param configId 传 null 表示同步全部启用的分类
     */
    String triggerSync(Long configId);

    /** 供定时任务调用：同步全部启用的分类 */
    void syncAll();
}