package com.yxsc;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.yxsc.mapper")
@EnableAsync
@EnableScheduling
public class YxscApplication {

    public static void main(String[] args) {
        SpringApplication.run(YxscApplication.class, args);
        System.out.println("========================================");
        System.out.println("  粤西水产产销对接服务系统启动成功!");
        System.out.println("========================================");
    }
}
