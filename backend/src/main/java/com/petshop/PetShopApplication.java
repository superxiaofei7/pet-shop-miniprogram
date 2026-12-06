package com.petshop;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 宠物商城后端启动类。
 *
 * <p>采用模块化单体（modular monolith）组织代码：user / product / cart / order /
 * service / marketing / ai / admin 各业务域独立分包，后续可平滑拆分为微服务。</p>
 */
@SpringBootApplication
@EnableScheduling
@MapperScan("com.petshop.**.mapper")
public class PetShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(PetShopApplication.class, args);
    }
}
