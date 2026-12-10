package com.imghub.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 同步任务的实时进度，供后台进度条轮询。
 * 存在内存里（同步任务本来就是一过性的），重启后端就没了。
 */
@Data
public class SyncProgress {

    /** 任务 id，前端拿它轮询 */
    private String taskId;

    /** single = 只抓一个分类；all = 抓全部启用的分类 */
    private String mode;

    /** queued / running / done / failed */
    private String status;

    /** 全部同步时的分类总数与已完成数 */
    private int totalConfigs;
    private int doneConfigs;

    /** 当前正在抓的分类 */
    private Long configId;
    private String query;

    /** 本次目标张数、已抓张数、新入库张数 */
    private int target;
    private int fetched;
    private int saved;

    /** 整次任务累计：抓了多少张、真正新增多少张（全部同步时是各分类之和） */
    private int totalFetched;
    private int totalSaved;

    /** 当前页码，以及这次是从第几页开始抓的 */
    private int page;
    private int startPage;

    private String message;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;

    /** 百分比由这里算，前端不用自己算 */
    public int getPercent() {
        if ("done".equals(status)) {
            return 100;
        }
        int total = Math.max(totalConfigs, 1);
        double unit = 100.0 / total;
        double current = target > 0 ? Math.min(1.0, fetched / (double) target) * unit : 0;
        int pct = (int) Math.round(doneConfigs * unit + current);
        return Math.max(0, Math.min(99, pct));
    }

    @JsonIgnore
    public boolean isFinished() {
        return "done".equals(status) || "failed".equals(status);
    }
}