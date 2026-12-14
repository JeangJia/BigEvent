package com.jeang.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 单个分类的统计项
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryOverviewVO {

    private Long categoryId;

    private String categoryName;

    /**
     * 该分类下的文章数
     */
    private Long articleCount;
}
