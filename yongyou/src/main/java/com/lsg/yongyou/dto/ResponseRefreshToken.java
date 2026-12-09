package com.lsg.yongyou.dto;

import lombok.Data;

@Data
public class ResponseRefreshToken {
    private Result result;
    private String code;
    private String message;

    @Data
    public class Result{
//        private String accessToken;
        private String access_token;
//        private String refreshToken;
        private String refresh_token;
//        private String appName;
        private String app_name;
//        private String userId;
        private String user_id;
//        private String orgId;
        private String org_id;
//        private long refreshExpiresIn;
        private long refresh_expires_in;
        private String scope;
//        private long expiresIn;
        private long expires_in;
        private String appId;
        private String userAuthPermanentCode;
        private String sid;
    }
}