package com.imghub.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Category {
    private Long id;
    private String name;
    private String nameEn;
    private String icon;
    private Integer sort;
    private Integer status;
    private LocalDateTime createdAt;
}
