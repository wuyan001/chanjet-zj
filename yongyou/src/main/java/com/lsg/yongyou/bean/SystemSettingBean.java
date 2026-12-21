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
     * 依据货品类别本地同步畅捷通商品-货品类别名称(逗号分隔)
     */
    @TableField(value = "needGoodsTypes")
    private String needGoodsTypes;

    /**
     * 单据创建日期设置:1-默认(当天日期) 2-第二天
     */
    @TableField(value = "pushDateType")
    private Integer pushDateType = 1;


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