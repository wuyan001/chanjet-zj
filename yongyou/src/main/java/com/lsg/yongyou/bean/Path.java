package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 
 * @TableName path
 */
@TableName(value ="path")
@Data
public class Path implements Serializable {
    /**
     * 
     */
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    /**
     * 
     */
    @TableField(value = "name")
    private String name;

    /**
     * 
     */
    @TableField(value = "ps")
    private String ps;

    /**
     * 
     */
    @TableField(value = "appkey")
    private String appkey;


    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


    /**
     * 下单客户数
     */
    @TableField(exist = false)
    private long countCust;
    /**
     * 下单数
     */
    @TableField(exist = false)
    private int countOrders;


    /**
     * 订单金额
     */
    @TableField(exist = false)
    private String orderMoney;


    /**
     * 分拣金额
     */
    @TableField(exist = false)
    private String sortMoney;


    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}