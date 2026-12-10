package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 
 * @TableName goods
 */
@TableName(value ="goods")
@Data
public class Goods {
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
    @TableField(value = "code")
    private String code;

    /**
     * 
     */
    @TableField(value = "name")
    private String name;

    //是否开启了批次管理
    @TableField(value = "lotCtrlEnabled")
    private boolean lotCtrlEnabled;

    /**
     * 
     */
    @TableField(value = "specNo")
    private String specNo;

    /**
     * 主计量单位名称
     */
    @TableField(value = "baseUomName")
    private String baseUomName;


    /**
     * 是否称重
     */
    @TableField(value = "isWeigh")
    @JsonProperty("isWeigh")
    private boolean isWeigh;

    /**
     * 主计量单位编码
     */
    @TableField(value = "baseUomCode")
    private String baseUomCode;

    /**
     * 默认仓库名称
     */
    @TableField(value = "defaultWarehouseName")
    private String defaultWarehouseName;

    /**
     * 默认仓库编码
     */
    @TableField(value = "defaultWarehouseCode")
    private String defaultWarehouseCode;

    /**
     * 商品分类名称
     */
    @TableField(value = "parentName")
    private String parentName;

    /**
     * 商品分类编码
     */
    @TableField(value = "parentCode")
    private String parentCode;

    /**
     * 基础零售价
     */
    @TableField(value = "baseUomRetailPrice")
    private BigDecimal baseUomRetailPrice;

    /**
     * 税率
     */
    @TableField(value = "taxRate")
    private BigDecimal taxRate;



    /**
     * 是否是多单位
     */
    @TableField(value = "isMultiUomEnabled")
    private boolean isMultiUomEnabled;

    /**
     * 是否是浮动换算
     */
    @TableField(value = "auxUomIsFloating")
    private boolean auxUomIsFloating;

    /**
     * 最近销售价格
     */
    @TableField(value = "lastSalePrice")
    private BigDecimal lastSalePrice;

    /**
     * 辅单位
     */
    @TableField(value = "auxUomName")
    private String auxUomName;

    /**
     *
     */
    @TableField(value = "auxUomCode")
    private String auxUomCode;

    /**
     * 主辅单位换算比例  辅单位/主单位
     */
    @TableField(value = "auxUomConversionRate")
    private BigDecimal auxUomConversionRate;


    @TableField(value = "appKey")
    private String appKey;
}