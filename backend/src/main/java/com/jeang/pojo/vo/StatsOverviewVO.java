package com.jeang.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 统计概览出参（只统计当前登录用户的数据）
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatsOverviewVO<T> {

    /**
     * 文章总数
     */
    private Long articleTotal;

    /**
     * 已发布文章数
     */
    private Long publishedCount;

    /**
     * 草稿文章数
     */
    private Long draftCount;

    /**
     * 分类数
     */
    private Long categoryCount;

    /**
     * 各分类的文章数
     */
    private List<T> categoryStatsList;
}
