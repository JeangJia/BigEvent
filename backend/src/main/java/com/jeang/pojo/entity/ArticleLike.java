package com.jeang.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文章点赞实体，对应 article_like 表
 * <p>
 * (article_id, user_id) 唯一，保证重复点赞幂等。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("article_like")
public class ArticleLike {

    @TableId(type = IdType.AUTO)
    private Long id;

    // 文章 id
    private Long articleId;

    // 点赞人 id
    private Long userId;

    // 点赞时间
    private LocalDateTime createTime;
}
