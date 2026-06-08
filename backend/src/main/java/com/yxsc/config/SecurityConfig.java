package com.yxsc.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> {})
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // 公开接口
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/doc.html", "/webjars/**", "/v3/api-docs/**", "/swagger-resources/**").permitAll()
                // 供需信息、价格行情 - 查询公开
                .requestMatchers(HttpMethod.GET, "/api/supply/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/demand/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/price/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/traceability/**").permitAll()
                // 需要养殖户/采购商角色的接口
                .requestMatchers(HttpMethod.POST, "/api/supply/**").hasAnyRole("FARMER", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/supply/**").hasAnyRole("FARMER", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/supply/**").hasAnyRole("FARMER", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/demand/**").hasAnyRole("BUYER", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/demand/**").hasAnyRole("BUYER", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/demand/**").hasAnyRole("BUYER", "ADMIN")
                // 订单接口 - 需要登录
                .requestMatchers("/api/order/**").authenticated()
                // 匹配接口 - 需要登录
                .requestMatchers("/api/match/**").authenticated()
                // 用户接口 - 需要登录
                .requestMatchers("/api/user/**").authenticated()
                // 管理员接口
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                // 其他请求需认证
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
