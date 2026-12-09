package com.lsg.yongyou.config;

import com.lsg.yongyou.filter_interceptor.TestInterceptor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfiger  implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 这个方法用来注册拦截器，我们自己写好的拦截器需要通过这里添加注册才能生效
        //.addPathPatterns("/**")，设置拦截的范围，/**代表全部
        // .excludePathPatterns是设置白名单，这里本项目中的首页、登录注册、商品的浏览和查找是不需要判断是否已登录的
//        registry.addInterceptor(new TestInterceptor()).addPathPatterns("/**")
//                .excludePathPatterns("/index","/login", "/register");
    }
}
