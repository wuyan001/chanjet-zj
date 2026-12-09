package com.lsg.yongyou.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public enum ResultCode {

    SUCCESS(200,"成功"),
    ERROR(500,"失败"),
    ERROR_SORTED(5001,"货品已被分拣"),
    NOAUTH(401,"无权限"),
    USERNAME_NOT_FOUND(1002,"用户名未找到");
    private Integer code;
    private String msg;

}

