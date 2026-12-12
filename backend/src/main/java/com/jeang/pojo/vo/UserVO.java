package com.jeang.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户信息出参
 * <p>
 * 与实体分开，避免把 password 等内部字段带出去；字段增减都在这里控制。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserVO {

    private Integer id;

    private String username;

    private String nickname;

    private String email;

    private String userPic;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
