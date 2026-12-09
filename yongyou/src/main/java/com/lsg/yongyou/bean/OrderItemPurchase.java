package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 
 * @TableName order_item_purchase
 */
@TableName(value ="order_item_purchase")
@Data
public class OrderItemPurchase {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 货品名称
     */
    @TableField(value = "productName")
    private String productName;

    /**
     * 货品规格
     */
    @TableField(value = "productSpecNo")
    private String productSpecNo;

    /**
     * 货品编码
     */
    @TableField(value = "productCode")
    private String productCode;

    /**
     * 如果是称重的----单价是基准单位的价格;如果是非称重的---单价是订货单位的价格
     */
    @TableField(value = "price")
    private BigDecimal price;

    /**
     * 订货量----1件40斤----1
     */
    @TableField(value = "transQty")
    private BigDecimal transQty;

    /**
     * 订货单位----1件40斤----件
     */
    @TableField(value = "transUomName")
    private String transUomName;

    /**
     * 辅订货量  1件40斤----40---有空的可能
     */
    @TableField(value = "trans2Qty")
    private BigDecimal trans2Qty;

    /**
     * 辅订货单位----1件40斤----斤----有空的可能
     */
    @TableField(value = "trans2UomName")
    private String trans2UomName;

    /**
     * 含税单价
     */
    @TableField(value = "netPriceWithTax")
    private BigDecimal netPriceWithTax;

    /**
     * 含税订货金额
     */
    @TableField(value = "netAmountWithTax")
    private BigDecimal netAmountWithTax;

    /**
     * 
     */
    @TableField(value = "supplierName")
    private String supplierName;

    @TableField(value = "lotNo")
    private String lotNo;

    /**
     * 供应商编码
     */
    @TableField(value = "supplierCode")
    private String supplierCode;

    /**
     * 
     */
    @TableField(value = "bizDate")
    private String bizDate;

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
     * 备注
     */
    @TableField(value = "comments")
    private String comments;

    /**
     * 税率
     */
    @TableField(value = "taxPct")
    private String taxPct;

    /**
     * 
     */
    @TableField(value = "orderId")
    private Long orderId;

    /**
     * 
     */
    @TableField(value = "appKey")
    private String appKey;

    /**
     * 实收数量
     */
    @TableField(value = "actualQuantity")
    private BigDecimal actualQuantity;

    /**
     * 实收重量
     */
    @TableField(value = "actualWeight")
    private BigDecimal actualWeight;

    /**
     * 是否是双单位
     */
    @TableField(value = "hasDoubleUnit")
    private boolean hasDoubleUnit;

    /**
     * 是否称重
     */
    @TableField(value = "isWeigh")
    @JsonProperty("isWeigh")
    private boolean isWeigh;

    /**
     * 完成时间
     */
    @TableField(value = "finishTime")
    private String finishTime;

    /**
     * 
     */
    @TableField(value = "otherKey")
    private Long otherKey;

    /**
     * 
     */
    @TableField(value = "ratio")
    private BigDecimal ratio;

    /**
     * 多计量浮动换算
     */
    @TableField(value = "floatRate")
    private boolean floatRate;

    /**
     * 
     */
    @TableField(value = "goodsCategory")
    private String goodsCategory;

    /**
     * 单件皮重
     */
    @TableField(value = "singleTareWeight")
    private BigDecimal singleTareWeight = BigDecimal.ZERO;
}