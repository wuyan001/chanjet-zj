package com.lsg.yongyou.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lsg.yongyou.bean.*;
import com.lsg.yongyou.dto.ResponseRefreshToken;
import com.lsg.yongyou.dto.ResponseToken;
import com.lsg.yongyou.dto.TokenParams;
import com.lsg.yongyou.service.TicketService;
import com.lsg.yongyou.service.TokenService;
import com.lsg.yongyou.mapper.TokenMapper;
import com.lsg.yongyou.utils.DateUtils;
import com.lsg.yongyou.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * @author HP
 * @description 针对表【token】的数据库操作Service实现
 * @createDate 2024-06-29 15:32:42
 */
@Service
@Slf4j
public class TokenServiceImpl extends ServiceImpl<TokenMapper, Token>
        implements TokenService {

    @Autowired
    TicketService ticketService;
    @Autowired
    RestClient restClient;


    @Override
    public Result getToken(String appKey) {
        Token token = getOneOpt(new QueryWrapper<Token>().eq("appKey", appKey)).orElse(null);
        if (token == null) {
            System.out.println(appKey + ": AppKey未入驻,请联系平台");
            return Result.error("AppKey未入驻,请联系平台");
        } else {
            if (StrUtil.isEmptyIfStr(token.getToken())) { //第一次登陆/入驻
                Result result_token = getToken_rpc(appKey);
                return result_token;
            } else { //不是第一次
                //1.token过期了--6天过期
                if (System.currentTimeMillis() - token.getCreateTime() >= token.getExpiresIn() * 1000) { //token过期了--6天过期
                    System.out.println("token过期了");
                    //2.refreshToken过期--29天过期
                    if (System.currentTimeMillis() - token.getCreateTime() >= token.getRefreshExpiresIn() * 1000) {//refreshToken过期--29天过期
                        log.info("refreshToken已过期");
                        return getToken_rpc(appKey);
                    } else {
                        //3.refreshToken没有过期,直接刷新
                        Result result_refresh_token = refreshToken(token);
                        if (result_refresh_token.getCode() == 200) {
                            return result_refresh_token;
                        } else {
                            //4.刷新token失败---远程获取token
                            log.info("刷新token失败,开始远程获取token");
                            return getToken_rpc(appKey);
                        }
                    }
                } else {
                    //5.token没有过期,直接返回
                    log.info("token未过期,直接返回");
                    return Result.success(token);
                }
            }
        }

    }

    @Override
    public Result getToken_rpc(String appKey) {
        log.info("远程获取token");
        Token token = getOneOpt(new LambdaQueryWrapper<Token>().eq(Token::getAppKey, appKey)).orElse(new Token());
        if (StrUtil.isEmptyIfStr(token.getAppKey())) {
            return Result.error("获取token失败:appKey未入驻!");
        }


        Ticket ticket = ticketService.getOneOpt(new QueryWrapper<Ticket>().eq("appKey", token.getAppKey())).orElse(null);
        if (ticket == null) {
            System.out.println(token.getAppKey() + ":ticket为null");
            return Result.error(token.getAppKey() + "ticket为null");
        } else {
            TokenParams params = new TokenParams();
            params.setAppTicket(ticket.getTicket());
            params.setCertificate(ticket.getCertificate());
            //开始获取token----appTicket---后台一直刷新--肯定存在
//            ResponseEntity<ResponseToken> response = restClient.post().uri("/v1/common/auth/selfBuiltApp/generateToken").headers(h -> {
//                h.add("appKey", ticket.getAppKey());
//                h.add("appSecret", ticket.getAppSecret());
//                h.add("Content-Type", "application/json");
//            }).body(params).retrieve().toEntity(ResponseToken.class);
//            ResponseToken body = response.getBody();


            ResponseEntity<String> responseEntiry = restClient.post().uri("/v1/common/auth/selfBuiltApp/generateToken").headers(h -> {
                h.add("appKey", ticket.getAppKey());
                h.add("appSecret", ticket.getAppSecret());
                h.add("Content-Type", "application/json");
            }).body(params).retrieve().toEntity(String.class);
            String body_str = responseEntiry.getBody();
            System.out.println("getToken_rpc::" + body_str);
            if (responseEntiry.getStatusCode().is2xxSuccessful()) {
                JSONObject jsonBody = JSON.parseObject(body_str);
                Boolean result = jsonBody.getBoolean("result");
                if (result) {
                    ResponseToken body = JSON.parseObject(body_str, ResponseToken.class);
                    token.setAppKey(ticket.getAppKey());
                    token.setAppSecret(ticket.getAppSecret());
                    token.setToken(body.getValue().getAccessToken());
                    token.setRefreshToken(body.getValue().getRefreshToken());
                    token.setUpdateTime(DateUtils.get_hms2());
                    token.setCreateTime(System.currentTimeMillis());
                    token.setExpiresIn(body.getValue().getExpiresIn());
                    token.setRefreshExpiresIn(body.getValue().getRefreshExpiresIn());
                    //更新
                    updateById(token);
                    return Result.success(token);

                } else {
                    System.out.println(DateUtils.get_hms2() + "//////" + token.getAppKey() + ":获取token失败,信息是" + body_str);
                    return Result.error(body_str);
                }


            } else {
                System.out.println(token.getAppKey() + ":获取token失败,信息是" + body_str);
                return Result.error(body_str);
            }
        }
    }

    private Result refreshToken(Token token) {
        log.info("刷新token");
        String url = "/auth/v2/refreshToken?grantType=refresh_token&refreshToken=" + token.getRefreshToken();
        ResponseEntity<String> responseEntiry = restClient.get().uri(url).headers(h -> {
            h.add("appKey", token.getAppKey());
            h.add("appSecret", token.getAppSecret());
            h.add("Content-Type", "application/json");
        }).retrieve().toEntity(String.class);
        String body = responseEntiry.getBody();

        if (responseEntiry.getStatusCode().is2xxSuccessful()) {
            JSONObject jsonBody = JSON.parseObject(body);
            int code = jsonBody.getIntValue("code");
            if (code == 200) {
                ResponseRefreshToken response = JSON.parseObject(body, ResponseRefreshToken.class);
                //更新数据
                token.setToken(response.getResult().getAccess_token());
                token.setRefreshToken(response.getResult().getRefresh_token());
                token.setUpdateTime(DateUtils.get_hms2());
                token.setCreateTime(System.currentTimeMillis());
                token.setExpiresIn(response.getResult().getExpires_in());
                token.setRefreshExpiresIn(response.getResult().getRefresh_expires_in());
                updateById(token);
                log.info("刷新token成功:{}", response.getResult());
                return Result.success(token);
            } else {
                System.out.println(token.getAppKey() + ":刷新token失败,信息是" + body);
                return Result.error(body);
            }
        } else {
            System.out.println(token.getAppKey() + ":刷新token失败,信息是" + body);
            return Result.error(body);

        }
    }

}




