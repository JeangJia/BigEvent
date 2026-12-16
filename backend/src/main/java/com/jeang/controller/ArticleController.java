package com.jeang.controller;

import com.jeang.constant.MessageConstant;
import com.jeang.pojo.dto.ArticleAddDTO;
import com.jeang.pojo.dto.ArticleStateDTO;
import com.jeang.pojo.dto.ArticleUpdateDTO;
import com.jeang.pojo.vo.ArticleVO;
import com.jeang.result.PageResult;
import com.jeang.result.Result;
import com.jeang.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/article")
@Tag(name = "文章管理")
@Slf4j
@RequiredArgsConstructor
@Validated
public class ArticleController {

    private final ArticleService articleService;

    /**
     * 新增文章
     *
     * @param dto 标题、内容、封面、状态、分类
     * @return 新增结果
     */
    @PostMapping
    @Operation(summary = "新增文章")
    public Result<Void> addArticle(@Valid @RequestBody ArticleAddDTO dto) {
        log.info("新增文章，dto={}", dto);
        articleService.addArticle(dto);
        return Result.successMsg(MessageConstant.ARTICLE_ADD_SUCCESS);
    }

    /**
     * 获取文章详情
     *
     * @param id 文章 id
     * @return 文章详情
     */
    @GetMapping("/detail")
    @Operation(summary = "获取文章详情")
    public Result<ArticleVO> articleInfo(@RequestParam("id") Long id) {
        log.info("获取文章详情，id={}", id);
        return Result.success(articleService.getArticleById(id));
    }

    /**
     * 更新文章
     *
     * @param dto 文章 id 与内容
     * @return 更新结果
     */
    @PutMapping
    @Operation(summary = "更新文章")
    public Result<Void> updateArticle(@Valid @RequestBody ArticleUpdateDTO dto) {
        log.info("更新文章，dto={}", dto);
        articleService.updateArticle(dto);
        return Result.successMsg(MessageConstant.ARTICLE_UPDATE_SUCCESS);
    }

    /**
     * 删除文章
     *
     * @param id 文章 id
     * @return 删除结果
     */
    @DeleteMapping
    @Operation(summary = "删除文章")
    public Result<Void> deleteArticle(@RequestParam("id") Long id) {
        log.info("删除文章，id={}", id);
        articleService.deleteArticle(id);
        return Result.successMsg(MessageConstant.ARTICLE_DELETE_SUCCESS);
    }

    /**
     * 分页查询当前用户的文章
     *
     * @param pageNum    页码，默认 1
     * @param pageSize   每页条数，默认 10
     * @param categoryId 分类筛选，可选
     * @param state      状态筛选，可选
     * @return 分页结果
     */
    @GetMapping
    @Operation(summary = "分页查询文章")
    public Result<PageResult<ArticleVO>> listArticles(
            @RequestParam(value = "pageNum", required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "state", required = false) String state) {
        log.info("分页查询文章，pageNum={}, pageSize={}, categoryId={}, state={}",
                pageNum, pageSize, categoryId, state);
        return Result.success(articleService.listArticles(pageNum, pageSize, categoryId, state));
    }

    /**
     * 分页查询所有已发布文章
     * <p>
     * 只返回已发布文章，草稿仅作者本人可在 /article 里看到。
     *
     * @param pageNum    页码，默认 1
     * @param pageSize   每页条数，默认 10
     * @param categoryId 分类筛选，可选
     * @param keyword    关键词，匹配标题、内容或作者名，可选
     * @return 分页结果
     */
    @GetMapping("/listAll")
    @Operation(summary = "分页查询所有已发布文章")
    public Result<PageResult<ArticleVO>> listAllArticles(
            @RequestParam(value = "pageNum", required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "keyword", required = false) String keyword) {
        log.info("分页查询所有已发布文章，pageNum={}, pageSize={}, categoryId={}, keyword={}",
                pageNum, pageSize, categoryId, keyword);
        return Result.success(articleService.listAllArticles(pageNum, pageSize, categoryId, keyword));
    }

    /**
     * 更新文章状态
     *
     * @param dto
     * @return
     */
    @PatchMapping("/state")
    @Operation(summary = "更新文章状态")
    public Result<Void> updateArticleState(@Valid @RequestBody ArticleStateDTO dto) {
        log.info("更新文章状态，dto={}", dto);
        articleService.updateArticleState(dto);
        return Result.successMsg(MessageConstant.ARTICLE_UPDATE_SUCCESS);
    }

    /**
     * 批量删除文章
     * <p>
     * 接收方式：/article/batch?ids=45,46,47（也支持 ids=45&amp;ids=46 这种重复参数）。
     *
     * @param ids 文章 id 列表
     * @return 实际删除的条数
     */
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除文章")
    public Result<Integer> batchDeleteArticles(
            @RequestParam(value = "ids", required = false)
            @NotEmpty(message = "请选择要删除的文章")
            @Size(max = 100, message = "一次最多删除 100 篇")
            List<Long> ids) {
        log.info("批量删除文章，ids={}", ids);
        return Result.success(MessageConstant.ARTICLE_BATCH_DELETE_SUCCESS,
                articleService.batchDeleteArticles(ids));
    }

}
