package com.jeang.controller;

import com.jeang.result.Result;
import com.jeang.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
@Slf4j
@Tag(name = "用户管理")
public class UserController {
    @Autowired
    private UserService userService;


    /**
     * 注册用户
     *
     * @param username
     * @param password
     * @return
     */
    @PostMapping("/register")
    @Operation(summary = "注册用户")
    public Result<Void> register(String username, String password) {
        return Result.success();
    }

}
