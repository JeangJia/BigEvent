package com.jeang.pojo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 点赞 / 收藏入参（X-04、X-06）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InteractionDTO {

    @NotNull(message = "文章id不能为空")
    private Long articleId;
}
