package com.jeang.controller;

import com.jeang.pojo.vo.CategoryOverviewVO;
import com.jeang.pojo.vo.StatsOverviewVO;
import com.jeang.result.Result;
import com.jeang.service.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/stats")
@Tag(name = "统计管理")
@Slf4j
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    /**
     * 获取当前登录用户的统计概览
     *
     * @return 文章数、分类数与各分类文章数
     */
    @GetMapping("/overview")
    @Operation(summary = "获取统计概览")
    public Result<StatsOverviewVO<CategoryOverviewVO>> getStatsOverview() {
        log.info("获取统计概览...");
        return Result.success(statsService.getStatsOverview());
    }
}
