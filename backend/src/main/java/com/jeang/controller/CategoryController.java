package com.jeang.controller;

import com.jeang.constant.MessageConstant;
import com.jeang.pojo.dto.CategoryAddDTO;
import com.jeang.pojo.dto.CategoryUpdateDTO;
import com.jeang.pojo.entity.Category;
import com.jeang.result.Result;
import com.jeang.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/category")
@Tag(name = "分类管理")
@Slf4j
@RequiredArgsConstructor
@Validated
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 获取当前用户的分类列表
     *
     * @return 分类列表
     */
    @GetMapping
    @Operation(summary = "获取所有分类")
    public Result<List<Category>> listCategories() {
        log.info("获取所有分类");
        return Result.success(categoryService.listCategories());
    }

    /**
     * 获取分类详情
     *
     * @param id 分类 id
     * @return 分类详情
     */
    @GetMapping("/detail")
    @Operation(summary = "获取分类详情")
    public Result<Category> getCategoryById(@RequestParam("id") Long id) {
        log.info("获取分类详情: {}", id);
        return Result.success(categoryService.getCategoryById(id));
    }

    /**
     * 添加分类
     *
     * @param dto 分类名称与别名
     * @return 添加结果
     */
    @PostMapping
    @Operation(summary = "添加分类")
    public Result<Void> addCategory(@Valid @RequestBody CategoryAddDTO dto) {
        log.info("添加分类: {}", dto);
        categoryService.addCategory(dto);
        return Result.successMsg(MessageConstant.CATEGORY_ADD_SUCCESS);
    }

    /**
     * 更新分类
     *
     * @param dto 分类 id、名称与别名
     * @return 更新结果
     */
    @PutMapping
    @Operation(summary = "更新分类")
    public Result<Void> updateCategory(@Valid @RequestBody CategoryUpdateDTO dto) {
        log.info("更新分类: {}", dto);
        categoryService.updateCategory(dto);
        return Result.successMsg(MessageConstant.CATEGORY_UPDATE_SUCCESS);
    }

    /**
     * 删除分类
     *
     * @param id 分类 id
     * @return 删除结果
     */
    @DeleteMapping
    @Operation(summary = "删除分类")
    public Result<Void> deleteCategory(@RequestParam("id") Long id) {
        log.info("删除分类: {}", id);
        categoryService.deleteCategory(id);
        return Result.successMsg(MessageConstant.CATEGORY_DELETE_SUCCESS);
    }
}
