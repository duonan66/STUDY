package com.learnpath;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.learnpath.dao")
public class LearnPathApplication {

    public static void main(String[] args) {
        SpringApplication.run(LearnPathApplication.class, args);
    }
}
