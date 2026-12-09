package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.*;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 
 * @TableName item_sale_detail
 */
@TableName(value ="item_sale_detail")
@Data
public class OrderItemSaleDetail {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 
     */
    @TableField(value = "lotNo")
    private String lotNo;

    /**
     * 
     */
//    @TableField(value = "baseOnHandQty")
//    private BigDecimal baseOnHandQty;
//
//    /**
//     *
//     */
//    @TableField(value = "auxOnHandQty")
//    private BigDecimal auxOnHandQty;

    /**
     * 
     */
    @TableField(value = "productName")
    private String productName;

    @TableField(value = "productCode")
    private String productCode;

    @TableField(value = "originalProductCode")
    private String originalProductCode;

    /**
     * 
     */
    @TableField(value = "inventoryLotId")
    private Long inventoryLotId;

    /**
     * 对应主数量------kg
     */
    @TableField(value = "actualWeight")
    private BigDecimal actualWeight;

    /**
     * 对应辅数量----头
     */
    @TableField(value = "actualCount")
    private BigDecimal actualCount;

    /**
     * 
     */
//    @TableField(value = "pigFlag")
//    private boolean pigFlag;

    @TableField(value = "lotCtrl")
    private boolean lotCtrl;

    @TableField(value = "createTime", fill = FieldFill.INSERT)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 
     */
    @TableField(value = "orderItemSaleId")
    private Long orderItemSaleId;

    /**
     * 
     */
    @TableField(value = "storageId")
    private Long storageId;

    @TableField(value = "orderSaleId")
    private Long orderSaleId;

    @TableField(value = "useParent")
    private boolean useParent;

    @TableField(value = "bizDate")
    private String bizDate;

    @TableField(value = "warehouseName")
    private String warehouseName;

    @TableField(value = "warehouseCode")
    private String warehouseCode;

    @TableField(value = "appKey")
    private String appKey;

    @TableField(value = "soldToCustName")
    private String soldToCustName;

    @TableField(value = "originalProductName")
    private String originalProductName;


    @TableField(value = "orderSaleCode")
    private String orderSaleCode;

    @TableField(value = "otherInTime")
    private String otherInTime;
    @TableField(value = "otherOutTime")
    private String otherOutTime;

    @TableField(value = "baseUomName")
    private String baseUomName;


    @TableField(value = "orderInId")
    private Long orderInId;

    @TableField(value = "orderOutId")
    private Long orderOutId;

    @TableField(exist = false)
    private OrderItemSaleBean itemSaleBean;
}