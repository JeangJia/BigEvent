package com.jeang.service;

import com.jeang.pojo.dto.CategoryAddDTO;
import com.jeang.pojo.dto.CategoryUpdateDTO;
import com.jeang.pojo.entity.Category;

import java.util.List;

public interface CategoryService {

    /**
     * 获取当前用户的所有分类
     */
    List<Category> listCategories();

    /**
     * 获取分类详情，不存在或不属于当前用户时抛 BusinessException
     */
    Category getCategoryById(Long id);

    /**
     * 添加分类
     */
    void addCategory(CategoryAddDTO dto);

    /**
     * 更新分类，会校验归属
     */
    void updateCategory(CategoryUpdateDTO dto);

    /**
     * 删除分类，会校验归属；分类下还有文章时不允许删除
     */
    void deleteCategory(Long id);
}
