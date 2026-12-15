package com.jeang.controller;

import com.jeang.pojo.dto.InteractionDTO;
import com.jeang.pojo.vo.FavoriteArticleVO;
import com.jeang.pojo.vo.FavoriteResultVO;
import com.jeang.pojo.vo.InteractionStatusVO;
import com.jeang.pojo.vo.LikeResultVO;
import com.jeang.result.PageResult;
import com.jeang.result.Result;
import com.jeang.service.InteractionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

@RestController
@RequestMapping("/interaction")
@Tag(name = "文章互动")
@Slf4j
@RequiredArgsConstructor
@Validated
public class InteractionController {

    private final InteractionService interactionService;

    /**
     * 点赞，重复点赞幂等
     */
    @PostMapping("/like")
    @Operation(summary = "点赞")
    public Result<LikeResultVO> like(@Valid @RequestBody InteractionDTO dto) {
        log.info("点赞，articleId={}", dto.getArticleId());
        return Result.success(interactionService.like(dto.getArticleId()));
    }

    /**
     * 取消点赞
     */
    @DeleteMapping("/like")
    @Operation(summary = "取消点赞")
    public Result<LikeResultVO> unlike(@RequestParam(value = "articleId", required = false) Long articleId) {
        log.info("取消点赞，articleId={}", articleId);
        return Result.success(interactionService.unlike(articleId));
    }

    /**
     * 收藏，重复收藏幂等
     */
    @PostMapping("/favorite")
    @Operation(summary = "收藏")
    public Result<FavoriteResultVO> favorite(@Valid @RequestBody InteractionDTO dto) {
        log.info("收藏，articleId={}", dto.getArticleId());
        return Result.success(interactionService.favorite(dto.getArticleId()));
    }

    /**
     * 取消收藏
     */
    @DeleteMapping("/favorite")
    @Operation(summary = "取消收藏")
    public Result<FavoriteResultVO> unfavorite(@RequestParam(value = "articleId", required = false) Long articleId) {
        log.info("取消收藏，articleId={}", articleId);
        return Result.success(interactionService.unfavorite(articleId));
    }

    /**
     * 查询当前用户对文章的互动状态
     */
    @GetMapping("/status")
    @Operation(summary = "互动状态")
    public Result<InteractionStatusVO> status(@RequestParam(value = "articleId", required = false) Long articleId) {
        log.info("查询互动状态，articleId={}", articleId);
        return Result.success(interactionService.status(articleId));
    }

    /**
     * 我的收藏文章分页
     */
    @GetMapping("/favorites")
    @Operation(summary = "我的收藏")
    public Result<PageResult<FavoriteArticleVO>> favorites(
            @RequestParam(value = "pageNum", required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        log.info("查询我的收藏，pageNum={}, pageSize={}", pageNum, pageSize);
        return Result.success(interactionService.favorites(pageNum, pageSize));
    }
}
