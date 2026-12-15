package com.jeang.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 点赞 / 取消点赞结果（X-04、X-05）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LikeResultVO {

    private Boolean liked;

    private Long likeCount;
}
