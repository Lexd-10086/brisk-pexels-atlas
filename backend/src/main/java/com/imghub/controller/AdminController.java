package com.imghub.controller;

import com.imghub.dto.DownloadRecord;
import com.imghub.dto.ImageQueryDTO;
import com.imghub.dto.LoginDTO;
import com.imghub.dto.PageResult;
import com.imghub.dto.R;
import com.imghub.entity.Category;
import com.imghub.mapper.DownloadLogMapper;
import com.imghub.mapper.ImageMapper;
import com.imghub.service.AdminService;
import com.imghub.service.CategoryService;
import com.imghub.service.ImageService;
import com.imghub.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ImageService imageService;

    @Autowired
    private ImageMapper imageMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private DownloadLogMapper downloadLogMapper;

    @PostMapping("/login")
    public R<?> login(@RequestBody LoginDTO loginDTO) {
        return R.ok(adminService.login(loginDTO));
    }

    /** 首页点 10 次 logo、敲 admin 拿到的当日密钥，直接换后台 token */
    @PostMapping("/login-by-key")
    public R<?> loginByKey(@RequestBody(required = false) Map<String, String> body) {
        return R.ok(adminService.loginByKey(body != null ? body.get("key") : null));
    }

    @GetMapping("/stats")
    public R<?> stats() {
        Map<String, Object> stats = new LinkedHashMap<>(adminService.getStats());
        stats.putAll(userService.getUserStats());
        return R.ok(stats);
    }

    // ---------------- 图片 ----------------

    @GetMapping("/images")
    public R<?> imageList(ImageQueryDTO query) {
        return R.ok(imageService.getImageList(query));
    }

    @PutMapping("/images/{id}/status")
    public R<?> updateImageStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        imageMapper.updateStatus(id, body.get("status"));
        // 前台列表/详情缓存必须一起失效，否则改完要等 10-30 分钟才看得到
        imageService.clearImageCache();
        return R.ok();
    }

    @DeleteMapping("/images/{id}")
    public R<?> deleteImage(@PathVariable Long id) {
        imageMapper.deleteById(id);
        imageService.clearImageCache();
        return R.ok();
    }

    // ---------------- 分类 ----------------

    @GetMapping("/categories")
    public R<?> categoryList() {
        List<Category> categories = categoryService.getAllCategoriesAdmin();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Category c : categories) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", c.getId());
            item.put("name", c.getName());
            item.put("nameEn", c.getNameEn());
            item.put("icon", c.getIcon());
            item.put("sort", c.getSort());
            item.put("status", c.getStatus());
            item.put("createdAt", c.getCreatedAt());
            item.put("imageCount", imageMapper.countByCategoryId(c.getId()));
            result.add(item);
        }
        return R.ok(result);
    }

    @PostMapping("/categories")
    public R<?> addCategory(@RequestBody Category category) {
        categoryService.addCategory(category);
        return R.ok();
    }

    @PutMapping("/categories/{id}")
    public R<?> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryService.updateCategory(category);
        return R.ok();
    }

    @DeleteMapping("/categories/{id}")
    public R<?> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return R.ok();
    }

    // ---------------- 用户 ----------------

    @GetMapping("/users")
    public R<?> userList(@RequestParam(required = false) String keyword,
                         @RequestParam(required = false) Integer status,
                         @RequestParam(defaultValue = "1") int page,
                         @RequestParam(defaultValue = "20") int size) {
        return R.ok(userService.pageUsers(keyword, status, page, size));
    }

    @PutMapping("/users/{id}/status")
    public R<?> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        userService.updateStatus(id, body.get("status"));
        return R.ok();
    }

    @DeleteMapping("/users/{id}")
    public R<?> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return R.ok();
    }

    // ---------------- 下载记录 ----------------

    /**
     * 谁下载了哪张图。imageId 用于从图片管理页点进来只看某张图；
     * keyword 同时匹配图片标题和用户名；today=1 只看今天。
     */
    @GetMapping("/downloads")
    public R<?> downloadList(@RequestParam(required = false) Long imageId,
                             @RequestParam(required = false) String keyword,
                             @RequestParam(required = false) Integer today,
                             @RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "20") int size) {
        if (page < 1) page = 1;
        if (size < 1 || size > 100) size = 20;
        List<DownloadRecord> list = downloadLogMapper.queryList(imageId, keyword, today, (page - 1) * size, size);
        long total = downloadLogMapper.countList(imageId, keyword, today);
        return R.ok(new PageResult<>(list, total, page, size));
    }
}