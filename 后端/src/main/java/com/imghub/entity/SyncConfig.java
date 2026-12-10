package com.imghub.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SyncConfig {
    private Long id;
    private Long categoryId;
    private String query;
    private Integer perPage;
    /** 上一次抓到了第几页，下次从下一页接着抓，避免每次都抓同一批 */
    private Integer lastPage;
    private Integer enabled;
    private LocalDateTime lastSyncAt;
}
