package com.jeang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jeang.pojo.entity.ArticleFavorite;
import com.jeang.pojo.vo.FavoriteArticleVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ArticleFavoriteMapper extends BaseMapper<ArticleFavorite> {

    /**
     * 分页查询当前用户收藏的已发布文章摘要，按收藏时间倒序
     * <p>
     * 在 SQL 层过滤已删除/草稿文章，避免先分页再过滤导致 total、pages 不准确。
     */
    @Select("""
            SELECT a.id,
                   a.title,
                   a.cover_img,
                   c.category_name,
                   COALESCE(NULLIF(TRIM(u.nickname), ''), u.username, '') AS create_user_name,
                   a.update_time
            FROM article_favorite f
            JOIN article a ON a.id = f.article_id
            LEFT JOIN category c ON c.id = a.category_id
            LEFT JOIN `user` u ON u.id = a.create_user
            WHERE f.user_id = #{userId}
              AND a.state = '已发布'
            ORDER BY f.create_time DESC, f.id DESC
            """)
    Page<FavoriteArticleVO> selectFavoriteArticles(Page<FavoriteArticleVO> page, @Param("userId") Long userId);
}
