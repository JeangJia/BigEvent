package com.jeang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jeang.pojo.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
