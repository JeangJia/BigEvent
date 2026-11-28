package com.jeang.bigeventbackend.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jeang.bigeventbackend.validated.Rule;
import com.jeang.bigeventbackend.validated.State;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDateTime;

@Data
public class Article {
    private Integer id;//主键ID

    @NotBlank(message = "文章标题不能为空")
    @Pattern(regexp = Rule.ARTICLE_TITLE_REGEX, message = "文章标题长度为1-20位")
    private String title;//文章标题

    @NotBlank(message = "文章内容不能为空")
    private String content;//文章内容

    // 封面可空：为空时不校验格式，填了就必须是 http(s) 链接
    @Pattern(regexp = "^$|^https?://\\S+$", message = "封面地址需以 http(s):// 开头")
    private String coverImg;//封面图像

    @NotBlank(message = "文章状态不能为空")
    @State
    private String state;//发布状态 已发布|草稿

    @NotNull
    private Integer categoryId;//文章分类id

    private Integer createUser;//创建人ID

    // 以下两个不是数据库字段，仅用于列表接口 join 出来的展示信息
    private String categoryName;//分类名称
    private String createUserName;//创建人用户名

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;//创建时间

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;//更新时间
}
