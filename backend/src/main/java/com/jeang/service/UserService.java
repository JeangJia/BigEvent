package com.jeang.service;

import com.jeang.pojo.dto.UserLoginDTO;
import com.jeang.pojo.dto.UserRegisterDTO;
import com.jeang.pojo.dto.UserUpdateDTO;
import com.jeang.pojo.dto.UserPasswordUpdateDTO;
import com.jeang.pojo.vo.UserVO;

public interface UserService {

    /**
     * 注册用户，用户名重复时抛 BusinessException
     */
    void register(UserRegisterDTO dto);

    /**
     * 登录，账号或密码错误时抛 BusinessException
     *
     * @return 签好的 token
     */
    String login(UserLoginDTO dto);

    /**
     * 查询用户信息
     */
    UserVO getUserInfo(Long userId);

    /**
     * 更新当前登录用户的信息
     */
    void updateUserInfo(UserUpdateDTO dto);

    /**
     * 修改当前登录用户的密码，需要校验旧密码
     */
    void updatePassword(UserPasswordUpdateDTO dto);

    /**
     * 更新当前登录用户的头像
     */
    void updateUserAvatar(String url);

    /**
     * 注销当前登录账号，连同名下的文章与分类一起删除
     */
    void deleteCurrentUser();
}
