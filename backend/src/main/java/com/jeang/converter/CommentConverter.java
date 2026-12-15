package com.jeang.converter;

import com.jeang.pojo.dto.ArticleRecordsDTO;
import com.jeang.pojo.entity.Comment;
import com.jeang.pojo.entity.User;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 评论实体到评论记录 DTO 的转换器
 * <p>
 * 评论数据存放在 comment 表，用户昵称、头像来自 user 表，
 * 这里统一处理空值、缺失用户、序号/时间排序与两级回复组装，
 * 保证输出结构稳定（replyList 恒不为 null）。
 */
public final class CommentConverter {

    /**
     * 评论时间升序，时间为空排后，再按 id 升序保证顺序稳定
     */
    private static final Comparator<Comment> COMMENT_ORDER = Comparator
            .comparing(Comment::getCreateTime, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(Comment::getId, Comparator.nullsLast(Long::compareTo));

    private CommentConverter() {
    }

    /**
     * 单条评论 -> 评论记录 DTO
     *
     * @param comment 评论实体，为 null 时返回 null
     * @param author  评论人，可能为 null（用户被删除或查询缺失）
     * @return 评论记录 DTO
     */
    public static ArticleRecordsDTO toRecord(Comment comment, User author) {
        if (comment == null) {
            return null;
        }
        ArticleRecordsDTO dto = new ArticleRecordsDTO();
        dto.setId(comment.getId());
        dto.setArticleId(comment.getArticleId());
        dto.setContent(defaultString(comment.getContent()));
        dto.setUserId(comment.getUserId());
        dto.setUserName(displayName(author));
        dto.setUserPic(author == null ? "" : defaultString(author.getUserPic()));
        dto.setCreateTime(comment.getCreateTime());
        dto.setParentId(comment.getParentId());
        // 回复列表恒为空集合，避免前端对 null 做判空
        dto.setReplyList(new ArrayList<>());
        return dto;
    }

    /**
     * 评论集合 -> 两级评论树
     * <p>
     * 仅 parentId 为 null 的评论作为一级记录；回复按 parentId 挂到对应一级记录下，
     * 父评论缺失的孤儿回复会被忽略，避免脏数据导致异常。
     *
     * @param comments  同一篇文章的评论（一级与回复可混合传入）
     * @param usersById 评论人 id(Long) -> User，可为 null
     * @return 一级评论记录列表
     */
    public static List<ArticleRecordsDTO> toRecordTree(List<Comment> comments, Map<Long, User> usersById) {
        if (comments == null || comments.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, User> safeUsers = usersById == null ? Collections.emptyMap() : usersById;

        List<Comment> sorted = comments.stream()
                .filter(Objects::nonNull)
                .sorted(COMMENT_ORDER)
                .toList();

        Map<Long, List<Comment>> repliesByParent = new LinkedHashMap<>();
        for (Comment comment : sorted) {
            if (comment.getParentId() != null) {
                repliesByParent.computeIfAbsent(comment.getParentId(), key -> new ArrayList<>()).add(comment);
            }
        }

        List<ArticleRecordsDTO> records = new ArrayList<>();
        for (Comment comment : sorted) {
            if (comment.getParentId() != null) {
                continue;
            }
            ArticleRecordsDTO record = toRecord(comment, authorOf(safeUsers, comment.getUserId()));
            List<Comment> children = comment.getId() == null
                    ? Collections.emptyList()
                    : repliesByParent.getOrDefault(comment.getId(), Collections.emptyList());
            List<ArticleRecordsDTO> replies = new ArrayList<>(children.size());
            for (Comment child : children) {
                ArticleRecordsDTO reply = toRecord(child, authorOf(safeUsers, child.getUserId()));
                if (reply != null) {
                    replies.add(reply);
                }
            }
            record.setReplyList(replies);
            records.add(record);
        }
        return records;
    }

    private static User authorOf(Map<Long, User> usersById, Long userId) {
        return userId == null ? null : usersById.get(userId);
    }

    /**
     * 昵称优先，昵称为空时回退用户名，均缺失时返回空串
     */
    private static String displayName(User user) {
        if (user == null) {
            return "";
        }
        if (StringUtils.hasText(user.getNickname())) {
            return user.getNickname();
        }
        return defaultString(user.getUsername());
    }

    private static String defaultString(String value) {
        return value == null ? "" : value;
    }
}
