package com.jeang.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文章收藏实体，对应 article_favorite 表
 * <p>
 * (article_id, user_id) 唯一，保证重复收藏幂等。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("article_favorite")
public class ArticleFavorite {

    @TableId(type = IdType.AUTO)
    private Long id;

    // 文章 id
    private Long articleId;

    // 收藏人 id
    private Long userId;

    // 收藏时间
    private LocalDateTime createTime;
}
