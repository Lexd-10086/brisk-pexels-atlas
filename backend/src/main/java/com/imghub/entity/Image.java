package com.imghub.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Image {
    private Long id;
    private String pexelsId;
    private String title;
    private String photographer;
    private String photographerUrl;
    private Integer width;
    private Integer height;
    private String urlOriginal;
    private String urlLarge;
    private String urlMedium;
    private String urlSmall;
    private String avgColor;
    private Long categoryId;
    private String tags;
    private Integer downloadCount;
    private Integer viewCount;
    private Integer status;
    private Integer source;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
