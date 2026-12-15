package com.jeang.pojo.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论记录 DTO，用于评论列表（X-01）的一级评论与回复
 * <p>
 * Java 字段保持 userName / replyList，序列化时按接口文档输出 username / replies / parentId。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ArticleRecordsDTO {

    // 评论 id
    private Long id;

    // 文章 id
    private Long articleId;

    // 评论内容
    private String content;

    // 评论人 id
    private Long userId;

    // 评论人昵称（昵称为空时取用户名）
    @JsonProperty("username")
    private String userName;

    // 评论人头像
    private String userPic;

    // 评论时间
    private LocalDateTime createTime;

    // 父评论 id，一级评论为 null 时不参与序列化
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long parentId;

    // 回复列表，一级评论返回其回复，回复自身的 replyList 恒为空数组
    @JsonProperty("replies")
    private List<ArticleRecordsDTO> replyList;
}
