package com.jeang.converter;

import com.jeang.pojo.dto.ArticleRecordsDTO;
import com.jeang.pojo.entity.Comment;
import com.jeang.pojo.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 评论实体 -> ArticleRecordsDTO 转换逻辑单元测试
 */
class CommentConverterTest {

    @Test
    @DisplayName("空值与缺失用户：不抛异常，字符串兜底为空串，replyList 非 null")
    void toRecordHandlesNullsAndMissingAuthor() {
        assertNull(CommentConverter.toRecord(null, null));

        Comment comment = new Comment();
        comment.setId(1L);
        comment.setArticleId(10L);
        comment.setUserId(100L);
        comment.setContent(null);
        comment.setCreateTime(LocalDateTime.of(2026, 12, 1, 10, 0));

        ArticleRecordsDTO dto = CommentConverter.toRecord(comment, null);
        assertNotNull(dto);
        assertEquals(1L, dto.getId());
        assertEquals(10L, dto.getArticleId());
        assertEquals(100L, dto.getUserId());
        assertEquals("", dto.getContent());
        assertEquals("", dto.getUserName());
        assertEquals("", dto.getUserPic());
        assertNull(dto.getParentId());
        assertNotNull(dto.getReplyList());
        assertTrue(dto.getReplyList().isEmpty());
    }

    @Test
    @DisplayName("用户展示名：昵称优先，昵称空白回退用户名")
    void displayNameFallsBackToUsername() {
        Comment comment = new Comment();
        comment.setId(1L);
        comment.setContent("评论");

        User nicknameUser = new User();
        nicknameUser.setId(3);
        nicknameUser.setUsername("jeang");
        nicknameUser.setNickname("JeangJia");
        nicknameUser.setUserPic("https://x/a.png");
        ArticleRecordsDTO byNickname = CommentConverter.toRecord(comment, nicknameUser);
        assertEquals("JeangJia", byNickname.getUserName());
        assertEquals("https://x/a.png", byNickname.getUserPic());

        User blankNicknameUser = new User();
        blankNicknameUser.setId(4);
        blankNicknameUser.setUsername("jeangjia");
        blankNicknameUser.setNickname("   ");
        ArticleRecordsDTO byUsername = CommentConverter.toRecord(comment, blankNicknameUser);
        assertEquals("jeangjia", byUsername.getUserName());
        assertEquals("", byUsername.getUserPic());
    }

    @Test
    @DisplayName("两级评论树：按时间升序，回复挂到一级评论，孤儿回复被忽略")
    void toRecordTreeBuildsTwoLevelReplies() {
        LocalDateTime base = LocalDateTime.of(2026, 12, 1, 10, 0);
        Comment laterRoot = comment(2L, 10L, 1L, null, "后评论", base.plusMinutes(5));
        Comment earlierRoot = comment(1L, 10L, 1L, null, "先评论", base);
        Comment reply = comment(3L, 10L, 2L, 1L, "回复先评论", base.plusMinutes(1));
        Comment orphan = comment(4L, 10L, 3L, 999L, "孤儿回复", base.plusMinutes(2));
        Comment nested = comment(5L, 10L, 2L, 3L, "多级脏数据", base.plusMinutes(3));

        User user = new User();
        user.setId(2);
        user.setUsername("u2");
        user.setNickname("用户二");
        Map<Long, User> users = Map.of(1L, userOf(1, "u1", "用户一"), 2L, user);

        List<ArticleRecordsDTO> records = CommentConverter.toRecordTree(
                Arrays.asList(laterRoot, reply, null, earlierRoot, orphan, nested), users);

        assertEquals(2, records.size());
        assertEquals("先评论", records.get(0).getContent());
        assertEquals("后评论", records.get(1).getContent());
        assertEquals(1, records.get(0).getReplyList().size());
        assertEquals("回复先评论", records.get(0).getReplyList().get(0).getContent());
        assertEquals("用户二", records.get(0).getReplyList().get(0).getUserName());
        assertTrue(records.get(0).getReplyList().get(0).getReplyList().isEmpty());
        assertTrue(records.get(1).getReplyList().isEmpty());
        // 孤儿回复与非法嵌套都没有被挂到任何一级评论上
        assertFalse(records.stream().flatMap(r -> r.getReplyList().stream())
                .anyMatch(r -> "孤儿回复".equals(r.getContent()) || "多级脏数据".equals(r.getContent())));
    }

    @Test
    @DisplayName("空集合与空用户表安全返回空列表")
    void toRecordTreeHandlesEmptyInput() {
        assertTrue(CommentConverter.toRecordTree(null, null).isEmpty());
        assertTrue(CommentConverter.toRecordTree(List.of(), null).isEmpty());

        Comment root = comment(1L, 10L, 1L, null, "评论", LocalDateTime.now());
        List<ArticleRecordsDTO> records = CommentConverter.toRecordTree(List.of(root), null);
        assertEquals(1, records.size());
        assertEquals("", records.get(0).getUserName());
    }

    private Comment comment(Long id, Long articleId, Long userId, Long parentId, String content, LocalDateTime time) {
        Comment comment = new Comment();
        comment.setId(id);
        comment.setArticleId(articleId);
        comment.setUserId(userId);
        comment.setParentId(parentId);
        comment.setContent(content);
        comment.setCreateTime(time);
        return comment;
    }

    private User userOf(int id, String username, String nickname) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setNickname(nickname);
        return user;
    }
}
