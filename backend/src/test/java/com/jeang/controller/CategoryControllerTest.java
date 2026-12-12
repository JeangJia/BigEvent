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

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 分类接口回归测试，@Transactional 保证用例结束后回滚
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CategoryControllerTest {

    private static final MediaType JSON = MediaType.APPLICATION_JSON;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("添加分类成功并出现在列表中")
    void addCategorySuccess() throws Exception {
        String token = registerAndLogin("itest_ct_a1");

        mockMvc.perform(post("/category")
                        .header("token", token)
                        .contentType(JSON)
                        .content(categoryBody("测试分类", "test")))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("添加分类成功"));

        mockMvc.perform(get("/category").header("token", token))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].categoryName").value("测试分类"))
                .andExpect(jsonPath("$.data[0].categoryAlias").value("test"));
    }

    @Test
    @DisplayName("分类名称为空时被 @Valid 拦下")
    void addCategoryInvalidParam() throws Exception {
        String token = registerAndLogin("itest_ct_a2");

        mockMvc.perform(post("/category")
                        .header("token", token)
                        .contentType(JSON)
                        .content("{}"))
                .andExpect(jsonPath("$.code").value(1))
                // 字段错误的拼接顺序由校验器决定，这里只断言两条提示都在
                .andExpect(jsonPath("$.msg").value(containsString("分类名称不能为空")))
                .andExpect(jsonPath("$.msg").value(containsString("分类别名不能为空")));
    }

    @Test
    @DisplayName("分类不存在时返回明确提示")
    void getCategoryNotFound() throws Exception {
        String token = registerAndLogin("itest_ct_a3");

        mockMvc.perform(get("/category/detail").param("id", "999999").header("token", token))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("分类不存在"));
    }

    @Test
    @DisplayName("查询他人分类返回无权操作")
    void getCategoryNoPermission() throws Exception {
        String tokenA = registerAndLogin("itest_ct_a4");
        String tokenB = registerAndLogin("itest_ct_b4");
        long id = addCategory(tokenA, "A 的分类", "a");

        mockMvc.perform(get("/category/detail").param("id", String.valueOf(id)).header("token", tokenB))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("无权操作该分类"));
    }

    @Test
    @DisplayName("更新分类成功")
    void updateCategorySuccess() throws Exception {
        String token = registerAndLogin("itest_ct_a5");
        long id = addCategory(token, "旧名称", "old");

        mockMvc.perform(put("/category")
                        .header("token", token)
                        .contentType(JSON)
                        .content("{\"id\":" + id + ",\"categoryName\":\"新名称\",\"categoryAlias\":\"new\"}"))
                .andExpect(jsonPath("$.code").value(0));

        mockMvc.perform(get("/category/detail").param("id", String.valueOf(id)).header("token", token))
                .andExpect(jsonPath("$.data.categoryName").value("新名称"))
                .andExpect(jsonPath("$.data.categoryAlias").value("new"));
    }

    @Test
    @DisplayName("删除他人分类被拒绝")
    void deleteCategoryNoPermission() throws Exception {
        String tokenA = registerAndLogin("itest_ct_a6");
        String tokenB = registerAndLogin("itest_ct_b6");
        long id = addCategory(tokenA, "A 的分类", "a");

        mockMvc.perform(delete("/category").param("id", String.valueOf(id)).header("token", tokenB))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("无权操作该分类"));
    }

    @Test
    @DisplayName("删除自己的分类成功")
    void deleteCategorySuccess() throws Exception {
        String token = registerAndLogin("itest_ct_a7");
        long id = addCategory(token, "待删除", "del");

        mockMvc.perform(delete("/category").param("id", String.valueOf(id)).header("token", token))
                .andExpect(jsonPath("$.code").value(0));

        mockMvc.perform(get("/category").header("token", token))
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    @DisplayName("同一用户添加同名分类被拒绝")
    void addCategoryDuplicateName() throws Exception {
        String token = registerAndLogin("itest_ct_d1");
        addCategory(token, "重复分类", "dup1");

        mockMvc.perform(post("/category")
                        .header("token", token)
                        .contentType(JSON)
                        .content(categoryBody("重复分类", "dup2")))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("分类名称已存在"));
    }

    @Test
    @DisplayName("改名为已存在的分类名被拒绝")
    void updateCategoryDuplicateName() throws Exception {
        String token = registerAndLogin("itest_ct_d2");
        addCategory(token, "分类一", "c1");
        long id2 = addCategory(token, "分类二", "c2");

        mockMvc.perform(put("/category")
                        .header("token", token)
                        .contentType(JSON)
                        .content("{\"id\":" + id2 + ",\"categoryName\":\"分类一\",\"categoryAlias\":\"c1\"}"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("分类名称已存在"));
    }

    @Test
    @DisplayName("未登录访问分类接口返回 401")
    void listCategoriesWithoutToken() throws Exception {
        mockMvc.perform(get("/category"))
                .andExpect(status().isUnauthorized());
    }

    // ---------- 工具方法 ----------

    private String categoryBody(String name, String alias) {
        return "{\"categoryName\":\"" + name + "\",\"categoryAlias\":\"" + alias + "\"}";
    }

    private String registerAndLogin(String username) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"123456\"}";
        mockMvc.perform(post("/user/register").contentType(JSON).content(body))
                .andExpect(jsonPath("$.code").value(0));

        MvcResult result = mockMvc.perform(post("/user/login").contentType(JSON).content(body))
                .andExpect(jsonPath("$.code").value(0))
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        return node.path("data").asText();
    }

    private long addCategory(String token, String name, String alias) throws Exception {
        mockMvc.perform(post("/category")
                        .header("token", token)
                        .contentType(JSON)
                        .content(categoryBody(name, alias)))
                .andExpect(jsonPath("$.code").value(0));

        MvcResult result = mockMvc.perform(get("/category").header("token", token))
                .andReturn();
        JsonNode data = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data");
        for (JsonNode node : data) {
            if (name.equals(node.path("categoryName").asText())) {
                return node.path("id").asLong();
            }
        }
        throw new IllegalStateException("未找到刚添加的分类: " + name);
    }
}
