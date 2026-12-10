package com.imghub.service.impl;

import com.imghub.dto.SyncProgress;
import com.imghub.entity.SyncConfig;
import com.imghub.mapper.SyncConfigMapper;
import com.imghub.service.SyncProgressTracker;
import com.imghub.service.SyncRunner;
import com.imghub.service.SyncService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class SyncServiceImpl implements SyncService {

    @Autowired
    private SyncConfigMapper syncConfigMapper;

    @Autowired
    private SyncRunner syncRunner;

    @Autowired
    private SyncProgressTracker tracker;

    @Override
    public List<SyncConfig> getSyncConfigs() {
        return syncConfigMapper.findAll();
    }

    @Override
    public void updateSyncConfig(SyncConfig config) {
        syncConfigMapper.update(config);
    }

    @Override
    public String triggerSync(Long configId) {
        SyncProgress p = tracker.create(configId == null ? "all" : "single",
                configId == null ? syncConfigMapper.findAllEnabled().size() : 1);
        log.info("Sync task {} queued, configId={}", p.getTaskId(), configId);
        if (configId == null) {
            syncRunner.runAll(p.getTaskId());
        } else {
            syncRunner.runSingle(p.getTaskId(), configId);
        }
        return p.getTaskId();
    }

    @Override
    public void syncAll() {
        triggerSync(null);
    }
}