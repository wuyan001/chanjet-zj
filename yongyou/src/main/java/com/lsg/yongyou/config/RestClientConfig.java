package com.lsg.yongyou.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {
    @Bean
    public RestClient restClient() {
        return   RestClient.builder().baseUrl("https://openapi.chanjet.com").build();
    }


    @Bean("restClient2")
    public RestClient restClient2() {
//        return   RestClient.builder().baseUrl("https://www.lansdata.site:8888").build();
        return   RestClient.builder().baseUrl("https://www.lansdata.site/instruction").build();
    }
}
