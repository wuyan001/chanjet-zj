package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 
 * @TableName customer_price
 */
@TableName(value ="customer_price")
@Data
public class CustomerPrice {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 
     */
    @TableField(value = "otherId")
    private Long otherId;

    /**
     * 
     */
    @TableField(value = "customerCode")
    private String customerCode;

    @TableField(value = "customerName")
    private String customerName;


    @TableField(value = "chanjetUpdateTime")
    private String chanjetUpdateTime;

    /**
     * 
     */
    @TableField(value = "customerId")
    private Long customerId;

    @TableField(value = "productId")
    private Long productId;

    /**
     * 
     */
    @TableField(value = "productName")
    private String productName;

    /**
     * 
     */
    @TableField(value = "productCode")
    private String productCode;

    /**
     * 
     */
    @TableField(value = "unitName")
    private String unitName;

    /**
     * 
     */
    @TableField(value = "unitCode")
    private String unitCode;

    /**
     * 
     */
    @TableField(value = "spec")
    private String spec;

    /**
     * 成交价
     */
    @TableField(value = "transactionPrice")
    private BigDecimal transactionPrice;

    /**
     * 
     */
    @TableField(value = "appKey")
    private String appKey;
}