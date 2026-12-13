package com.jeang.pojo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ArticleStateDTO {
    @NotNull(message = "文章id不能为空")
    private Long id;

    @NotNull(message = "状态不能为空")
    @Pattern(regexp = "已发布|草稿", message = "状态只能是：已发布 或 草稿")
    private String state;
}
