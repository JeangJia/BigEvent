package com.jeang.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 我的收藏文章摘要（X-09）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteArticleVO {

    private Long id;

    private String title;

    private String coverImg;

    private String categoryName;

    /**
     * 作者展示名，昵称优先，其次用户名
     */
    private String createUserName;

    private LocalDateTime updateTime;
}
