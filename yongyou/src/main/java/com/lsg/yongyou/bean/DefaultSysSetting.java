package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

public class DefaultSysSetting {
    public static  boolean sutoSyncOrder = true;
}