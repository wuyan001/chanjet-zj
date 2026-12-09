package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 
 * @TableName order_purchase
 */
@TableName(value ="order_purchase")
@Data
public class OrderPurchase {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 
     */
    @TableField(value = "code")
    private String code;

    /**
     * 单据日期
     */
    @TableField(value = "bizDate")
    private String bizDate;

    /**
     * 是否已同步
     */
    @TableField(value = "synced")
    private boolean synced = false;

    /**
     * 供应商名称
     */
    @TableField(value = "supplierName")
    private String supplierName;

    /**
     * 供应商编码
     */
    @TableField(value = "supplierCode")
    private String supplierCode;

    /**
     * 含税总金额
     */
    @TableField(value = "OrigTotalTaxAmount")
    private BigDecimal origTotalTaxAmount;

    /**
     * 
     */
    @TableField(value = "count")
    private Integer count;

    /**
     * 备注
     */
    @TableField(value = "Memo")
    private String memo;

    /**
     * 
     */
    @TableField(value = "finishCount")
    private Integer finishCount;

    /**
     * 
     */
    @TableField(value = "uploadTime")
    private String uploadTime;

    /**
     * 
     */
    @TableField(value = "createTime", fill = FieldFill.INSERT)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 
     */
    @TableField(value = "otherKey")
    private Long otherKey;

    /**
     * 仓库编码
     */
    @TableField(value = "warehouseCode")
    private String warehouseCode;

    /**
     * 
     */
    @TableField(value = "warehouseName")
    private String warehouseName;

    /**
     * 推送畅捷通失败重试次数
     */
    @TableField(value = "retryCount")
    private Integer retryCount;

    /**
     * 
     */
    @TableField(value = "code2")
    private String code2;

    /**
     * 
     */
    @TableField(value = "id2")
    private Long id2;

    /**
     * 
     */
    @TableField(value = "externalCode")
    private String externalCode;

    /**
     * 
     */
    @TableField(value = "appKey")
    private String appKey;

    /**
     * 拆弹时间
     */
    @TableField(value = "splitOrderTime")
    private String splitOrderTime;

    /**
     * 
     */
    @TableField(value = "pid")
    private Long pid;


    @TableField(exist = false)
    private List<OrderItemPurchase> list_items;
    @TableField(exist = false)
    private List<OrderPurchase>children;
}