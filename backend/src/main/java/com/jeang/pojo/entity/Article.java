package com.jeang.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jeang.pojo.dto.ArticleRecordsDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("article")
public class Article {

    private Long id;

    // 标题
    private String title;

    // 内容
    private String content;

    // 封面图片
    private String coverImg;

    /**
     * 只能是“已发布”或“草稿”，由 DTO 校验
     */
    private String state;

    // 分类id
    private Long categoryId;

    // 创建人id
    private Long createUser;

    // 浏览量
    private Long viewCount;

    // 点赞量，非表字段，由互动模块按需聚合填充
    @TableField(exist = false)
    private Long likedCound;

    // 收藏量，非表字段，由互动模块按需聚合填充
    @TableField(exist = false)
    private Long collectionCount;

    // 评论量，非表字段，由评论模块按需聚合填充
    @TableField(exist = false)
    private Long commentCount;

    // 评论列表，非表字段，评论数据存放在 comment 表
    @TableField(exist = false)
    private List<ArticleRecordsDTO> comment;

    // 创建时间
    private LocalDateTime createTime;

    // 修改时间
    private LocalDateTime updateTime;
}
