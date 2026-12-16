package com.jeang.service;

import com.jeang.pojo.dto.ArticleAddDTO;
import com.jeang.pojo.dto.ArticleStateDTO;
import com.jeang.pojo.dto.ArticleUpdateDTO;
import com.jeang.pojo.vo.ArticleVO;
import com.jeang.result.PageResult;

import java.util.List;

public interface ArticleService {

    /**
     * 新增文章，会校验分类是否属于当前用户
     */
    void addArticle(ArticleAddDTO dto);

    /**
     * 分页查询当前用户的文章
     *
     * @param pageNum    页码，从 1 开始
     * @param pageSize   每页条数
     * @param categoryId 分类筛选，可为空
     * @param state      状态筛选，可为空
     */
    PageResult<ArticleVO> listArticles(Integer pageNum, Integer pageSize, Long categoryId, String state);

    /**
     * 分页查询所有用户已发布的文章（广场/首页用）
     *
     * @param pageNum    页码，从 1 开始
     * @param pageSize   每页条数
     * @param categoryId 分类筛选，可为空
     * @param keyword    关键词，匹配标题、内容或作者名，可为空
     */
    PageResult<ArticleVO> listAllArticles(Integer pageNum, Integer pageSize, Long categoryId, String keyword);

    /**
     * 查询文章详情，不存在或不属于当前用户时抛 BusinessException
     */
    ArticleVO getArticleById(Long id);

    /**
     * 更新文章，会校验文章归属与分类归属
     */
    void updateArticle(ArticleUpdateDTO dto);

    /**
     * 删除文章，会校验归属
     */
    void deleteArticle(Long id);

    /**
     * 更新文章状态
     */
    void updateArticleState(ArticleStateDTO dto);

    /**
     * 批量删除当前用户的文章
     *
     * @param ids 文章 id 列表
     * @return 实际删除的条数
     */
    int batchDeleteArticles(List<Long> ids);
}
