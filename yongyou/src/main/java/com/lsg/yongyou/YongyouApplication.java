package com.lsg.yongyou;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@Slf4j
//public class YongyouApplication {
public class YongyouApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        System.out.println("==========================");
        System.out.println("qidongle======");
        log.warn("===================启动了");
        return builder.sources(YongyouApplication.class);
    }

    public static void main(String[] args) {

        SpringApplication.run(YongyouApplication.class, args);
    }

}
