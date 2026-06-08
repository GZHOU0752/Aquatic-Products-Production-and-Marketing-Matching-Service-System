package com.yxsc.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yxsc.entity.User;
import com.yxsc.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器：确保测试账号存在且密码正确BCrypt编码
 */
@Slf4j
@Component
@Profile("!prod")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initUser("admin", "admin123", "13800000000", "系统管理员", "ADMIN");
        initUser("farmer1", "admin123", "13800000001", "陈建国", "FARMER");
        initUser("farmer2", "admin123", "13800000002", "黄志强", "FARMER");
        initUser("buyer1", "admin123", "13900000001", "李明", "BUYER");
        initUser("buyer2", "admin123", "13900000002", "王芳", "BUYER");
        log.info("测试账号初始化完成");
    }

    private void initUser(String username, String rawPassword, String phone, String nickname, String role) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (count == 0) {
            User user = new User();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(rawPassword));
            user.setPhone(phone);
            user.setNickname(nickname);
            user.setRole(role);
            user.setStatus(1);
            userMapper.insert(user);
            log.info("创建测试账号: {} (角色: {})", username, role);
        } else {
            User existing = userMapper.selectOne(
                    new LambdaQueryWrapper<User>().eq(User::getUsername, username));
            if (existing != null && !passwordEncoder.matches(rawPassword, existing.getPassword())) {
                existing.setPassword(passwordEncoder.encode(rawPassword));
                userMapper.updateById(existing);
                log.info("修复测试账号密码: {}", username);
            }
        }
    }
}
