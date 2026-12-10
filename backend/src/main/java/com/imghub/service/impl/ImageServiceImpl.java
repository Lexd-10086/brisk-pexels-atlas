package com.imghub.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.imghub.dto.ImageQueryDTO;
import com.imghub.dto.PageResult;
import com.imghub.entity.DownloadLog;
import com.imghub.entity.Image;
import com.imghub.mapper.DownloadLogMapper;
import com.imghub.mapper.ImageMapper;
import com.imghub.service.ImageService;
import com.imghub.util.IpUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class ImageServiceImpl implements ImageService {

    @Autowired
    private ImageMapper imageMapper;

    @Autowired
    private DownloadLogMapper downloadLogMapper;

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    @Autowired
    private IpUtil ipUtil;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

    @Override
    public PageResult<Image> getImageList(ImageQueryDTO query) {
        if (query.getPage() == null || query.getPage() < 1) query.setPage(1);
        if (query.getSize() == null || query.getSize() < 1) query.setSize(20);

        String cacheKey = "images:list:" + DigestUtils.md5DigestAsHex(
                (query.getKeyword() + query.getCategoryId() + query.getSort()
                        + query.getPage() + query.getSize() + query.getStatus()).getBytes()
        );

        if (redisTemplate != null) {
            try {
                String cached = redisTemplate.opsForValue().get(cacheKey);
                if (cached != null) {
                    return objectMapper.readValue(cached, new TypeReference<PageResult<Image>>() {});
                }
            } catch (Exception e) {
                log.warn("Cache read error: {}", e.getMessage());
            }
        }

        int offset = (query.getPage() - 1) * query.getSize();
        List<Image> list = imageMapper.queryList(
                query.getKeyword(), query.getCategoryId(), query.getStatus(),
                query.getSort(), offset, query.getSize()
        );
        long total = imageMapper.countList(query.getKeyword(), query.getCategoryId(), query.getStatus());
        PageResult<Image> result = new PageResult<>(list, total, query.getPage(), query.getSize());

        if (redisTemplate != null) {
            try {
                redisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(result), 10, TimeUnit.MINUTES);
            } catch (Exception e) {
                log.warn("Cache write error: {}", e.getMessage());
            }
        }
        return result;
    }

    @Override
    public Image getImageById(Long id) {
        String cacheKey = "images:detail:" + id;
        if (redisTemplate != null) {
            try {
                String cached = redisTemplate.opsForValue().get(cacheKey);
                if (cached != null) {
                    Image img = objectMapper.readValue(cached, Image.class);
                    imageMapper.incrementViewCount(id);
                    return img;
                }
            } catch (Exception e) {
                log.warn("Cache read error: {}", e.getMessage());
            }
        }

        Image image = imageMapper.findById(id);
        if (image != null) {
            imageMapper.incrementViewCount(id);
            if (redisTemplate != null) {
                try {
                    redisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(image), 30, TimeUnit.MINUTES);
                } catch (Exception e) {
                    log.warn("Cache write error: {}", e.getMessage());
                }
            }
        }
        return image;
    }

    @Override
    public List<Image> getRandomImages(int size) {
        if (size <= 0 || size > 50) size = 10;
        return imageMapper.findRandom(size);
    }

    @Override
    public Map<String, Object> downloadImage(Long id, String quality, HttpServletRequest request, Long userId) {
        Image image = imageMapper.findById(id);
        if (image == null) throw new RuntimeException("图片不存在");

        if (quality == null || quality.isBlank()) quality = "large";

        String url;
        switch (quality) {
            case "original" -> url = image.getUrlOriginal();
            case "medium"   -> url = image.getUrlMedium();
            default         -> url = image.getUrlLarge();
        }

        imageMapper.incrementDownloadCount(id);

        DownloadLog logEntry = new DownloadLog();
        logEntry.setImageId(id);
        logEntry.setUserId(userId);
        logEntry.setIp(ipUtil.getIp(request));
        logEntry.setQuality(quality);
        downloadLogMapper.insert(logEntry);

        if (redisTemplate != null) {
            try { redisTemplate.delete("images:detail:" + id); } catch (Exception e) { log.warn("Cache delete error: {}", e.getMessage()); }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("url", url);
        return result;
    }

    @Override
    public void clearImageCache() {
        if (redisTemplate == null) return;
        List<String> batch = new ArrayList<>();
        try (Cursor<String> cursor = redisTemplate.scan(
                ScanOptions.scanOptions().match("images:*").count(200).build())) {
            while (cursor.hasNext()) {
                batch.add(cursor.next());
                if (batch.size() >= 500) {
                    redisTemplate.delete(batch);
                    batch.clear();
                }
            }
        } catch (Exception e) {
            log.warn("Cache scan error: {}", e.getMessage());
        }
        if (!batch.isEmpty()) {
            try {
                redisTemplate.delete(batch);
            } catch (Exception e) {
                log.warn("Cache delete error: {}", e.getMessage());
            }
        }
    }

    @Override
    public List<Image> getRelatedImages(Long id) {
        Image image = imageMapper.findById(id);
        if (image == null) return List.of();
        return imageMapper.findRelated(image.getCategoryId(), id);
    }
}
