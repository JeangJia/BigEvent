package com.jeang.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文章出参，带分类名称与作者名，避免前端再查一次
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleVO {

    private Long id;

    private String title;

    private String content;

    private String coverImg;

    private String state;

    private Long categoryId;

    /**
     * 分类名称，由 Service 批量补齐
     */
    private String categoryName;

    private Long createUser;

    /**
     * 作者昵称，昵称为空时用用户名
     */
    private String authorName;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
