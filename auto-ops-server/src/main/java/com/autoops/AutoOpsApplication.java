package com.autoops;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.autoops.mapper")
public class AutoOpsApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutoOpsApplication.class, args);
    }
}
