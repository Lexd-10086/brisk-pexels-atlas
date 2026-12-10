package com.imghub.controller;

import com.imghub.dto.R;
import com.imghub.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public R<?> list() {
        return R.ok(categoryService.getAllCategories());
    }
}
