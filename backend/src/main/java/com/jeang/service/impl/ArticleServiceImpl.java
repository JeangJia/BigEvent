package com.jeang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jeang.constant.MessageConstant;
import com.jeang.context.BaseContext;
import com.jeang.exception.BusinessException;
import com.jeang.mapper.ArticleMapper;
import com.jeang.mapper.CategoryMapper;
import com.jeang.mapper.UserMapper;
import com.jeang.pojo.dto.ArticleAddDTO;
import com.jeang.pojo.dto.ArticleStateDTO;
import com.jeang.pojo.dto.ArticleUpdateDTO;
import com.jeang.pojo.entity.Article;
import com.jeang.pojo.entity.Category;
import com.jeang.pojo.entity.User;
import com.jeang.pojo.vo.ArticleVO;
import com.jeang.result.PageResult;
import com.jeang.service.ArticleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_BATCH_SIZE = 100;

    /**
     * 广场列表只展示已发布文章，草稿仅作者本人可见
     */
    private static final String STATE_PUBLISHED = "已发布";

    private final ArticleMapper articleMapper;
    private final CategoryMapper categoryMapper;
    private final UserMapper userMapper;

    @Override
    public void addArticle(ArticleAddDTO dto) {
        checkCategoryOwner(dto.getCategoryId());

        Article article = new Article();
        BeanUtils.copyProperties(dto, article);
        article.setCreateUser(BaseContext.getCurrentId());
        LocalDateTime now = LocalDateTime.now();
        article.setCreateTime(now);
        article.setUpdateTime(now);

        articleMapper.insert(article);
        log.info("新增文章成功，id={}", article.getId());
    }

    @Override
    public PageResult<ArticleVO> listArticles(Integer pageNum, Integer pageSize, Long categoryId, String state) {
        return pageArticles(BaseContext.getCurrentId(), pageNum, pageSize, categoryId, state, null);
    }

    @Override
    public PageResult<ArticleVO> listAllArticles(Integer pageNum, Integer pageSize, Long categoryId, String keyword) {
        // createUser 传 null 表示不限用户，状态固定为已发布，避免把他人草稿暴露出去
        return pageArticles(null, pageNum, pageSize, categoryId, STATE_PUBLISHED, keyword);
    }

    @Override
    public ArticleVO getArticleById(Long id) {
        Article article = checkArticleOwner(articleMapper.selectById(id));
        return toVO(article, categoryNameOf(article.getCategoryId()), authorNameOf(article.getCreateUser()));
    }

    @Override
    public void updateArticle(ArticleUpdateDTO dto) {
        Article article = checkArticleOwner(articleMapper.selectById(dto.getId()));
        checkCategoryOwner(dto.getCategoryId());
        BeanUtils.copyProperties(dto, article);
        article.setUpdateTime(LocalDateTime.now());
        articleMapper.updateById(article);
        log.info("更新文章成功，id={}", article.getId());
    }

    @Override
    public void deleteArticle(Long id) {
        checkArticleOwner(articleMapper.selectById(id));
        articleMapper.deleteById(id);
        log.info("删除文章成功，id={}", id);
    }

    @Override
    public void updateArticleState(ArticleStateDTO dto) {
        // checkArticleOwner 已经处理了文章不存在（不会 NPE）和越权两种情况
        Article article = checkArticleOwner(articleMapper.selectById(dto.getId()));
        article.setState(dto.getState());
        article.setUpdateTime(LocalDateTime.now());
        articleMapper.updateById(article);
        log.info("更新文章状态成功，id={}, state={}", article.getId(), article.getState());
    }

    @Override
    public int batchDeleteArticles(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(MessageConstant.ARTICLE_BATCH_EMPTY);
        }
        if (ids.size() > MAX_BATCH_SIZE) {
            throw new BusinessException(MessageConstant.ARTICLE_BATCH_TOO_MANY);
        }

        // 归属条件直接拼进 DELETE，避免删到别人的文章
        int deleted = articleMapper.delete(Wrappers.<Article>lambdaQuery()
                .in(Article::getId, ids)
                .eq(Article::getCreateUser, BaseContext.getCurrentId()));

        if (deleted == 0) {
            // 全部 id 都不存在或不属于当前用户，不能给前端“删除成功”的错觉
            throw new BusinessException(MessageConstant.ARTICLE_BATCH_NOTHING_DELETED);
        }
        if (deleted != ids.size()) {
            log.warn("批量删除部分未命中，请求={}, 实际={}", ids.size(), deleted);
        }
        log.info("批量删除文章完成，请求={}, 实际={}", ids.size(), deleted);
        return deleted;
    }

    /**
     * 分页查询，createUser 为 null 时不按用户过滤
     */
    private PageResult<ArticleVO> pageArticles(Long createUser, Integer pageNum, Integer pageSize,
                                               Long categoryId, String state, String keyword) {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? DEFAULT_PAGE_SIZE : Math.min(pageSize, MAX_PAGE_SIZE);

        LambdaQueryWrapper<Article> wrapper = Wrappers.<Article>lambdaQuery()
                .eq(createUser != null, Article::getCreateUser, createUser)
                .eq(categoryId != null, Article::getCategoryId, categoryId)
                .eq(StringUtils.hasText(state), Article::getState, state)
                .orderByDesc(Article::getUpdateTime);

        if (StringUtils.hasText(keyword)) {
            // 关键词匹配标题、正文，或匹配作者的用户名/昵称
            List<Long> authorIds = userMapper.selectList(Wrappers.<User>lambdaQuery()
                            .select(User::getId)
                            .like(User::getUsername, keyword)
                            .or()
                            .like(User::getNickname, keyword))
                    .stream()
                    .map(user -> user.getId().longValue())
                    .toList();
            wrapper.and(w -> {
                w.like(Article::getTitle, keyword).or().like(Article::getContent, keyword);
                if (!authorIds.isEmpty()) {
                    w.or().in(Article::getCreateUser, authorIds);
                }
            });
        }

        Page<Article> page = articleMapper.selectPage(new Page<>(safePageNum, safePageSize), wrapper);
        List<Article> records = page.getRecords();

        // 一页内的分类名、作者名各查一次，避免逐条查询
        Map<Long, String> categoryNames = new HashMap<>();
        List<Long> categoryIds = records.stream()
                .map(Article::getCategoryId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (!categoryIds.isEmpty()) {
            categoryMapper.selectBatchIds(categoryIds)
                    .forEach(category -> categoryNames.put(category.getId(), category.getCategoryName()));
        }

        Map<Long, String> authorNames = new HashMap<>();
        List<Long> userIds = records.stream()
                .map(Article::getCreateUser)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (!userIds.isEmpty()) {
            userMapper.selectBatchIds(userIds)
                    .forEach(user -> authorNames.put(user.getId().longValue(), displayName(user)));
        }

        List<ArticleVO> vos = records.stream()
                .map(article -> toVO(article,
                        categoryNames.get(article.getCategoryId()),
                        authorNames.get(article.getCreateUser())))
                .toList();
        return new PageResult<>(
                page.getTotal(),
                page.getPages(),
                (int) page.getCurrent(),
                (int) page.getSize(),
                vos);
    }

    private String categoryNameOf(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        Category category = categoryMapper.selectById(categoryId);
        return category == null ? null : category.getCategoryName();
    }

    private String authorNameOf(Long userId) {
        if (userId == null) {
            return null;
        }
        User user = userMapper.selectById(userId);
        return user == null ? null : displayName(user);
    }

    /**
     * 昵称优先，没有昵称时用用户名
     */
    private String displayName(User user) {
        return StringUtils.hasText(user.getNickname()) ? user.getNickname() : user.getUsername();
    }

    /**
     * 校验分类存在且属于当前登录用户
     */
    private Category checkCategoryOwner(Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null || !Objects.equals(category.getCreateUser(), BaseContext.getCurrentId())) {
            throw new BusinessException(MessageConstant.CATEGORY_NOT_FOUND);
        }
        return category;
    }

    /**
     * 校验文章存在且属于当前登录用户
     */
    private Article checkArticleOwner(Article article) {
        if (article == null) {
            throw new BusinessException(MessageConstant.ARTICLE_NOT_FOUND);
        }
        if (!Objects.equals(article.getCreateUser(), BaseContext.getCurrentId())) {
            throw new BusinessException(MessageConstant.ARTICLE_NO_PERMISSION);
        }
        return article;
    }

    private ArticleVO toVO(Article article, String categoryName, String authorName) {
        ArticleVO vo = new ArticleVO();
        BeanUtils.copyProperties(article, vo);
        vo.setCategoryName(categoryName);
        vo.setAuthorName(authorName);
        return vo;
    }
}
