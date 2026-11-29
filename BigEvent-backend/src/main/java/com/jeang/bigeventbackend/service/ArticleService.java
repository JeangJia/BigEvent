package com.jeang.bigeventbackend.service;

import com.jeang.bigeventbackend.pojo.Article;
import com.jeang.bigeventbackend.pojo.PageResult;
import com.jeang.bigeventbackend.pojo.Result;

import java.util.List;

public interface ArticleService {
    Result<String> add(Article article);

    boolean delete(Integer id);

    Result<String> update(Article article);

    Article findById(Integer id);

    PageResult<Article> list(Integer pageNum, Integer pageSize, Integer categoryId, String state);

    List<Article> listAll();
}
