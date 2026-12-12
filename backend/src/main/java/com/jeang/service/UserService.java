package com.jeang.service;

import com.jeang.pojo.dto.LoginUserDTO;
import com.jeang.pojo.dto.RegisterUserDTO;
import com.jeang.pojo.dto.UpdateUserDTO;
import com.jeang.pojo.dto.UpdateUserPasswordDTO;
import com.jeang.pojo.vo.UserVO;

public interface UserService {

    /**
     * 注册用户，用户名重复时抛 BusinessException
     */
    void register(RegisterUserDTO dto);

    /**
     * 登录，账号或密码错误时抛 BusinessException
     *
     * @return 签好的 token
     */
    String login(LoginUserDTO dto);

    /**
     * 查询用户信息
     */
    UserVO getUserInfo(Long userId);

    /**
     * 更新当前登录用户的信息
     */
    void updateUserInfo(UpdateUserDTO dto);

    /**
     * 修改当前登录用户的密码，需要校验旧密码
     */
    void updatePassword(UpdateUserPasswordDTO dto);

    /**
     * 更新当前登录用户的头像
     */
    void updateUserAvatar(String url);
}
