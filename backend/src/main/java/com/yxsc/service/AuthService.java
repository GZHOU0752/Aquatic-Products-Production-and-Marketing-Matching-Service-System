package com.yxsc.service;

import com.yxsc.dto.LoginDto;
import com.yxsc.dto.RegisterDto;
import java.util.Map;

public interface AuthService {

    /**
     * 用户注册
     */
    void register(RegisterDto dto);

    /**
     * 用户登录，返回Token和用户信息
     */
    Map<String, Object> login(LoginDto dto);

    /**
     * 退出登录（将Token加入黑名单）
     */
    void logout(String token);
}
