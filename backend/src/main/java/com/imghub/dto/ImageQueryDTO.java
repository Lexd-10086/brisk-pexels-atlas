package com.imghub.dto;

import lombok.Data;

@Data
public class ImageQueryDTO {
    private Integer page = 1;
    private Integer size = 20;
    private String keyword;
    private Long categoryId;
    private String sort;
    private Integer status;
}
