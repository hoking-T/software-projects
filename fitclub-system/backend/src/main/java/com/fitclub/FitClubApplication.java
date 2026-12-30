package com.fitclub;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.fitclub.module.**.mapper")
@EnableScheduling
public class FitClubApplication {
    public static void main(String[] args) {
        SpringApplication.run(FitClubApplication.class, args);
    }
}
