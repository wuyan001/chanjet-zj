package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 
 * @TableName item_bom
 */
@TableName(value ="item_bom")
@Data
public class ItemBomBean {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;


    @TableField(value = "goodsId")
    private Long goodsId;


    @TableField(value = "pid")
    private Long pid;

    /**
     * 
     */
    @TableField(value = "goodsName")
    private String goodsName;


    /**
     * 是否称重
     */
    @TableField(value = "isWeigh")
    @JsonProperty("isWeigh")
    private boolean isWeigh;


    /**
     * 
     */
    @TableField(value = "goodsCode")
    private String goodsCode;

    @TableField(value = "appKey")
    private String appKey;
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
     * 生产数量--指的是父组件的数量
     */
    @TableField(value = "productionQty")
    private BigDecimal productionQty;


    /**
     * 比例:requiredQty/productionQty
     * 那么新的requireQty2--所对应的数据---直接用ratio*requiredQty2*ratio就可以了
     */
//    @TableField(value = "ratio")
//    private BigDecimal ratio;

    /**
     * 需用数量--指的是生产父组件数量---所需要的子组件的数量
     */
    @TableField(value = "requiredQty")
    private BigDecimal requiredQty;


    /**
     * 相当于订货量--需要多少
     * 需要的精确数量
     */
    @TableField(value = "requiredQty2")
    private BigDecimal requiredQty2;

    /**
     * 成本金额
     */
    @TableField(value = "amount")
    private BigDecimal amount;


    /**
     * 成本单价---这个是固定的--金额是依据需用数量进行变化的
     */
    @TableField(value = "unitCost")
    private BigDecimal unitCost;



    /**
     * 比例:父组件是1斤,需要的子组件是多少
     * 生产量是100斤:需求量是5斤----100斤指的是父组件
     * 那么比例指的是:父组件生产1斤,所需要的父组件是多少
     */
//    @TableField(value = "ratio")
//    private BigDecimal ratio;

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



    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;



    @TableField(exist = false)
    private List<ItemBomBean> children;


    @TableField(exist = false)
    private BigDecimal actualQuantity;

    @TableField(exist = false)
    private BigDecimal actualWeight;

}