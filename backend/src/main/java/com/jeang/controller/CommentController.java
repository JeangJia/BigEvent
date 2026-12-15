package com.jeang.controller;

import com.jeang.constant.MessageConstant;
import com.jeang.pojo.dto.ArticleRecordsDTO;
import com.jeang.pojo.dto.CommentAddDTO;
import com.jeang.result.PageResult;
import com.jeang.result.Result;
import com.jeang.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/comment")
@Tag(name = "评论管理")
@Slf4j
@RequiredArgsConstructor
@Validated
public class CommentController {

    private final CommentService commentService;

    /**
     * 评论列表，无需登录；只分页一级评论，回复随一级评论返回
     *
     * @param articleId 文章 id
     * @param pageNum   页码，默认 1
     * @param pageSize  每页条数，默认 10
     * @return 评论分页结果
     */
    @GetMapping("/list")
    @Operation(summary = "评论列表")
    public Result<PageResult<ArticleRecordsDTO>> listComments(
            @RequestParam(value = "articleId", required = false) Long articleId,
            @RequestParam(value = "pageNum", required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        log.info("查询评论列表，articleId={}, pageNum={}, pageSize={}", articleId, pageNum, pageSize);
        return Result.success(commentService.listComments(articleId, pageNum, pageSize));
    }

    /**
     * 发表评论或回复，需要登录
     *
     * @param dto 文章 id、评论内容与可选父评论 id
     * @return 新增评论 id
     */
    @PostMapping
    @Operation(summary = "发表评论")
    public Result<Map<String, Long>> addComment(@Valid @RequestBody CommentAddDTO dto) {
        log.info("发表评论，dto={}", dto);
        return Result.success(Map.of("id", commentService.addComment(dto)));
    }

    /**
     * 删除评论，仅评论作者本人可删除
     *
     * @param id 评论 id
     * @return 删除结果
     */
    @DeleteMapping
    @Operation(summary = "删除评论")
    public Result<Void> deleteComment(
            @RequestParam(value = "id", required = false)
            @NotNull(message = "评论id不能为空") Long id) {
        log.info("删除评论，id={}", id);
        commentService.deleteComment(id);
        return Result.successMsg(MessageConstant.COMMENT_DELETE_SUCCESS);
    }
}
