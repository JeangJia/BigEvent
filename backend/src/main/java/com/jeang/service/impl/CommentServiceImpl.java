package com.jeang.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jeang.constant.MessageConstant;
import com.jeang.context.BaseContext;
import com.jeang.converter.CommentConverter;
import com.jeang.exception.BusinessException;
import com.jeang.mapper.ArticleMapper;
import com.jeang.mapper.CommentMapper;
import com.jeang.mapper.UserMapper;
import com.jeang.pojo.dto.ArticleRecordsDTO;
import com.jeang.pojo.dto.CommentAddDTO;
import com.jeang.pojo.entity.Article;
import com.jeang.pojo.entity.Comment;
import com.jeang.pojo.entity.User;
import com.jeang.result.PageResult;
import com.jeang.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final String STATE_PUBLISHED = "已发布";

    private final CommentMapper commentMapper;
    private final ArticleMapper articleMapper;
    private final UserMapper userMapper;

    @Override
    public PageResult<ArticleRecordsDTO> listComments(Long articleId, Integer pageNum, Integer pageSize) {
        requireArticleId(articleId);
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? DEFAULT_PAGE_SIZE : Math.min(pageSize, MAX_PAGE_SIZE);

        // 文章不存在或仍是草稿时返回空分页，不报错
        Article article = articleMapper.selectById(articleId);
        if (article == null || !STATE_PUBLISHED.equals(article.getState())) {
            return new PageResult<>(0L, 0L, safePageNum, safePageSize, new ArrayList<>());
        }

        // 先分页一级评论，再一次性查出这些一级评论下的全部回复，避免逐条查询
        Page<Comment> page = commentMapper.selectPage(new Page<>(safePageNum, safePageSize),
                Wrappers.<Comment>lambdaQuery()
                        .eq(Comment::getArticleId, articleId)
                        .isNull(Comment::getParentId)
                        .orderByAsc(Comment::getCreateTime)
                        .orderByAsc(Comment::getId));
        List<Comment> roots = page.getRecords();

        List<Comment> allComments = new ArrayList<>(roots);
        if (!roots.isEmpty()) {
            List<Long> rootIds = roots.stream()
                    .map(Comment::getId)
                    .filter(Objects::nonNull)
                    .toList();
            if (!rootIds.isEmpty()) {
                List<Comment> replies = commentMapper.selectList(Wrappers.<Comment>lambdaQuery()
                        .in(Comment::getParentId, rootIds)
                        .orderByAsc(Comment::getCreateTime)
                        .orderByAsc(Comment::getId));
                allComments.addAll(replies);
            }
        }

        Map<Long, User> usersById = loadUsers(allComments);
        List<ArticleRecordsDTO> records = CommentConverter.toRecordTree(allComments, usersById);
        return new PageResult<>(
                page.getTotal(),
                page.getPages(),
                (int) page.getCurrent(),
                (int) page.getSize(),
                records);
    }

    @Override
    public Long addComment(CommentAddDTO dto) {
        if (dto == null) {
            throw new BusinessException(MessageConstant.COMMENT_CONTENT_EMPTY);
        }
        if (dto.getArticleId() == null) {
            throw new BusinessException(MessageConstant.ARTICLE_ID_EMPTY);
        }

        Article article = articleMapper.selectById(dto.getArticleId());
        if (article == null || !STATE_PUBLISHED.equals(article.getState())) {
            throw new BusinessException(MessageConstant.ARTICLE_NOT_PUBLIC);
        }

        Long parentId = normalizeParentId(dto.getParentId(), article.getId());

        Comment comment = new Comment();
        comment.setArticleId(article.getId());
        comment.setUserId(BaseContext.getCurrentId());
        comment.setParentId(parentId);
        comment.setContent(dto.getContent());
        comment.setCreateTime(LocalDateTime.now());
        commentMapper.insert(comment);

        log.info("发表评论成功，id={}, articleId={}, parentId={}", comment.getId(), article.getId(), parentId);
        return comment.getId();
    }

    @Override
    public void deleteComment(Long id) {
        if (id == null) {
            throw new BusinessException(MessageConstant.COMMENT_ID_EMPTY);
        }
        Comment comment = commentMapper.selectById(id);
        // 不区分「不存在」与「无权限」，避免暴露他人评论是否存在
        if (comment == null || !Objects.equals(comment.getUserId(), BaseContext.getCurrentId())) {
            throw new BusinessException(MessageConstant.COMMENT_DELETE_FAIL);
        }
        // 一级评论的回复由 parent_id 自引用外键 ON DELETE CASCADE 一并删除
        commentMapper.deleteById(id);
        log.info("删除评论成功，id={}", id);
    }

    /**
     * 校验并归一化父评论：必须存在且属于同一篇文章；
     * 只支持两级，回复二级评论时归一到它所属的一级评论
     */
    private Long normalizeParentId(Long parentId, Long articleId) {
        if (parentId == null) {
            return null;
        }
        Comment parent = commentMapper.selectById(parentId);
        if (parent == null || !Objects.equals(parent.getArticleId(), articleId)) {
            throw new BusinessException(MessageConstant.PARENT_COMMENT_NOT_FOUND);
        }
        return parent.getParentId() != null ? parent.getParentId() : parent.getId();
    }

    /**
     * 批量加载评论人信息，User.id 为 Integer，转为 Long 作为 map key
     */
    private Map<Long, User> loadUsers(List<Comment> comments) {
        List<Long> userIds = comments.stream()
                .map(Comment::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (userIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, User> usersById = new HashMap<>();
        for (User user : userMapper.selectBatchIds(userIds)) {
            if (user != null && user.getId() != null) {
                usersById.put(user.getId().longValue(), user);
            }
        }
        return usersById;
    }

    private void requireArticleId(Long articleId) {
        if (articleId == null) {
            throw new BusinessException(MessageConstant.ARTICLE_ID_EMPTY);
        }
    }
}
