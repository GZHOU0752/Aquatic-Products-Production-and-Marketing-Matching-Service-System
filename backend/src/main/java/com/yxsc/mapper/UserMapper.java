package com.yxsc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yxsc.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
