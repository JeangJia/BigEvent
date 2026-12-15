package com.jeang.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 评论模块（X-01 ~ X-03）回归测试
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CommentControllerTest {

    private static final MediaType JSON = MediaType.APPLICATION_JSON;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("评论列表无需登录，一级评论分页并携带两级回复")
    void commentListPublicAndNestedReplies() throws Exception {
        String tokenA = registerAndLogin("itest_cm_a1");
        String tokenB = registerAndLogin("itest_cm_b1");
        long articleId = addArticle(tokenA, addCategory(tokenA, "前端", "fe"), "评论文章", "已发布");

        long rootId = addComment(tokenA, articleId, "一级评论", null);
        long replyId = addComment(tokenB, articleId, "回复一级评论", rootId);
        // 回复二级评论应归一到一级评论
        addComment(tokenA, articleId, "回复二级评论", replyId);

        mockMvc.perform(get("/comment/list").param("articleId", String.valueOf(articleId)))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.pages").value(1))
                .andExpect(jsonPath("$.data.records[0].id").value(rootId))
                .andExpect(jsonPath("$.data.records[0].content").value("一级评论"))
                .andExpect(jsonPath("$.data.records[0].username").value("itest_cm_a1"))
                .andExpect(jsonPath("$.data.records[0].userPic").value(""))
                .andExpect(jsonPath("$.data.records[0].parentId").doesNotExist())
                .andExpect(jsonPath("$.data.records[0].replies.length()").value(2))
                .andExpect(jsonPath("$.data.records[0].replies[0].content").value("回复一级评论"))
                .andExpect(jsonPath("$.data.records[0].replies[0].username").value("itest_cm_b1"))
                .andExpect(jsonPath("$.data.records[0].replies[0].parentId").value(rootId))
                .andExpect(jsonPath("$.data.records[0].replies[0].replies.length()").value(0))
                .andExpect(jsonPath("$.data.records[0].replies[1].content").value("回复二级评论"))
                .andExpect(jsonPath("$.data.records[0].replies[1].parentId").value(rootId));
    }

    @Test
    @DisplayName("草稿或不存在的文章返回空分页，不报错")
    void commentListEmptyForDraftOrMissingArticle() throws Exception {
        String token = registerAndLogin("itest_cm_a2");
        long draftArticleId = addArticle(token, addCategory(token, "后端", "be"), "草稿文章", "草稿");

        mockMvc.perform(get("/comment/list").param("articleId", String.valueOf(draftArticleId)))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.records.length()").value(0));

        mockMvc.perform(get("/comment/list").param("articleId", "999999"))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(0));
    }

    @Test
    @DisplayName("评论列表缺少或传错 articleId 返回文章id不能为空")
    void commentListMissingArticleId() throws Exception {
        mockMvc.perform(get("/comment/list"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("文章id不能为空"));

        mockMvc.perform(get("/comment/list").param("articleId", "abc"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("文章id不能为空"));
    }

    @Test
    @DisplayName("发表评论校验内容、文章状态与父评论归属")
    void addCommentValidation() throws Exception {
        String tokenA = registerAndLogin("itest_cm_a3");
        String tokenB = registerAndLogin("itest_cm_b3");
        long articleA = addArticle(tokenA, addCategory(tokenA, "前端", "fe"), "A 的文章", "已发布");
        long articleB = addArticle(tokenB, addCategory(tokenB, "前端", "fe"), "B 的文章", "已发布");
        long draftArticle = addArticle(tokenA, addCategory(tokenA, "后端", "be"), "草稿", "草稿");
        long parentInB = addComment(tokenB, articleB, "B 的评论", null);

        mockMvc.perform(post("/comment").header("token", tokenA).contentType(JSON)
                        .content("{\"content\":\"评论\"}"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("文章id不能为空"));

        mockMvc.perform(post("/comment").header("token", tokenA).contentType(JSON)
                        .content("{\"articleId\":" + articleA + ",\"content\":\"   \"}"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("评论内容不能为空"));

        mockMvc.perform(post("/comment").header("token", tokenA).contentType(JSON)
                        .content("{\"articleId\":" + articleA + ",\"content\":\"" + "a".repeat(501) + "\"}"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("评论内容不能超过500字"));

        mockMvc.perform(post("/comment").header("token", tokenA).contentType(JSON)
                        .content("{\"articleId\":" + draftArticle + ",\"content\":\"评论\"}"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("文章不存在或未公开"));

        mockMvc.perform(post("/comment").header("token", tokenA).contentType(JSON)
                        .content("{\"articleId\":" + articleA + ",\"content\":\"跨文章回复\",\"parentId\":" + parentInB + "}"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("父评论不存在"));
    }

    @Test
    @DisplayName("删除评论仅作者本人可操作，删除一级评论级联删除回复")
    void deleteCommentOnlyByAuthor() throws Exception {
        String tokenA = registerAndLogin("itest_cm_a4");
        String tokenB = registerAndLogin("itest_cm_b4");
        long articleId = addArticle(tokenA, addCategory(tokenA, "前端", "fe"), "文章", "已发布");
        long rootId = addComment(tokenA, articleId, "一级评论", null);
        addComment(tokenB, articleId, "回复", rootId);

        mockMvc.perform(delete("/comment").param("id", String.valueOf(rootId)).header("token", tokenB))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("评论不存在或无权删除"));

        mockMvc.perform(delete("/comment").param("id", String.valueOf(rootId)).header("token", tokenA))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("删除成功"));

        mockMvc.perform(get("/comment/list").param("articleId", String.valueOf(articleId)))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.records.length()").value(0));

        mockMvc.perform(delete("/comment").header("token", tokenA))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("评论id不能为空"));
    }

    @Test
    @DisplayName("未登录发表评论返回 401")
    void addCommentRequiresLogin() throws Exception {
        mockMvc.perform(post("/comment").contentType(JSON)
                        .content("{\"articleId\":1,\"content\":\"评论\"}"))
                .andExpect(status().isUnauthorized());
    }

    // ---------- 工具方法 ----------

    private long addComment(String token, long articleId, String content, Long parentId) throws Exception {
        String body = "{\"articleId\":" + articleId + ",\"content\":\"" + content + "\""
                + (parentId == null ? "" : ",\"parentId\":" + parentId) + "}";
        MvcResult result = mockMvc.perform(post("/comment").header("token", token).contentType(JSON).content(body))
                .andExpect(jsonPath("$.code").value(0))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("id").asLong();
    }

    private String registerAndLogin(String username) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"123456\"}";
        mockMvc.perform(post("/user/register").contentType(JSON).content(body))
                .andExpect(jsonPath("$.code").value(0));

        MvcResult result = mockMvc.perform(post("/user/login").contentType(JSON).content(body))
                .andExpect(jsonPath("$.code").value(0))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").asText();
    }

    private long addCategory(String token, String name, String alias) throws Exception {
        mockMvc.perform(post("/category")
                        .header("token", token)
                        .contentType(JSON)
                        .content("{\"categoryName\":\"" + name + "\",\"categoryAlias\":\"" + alias + "\"}"))
                .andExpect(jsonPath("$.code").value(0));

        MvcResult result = mockMvc.perform(get("/category").header("token", token)).andReturn();
        JsonNode data = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data");
        for (JsonNode node : data) {
            if (name.equals(node.path("categoryName").asText())) {
                return node.path("id").asLong();
            }
        }
        throw new IllegalStateException("未找到刚添加的分类: " + name);
    }

    private long addArticle(String token, long categoryId, String title, String state) throws Exception {
        mockMvc.perform(post("/article")
                        .header("token", token)
                        .contentType(JSON)
                        .content("{\"title\":\"" + title + "\",\"content\":\"内容\",\"coverImg\":\"\","
                                + "\"state\":\"" + state + "\",\"categoryId\":" + categoryId + "}"))
                .andExpect(jsonPath("$.code").value(0));

        MvcResult result = mockMvc.perform(get("/article").header("token", token)).andReturn();
        JsonNode records = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("records");
        for (JsonNode node : records) {
            if (title.equals(node.path("title").asText())) {
                return node.path("id").asLong();
            }
        }
        throw new IllegalStateException("未找到刚添加的文章: " + title);
    }
}
