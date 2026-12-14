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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

/**
 * 统计接口回归测试，重点验证只统计当前用户的数据
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StatsControllerTest {

    private static final MediaType JSON = MediaType.APPLICATION_JSON;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("新用户统计全部为 0，不包含全站数据")
    void statsIsEmptyForNewUser() throws Exception {
        String token = registerAndLogin("itest_st_a1");

        mockMvc.perform(get("/stats/overview").header("token", token))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.articleTotal").value(0))
                .andExpect(jsonPath("$.data.publishedCount").value(0))
                .andExpect(jsonPath("$.data.draftCount").value(0))
                .andExpect(jsonPath("$.data.categoryCount").value(0))
                .andExpect(jsonPath("$.data.categoryStatsList.length()").value(0));
    }

    @Test
    @DisplayName("统计只计算当前用户的文章与分类")
    void statsCountsOnlyCurrentUser() throws Exception {
        String token = registerAndLogin("itest_st_a2");
        long categoryId = addCategory(token, "前端");
        addArticle(token, categoryId, "已发布文章", "已发布");
        addArticle(token, categoryId, "草稿文章", "草稿");

        mockMvc.perform(get("/stats/overview").header("token", token))
                .andExpect(jsonPath("$.data.articleTotal").value(2))
                .andExpect(jsonPath("$.data.publishedCount").value(1))
                .andExpect(jsonPath("$.data.draftCount").value(1))
                .andExpect(jsonPath("$.data.categoryCount").value(1))
                .andExpect(jsonPath("$.data.categoryStatsList[0].categoryName").value("前端"))
                .andExpect(jsonPath("$.data.categoryStatsList[0].articleCount").value(2));
    }

    @Test
    @DisplayName("用户之间统计互不影响")
    void statsIsolatedBetweenUsers() throws Exception {
        String tokenA = registerAndLogin("itest_st_a3");
        String tokenB = registerAndLogin("itest_st_b3");
        long categoryId = addCategory(tokenA, "A 的分类");
        addArticle(tokenA, categoryId, "A 的文章", "已发布");

        mockMvc.perform(get("/stats/overview").header("token", tokenA))
                .andExpect(jsonPath("$.data.articleTotal").value(1));

        mockMvc.perform(get("/stats/overview").header("token", tokenB))
                .andExpect(jsonPath("$.data.articleTotal").value(0))
                .andExpect(jsonPath("$.data.categoryCount").value(0));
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

    private long addCategory(String token, String name) throws Exception {
        mockMvc.perform(post("/category")
                        .header("token", token)
                        .contentType(JSON)
                        .content("{\"categoryName\":\"" + name + "\",\"categoryAlias\":\"alias\"}"))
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

    private void addArticle(String token, long categoryId, String title, String state) throws Exception {
        mockMvc.perform(post("/article")
                        .header("token", token)
                        .contentType(JSON)
                        .content("{\"title\":\"" + title + "\",\"content\":\"内容\","
                                + "\"coverImg\":\"https://x/a.png\",\"state\":\"" + state + "\","
                                + "\"categoryId\":" + categoryId + "}"))
                .andExpect(jsonPath("$.code").value(0));
    }
}
