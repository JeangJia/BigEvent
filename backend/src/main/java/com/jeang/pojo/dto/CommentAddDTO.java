package com.jeang.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 发表评论入参（X-02）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentAddDTO {

    @NotNull(message = "文章id不能为空")
    private Long articleId;

    @NotBlank(message = "评论内容不能为空")
    @Size(max = 500, message = "评论内容不能超过500字")
    private String content;

    /**
     * 回复目标；传二级评论 id 时服务端会归一到它所属的一级评论
     */
    private Long parentId;
}
