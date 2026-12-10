package com.lsg.yongyou.security.handler;

import com.lsg.yongyou.bean.User;
import com.lsg.yongyou.config.Constant;
import com.lsg.yongyou.utils.DateUtils;
import com.lsg.yongyou.utils.JwtUtils;
import com.lsg.yongyou.utils.Result;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication auth) throws IOException, ServletException {
        User user = (User) auth.getPrincipal();

        System.out.println(DateUtils.get_hms2()+"::登陆成功::"+user);
        response.setContentType("application/json;charset=UTF-8");


        //token中可以获取到auth--auth中可以获取到user
        String token = JwtUtils.token(auth, Constant.token_expires_time);
        String refreshToken = JwtUtils.token(auth, Constant.token_refresh_expires_time);
        response.addHeader("token", token);
        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("appKey", user.getAppkey());
        data.put("password", user.getPassword());
        data.put("roles", Arrays.asList(user.getRoles().split(",")));
        data.put("accessToken", token);
        data.put("uid", user.getId());
        data.put("refreshToken", refreshToken);
        data.put("expires", System.currentTimeMillis() + Constant.token_expires_time); //token的过期时间--12小时后
        data.put("orderTransType",user.getOrderTransType());//单据转换类型
        data.put("userType", user.getType());//产品类型 1:好业财 2:T+
        log.info("登录成功 {}", user.getUsername());

        response.getWriter().write(Result.okJSON(data));

    }
}
