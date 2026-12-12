package com.jeang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jeang.pojo.entity.Category;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
