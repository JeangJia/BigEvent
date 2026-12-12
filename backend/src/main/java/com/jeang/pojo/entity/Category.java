package com.jeang.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("category")
public class Category {

    private Long id;

    private String categoryName;

    private String categoryAlias;

    private Long createUser;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
