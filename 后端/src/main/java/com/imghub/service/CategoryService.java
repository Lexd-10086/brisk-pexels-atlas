package com.imghub.service;

import com.imghub.entity.Category;
import java.util.List;

public interface CategoryService {
    List<Category> getAllCategories();
    List<Category> getAllCategoriesAdmin();
    void addCategory(Category category);
    void updateCategory(Category category);
    void deleteCategory(Long id);
}
