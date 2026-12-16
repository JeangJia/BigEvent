package com.jeang.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.jeang.constant.MessageConstant;
import com.jeang.context.BaseContext;
import com.jeang.exception.BusinessException;
import com.jeang.mapper.ArticleMapper;
import com.jeang.mapper.CategoryMapper;
import com.jeang.mapper.UserMapper;
import com.jeang.pojo.dto.UserLoginDTO;
import com.jeang.pojo.dto.UserRegisterDTO;
import com.jeang.pojo.dto.UserUpdateDTO;
import com.jeang.pojo.dto.UserPasswordUpdateDTO;
import com.jeang.pojo.entity.Article;
import com.jeang.pojo.entity.Category;
import com.jeang.pojo.entity.User;
import com.jeang.pojo.vo.UserVO;
import com.jeang.service.UserService;
import com.jeang.utils.JwtUtil;
import com.jeang.utils.Md5Util;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final ArticleMapper articleMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public void register(UserRegisterDTO dto) {
        if (userMapper.exists(Wrappers.<User>lambdaQuery().eq(User::getUsername, dto.getUsername()))) {
            log.warn("注册失败，用户名已存在: {}", dto.getUsername());
            throw new BusinessException(MessageConstant.REGISTER_FAIL);
        }
        User user = new User();
        BeanUtils.copyProperties(dto, user);
        user.setPassword(Md5Util.encrypt(dto.getPassword()));
        LocalDateTime now = LocalDateTime.now();
        user.setCreateTime(now);
        user.setUpdateTime(now);

        userMapper.insert(user);
        log.info("注册成功，userId={}, username={}", user.getId(), user.getUsername());
    }

    @Override
    public String login(UserLoginDTO dto) {
        User user = findByUsername(dto.getUsername());
        if (user == null || !Md5Util.matches(dto.getPassword(), user.getPassword())) {
            log.warn("登录失败，用户名或密码错误: {}", dto.getUsername());
            throw new BusinessException(MessageConstant.LOGIN_FAIL);
        }
        return JwtUtil.genToken(Map.of("userId", user.getId(), "username", user.getUsername()));
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(MessageConstant.NOT_LOGIN);
        }
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    @Override
    public void updateUserInfo(UserUpdateDTO dto) {
        User user = currentUser();
        BeanUtils.copyProperties(dto, user);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    @Override
    public void updatePassword(UserPasswordUpdateDTO dto) {
        // 纯参数校验放在查库之前
        if (!dto.getNewPwd().equals(dto.getRePwd())) {
            throw new BusinessException(MessageConstant.PASSWORD_NOT_MATCH);
        }
        User user = currentUser();
        if (!Md5Util.matches(dto.getOldPwd(), user.getPassword())) {
            throw new BusinessException(MessageConstant.OLD_PASSWORD_ERROR);
        }
        user.setPassword(Md5Util.encrypt(dto.getNewPwd()));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        log.info("修改密码成功，userId={}", user.getId());
    }

    @Override
    public void updateUserAvatar(String url) {
        User user = currentUser();
        user.setUserPic(url);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        log.info("修改头像成功，userId={}", user.getId());
    }

    @Override
    @Transactional
    public void deleteCurrentUser() {
        Long currentId = BaseContext.getCurrentId();

        // article.create_user / category.create_user 外键没有级联，必须按 文章 → 分类 → 用户 顺序删；
        // comment、article_like、article_favorite 的外键是 ON DELETE CASCADE，会自动清理
        int articleCount = articleMapper.delete(Wrappers.<Article>lambdaQuery()
                .eq(Article::getCreateUser, currentId));
        int categoryCount = categoryMapper.delete(Wrappers.<Category>lambdaQuery()
                .eq(Category::getCreateUser, currentId));
        int userCount = userMapper.deleteById(currentId);

        log.info("注销账号完成，userId={}, 文章={}, 分类={}, 用户={}",
                currentId, articleCount, categoryCount, userCount);
    }

    /**
     * 取当前登录用户，取不到说明账号已被删除或 token 已失效
     */
    private User currentUser() {
        User user = userMapper.selectById(BaseContext.getCurrentId());
        if (user == null) {
            throw new BusinessException(MessageConstant.NOT_LOGIN);
        }
        return user;
    }

    private User findByUsername(String username) {
        return userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, username));
    }
}
