package com.smartclinic.apigateway.config;

import com.smartclinic.apigateway.filter.JwtFilter;
import com.smartclinic.apigateway.util.JwtUtil;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<JwtFilter> jwtFilterRegistration(JwtUtil jwtUtil) {
        FilterRegistrationBean<JwtFilter> bean = new FilterRegistrationBean<>();
        bean.setFilter(new JwtFilter(jwtUtil));
        bean.addUrlPatterns("/api/*"); // everything under /api is protected
        return bean;
    }
}