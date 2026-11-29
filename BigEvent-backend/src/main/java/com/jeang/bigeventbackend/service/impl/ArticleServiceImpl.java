package com.jeang.bigeventbackend.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jeang.bigeventbackend.mapper.ArticleMapper;
import com.jeang.bigeventbackend.mapper.CategoryMapper;
import com.jeang.bigeventbackend.pojo.Article;
import com.jeang.bigeventbackend.pojo.PageResult;
import com.jeang.bigeventbackend.pojo.Result;
import com.jeang.bigeventbackend.service.ArticleService;
import com.jeang.bigeventbackend.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ArticleServiceImpl implements ArticleService {
    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public Result<String> add(Article article) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer createUser = (Integer) map.get("id");
        // 分类必须存在且属于当前用户，否则会撞外键约束、也可能挂到别人的分类下
        if (categoryMapper.findById(article.getCategoryId(), createUser) == null) {
            return Result.error("分类不存在或无权使用");
        }
        article.setCreateUser(createUser);
        articleMapper.add(article);
        return Result.success("添加成功");
    }

    @Override
    public boolean delete(Integer id) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer createUser = (Integer) map.get("id");
        return articleMapper.delete(createUser, id);
    }

    @Override
    public Result<String> update(Article article) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer createUser = (Integer) map.get("id");
        // 允许调整分类，但同样只能选自己的分类
        if (categoryMapper.findById(article.getCategoryId(), createUser) == null) {
            return Result.error("分类不存在或无权使用");
        }
        article.setCreateUser(createUser);
        if (!articleMapper.update(article)) {
            return Result.error("文章不存在或无权修改");
        }
        return Result.success("修改成功");
    }

    @Override
    public Article findById(Integer id) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer createUser = (Integer) map.get("id");
        return articleMapper.findById(id, createUser);
    }

    @Override
    public PageResult<Article> list(Integer pageNum, Integer pageSize, Integer categoryId, String state) {
        Page<Article> page = new Page<>(pageNum, pageSize);
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer createUser = (Integer) map.get("id");
        IPage<Article> result = articleMapper.list(page, createUser, categoryId, state);
        return new PageResult<>(result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    @Override
    public List<Article> listAll() {
        return articleMapper.getAll();
    }
}
