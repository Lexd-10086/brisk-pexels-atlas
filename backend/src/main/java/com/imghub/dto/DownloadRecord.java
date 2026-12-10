package com.imghub.dto;

import lombok.Data;
import java.time.LocalDateTime;

/** 后台「下载记录」一行：谁、下了哪张图、什么规格、什么时候 */
@Data
public class DownloadRecord {
    private Long id;
    private Long imageId;
    private String title;
    private String urlSmall;
    private Long userId;
    private String username;
    private String quality;
    /** IP 只落库做审计，不返回给前端 */
    private LocalDateTime createdAt;
}