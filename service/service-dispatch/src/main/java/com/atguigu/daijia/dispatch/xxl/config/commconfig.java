package com.atguigu.daijia.dispatch.xxl.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class commconfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

}
