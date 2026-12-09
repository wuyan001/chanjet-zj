package com.lsg.yongyou.dto;

import lombok.Data;

@Data
public class ResponseToken{
    private boolean result;
    private String traceId;
    private String error;
    private Value value;


    @Data
    public   class Value{
        private long expiresIn;
        private String appName;
        private String scope;
        private String accessToken;
        private String userId;
        private String orgId;
        private String refreshToken;
        private long refreshExpiresIn;
    }
}