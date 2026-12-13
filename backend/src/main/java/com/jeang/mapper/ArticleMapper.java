package com.jeang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jeang.pojo.entity.Article;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
}
