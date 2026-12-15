package com.jeang.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文章评论实体，对应 comment 表
 * <p>
 * 只支持两级评论：parentId 为 null 表示一级评论，
 * 回复的 parentId 统一指向一级评论 id。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("comment")
public class Comment {

    @TableId(type = IdType.AUTO)
    private Long id;

    // 文章 id
    private Long articleId;

    // 评论人 id
    private Long userId;

    // 父评论 id，null 表示一级评论
    private Long parentId;

    // 评论内容
    private String content;

    // 评论时间
    private LocalDateTime createTime;
}
