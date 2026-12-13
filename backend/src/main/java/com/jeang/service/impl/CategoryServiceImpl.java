package com.jeang.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.jeang.constant.MessageConstant;
import com.jeang.context.BaseContext;
import com.jeang.exception.BusinessException;
import com.jeang.mapper.CategoryMapper;
import com.jeang.pojo.dto.CategoryAddDTO;
import com.jeang.pojo.dto.CategoryUpdateDTO;
import com.jeang.pojo.entity.Category;
import com.jeang.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    @Override
    public List<Category> listCategories() {
        Long currentId = BaseContext.getCurrentId();
        return categoryMapper.selectList(Wrappers.<Category>lambdaQuery()
                .eq(Category::getCreateUser, currentId));
    }

    @Override
    public Category getCategoryById(Long id) {
        return checkOwner(categoryMapper.selectById(id));
    }

    @Override
    public void addCategory(CategoryAddDTO dto) {
        Long currentId = BaseContext.getCurrentId();
        checkNameDuplicate(currentId, dto.getCategoryName(), null);

        Category category = new Category();
        BeanUtils.copyProperties(dto, category);
        category.setCreateUser(currentId);
        LocalDateTime now = LocalDateTime.now();
        category.setCreateTime(now);
        category.setUpdateTime(now);

        categoryMapper.insert(category);
        log.info("新增分类成功，id={}, name={}", category.getId(), category.getCategoryName());
    }

    @Override
    public void updateCategory(CategoryUpdateDTO dto) {
        Category category = checkOwner(categoryMapper.selectById(dto.getId()));
        checkNameDuplicate(category.getCreateUser(), dto.getCategoryName(), dto.getId());

        BeanUtils.copyProperties(dto, category);
        category.setUpdateTime(LocalDateTime.now());
        categoryMapper.updateById(category);
        log.info("更新分类成功，id={}", category.getId());
    }

    @Override
    public void deleteCategory(Long id) {
        checkOwner(categoryMapper.selectById(id));
        try {
            categoryMapper.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            // article.category_id 有外键指向 category
            log.warn("删除分类失败，分类下仍有文章，id={}", id);
            throw new BusinessException(MessageConstant.CATEGORY_HAS_ARTICLE);
        }
        log.info("删除分类成功，id={}", id);
    }

    /**
     * 校验同一用户下分类名是否重复
     *
     * @param excludeId 更新时排除自身，新增时传 null
     */
    private void checkNameDuplicate(Long createUser, String categoryName, Long excludeId) {
        boolean duplicated = categoryMapper.exists(Wrappers.<Category>lambdaQuery()
                .eq(Category::getCreateUser, createUser)
                .eq(Category::getCategoryName, categoryName)
                .ne(excludeId != null, Category::getId, excludeId));
        if (duplicated) {
            throw new BusinessException(MessageConstant.CATEGORY_NAME_EXISTS);
        }
    }

    /**
     * 校验分类存在且属于当前登录用户
     */
    private Category checkOwner(Category category) {
        if (category == null) {
            throw new BusinessException(MessageConstant.CATEGORY_NOT_FOUND);
        }
        if (!Objects.equals(category.getCreateUser(), BaseContext.getCurrentId())) {
            throw new BusinessException(MessageConstant.CATEGORY_NO_PERMISSION);
        }
        return category;
    }
}
