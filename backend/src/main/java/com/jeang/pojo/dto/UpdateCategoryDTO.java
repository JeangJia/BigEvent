package com.jeang.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateCategoryDTO {

    @NotNull(message = "分类 ID 不能为空")
    private Long id;

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 32, message = "分类名称不能超过 32 个字符")
    private String categoryName;

    @NotBlank(message = "分类别名不能为空")
    @Size(max = 32, message = "分类别名不能超过 32 个字符")
    private String categoryAlias;
}
