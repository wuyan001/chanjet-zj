package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 
 * @TableName order_assembly
 */
@TableName(value ="order_assembly")
@Data
public class OrderAssembly {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField(value = "createTime", fill = FieldFill.INSERT)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 
     */
    @TableField(value = "appKey")
    private String appKey;

//    /**
//     * 有几个父件
//     */
//    @TableField(value = "countFu")
//    private Integer countFu;

    /**
     * 
     */
    @TableField(value = "pushedTime")
    private String pushedTime;

    @TableField(value = "code")
    private String code;

    /**
     * 
     */
    @TableField(value = "retryCount")
    private Integer retryCount;
}