package com.jeang.controller;

import com.jeang.constant.MessageConstant;
import com.jeang.context.BaseContext;
import com.jeang.pojo.dto.UserLoginDTO;
import com.jeang.pojo.dto.UserRegisterDTO;
import com.jeang.pojo.dto.UserUpdateDTO;
import com.jeang.pojo.dto.UserPasswordUpdateDTO;
import com.jeang.pojo.vo.UserVO;
import com.jeang.result.Result;
import com.jeang.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.URL;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@Slf4j
@RequiredArgsConstructor
@Validated
@Tag(name = "用户管理")
public class UserController {

    private final UserService userService;

    /**
     * 注册用户
     *
     * @param dto 注册信息
     * @return 注册结果
     */
    @PostMapping("/register")
    @Operation(summary = "注册用户")
    public Result<Void> register(@Valid @RequestBody UserRegisterDTO dto) {
        log.info("注册用户: {}", dto.getUsername());
        userService.register(dto);
        return Result.successMsg(MessageConstant.REGISTER_SUCCESS);
    }

    /**
     * 登录用户
     *
     * @param dto 登录信息
     * @return token
     */
    @PostMapping("/login")
    @Operation(summary = "登录用户")
    public Result<String> login(@Valid @RequestBody UserLoginDTO dto) {
        log.info("登录用户: {}", dto.getUsername());
        return Result.success(MessageConstant.LOGIN_SUCCESS, userService.login(dto));
    }

    /**
     * 退出用户
     * <p>
     * JWT 无状态，服务端不保存会话，前端删除本地 token 即为登出。
     *
     * @return 退出结果
     */
    @PostMapping("/logout")
    @Operation(summary = "退出用户")
    public Result<Void> logout() {
        return Result.successMsg(MessageConstant.LOGOUT_SUCCESS);
    }

    /**
     * 获取用户信息
     *
     * @return 当前登录用户信息
     */
    @GetMapping
    @Operation(summary = "获取用户信息")
    public Result<UserVO> getUserInfo() {
        log.info("获取用户信息: {}", BaseContext.getCurrentId());
        return Result.success(userService.getUserInfo(BaseContext.getCurrentId()));
    }

    /**
     * 更新用户信息
     *
     * @param dto 昵称、邮箱
     * @return 更新结果
     */
    @PutMapping("/update")
    @Operation(summary = "更新用户信息")
    public Result<Void> updateUserInfo(@Valid @RequestBody UserUpdateDTO dto) {
        log.info("更新用户信息: {}", dto);
        userService.updateUserInfo(dto);
        return Result.successMsg(MessageConstant.OPERATION_SUCCESS);
    }

    /**
     * 更新用户头像
     * <p>
     * 使用 query 参数；约束注解配合类上的 @Validated 生效，
     * 校验失败抛 ConstraintViolationException，由全局异常处理转成 Result。
     *
     * @param avatarUrl 头像地址
     * @return 更新结果
     */
    @PatchMapping("/updateAvatar")
    @Operation(summary = "更新用户头像")
    public Result<Void> updateUserAvatar(
            @RequestParam(value = "avatarUrl", required = false)
            @NotBlank(message = "头像地址不能为空")
            @URL(message = "图片地址不合法")
            @Size(max = 1024, message = "图片地址长度不能超过 1024 个字符")
            String avatarUrl) {
        log.info("更新用户头像: {}", avatarUrl);
        userService.updateUserAvatar(avatarUrl);
        return Result.successMsg(MessageConstant.OPERATION_SUCCESS);
    }

    /**
     * 修改用户密码
     *
     * @param dto 旧密码、新密码、确认密码
     * @return 修改结果
     */
    @PatchMapping("/updatePwd")
    @Operation(summary = "更新用户密码")
    public Result<Void> updateUserPassword(@Valid @RequestBody UserPasswordUpdateDTO dto) {
        log.info("修改密码，userId={}", BaseContext.getCurrentId());
        userService.updatePassword(dto);
        return Result.successMsg(MessageConstant.PASSWORD_UPDATE_SUCCESS);
    }

    /**
     * 注销账号
     * <p>
     * 连同名下文章与分类一起删除，评论/点赞/收藏随外键级联删除。
     *
     * @return 注销结果
     */
    @DeleteMapping("/delete")
    @Operation(summary = "注销账号")
    public Result<Void> deleteCurrentUser() {
        log.info("注销账号，userId={}", BaseContext.getCurrentId());
        userService.deleteCurrentUser();
        return Result.successMsg(MessageConstant.USER_DELETE_SUCCESS);
    }
}
