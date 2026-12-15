package com.jeang.service;

import com.jeang.pojo.vo.FavoriteArticleVO;
import com.jeang.pojo.vo.FavoriteResultVO;
import com.jeang.pojo.vo.InteractionStatusVO;
import com.jeang.pojo.vo.LikeResultVO;
import com.jeang.result.PageResult;

public interface InteractionService {

    /**
     * 点赞，重复点赞幂等
     */
    LikeResultVO like(Long articleId);

    /**
     * 取消点赞，未点赞时也视为成功
     */
    LikeResultVO unlike(Long articleId);

    /**
     * 收藏，重复收藏幂等
     */
    FavoriteResultVO favorite(Long articleId);

    /**
     * 取消收藏，未收藏时也视为成功
     */
    FavoriteResultVO unfavorite(Long articleId);

    /**
     * 查询当前用户对文章的点赞、收藏状态与计数
     */
    InteractionStatusVO status(Long articleId);

    /**
     * 分页查询当前用户收藏的已发布文章摘要
     */
    PageResult<FavoriteArticleVO> favorites(Integer pageNum, Integer pageSize);
}
