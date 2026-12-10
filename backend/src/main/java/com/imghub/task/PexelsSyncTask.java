package com.imghub.task;

import com.imghub.service.SyncService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PexelsSyncTask {

    @Autowired
    private SyncService syncService;

    @Scheduled(cron = "0 0 2 * * ?")
    public void syncImages() {
        log.info("Scheduled sync started");
        syncService.syncAll();
    }
}
