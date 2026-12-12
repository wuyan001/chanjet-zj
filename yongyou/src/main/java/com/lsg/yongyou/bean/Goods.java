package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.lsg.yongyou.dto.GoodsUomOption;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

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
     * 是否启用多计量(好业财)
     */
    @TableField(value = "isMultiUomEnabled")
    @JsonProperty("isMultiUomEnabled")
    private Boolean isMultiUomEnabled;

    /**
     * 辅单位是否浮动换算(好业财)
     */
    @TableField(value = "auxUomIsFloating")
    private Boolean auxUomIsFloating;

    /**
     * 辅计量单位ID(好业财)
     */
    @TableField(value = "auxUomId")
    private Long auxUomId;

    /**
     * 辅计量单位名称(好业财)
     */
    @TableField(value = "auxUomName")
    private String auxUomName;

    /**
     * 默认销售计量单位名称(好业财)
     */
    @TableField(value = "salesUomName")
    private String salesUomName;

    /**
     * 辅单位相对主单位换算比例(1辅=N主)
     */
    @TableField(value = "conversionRate")
    private BigDecimal conversionRate;

    /**
     * 辅计量单位零售价(好业财)
     */
    @TableField(value = "auxUomRetailPrice")
    private BigDecimal auxUomRetailPrice;

    /**
     * 多计量单位与换算配置JSON(好业财)
     */
    @TableField(value = "uomGroupJson")
    private String uomGroupJson;

    /**
     * 货品可选单位列表（供 Web/Android 建单直接消费）
     */
    @TableField(exist = false)
    private List<GoodsUomOption> uomOptions;


    @TableField(value = "appKey")
    private String appKey;
}