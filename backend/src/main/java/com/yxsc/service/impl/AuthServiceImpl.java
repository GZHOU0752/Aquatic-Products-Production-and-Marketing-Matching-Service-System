package com.yxsc.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yxsc.common.exception.BusinessException;
import com.yxsc.dto.LoginDto;
import com.yxsc.dto.RegisterDto;
import com.yxsc.entity.User;
import com.yxsc.mapper.UserMapper;
import com.yxsc.service.AuthService;
import com.yxsc.utils.JwtUtils;
import com.yxsc.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final RedisUtils redisUtils;

    private static final String TOKEN_BLACKLIST_PREFIX = "token:blacklist:";

    @Override
    public void register(RegisterDto dto) {
        // 校验用户名唯一
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 校验手机号唯一
        if (StrUtil.isNotBlank(dto.getPhone())) {
            count = userMapper.selectCount(
                    new LambdaQueryWrapper<User>().eq(User::getPhone, dto.getPhone()));
            if (count > 0) {
                throw new BusinessException("手机号已被注册");
            }
        }

        // 校验角色
        if (!"FARMER".equals(dto.getRole()) && !"BUYER".equals(dto.getRole())) {
            throw new BusinessException("角色只能为FARMER或BUYER");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPhone(dto.getPhone());
        user.setNickname(StrUtil.isNotBlank(dto.getNickname()) ? dto.getNickname() : dto.getUsername());
        user.setRole(dto.getRole());
        user.setStatus(1);

        userMapper.insert(user);
        log.info("用户注册成功: {}", dto.getUsername());
    }

    @Override
    public Map<String, Object> login(LoginDto dto) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被冻结，请联系管理员");
        }

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 生成Token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 生成头像URL：已有则用已有，否则用 UI Avatars 生成首字头像
        String avatar = user.getAvatar();
        if (StrUtil.isBlank(avatar)) {
            String name = StrUtil.isNotBlank(user.getNickname()) ? user.getNickname() : user.getUsername();
            String firstChar = name.substring(0, 1);
            avatar = "https://ui-avatars.com/api/?name=" + firstChar + "&size=80&background=60a5fa&color=fff&font-size=0.4";
        }

        // 构建返回信息
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("nickname", user.getNickname());
        result.put("avatar", avatar);
        result.put("role", user.getRole());
        result.put("phone", user.getPhone());

        log.info("用户登录成功: {}", dto.getUsername());
        return result;
    }

    @Override
    public void logout(String token) {
        // 将Token加入Redis黑名单，过期时间与Token一致
        try {
            long expiration = jwtUtils.parseToken(token).getExpiration().getTime() - System.currentTimeMillis();
            if (expiration > 0) {
                redisUtils.set(TOKEN_BLACKLIST_PREFIX + token, "1", expiration, TimeUnit.MILLISECONDS);
            }
        } catch (Exception e) {
            log.warn("Redis写入Token黑名单失败: {}", e.getMessage());
        }
        log.info("用户退出登录");
    }
}
