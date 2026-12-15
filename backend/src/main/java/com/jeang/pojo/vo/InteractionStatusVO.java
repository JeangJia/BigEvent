package com.jeang.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 当前用户对文章的互动状态（X-08）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InteractionStatusVO {

    private Boolean liked;

    private Boolean favorited;

    private Long likeCount;

    private Long favoriteCount;
}
