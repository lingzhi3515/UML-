package edu.fdzc.mall.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("edu.fdzc.mall.user.mapper")
@ComponentScan(basePackages = {
        "edu.fdzc.mall.user",      // 用户模块
        "edu.fdzc.mall.product",   // 商品模块（重要！）
        "edu.fdzc.common"          // 公共模块
})
public class MallUserApplication {
    public static void main(String[] args) {
        SpringApplication.run(MallUserApplication.class, args);
    }
}