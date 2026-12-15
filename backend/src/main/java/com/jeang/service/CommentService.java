package com.jeang.service;

import com.jeang.pojo.dto.ArticleRecordsDTO;
import com.jeang.pojo.dto.CommentAddDTO;
import com.jeang.result.PageResult;

public interface CommentService {

    /**
     * 分页查询文章评论（一级评论分页，回复随一级评论返回）
     *
     * @param articleId 文章 id
     * @param pageNum   页码，从 1 开始
     * @param pageSize  每页条数
     * @return 评论分页结果；文章不存在或未公开时返回空分页
     */
    PageResult<ArticleRecordsDTO> listComments(Long articleId, Integer pageNum, Integer pageSize);

    /**
     * 发表评论或回复
     *
     * @param dto 文章 id、内容与可选父评论 id
     * @return 新增评论 id
     */
    Long addComment(CommentAddDTO dto);

    /**
     * 删除评论，仅评论作者本人可删除
     *
     * @param id 评论 id
     */
    void deleteComment(Long id);
}
