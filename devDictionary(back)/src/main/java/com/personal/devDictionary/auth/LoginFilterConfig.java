package com.personal.devDictionary.auth;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*
[주요 역할]
        1. LoginCheckFilter 등록시키고
        2. 필터 등록 정보를 반환
*/

@Configuration
public class LoginFilterConfig {


    @Bean
    public FilterRegistrationBean<LoginCheckFilter> authRegistration(
            LoginCheckFilter filter
    ) {
        FilterRegistrationBean<LoginCheckFilter> registrationBean = new FilterRegistrationBean<>(filter);

        return registrationBean;
    }
}

