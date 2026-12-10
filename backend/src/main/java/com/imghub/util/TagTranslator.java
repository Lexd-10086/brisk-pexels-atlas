package com.imghub.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 标签中英映射：启动时加载 classpath 下的 tag-zh-mapping.json，
 * 将 Pexels 返回的英文标签翻译为中文，未命中则保留原文。
 */
@Component
@Slf4j
public class TagTranslator {

    private static final String RESOURCE = "tag-zh-mapping.json";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private Map<String, String> mapping = Collections.emptyMap();

    @PostConstruct
    public void load() {
        try (InputStream in = new ClassPathResource(RESOURCE).getInputStream()) {
            mapping = objectMapper.readValue(in, new TypeReference<HashMap<String, String>>() {});
            log.info("TagTranslator loaded {} entries from {}", mapping.size(), RESOURCE);
        } catch (Exception e) {
            log.warn("TagTranslator failed to load {}: {}", RESOURCE, e.getMessage());
        }
    }

    /** 翻译单个标签；未命中返回原文 */
    public String translate(String tag) {
        if (tag == null) {
            return null;
        }
        String key = tag.trim().toLowerCase();
        String zh = mapping.get(key);
        return (zh != null && !zh.isBlank()) ? zh : tag.trim();
    }
}
