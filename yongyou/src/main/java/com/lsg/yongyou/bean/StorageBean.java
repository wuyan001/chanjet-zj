package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.*;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 
 * @TableName storage
 */
@TableName(value ="storage")
@Data
public class StorageBean {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 
     */
    @TableField(value = "productCode")
    private String productCode;

    /**
     * 
     */
    @TableField(value = "productName")
    private String productName;

    /**
     * 
     */
    @TableField(value = "productId")
    private Long productId;


    @TableField(value = "appKey")
    private String appKey;

    /**
     * 批次
     */
    @TableField(value = "lotNo")
    private String lotNo;

    /**
     * 批次在仓库中的id
     */
    @TableField(value = "inventoryLotId")
    private Long inventoryLotId;

    /**
     * 主计量单位
     */
    @TableField(value = "baseUomName")
    private String baseUomName;

    @TableField(value = "warehouseName")
    private String warehouseName;

    @TableField(value = "warehouseCode")
    private String warehouseCode;

    /**
     * 现存量(主)
     */
    @TableField(value = "baseOnHandQty")
    private BigDecimal baseOnHandQty;

    /**
     * 辅计量单位
     */
    @TableField(value = "auxUomName")
    private String auxUomName;

    /**
     * 剩余现存量(主)
     */
    @TableField(value = "remainBaseOnHandQty")
    private BigDecimal remainBaseOnHandQty;

    /**
     * 剩余现存量(辅)
     */
    @TableField(value = "remainAuxOnHandQty")
    private BigDecimal remainAuxOnHandQty;

    /**
     * 现存量(辅)
     */
    @TableField(value = "auxOnHandQty")
    private BigDecimal auxOnHandQty;

    @TableField(value = "createTime", fill = FieldFill.INSERT)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 
     */
    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}