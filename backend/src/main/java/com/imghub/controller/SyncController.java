package com.imghub.controller;

import com.imghub.dto.R;
import com.imghub.dto.SyncProgress;
import com.imghub.entity.SyncConfig;
import com.imghub.service.SyncProgressTracker;
import com.imghub.service.SyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/sync")
public class SyncController {

    @Autowired
    private SyncService syncService;

    @Autowired
    private SyncProgressTracker tracker;

    @GetMapping("/config")
    public R<?> getConfigs() {
        return R.ok(syncService.getSyncConfigs());
    }

    @PutMapping("/config/{id}")
    public R<?> updateConfig(@PathVariable Long id, @RequestBody SyncConfig config) {
        config.setId(id);
        syncService.updateSyncConfig(config);
        return R.ok();
    }

    /** 触发同步：立刻返回任务 id，抓取在后台跑，前端拿 taskId 轮询进度 */
    @PostMapping("/trigger")
    public R<?> trigger(@RequestParam(required = false) Long configId) {
        String taskId = syncService.triggerSync(configId);
        return R.ok(Map.of("taskId", taskId));
    }

    @GetMapping("/progress/{taskId}")
    public R<?> progress(@PathVariable String taskId) {
        SyncProgress progress = tracker.get(taskId);
        if (progress == null) {
            return R.fail("任务不存在或已过期");
        }
        return R.ok(progress);
    }

    /** 最近一次任务，刷新页面后还能接上进度 */
    @GetMapping("/progress/latest")
    public R<?> latestProgress() {
        return R.ok(tracker.latest());
    }
}