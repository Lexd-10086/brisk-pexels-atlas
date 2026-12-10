package com.imghub.service;

import com.imghub.dto.ImageQueryDTO;
import com.imghub.dto.PageResult;
import com.imghub.entity.Image;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.Map;

public interface ImageService {
    PageResult<Image> getImageList(ImageQueryDTO query);
    Image getImageById(Long id);
    List<Image> getRandomImages(int size);
    Map<String, Object> downloadImage(Long id, String quality, HttpServletRequest request, Long userId);
    List<Image> getRelatedImages(Long id);

    /** 清掉列表 + 详情缓存（后台改状态、删图、同步后调用） */
    void clearImageCache();
}