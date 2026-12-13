package com.jeang.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ArticleUpdateDTO {

    @NotNull(message = "文章id不能为空")
    private Long id;

    @NotBlank(message = "标题不能为空")
    @Size(max = 30, message = "标题不能超过 30 个字符")
    private String title;

    @NotBlank(message = "内容不能为空")
    @Size(max = 10000, message = "内容不能超过 10000 个字符")
    private String content;

    @URL(message = "封面图片地址不合法")
    @Size(max = 1024, message = "封面图片地址不能超过 1024 个字符")
    private String coverImg;

    @NotBlank(message = "状态不能为空")
    @Pattern(regexp = "已发布|草稿", message = "状态只能是：已发布 或 草稿")
    private String state;

    @NotNull(message = "分类id不能为空")
    private Long categoryId;
}
