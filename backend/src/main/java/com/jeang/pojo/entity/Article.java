package com.jeang.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("article")
public class Article {

    private Long id;

    private String title;

    private String content;

    private String coverImg;

    /**
     * 只能是“已发布”或“草稿”，由 DTO 校验
     */
    private String state;

    private Long categoryId;

    private Long createUser;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
