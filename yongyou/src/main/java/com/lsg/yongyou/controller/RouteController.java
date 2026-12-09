package com.lsg.yongyou.controller;

import com.lsg.yongyou.config.Constant;
import com.lsg.yongyou.dto.TokenPojo;
import com.lsg.yongyou.utils.JwtUtils;
import com.lsg.yongyou.utils.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@RestController
public class RouteController {

    @GetMapping("/route/getRoutes")
    public Result getAsyncRoutes(){
        return Result.success(new ArrayList<>());
    }

    @PostMapping("/refreshToken")
    public Result refreshToken(@RequestBody TokenPojo pojo){
        Map<String, Object> data = new HashMap<>();
        //直接重新生成token即可
        String token = JwtUtils.refreshToken(pojo.getRefreshToken());
        String refreshToken = JwtUtils.refreshRefreshToken(pojo.getRefreshToken());
        data.put("accessToken", token);
        data.put("refreshToken", refreshToken);
        data.put("expires", System.currentTimeMillis() + Constant.token_expires_time); //token的过期时间--12小时后
        return Result.success(data);
    }
}
