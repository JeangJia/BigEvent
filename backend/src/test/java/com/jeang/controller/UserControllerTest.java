package com.jeang.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jeang.mapper.ArticleMapper;
import com.jeang.mapper.CategoryMapper;
import com.jeang.mapper.UserMapper;
import com.jeang.pojo.entity.Article;
import com.jeang.pojo.entity.Category;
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
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 用户接口回归测试
 * <p>
 * @Transactional 让每个用例结束后回滚，不会往库里留下测试数据。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserControllerTest {

    private static final MediaType JSON = MediaType.APPLICATION_JSON;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    // ---------- 注册 ----------

    @Test
    @DisplayName("注册成功返回 code 0")
    void registerSuccess() throws Exception {
        mockMvc.perform(post("/user/register")
                        .contentType(JSON)
                        .content(credentials("itest_reg_ok", "123456")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("注册成功"));
    }

    @Test
    @DisplayName("用户名重复注册返回业务失败")
    void registerDuplicateUsername() throws Exception {
        doRegister("itest_reg_dup", "123456");
        mockMvc.perform(post("/user/register")
                        .contentType(JSON)
                        .content(credentials("itest_reg_dup", "123456")))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("用户名已被占用!"));
    }

    @Test
    @DisplayName("注册参数不合法时由 @Valid 拦截")
    void registerInvalidParam() throws Exception {
        mockMvc.perform(post("/user/register")
                        .contentType(JSON)
                        .content(credentials("ab", "123456")))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("用户名长度必须在5-16之间"));
    }

    // ---------- 登录 ----------

    @Test
    @DisplayName("登录成功返回 token")
    void loginSuccess() throws Exception {
        doRegister("itest_login_ok", "123456");
        mockMvc.perform(post("/user/login")
                        .contentType(JSON)
                        .content(credentials("itest_login_ok", "123456")))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").isNotEmpty());
    }

    @Test
    @DisplayName("密码错误时登录失败")
    void loginWrongPassword() throws Exception {
        doRegister("itest_login_bad", "123456");
        mockMvc.perform(post("/user/login")
                        .contentType(JSON)
                        .content(credentials("itest_login_bad", "wrongpwd")))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("用户名或密码错误"));
    }

    // ---------- 用户信息 ----------

    @Test
    @DisplayName("未携带 token 访问用户信息返回 401")
    void getUserInfoWithoutToken() throws Exception {
        mockMvc.perform(get("/user"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("携带 token 获取用户信息，且不返回密码字段")
    void getUserInfoReturnsVo() throws Exception {
        String token = doRegisterAndLogin("itest_info", "123456");
        mockMvc.perform(get("/user").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.username").value("itest_info"))
                .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    @Test
    @DisplayName("更新昵称与邮箱成功")
    void updateUserInfo() throws Exception {
        String token = doRegisterAndLogin("itest_update", "123456");
        mockMvc.perform(put("/user/update")
                        .header("token", token)
                        .contentType(JSON)
                        .content("{\"nickname\":\"小光头\",\"email\":\"itest@qq.com\"}"))
                .andExpect(jsonPath("$.code").value(0));

        mockMvc.perform(get("/user").header("token", token))
                .andExpect(jsonPath("$.data.nickname").value("小光头"));
    }

    @Test
    @DisplayName("昵称超长时更新失败并提示具体原因")
    void updateUserInfoInvalidNickname() throws Exception {
        String token = doRegisterAndLogin("itest_update_bad", "123456");
        mockMvc.perform(put("/user/update")
                        .header("token", token)
                        .contentType(JSON)
                        .content("{\"nickname\":\"这是一个超过十个字的昵称\",\"email\":\"itest@qq.com\"}"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("昵称长度必须在 1-10 之间"));
    }

    // ---------- 密码 ----------

    @Test
    @DisplayName("改密成功后新密码可登录、旧密码失效")
    void updatePasswordThenLoginWithNewPassword() throws Exception {
        String token = doRegisterAndLogin("itest_pwd", "123456");
        mockMvc.perform(patch("/user/updatePwd")
                        .header("token", token)
                        .contentType(JSON)
                        .content("{\"oldPwd\":\"123456\",\"newPwd\":\"abcdef\",\"rePwd\":\"abcdef\"}"))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("密码更新成功"));

        // 新密码可登录
        mockMvc.perform(post("/user/login")
                        .contentType(JSON)
                        .content(credentials("itest_pwd", "abcdef")))
                .andExpect(jsonPath("$.code").value(0));

        // 旧密码失效
        mockMvc.perform(post("/user/login")
                        .contentType(JSON)
                        .content(credentials("itest_pwd", "123456")))
                .andExpect(jsonPath("$.code").value(1));
    }

    @Test
    @DisplayName("两次输入的新密码不一致时改密失败")
    void updatePasswordMismatch() throws Exception {
        String token = doRegisterAndLogin("itest_pwd_mis", "123456");
        mockMvc.perform(patch("/user/updatePwd")
                        .header("token", token)
                        .contentType(JSON)
                        .content("{\"oldPwd\":\"123456\",\"newPwd\":\"abcdef\",\"rePwd\":\"abcdeg\"}"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("两次输入的密码不一致"));
    }

    @Test
    @DisplayName("旧密码错误时改密失败")
    void updatePasswordWrongOldPassword() throws Exception {
        String token = doRegisterAndLogin("itest_pwd_old", "123456");
        mockMvc.perform(patch("/user/updatePwd")
                        .header("token", token)
                        .contentType(JSON)
                        .content("{\"oldPwd\":\"wrongold\",\"newPwd\":\"abcdef\",\"rePwd\":\"abcdef\"}"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("旧密码不正确"));
    }

    // ---------- 头像 ----------

    @Test
    @DisplayName("头像地址不合法时被 query 参数校验拦下")
    void updateAvatarInvalidUrl() throws Exception {
        String token = doRegisterAndLogin("itest_avatar_bad", "123456");
        mockMvc.perform(patch("/user/updateAvatar")
                        .header("token", token)
                        .param("avatarUrl", "not-a-url"))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("图片地址不合法"));
    }

    @Test
    @DisplayName("头像地址缺失时提示不能为空")
    void updateAvatarMissingParam() throws Exception {
        String token = doRegisterAndLogin("itest_avatar_np", "123456");
        mockMvc.perform(patch("/user/updateAvatar").header("token", token))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("头像地址不能为空"));
    }

    @Test
    @DisplayName("合法头像地址更新成功")
    void updateAvatarSuccess() throws Exception {
        String token = doRegisterAndLogin("itest_avatar_ok", "123456");
        mockMvc.perform(patch("/user/updateAvatar")
                        .header("token", token)
                        .param("avatarUrl", "https://img.qq.com/a.png"))
                .andExpect(jsonPath("$.code").value(0));

        mockMvc.perform(get("/user").header("token", token))
                .andExpect(jsonPath("$.data.userPic").value("https://img.qq.com/a.png"));
    }

    // ---------- 注销 ----------

    @Test
    @DisplayName("注销账号后用户、文章、分类一起被删除")
    void deleteCurrentUser() throws Exception {
        String token = doRegisterAndLogin("itest_del_ok", "123456");
        MvcResult info = mockMvc.perform(get("/user").header("token", token)).andReturn();
        long userId = objectMapper.readTree(info.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("id").asLong();

        // 直接插一条分类和文章，用来验证级联删除
        LocalDateTime now = LocalDateTime.now();
        Category category = new Category();
        category.setCategoryName("注销用的分类");
        category.setCategoryAlias("del");
        category.setCreateUser(userId);
        category.setCreateTime(now);
        category.setUpdateTime(now);
        categoryMapper.insert(category);

        Article article = new Article();
        article.setTitle("注销用的文章");
        article.setContent("内容");
        article.setCoverImg("https://x/a.png");
        article.setState("草稿");
        article.setCategoryId(category.getId());
        article.setCreateUser(userId);
        article.setCreateTime(now);
        article.setUpdateTime(now);
        articleMapper.insert(article);

        mockMvc.perform(delete("/user/delete").header("token", token))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("注销成功"));

        assertNull(userMapper.selectById(userId));
        assertEquals(0L, articleMapper.selectCount(Wrappers.<Article>lambdaQuery()
                .eq(Article::getCreateUser, userId)));
        assertEquals(0L, categoryMapper.selectCount(Wrappers.<Category>lambdaQuery()
                .eq(Category::getCreateUser, userId)));

        // 旧 token 仍可解析，但用户已不存在：查询信息返回未登录
        mockMvc.perform(get("/user").header("token", token))
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("未登录或登录已过期"));
    }

    // ---------- 工具方法 ----------

    private String credentials(String username, String password) {
        return "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
    }

    private void doRegister(String username, String password) throws Exception {
        mockMvc.perform(post("/user/register")
                        .contentType(JSON)
                        .content(credentials(username, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }

    private String doLogin(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/user/login")
                        .contentType(JSON)
                        .content(credentials(username, password)))
                .andExpect(jsonPath("$.code").value(0))
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        return node.path("data").asText();
    }

    private String doRegisterAndLogin(String username, String password) throws Exception {
        doRegister(username, password);
        return doLogin(username, password);
    }
}
