package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 
 * @TableName label
 */
@TableName(value ="label")
@Data
public class Label {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 
     */
    @TableField(value = "labelWidth")
    private String labelWidth;

    /**
     * 标签宽度(mm)
     */
    @TableField(value = "labelHeight")
    private String labelHeight;


    @TableField(value = "defaultTextSize")
    private float defaultTextSize = 32f;
    /**
     * 
     */
    @TableField(value = "orgId")
    private String orgId;

    @TableField(value = "createTime", fill = FieldFill.INSERT)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 
     */
    @TableField(value = "updateBy", fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /**
     * 是否激活
     */
    @TableField(value = "active")
    private Integer active;

    /**
     * 标签类型
     */
    @TableField(value = "type")
    private Integer type;

    @TableField(exist = false)
    private List<LableWidget> widgets;
}