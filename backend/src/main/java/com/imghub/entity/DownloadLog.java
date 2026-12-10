package com.imghub.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DownloadLog {
    private Long id;
    private Long imageId;
    /** 下载人；老数据可能为 null（功能上线前没有记录用户） */
    private Long userId;
    private String ip;
    private String quality;
    private LocalDateTime createdAt;
}