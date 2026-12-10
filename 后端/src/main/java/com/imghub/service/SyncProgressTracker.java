package com.imghub.service;

import com.imghub.dto.SyncProgress;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 同步任务进度登记处。任务本来就是一过性的，所以放内存就够，
 * 只保留最近 20 条，免得一直涨。
 */
@Component
public class SyncProgressTracker {

    private static final int MAX_KEEP = 20;

    private final Map<String, SyncProgress> tasks = new ConcurrentHashMap<>();
    private volatile String latestTaskId;

    public SyncProgress create(String mode, int totalConfigs) {
        SyncProgress p = new SyncProgress();
        p.setTaskId(UUID.randomUUID().toString().replace("-", ""));
        p.setMode(mode);
        p.setStatus("queued");
        p.setTotalConfigs(totalConfigs);
        p.setMessage("任务已排入后台，马上开始");
        p.setStartedAt(java.time.LocalDateTime.now());
        tasks.put(p.getTaskId(), p);
        latestTaskId = p.getTaskId();
        trim();
        return p;
    }

    public SyncProgress get(String taskId) {
        return taskId == null ? null : tasks.get(taskId);
    }

    public SyncProgress latest() {
        String id = latestTaskId;
        return id == null ? null : tasks.get(id);
    }

    public void update(SyncProgress p) {
        if (p != null) {
            tasks.put(p.getTaskId(), p);
        }
    }

    private void trim() {
        if (tasks.size() <= MAX_KEEP) {
            return;
        }
        tasks.entrySet().stream()
                .filter(e -> !e.getKey().equals(latestTaskId))
                .sorted((a, b) -> {
                    java.time.LocalDateTime x = a.getValue().getStartedAt();
                    java.time.LocalDateTime y = b.getValue().getStartedAt();
                    if (x == null || y == null) {
                        return 0;
                    }
                    return x.compareTo(y);
                })
                .limit(tasks.size() - MAX_KEEP)
                .map(Map.Entry::getKey)
                .forEach(tasks::remove);
    }
}