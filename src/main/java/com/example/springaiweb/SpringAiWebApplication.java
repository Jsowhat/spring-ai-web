package com.example.springaiweb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring AI Web应用主类
 * 负责启动Spring Boot应用程序
 */
@SpringBootApplication
public class SpringAiWebApplication {

    /**
     * 应用程序主入口方法
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SpringAiWebApplication.class, args);
    }
}