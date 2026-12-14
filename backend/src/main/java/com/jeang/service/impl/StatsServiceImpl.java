package com.jeang.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.jeang.context.BaseContext;
import com.jeang.mapper.ArticleMapper;
import com.jeang.mapper.CategoryMapper;
import com.jeang.pojo.entity.Article;
import com.jeang.pojo.entity.Category;
import com.jeang.pojo.vo.CategoryOverviewVO;
import com.jeang.pojo.vo.StatsOverviewVO;
import com.jeang.service.StatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private static final String STATE_PUBLISHED = "已发布";
    private static final String STATE_DRAFT = "草稿";

    private final ArticleMapper articleMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public StatsOverviewVO<CategoryOverviewVO> getStatsOverview() {
        // 统计必须限定当前登录用户，否则会把别人的文章、分类一并算进来
        Long currentId = BaseContext.getCurrentId();

        Long articleTotal = articleMapper.selectCount(Wrappers.<Article>lambdaQuery()
                .eq(Article::getCreateUser, currentId));
        Long publishedCount = articleMapper.selectCount(Wrappers.<Article>lambdaQuery()
                .eq(Article::getCreateUser, currentId)
                .eq(Article::getState, STATE_PUBLISHED));
        Long draftCount = articleMapper.selectCount(Wrappers.<Article>lambdaQuery()
                .eq(Article::getCreateUser, currentId)
                .eq(Article::getState, STATE_DRAFT));

        List<Category> categories = categoryMapper.selectList(Wrappers.<Category>lambdaQuery()
                .eq(Category::getCreateUser, currentId)
                .orderByAsc(Category::getId));

        // 一次查出当前用户所有文章的 category_id，在内存里聚合，避免每个分类查一次
        Map<Long, Long> articleCountByCategory = articleMapper.selectList(Wrappers.<Article>lambdaQuery()
                        .eq(Article::getCreateUser, currentId)
                        .select(Article::getCategoryId))
                .stream()
                .map(Article::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(id -> id, Collectors.counting()));

        List<CategoryOverviewVO> categoryStatsList = categories.stream()
                .map(category -> new CategoryOverviewVO(
                        category.getId(),
                        category.getCategoryName(),
                        articleCountByCategory.getOrDefault(category.getId(), 0L)))
                .toList();

        StatsOverviewVO<CategoryOverviewVO> overview = new StatsOverviewVO<>();
        overview.setArticleTotal(articleTotal);
        overview.setPublishedCount(publishedCount);
        overview.setDraftCount(draftCount);
        overview.setCategoryCount((long) categories.size());
        overview.setCategoryStatsList(categoryStatsList);

        log.info("统计概览，userId={}, 文章={}, 分类={}", currentId, articleTotal, categories.size());
        return overview;
    }
}
