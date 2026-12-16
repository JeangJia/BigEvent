package com.jeang.constant;

public class MessageConstant {
    public static final String OPERATION_SUCCESS = "success";
    public static final String OPERATION_FAIL = "操作失败";

    public static final String LOGIN_SUCCESS = "登录成功";
    public static final String LOGIN_FAIL = "用户名或密码错误";
    public static final String LOGOUT_SUCCESS = "退出成功";

    public static final String REGISTER_SUCCESS = "注册成功";
    public static final String REGISTER_FAIL = "用户名已被占用!";

    public static final String PASSWORD_UPDATE_SUCCESS = "密码更新成功";
    public static final String PASSWORD_NOT_MATCH = "两次输入的密码不一致";
    public static final String OLD_PASSWORD_ERROR = "旧密码不正确";
    public static final String USER_DELETE_SUCCESS = "注销成功";

    public static final String NOT_LOGIN = "未登录或登录已过期";

    public static final String CATEGORY_ADD_SUCCESS = "添加分类成功";
    public static final String CATEGORY_UPDATE_SUCCESS = "更新分类成功";
    public static final String CATEGORY_DELETE_SUCCESS = "删除分类成功";

    public static final String CATEGORY_NOT_FOUND = "分类不存在";
    public static final String CATEGORY_NO_PERMISSION = "无权操作该分类";
    public static final String CATEGORY_NAME_EXISTS = "分类名称已存在";
    public static final String CATEGORY_HAS_ARTICLE = "该分类下还有文章，无法删除";

    public static final String ARTICLE_ADD_SUCCESS = "新增文章成功";
    public static final String ARTICLE_UPDATE_SUCCESS = "更新文章成功";
    public static final String ARTICLE_DELETE_SUCCESS = "删除文章成功";

    public static final String ARTICLE_STATE_UPDATE_SUCCESS = "文章状态更新成功";
    public static final String ARTICLE_BATCH_DELETE_SUCCESS = "批量删除成功";

    public static final String ARTICLE_NOT_FOUND = "文章不存在";
    public static final String ARTICLE_NO_PERMISSION = "无权操作该文章";

    public static final String ARTICLE_BATCH_EMPTY = "请选择要删除的文章";
    public static final String ARTICLE_BATCH_TOO_MANY = "一次最多删除 100 篇";
    public static final String ARTICLE_BATCH_NOTHING_DELETED = "没有可删除的文章，或无权删除";

    public static final String ARTICLE_ID_EMPTY = "文章id不能为空";
    public static final String ARTICLE_NOT_PUBLIC = "文章不存在或未公开";

    public static final String COMMENT_ID_EMPTY = "评论id不能为空";
    public static final String COMMENT_CONTENT_EMPTY = "评论内容不能为空";
    public static final String COMMENT_CONTENT_TOO_LONG = "评论内容不能超过500字";
    public static final String COMMENT_DELETE_SUCCESS = "删除成功";
    public static final String COMMENT_DELETE_FAIL = "评论不存在或无权删除";
    public static final String PARENT_COMMENT_NOT_FOUND = "父评论不存在";
}
