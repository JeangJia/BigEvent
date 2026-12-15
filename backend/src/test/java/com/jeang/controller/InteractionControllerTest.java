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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 点赞与收藏模块（X-04 ~ X-09）回归测试
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class InteractionControllerTest {

    private static final MediaType JSON = MediaType.APPLICATION_JSON;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("点赞幂等，计数与互动状态正确")
    void likeIdempotentAndStatus() throws Exception {
        String tokenA = registerAndLogin("itest_in_a1");
        String tokenB = registerAndLogin("itest_in_b1");
        long articleId = addArticle(tokenA, addCategory(tokenA, "前端", "fe"), "点赞文章", "已发布");
        String likeBody = "{\"articleId\":" + articleId + "}";

        mockMvc.perform(post("/interaction/like").header("token", tokenA).contentType(JSON).content(likeBody))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.liked").value(true))
                .andExpect(jsonPath("$.data.likeCount").value(1));
        // 重复点赞幂等
        mockMvc.perform(post("/interaction/like").header("token", tokenA).contentType(JSON).content(likeBody))
                .andExpect(jsonPath("$.data.liked").value(true))
                .andExpect(jsonPath("$.data.likeCount").value(1));

        mockMvc.perform(post("/interaction/like").header("token", tokenB).contentType(JSON).content(likeBody))
                .andExpect(jsonPath("$.data.likeCount").value(2));

        mockMvc.perform(get("/interaction/status").param("articleId", String.valueOf(articleId))
                        .header("token", tokenA))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.liked").value(true))
                .andExpect(jsonPath("$.data.favorited").value(false))
                .andExpect(jsonPath("$.data.likeCount").value(2))
                .andExpect(jsonPath("$.data.favoriteCount").value(0));

        mockMvc.perform(delete("/interaction/like").param("articleId", String.valueOf(articleId))
                        .header("token", tokenA))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.liked").value(false))
                .andExpect(jsonPath("$.data.likeCount").value(1));
        // 未点赞时取消也视为成功
        mockMvc.perform(delete("/interaction/like").param("articleId", String.valueOf(articleId))
                        .header("token", tokenA))
                .andExpect(jsonPath("$.data.liked").value(false))
                .andExpect(jsonPath("$.data.likeCount").value(1));
    }

    @Test
    @DisplayName("收藏幂等，我的收藏返回摘要并过滤草稿")
    void favoriteAndFavoriteList() throws Exception {
        String token = registerAndLogin("itest_in_a2");
        long categoryId = addCategory(token, "后端", "be");
        long articleId = addArticle(token, categoryId, "收藏文章", "已发布");
        String favoriteBody = "{\"articleId\":" + articleId + "}";

        mockMvc.perform(post("/interaction/favorite").header("token", token).contentType(JSON).content(favoriteBody))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.favorited").value(true))
                .andExpect(jsonPath("$.data.favoriteCount").value(1));
        mockMvc.perform(post("/interaction/favorite").header("token", token).contentType(JSON).content(favoriteBody))
                .andExpect(jsonPath("$.data.favorited").value(true))
                .andExpect(jsonPath("$.data.favoriteCount").value(1));

        mockMvc.perform(get("/interaction/status").param("articleId", String.valueOf(articleId)).header("token", token))
                .andExpect(jsonPath("$.data.favorited").value(true))
                .andExpect(jsonPath("$.data.favoriteCount").value(1));

        mockMvc.perform(get("/interaction/favorites").header("token", token))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].id").value(articleId))
                .andExpect(jsonPath("$.data.records[0].title").value("收藏文章"))
                .andExpect(jsonPath("$.data.records[0].categoryName").value("后端"))
                .andExpect(jsonPath("$.data.records[0].createUserName").value("itest_in_a2"));

        // 文章转为草稿后不再出现在收藏列表
        mockMvc.perform(patch("/article/state").header("token", token).contentType(JSON)
                        .content("{\"id\":" + articleId + ",\"state\":\"草稿\"}"))
                .andExpect(jsonPath("$.code").value(0));
        mockMvc.perform(get("/interaction/favorites").header("token", token))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.records.length()").value(0));

        // 公开文章状态恢复后可以取消收藏
        mockMvc.perform(patch("/article/state").header("token", token).contentType(JSON)
                        .content("{\"id\":" + articleId + ",\"state\":\"已发布\"}"))
                .andExpect(jsonPath("$.code").value(0));
        mockMvc.perform(delete("/interaction/favorite").param("articleId", String.valueOf(articleId))
                        .header("token", token))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.favorited").value(false))
                .andExpect(jsonPath("$.data.favoriteCount").value(0));
    }

    @Test
    @DisplayName("收藏列表按收藏时间倒序并支持分页")
    void favoriteListPaged() throws Exception {
        String token = registerAndLogin("itest_in_a3");
        long categoryId = addCategory(token, "前端", "fe");
        long first = addArticle(token, categoryId, "文章一", "已发布");
        long second = addArticle(token, categoryId, "文章二", "已发布");
        long third = addArticle(token, categoryId, "文章三", "已发布");
        for (long id : new long[]{first, second, third}) {
            mockMvc.perform(post("/interaction/favorite").header("token", token).contentType(JSON)
                            .content("{\"articleId\":" + id + "}"))
                    .andExpect(jsonPath("$.code").value(0));
        }

        mockMvc.perform(get("/interaction/favorites")
                        .param("pageNum", "1").param("pageSize", "2")
                        .header("token", token))
                .andExpect(jsonPath("$.data.total").value(3))
                .andExpect(jsonPath("$.data.pages").value(2))
                .andExpect(jsonPath("$.data.current").value(1))
                .andExpect(jsonPath("$.data.size").value(2))
                .andExpect(jsonPath("$.data.records.length()").value(2))
                .andExpect(jsonPath("$.data.records[0].id").value(third));
    }

    @Test
    @DisplayName("互动失败场景：缺少 articleId、文章不存在或为草稿")
    void interactionErrors() throws Exception {
        String token = registerAndLogin("itest_in_a4");
        long draftArticleId = addArticle(token, addCategory(token, "前端", "fe"), "草稿", "草稿");

        mockMvc.perform(post("/interaction/like").header("token", token).contentType(JSON).content("{}"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("文章id不能为空"));

        mockMvc.perform(post("/interaction/like").header("token", token).contentType(JSON)
                        .content("{\"articleId\":999999}"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("文章不存在或未公开"));

        mockMvc.perform(post("/interaction/favorite").header("token", token).contentType(JSON)
                        .content("{\"articleId\":" + draftArticleId + "}"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("文章不存在或未公开"));

        mockMvc.perform(delete("/interaction/like").header("token", token))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("文章id不能为空"));

        mockMvc.perform(get("/interaction/status").param("articleId", "abc").header("token", token))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("文章id不能为空"));
    }

    @Test
    @DisplayName("未登录访问互动接口返回 401")
    void interactionRequiresLogin() throws Exception {
        mockMvc.perform(get("/interaction/status").param("articleId", "1"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/interaction/like").contentType(JSON).content("{\"articleId\":1}"))
                .andExpect(status().isUnauthorized());
    }

    // ---------- 工具方法 ----------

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
                        .content("{\"title\":\"" + title + "\",\"content\":\"内容\","
                                + "\"coverImg\":\"https://picsum.photos/seed/test/640/400\","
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
