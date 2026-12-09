package com.lsg.yongyou.config;


import com.lsg.yongyou.security.filter.JwtAuthenticationTokenFilter;
import com.lsg.yongyou.security.filter.LoginAuthenticationFilter;
import com.lsg.yongyou.security.handler.LocationEntryPoint;
import com.lsg.yongyou.security.handler.LoginFaileHandler;
import com.lsg.yongyou.security.handler.LoginSuccessHandler;
import com.lsg.yongyou.security.handler.NoAuthAccessDeniedHandler;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CorsConfigurer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Autowired
    LoginSuccessHandler loginSuccessHandler;


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // 任何请求都可绕过security,但是login有限制--会触发security
        http.authorizeHttpRequests(e ->
//                e.requestMatchers("/login").hasRole("role_sys") //无效的,默认就是/login
//                        .requestMatchers("/dept/getMdList").hasRole("role_sys") //生效的
                        e.requestMatchers(Constant.annos).permitAll()
                        .anyRequest().authenticated())
                .cors(cors -> {}) // 启用全局 CORS 配置（自动使用 WebMvcConfigurer 的配置）
                .csrf(CsrfConfigurer::disable);  // 禁用 CSRF（根据需求）;
        //登录之前验证token 从token中获取到登录凭证
        http.addFilterBefore(new JwtAuthenticationTokenFilter(), UsernamePasswordAuthenticationFilter.class);

        //重写登陆---当重写登陆过滤器后,那么认证成功后,访问其他api,需要有认证信息--需要配合token使用
        http.addFilterAt(loginAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        //表单设置---必须的
        http.formLogin(e ->
                e.successHandler(loginSuccessHandler)
//                        .loginProcessingUrl("/login").permitAll(false)
                        .failureHandler(new LoginFaileHandler()));
        //未认证就请求/认证后无权限
        http.exceptionHandling(e -> e.authenticationEntryPoint(new LocationEntryPoint()).accessDeniedHandler(new NoAuthAccessDeniedHandler()));

        //退出登陆
        http.logout(logout -> logout.invalidateHttpSession(true));
//        http.csrf(CsrfConfigurer::disable);
//        http.cors(CorsConfigurer::disable);


//        http.csrf(e -> e.disable());
//        http.cors(e -> e.disable());

        return http.build();
    }
    @Resource
    AuthenticationConfiguration authenticationConfiguration;

    private LoginAuthenticationFilter loginAuthenticationFilter() throws Exception {
        LoginAuthenticationFilter filter = new LoginAuthenticationFilter();
//        filter.setAuthenticationSuccessHandler(new LoginSuccessHandler());
        filter.setAuthenticationSuccessHandler(loginSuccessHandler);
        filter.setAuthenticationFailureHandler(new LoginFaileHandler());
        filter.setAuthenticationManager(authenticationConfiguration.getAuthenticationManager());
        filter.setSecurityContextRepository(new HttpSessionSecurityContextRepository());
        return filter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        //明文加密
        return NoOpPasswordEncoder.getInstance();
//        return  new BCryptPasswordEncoder();
    }
}
