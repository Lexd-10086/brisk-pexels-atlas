package com.imghub.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.imghub.entity.Category;
import com.imghub.mapper.CategoryMapper;
import com.imghub.mapper.ImageMapper;
import com.imghub.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private ImageMapper imageMapper;

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

    private static final String CACHE_KEY = "categories:all";

    @Override
    public List<Category> getAllCategories() {
        if (redisTemplate != null) {
            try {
                String cached = redisTemplate.opsForValue().get(CACHE_KEY);
                if (cached != null) {
                    return objectMapper.readValue(cached, new TypeReference<List<Category>>() {
                    });
                }
            } catch (Exception e) {
                log.warn("Cache read error: {}", e.getMessage());
            }
        }

        List<Category> list = categoryMapper.findAllEnabled();
        if (redisTemplate != null) {
            try {
                redisTemplate.opsForValue().set(CACHE_KEY, objectMapper.writeValueAsString(list), 1, TimeUnit.HOURS);
            } catch (Exception e) {
                log.warn("Cache write error: {}", e.getMessage());
            }
        }
        return list;
    }

    @Override
    public List<Category> getAllCategoriesAdmin() {
        return categoryMapper.findAll();
    }

    @Override
    public void addCategory(Category category) {
        checkName(category.getName(), null);
        if (category.getStatus() == null)
            category.setStatus(1);
        if (category.getSort() == null)
            category.setSort(0);
        if (category.getNameEn() == null || category.getNameEn().isBlank())
            category.setNameEn(category.getName());
        categoryMapper.insert(category);
        clearCache();
    }

    @Override
    public void updateCategory(Category category) {
        checkName(category.getName(), category.getId());
        categoryMapper.update(category);
        clearCache();
    }

    /**
     * 删除分类前必须先确认分类下没有图片。
     * 以前这里只 delete 一行，留下 category_id 指向不存在分类的孤儿图片。
     */
    @Override
    public void deleteCategory(Long id) {
        Category category = categoryMapper.findById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        long count = imageMapper.countByCategoryId(id);
        if (count > 0) {
            throw new RuntimeException("「" + category.getName() + "」下还有 " + count
                    + " 张图片，请先把图片移到其他分类或删除图片，再删除分类");
        }
        categoryMapper.deleteById(id);
        clearCache();
    }

    private void checkName(String name, Long excludeId) {
        if (name == null || name.isBlank()) {
            throw new RuntimeException("分类名称不能为空");
        }
        for (Category c : categoryMapper.findAll()) {
            if (c.getName().equals(name.trim()) && (excludeId == null || !c.getId().equals(excludeId))) {
                throw new RuntimeException("分类「" + name + "」已存在");
            }
        }
    }

    private void clearCache() {
        if (redisTemplate != null) {
            try { redisTemplate.delete(CACHE_KEY); } catch (Exception e) { log.warn("Cache clear error: {}", e.getMessage()); }
        }
    }
}