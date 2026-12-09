package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 
 * @TableName sys_setting
 */
@TableName(value ="sys_setting")
@Data
public class SystemSettingBean {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 
     */
    @TableField(value = "autoSyncOrder")
    private boolean autoSyncOrder = false;

    @TableField(value = "openDoubleUnit")
    private boolean openDoubleUnit = false;


    /**
     * 
     */
    @TableField(value = "appKey")
    private String appKey;

    /**
     * 
     */
    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}