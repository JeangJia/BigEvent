package com.jeang.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jeang.constant.MessageConstant;
import com.jeang.context.BaseContext;
import com.jeang.exception.BusinessException;
import com.jeang.mapper.ArticleFavoriteMapper;
import com.jeang.mapper.ArticleLikeMapper;
import com.jeang.mapper.ArticleMapper;
import com.jeang.pojo.entity.Article;
import com.jeang.pojo.entity.ArticleFavorite;
import com.jeang.pojo.entity.ArticleLike;
import com.jeang.pojo.vo.FavoriteArticleVO;
import com.jeang.pojo.vo.FavoriteResultVO;
import com.jeang.pojo.vo.InteractionStatusVO;
import com.jeang.pojo.vo.LikeResultVO;
import com.jeang.result.PageResult;
import com.jeang.service.InteractionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class InteractionServiceImpl implements InteractionService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final String STATE_PUBLISHED = "已发布";

    private final ArticleMapper articleMapper;
    private final ArticleLikeMapper articleLikeMapper;
    private final ArticleFavoriteMapper articleFavoriteMapper;

    @Override
    public LikeResultVO like(Long articleId) {
        requirePublishedArticle(articleId);
        Long userId = BaseContext.getCurrentId();
        boolean exists = articleLikeMapper.exists(Wrappers.<ArticleLike>lambdaQuery()
                .eq(ArticleLike::getArticleId, articleId)
                .eq(ArticleLike::getUserId, userId));
        if (!exists) {
            ArticleLike like = new ArticleLike();
            like.setArticleId(articleId);
            like.setUserId(userId);
            like.setCreateTime(LocalDateTime.now());
            try {
                articleLikeMapper.insert(like);
            } catch (DuplicateKeyException e) {
                // 并发重复点赞，唯一键 uk_like_article_user 兜底，按幂等成功处理
                log.debug("重复点赞已忽略，articleId={}, userId={}", articleId, userId);
            }
        }
        return new LikeResultVO(true, countLikes(articleId));
    }

    @Override
    public LikeResultVO unlike(Long articleId) {
        requirePublishedArticle(articleId);
        Long userId = BaseContext.getCurrentId();
        articleLikeMapper.delete(Wrappers.<ArticleLike>lambdaQuery()
                .eq(ArticleLike::getArticleId, articleId)
                .eq(ArticleLike::getUserId, userId));
        return new LikeResultVO(false, countLikes(articleId));
    }

    @Override
    public FavoriteResultVO favorite(Long articleId) {
        requirePublishedArticle(articleId);
        Long userId = BaseContext.getCurrentId();
        boolean exists = articleFavoriteMapper.exists(Wrappers.<ArticleFavorite>lambdaQuery()
                .eq(ArticleFavorite::getArticleId, articleId)
                .eq(ArticleFavorite::getUserId, userId));
        if (!exists) {
            ArticleFavorite favorite = new ArticleFavorite();
            favorite.setArticleId(articleId);
            favorite.setUserId(userId);
            favorite.setCreateTime(LocalDateTime.now());
            try {
                articleFavoriteMapper.insert(favorite);
            } catch (DuplicateKeyException e) {
                // 并发重复收藏，唯一键 uk_fav_article_user 兜底，按幂等成功处理
                log.debug("重复收藏已忽略，articleId={}, userId={}", articleId, userId);
            }
        }
        return new FavoriteResultVO(true, countFavorites(articleId));
    }

    @Override
    public FavoriteResultVO unfavorite(Long articleId) {
        requirePublishedArticle(articleId);
        Long userId = BaseContext.getCurrentId();
        articleFavoriteMapper.delete(Wrappers.<ArticleFavorite>lambdaQuery()
                .eq(ArticleFavorite::getArticleId, articleId)
                .eq(ArticleFavorite::getUserId, userId));
        return new FavoriteResultVO(false, countFavorites(articleId));
    }

    @Override
    public InteractionStatusVO status(Long articleId) {
        requirePublishedArticle(articleId);
        Long userId = BaseContext.getCurrentId();
        boolean liked = articleLikeMapper.exists(Wrappers.<ArticleLike>lambdaQuery()
                .eq(ArticleLike::getArticleId, articleId)
                .eq(ArticleLike::getUserId, userId));
        boolean favorited = articleFavoriteMapper.exists(Wrappers.<ArticleFavorite>lambdaQuery()
                .eq(ArticleFavorite::getArticleId, articleId)
                .eq(ArticleFavorite::getUserId, userId));
        return new InteractionStatusVO(liked, favorited, countLikes(articleId), countFavorites(articleId));
    }

    @Override
    public PageResult<FavoriteArticleVO> favorites(Integer pageNum, Integer pageSize) {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? DEFAULT_PAGE_SIZE : Math.min(pageSize, MAX_PAGE_SIZE);

        Page<FavoriteArticleVO> page = articleFavoriteMapper.selectFavoriteArticles(
                new Page<>(safePageNum, safePageSize), BaseContext.getCurrentId());
        return new PageResult<>(
                page.getTotal(),
                page.getPages(),
                (int) page.getCurrent(),
                (int) page.getSize(),
                page.getRecords());
    }

    /**
     * 文章必须存在且已发布，游客/登录用户都只能对公开文章互动
     */
    private Article requirePublishedArticle(Long articleId) {
        if (articleId == null) {
            throw new BusinessException(MessageConstant.ARTICLE_ID_EMPTY);
        }
        Article article = articleMapper.selectById(articleId);
        if (article == null || !STATE_PUBLISHED.equals(article.getState())) {
            throw new BusinessException(MessageConstant.ARTICLE_NOT_PUBLIC);
        }
        return article;
    }

    private Long countLikes(Long articleId) {
        return articleLikeMapper.selectCount(Wrappers.<ArticleLike>lambdaQuery()
                .eq(ArticleLike::getArticleId, articleId));
    }

    private Long countFavorites(Long articleId) {
        return articleFavoriteMapper.selectCount(Wrappers.<ArticleFavorite>lambdaQuery()
                .eq(ArticleFavorite::getArticleId, articleId));
    }
}
