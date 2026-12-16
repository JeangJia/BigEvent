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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 文章接口回归测试，@Transactional 保证用例结束后回滚
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ArticleControllerTest {

    private static final MediaType JSON = MediaType.APPLICATION_JSON;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("新增文章成功并出现在列表中")
    void addArticleSuccess() throws Exception {
        String token = registerAndLogin("itest_at_a1");
        long categoryId = addCategory(token, "前端", "fe");

        mockMvc.perform(post("/article")
                        .header("token", token)
                        .contentType(JSON)
                        .content(articleBody("第一篇文章", categoryId)))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("新增文章成功"));

        mockMvc.perform(get("/article").header("token", token))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.pages").value(1))
                .andExpect(jsonPath("$.data.current").value(1))
                .andExpect(jsonPath("$.data.size").value(10))
                .andExpect(jsonPath("$.data.records[0].title").value("第一篇文章"))
                .andExpect(jsonPath("$.data.records[0].categoryName").value("前端"));
    }

    @Test
    @DisplayName("使用他人分类新增文章被拒绝")
    void addArticleWithOthersCategory() throws Exception {
        String tokenA = registerAndLogin("itest_at_a2");
        String tokenB = registerAndLogin("itest_at_b2");
        long categoryId = addCategory(tokenA, "A 的分类", "a");

        mockMvc.perform(post("/article")
                        .header("token", tokenB)
                        .contentType(JSON)
                        .content(articleBody("越权文章", categoryId)))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("分类不存在"));
    }

    @Test
    @DisplayName("状态不在允许范围内时被校验拦下")
    void addArticleInvalidState() throws Exception {
        String token = registerAndLogin("itest_at_a3");
        long categoryId = addCategory(token, "前端", "fe");

        mockMvc.perform(post("/article")
                        .header("token", token)
                        .contentType(JSON)
                        .content("{\"title\":\"标题\",\"content\":\"内容\",\"state\":\"随便写\",\"categoryId\":"
                                + categoryId + "}"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("状态只能是：已发布 或 草稿"));
    }

    @Test
    @DisplayName("查询文章详情返回分类名")
    void getArticleDetail() throws Exception {
        String token = registerAndLogin("itest_at_a4");
        long categoryId = addCategory(token, "后端", "be");
        long articleId = addArticle(token, categoryId, "详情文章");

        mockMvc.perform(get("/article/detail").param("id", String.valueOf(articleId)).header("token", token))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.title").value("详情文章"))
                .andExpect(jsonPath("$.data.categoryName").value("后端"));
    }

    @Test
    @DisplayName("文章不存在时返回明确提示")
    void getArticleNotFound() throws Exception {
        String token = registerAndLogin("itest_at_a5");

        mockMvc.perform(get("/article/detail").param("id", "999999").header("token", token))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("文章不存在"));
    }

    @Test
    @DisplayName("查看他人文章返回无权操作")
    void getArticleNoPermission() throws Exception {
        String tokenA = registerAndLogin("itest_at_a6");
        String tokenB = registerAndLogin("itest_at_b6");
        long categoryId = addCategory(tokenA, "A 的分类", "a");
        long articleId = addArticle(tokenA, categoryId, "A 的文章");

        mockMvc.perform(get("/article/detail").param("id", String.valueOf(articleId)).header("token", tokenB))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("无权操作该文章"));
    }

    @Test
    @DisplayName("更新文章成功")
    void updateArticleSuccess() throws Exception {
        String token = registerAndLogin("itest_at_a7");
        long categoryId = addCategory(token, "前端", "fe");
        long articleId = addArticle(token, categoryId, "旧标题");

        mockMvc.perform(put("/article")
                        .header("token", token)
                        .contentType(JSON)
                        .content("{\"id\":" + articleId + ",\"title\":\"新标题\",\"content\":\"新内容\","
                                + "\"coverImg\":\"https://x/b.png\",\"state\":\"已发布\",\"categoryId\":" + categoryId + "}"))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("更新文章成功"));

        mockMvc.perform(get("/article/detail").param("id", String.valueOf(articleId)).header("token", token))
                .andExpect(jsonPath("$.data.title").value("新标题"))
                .andExpect(jsonPath("$.data.state").value("已发布"));
    }

    @Test
    @DisplayName("更新时使用他人分类被拒绝")
    void updateArticleWithOthersCategory() throws Exception {
        String tokenA = registerAndLogin("itest_at_a8");
        String tokenB = registerAndLogin("itest_at_b8");
        long categoryA = addCategory(tokenA, "A 的分类", "a");
        long articleId = addArticle(tokenB, addCategory(tokenB, "B 的分类", "b"), "B 的文章");

        mockMvc.perform(put("/article")
                        .header("token", tokenB)
                        .contentType(JSON)
                        .content("{\"id\":" + articleId + ",\"title\":\"改标题\",\"content\":\"内容\","
                                + "\"state\":\"草稿\",\"categoryId\":" + categoryA + "}"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("分类不存在"));
    }

    @Test
    @DisplayName("删除文章成功")
    void deleteArticleSuccess() throws Exception {
        String token = registerAndLogin("itest_at_a9");
        long categoryId = addCategory(token, "前端", "fe");
        long articleId = addArticle(token, categoryId, "待删除");

        mockMvc.perform(delete("/article").param("id", String.valueOf(articleId)).header("token", token))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("删除文章成功"));

        mockMvc.perform(get("/article").header("token", token))
                .andExpect(jsonPath("$.data.total").value(0));
    }

    @Test
    @DisplayName("查询所有文章可以看到其他用户的文章并带作者名")
    void listAllArticles() throws Exception {
        String tokenA = registerAndLogin("itest_at_l1");
        String tokenB = registerAndLogin("itest_at_l2");
        // 必须是已发布，否则不会出现在 /listAll 结果里
        addArticleWithState(tokenA, addCategory(tokenA, "A 的分类", "a"), "A 的文章", "已发布");
        addArticleWithState(tokenB, addCategory(tokenB, "B 的分类", "b"), "B 的文章", "已发布");

        // 库里本来就有 db.sql 灌的文章，这里只断言两个用户的新文章都在结果中
        mockMvc.perform(get("/article/listAll").header("token", tokenA))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.records[?(@.title == 'A 的文章')]").isNotEmpty())
                .andExpect(jsonPath("$.data.records[?(@.title == 'B 的文章')]").isNotEmpty())
                .andExpect(jsonPath("$.data.records[0].authorName").isNotEmpty());

        // 自己的列表里只有自己的文章
        mockMvc.perform(get("/article").header("token", tokenA))
                .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    @DisplayName("所有文章列表只返回已发布，不暴露他人草稿")
    void listAllOnlyPublished() throws Exception {
        String token = registerAndLogin("itest_at_l3");
        long categoryId = addCategory(token, "分类", "c");
        addArticle(token, categoryId, "草稿文章");
        addArticleWithState(token, categoryId, "已发布文章", "已发布");

        // 用刚创建的分类限定范围，避免库里既有文章干扰断言
        mockMvc.perform(get("/article/listAll")
                        .param("categoryId", String.valueOf(categoryId))
                        .header("token", token))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].title").value("已发布文章"));
    }

    @Test
    @DisplayName("所有文章支持按标题与作者关键词搜索")
    void listAllSearchByKeyword() throws Exception {
        String token = registerAndLogin("itest_at_k1");
        long categoryId = addCategory(token, "分类", "c");
        addArticleWithState(token, categoryId, "Spring 实战", "已发布");
        addArticleWithState(token, categoryId, "Vue 指南", "已发布");

        // 按标题匹配
        mockMvc.perform(get("/article/listAll")
                        .param("categoryId", String.valueOf(categoryId))
                        .param("keyword", "Spring")
                        .header("token", token))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].title").value("Spring 实战"));

        // 按作者名匹配（该用户昵称为空，显示名是用户名，两篇都应命中）
        mockMvc.perform(get("/article/listAll")
                        .param("categoryId", String.valueOf(categoryId))
                        .param("keyword", "itest_at_k1")
                        .header("token", token))
                .andExpect(jsonPath("$.data.total").value(2));
    }

    @Test
    @DisplayName("批量删除返回实际删除条数")
    void batchDeleteArticles() throws Exception {
        String token = registerAndLogin("itest_at_b1");
        long categoryId = addCategory(token, "分类", "c");
        long firstId = addArticle(token, categoryId, "批量一");
        long secondId = addArticle(token, categoryId, "批量二");

        mockMvc.perform(delete("/article/batch")
                        .param("ids", firstId + "," + secondId)
                        .header("token", token))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("批量删除成功"))
                .andExpect(jsonPath("$.data").value(2));

        mockMvc.perform(get("/article").header("token", token))
                .andExpect(jsonPath("$.data.total").value(0));
    }

    @Test
    @DisplayName("批量删除未传 ids 时提示不能为空")
    void batchDeleteWithoutIds() throws Exception {
        String token = registerAndLogin("itest_at_b2");

        mockMvc.perform(delete("/article/batch").header("token", token))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("请选择要删除的文章"));
    }

    @Test
    @DisplayName("批量删除全部无权或不存在时明确报错，不再假成功")
    void batchDeleteNothingDeleted() throws Exception {
        String tokenA = registerAndLogin("itest_at_b3");
        String tokenB = registerAndLogin("itest_at_b4");
        long categoryId = addCategory(tokenA, "分类", "c");
        long articleId = addArticle(tokenA, categoryId, "A 的文章");

        mockMvc.perform(delete("/article/batch")
                        .param("ids", String.valueOf(articleId))
                        .header("token", tokenB))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("没有可删除的文章，或无权删除"));
    }

    @Test
    @DisplayName("修改文章状态成功")
    void updateArticleState() throws Exception {
        String token = registerAndLogin("itest_at_s1");
        long categoryId = addCategory(token, "分类", "c");
        long articleId = addArticle(token, categoryId, "状态文章");

        mockMvc.perform(patch("/article/state")
                        .header("token", token)
                        .contentType(JSON)
                        .content("{\"id\":" + articleId + ",\"state\":\"已发布\"}"))
                .andExpect(jsonPath("$.code").value(0));

        mockMvc.perform(get("/article/detail").param("id", String.valueOf(articleId)).header("token", token))
                .andExpect(jsonPath("$.data.state").value("已发布"));
    }

    @Test
    @DisplayName("修改不存在文章的状态返回文章不存在")
    void updateArticleStateNotFound() throws Exception {
        String token = registerAndLogin("itest_at_s2");

        mockMvc.perform(patch("/article/state")
                        .header("token", token)
                        .contentType(JSON)
                        .content("{\"id\":999999,\"state\":\"已发布\"}"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("文章不存在"));
    }

    @Test
    @DisplayName("未登录访问文章接口返回 401")
    void listArticlesWithoutToken() throws Exception {
        mockMvc.perform(get("/article"))
                .andExpect(status().isUnauthorized());
    }

    // ---------- 工具方法 ----------

    private String articleBody(String title, long categoryId) {
        return articleBody(title, categoryId, "草稿");
    }

    private String articleBody(String title, long categoryId, String state) {
        return "{\"title\":\"" + title + "\",\"content\":\"内容\",\"coverImg\":\"https://x/a.png\","
                + "\"state\":\"" + state + "\",\"categoryId\":" + categoryId + "}";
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

    private long addArticle(String token, long categoryId, String title) throws Exception {
        return addArticleWithState(token, categoryId, title, "草稿");
    }

    private long addArticleWithState(String token, long categoryId, String title, String state) throws Exception {
        mockMvc.perform(post("/article")
                        .header("token", token)
                        .contentType(JSON)
                        .content(articleBody(title, categoryId, state)))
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
