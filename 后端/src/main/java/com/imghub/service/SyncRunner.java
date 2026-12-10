package com.imghub.service;

import com.imghub.dto.SyncProgress;
import com.imghub.entity.Image;
import com.imghub.entity.SyncConfig;
import com.imghub.mapper.ImageMapper;
import com.imghub.mapper.SyncConfigMapper;
import com.imghub.util.PexelsApiUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 真正跑同步的地方。单独放一个 Bean，是因为 @Async 必须走代理，
 * 在 SyncServiceImpl 里自调用会变成同步执行。
 */
@Component
@Slf4j
public class SyncRunner {

    /** 单次同步最多抓多少张，防止误填一个巨大的数字把接口刷爆 */
    public static final int MAX_TOTAL_PER_SYNC = 500;

    @Autowired
    private SyncConfigMapper syncConfigMapper;

    @Autowired
    private ImageMapper imageMapper;

    @Autowired
    private PexelsApiUtil pexelsApiUtil;

    @Autowired
    private ImageService imageService;

    @Autowired
    private SyncProgressTracker tracker;

    @Async
    public void runSingle(String taskId, Long configId) {
        SyncProgress p = tracker.get(taskId);
        SyncConfig config = configId == null ? null : syncConfigMapper.findById(configId);
        if (p == null) {
            return;
        }
        if (config == null) {
            fail(p, "找不到这条同步配置");
            return;
        }
        p.setStatus("running");
        p.setConfigId(config.getId());
        p.setQuery(config.getQuery());
        p.setMessage("正在抓取「" + config.getQuery() + "」");
        try {
            doSync(config, p);
            p.setTotalFetched(p.getFetched());
            p.setTotalSaved(p.getSaved());
            p.setStatus("done");
            if (p.getSaved() > 0) {
                p.setMessage("同步完成：抓取 " + p.getFetched() + " 张，新增 " + p.getSaved() + " 张");
            } else {
                p.setMessage("同步完成：抓取 " + p.getFetched() + " 张，没有新图片（都是已有的，下次接着往后抓）");
            }
        } catch (Exception e) {
            log.error("Sync failed for config {}: {}", config.getId(), e.getMessage(), e);
            fail(p, "同步失败：" + e.getMessage());
        } finally {
            p.setFinishedAt(LocalDateTime.now());
            imageService.clearImageCache();
            log.info("Sync task {} finished: fetched={}, saved={}", taskId, p.getFetched(), p.getSaved());
        }
    }

    @Async
    public void runAll(String taskId) {
        SyncProgress p = tracker.get(taskId);
        if (p == null) {
            return;
        }
        List<SyncConfig> configs = syncConfigMapper.findAllEnabled();
        p.setStatus("running");
        p.setTotalConfigs(configs.size());
        p.setMessage("开始同步 " + configs.size() + " 个分类");
        int done = 0;
        int sumFetched = 0;
        int sumSaved = 0;
        for (SyncConfig config : configs) {
            p.setConfigId(config.getId());
            p.setQuery(config.getQuery());
            p.setFetched(0);
            p.setSaved(0);
            p.setStartPage(1);
            p.setTarget(0);
            p.setMessage("正在抓取「" + config.getQuery() + "」（第 " + (done + 1) + "/" + configs.size() + " 个）");
            try {
                doSync(config, p);
                sumFetched += p.getFetched();
                sumSaved += p.getSaved();
                done++;
                p.setDoneConfigs(done);
                p.setFetched(0);
                p.setSaved(0);
            } catch (Exception e) {
                log.error("Sync failed for config {}: {}", config.getId(), e.getMessage(), e);
                done++;
                p.setDoneConfigs(done);
            }
        }
        p.setTotalFetched(sumFetched);
        p.setTotalSaved(sumSaved);
        p.setStatus("done");
        p.setMessage("同步完成：" + configs.size() + " 个分类，共抓取 " + sumFetched
                + " 张，新增 " + sumSaved + " 张");
        p.setFinishedAt(LocalDateTime.now());
        imageService.clearImageCache();
        log.info("Sync all task {} finished", taskId);
    }

    /**
     * 抓一个分类。从上次抓到的下一页接着抓，抓完一页就把页码写回库，
     * 所以连续几次同步下来，取到的是越来越深的搜索结果，不会每次都撞同一批。
     */
    private void doSync(SyncConfig config, SyncProgress p) {
        int target = config.getPerPage() != null && config.getPerPage() > 0 ? config.getPerPage() : 30;
        target = Math.min(target, MAX_TOTAL_PER_SYNC);

        int lastPage = config.getLastPage() == null ? 0 : config.getLastPage();
        int startPage = Math.max(1, lastPage + 1);
        int page = startPage;
        boolean canWrap = startPage > 1;

        int fetched = 0;
        int saved = 0;
        int pages = 0;
        int maxPages = (int) Math.ceil(target / (double) PexelsApiUtil.MAX_PER_PAGE) + 1;

        p.setTarget(target);
        p.setStartPage(startPage);

        while (fetched < target && pages < maxPages) {
            int pageSize = Math.min(target - fetched, PexelsApiUtil.MAX_PER_PAGE);
            p.setPage(page);
            p.setFetched(fetched);
            p.setSaved(saved);

            List<Image> images = pexelsApiUtil.search(config.getQuery(), pageSize, page, config.getCategoryId());
            if (images.isEmpty()) {
                if (canWrap) {
                    // 翻到底了：回到第 1 页重新来，重复的图会被 INSERT IGNORE 挡掉
                    log.info("Page {} empty for '{}', wrapping to page 1", page, config.getQuery());
                    canWrap = false;
                    page = 1;
                    continue;
                }
                syncConfigMapper.resetPage(config.getId());
                break;
            }

            for (Image image : images) {
                try {
                    if (imageMapper.insertIgnore(image) > 0) {
                        saved++;
                    }
                } catch (Exception e) {
                    log.debug("Skip duplicate pexelsId={}: {}", image.getPexelsId(), e.getMessage());
                }
            }

            fetched += images.size();
            pages++;

            // 这一页抓完立刻记页码，中途失败了下一次也能接着走
            syncConfigMapper.updateProgress(config.getId(), page);
            page++;
        }

        p.setFetched(fetched);
        p.setSaved(saved);
        syncConfigMapper.updateLastSyncAt(config.getId());
        log.info("Sync '{}' done: startPage={}, pages={}, fetched={}, saved={}",
                config.getQuery(), startPage, pages, fetched, saved);
    }

    private void fail(SyncProgress p, String message) {
        p.setStatus("failed");
        p.setMessage(message);
        p.setFinishedAt(LocalDateTime.now());
    }
}