package com.jeang.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 收藏 / 取消收藏结果（X-06、X-07）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteResultVO {

    private Boolean favorited;

    private Long favoriteCount;
}
