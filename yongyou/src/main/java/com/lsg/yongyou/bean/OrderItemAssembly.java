package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.*;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 
 * @TableName order_item_assembly
 */
@TableName(value ="order_item_assembly")
@Data
public class OrderItemAssembly {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 
     */
    @TableField(value = "goodsName")
    private String goodsName;

    /**
     * 
     */
    @TableField(value = "goodsCode")
    private String goodsCode;

    /**
     * 
     */
    @TableField(value = "goodsId")
    private Long goodsId;

    /**
     * 主单位id
     */
    @TableField(value = "uomId")
    private Long uomId;

    /**
     * 主单位名称
     */
    @TableField(value = "uomName")
    private String uomName;

    /**
     * 生产数量
     */
    @TableField(value = "productionQty")
    private BigDecimal productionQty;

    /**
     * 需用数量
     */
    @TableField(value = "requiredQty")
    private BigDecimal requiredQty;

    /**
     * 相当于订货量
     */
    @TableField(value = "requiredQty2")
    private BigDecimal requiredQty2;

    /**
     * 仓库编码
     */
    @TableField(value = "warehouseCode")
    private String warehouseCode;

    /**
     * 仓库名称
     */
    @TableField(value = "warehouseName")
    private String warehouseName;

    /**
     * 
     */
//    @TableField(value = "updateTime")
//    private Date updateTime;

    /**
     * 
     */
    @TableField(value = "appKey")
    private String appKey;

    /**
     * 成本金额
     */
    @TableField(value = "amount")
    private BigDecimal amount;

    /**
     * 比例:requiredQty/productionQty
     * 那么新的requireQty2--所对应的数据---直接用ratio*requiredQty2*ratio就可以了
     */
//    @TableField(value = "ratio")
//    private BigDecimal ratio;

    /**
     * 成本单价
     */
    @TableField(value = "unitCost")
    private BigDecimal unitCost;

    /**
     * 
     */
    @TableField(value = "pid")
    private Long pid;

    /**
     * 
     */
    @TableField(value = "isWeigh")
    @JsonProperty("isWeigh")
    private boolean isWeigh;

    /**
     * 
     */
    @TableField(value = "actualWeight")
    private BigDecimal actualWeight;

    /**
     * 
     */
    @TableField(value = "actualCount")
    private BigDecimal actualCount;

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
    @TableField(value = "orderId")
    private Long orderId;

    /**
     * 
     */
    @TableField(value = "pushedTime")
    private String pushedTime;

    @TableField(value = "code")
    private String code;
}