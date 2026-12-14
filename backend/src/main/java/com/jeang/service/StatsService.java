package com.jeang.service;

import com.jeang.pojo.vo.CategoryOverviewVO;
import com.jeang.pojo.vo.StatsOverviewVO;

public interface StatsService {

    /**
     * 获取当前登录用户的统计概览
     *
     * @return 文章数、分类数以及各分类的文章数
     */
    StatsOverviewVO<CategoryOverviewVO> getStatsOverview();
}
