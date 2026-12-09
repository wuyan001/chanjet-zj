package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 *
 * @TableName item_xiaoshou
 */
@TableName(value = "order_item_sale")
@Data
public class OrderItemSaleBean implements Serializable {
    /**
     *
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 第三方id
     */
    @TableField(value = "otherKey")
    private Long otherKey;


    /**
     * 货品名称
     */
    @TableField(value = "productName")
    private String productName;

    @TableField(value = "jp")
    private String jp;

    /**
     * 货品编码
     */
    @TableField(value = "productCode")
    private String productCode;

    /**
     * 货品规格
     */
    @TableField(value = "productSpecNo")
    private String productSpecNo;

    @TableField(value = "bizDate")
    private String bizDate;

    @TableField(value = "appKey")
    private String appKey;


    /**
     * 价格
     */
    @TableField(value = "netPriceWithTax")
    private BigDecimal netPriceWithTax;


    /**
     * 金额
     */
    @TableField(value = "netAmountWithTax")
//    private BigDecimal netAmountWithTax = BigDecimal.ZERO;
    private String netAmountWithTax;

    /**
     * 主单位--斤
     */
    @TableField(value = "productBaseUomName")
    private String productBaseUomName;

    /**
     * 基准数量(转成基准单位后的数量)
     */
    @TableField(value = "vAvailSalesBaseQty")
    @JsonProperty("vAvailSalesBaseQty")
    private String vAvailSalesBaseQty;

    /**
     * 订货量
     * 下单1件---这里就是1件---这里是使用的单位
     */
    @TableField(value = "transQty")
    private BigDecimal transQty;
    /**
     * 如果是称重的----单价是基准单位的价格
     * 如果是非称重的---单价是订货单位的价格
     * <p>
     * <p>
     * 1.同一个货品,订货单位是件,与订货单位是斤-----他们两个所对应的单价是不一样的
     * 这里是使用呢单位
     *
     */
    @TableField(value = "price")
    private BigDecimal price;

    /**
     * 订货单位
     * 下单1件---这里就是1件
     */
    @TableField(value = "transUomName")
    private String transUomName;


    /**
     * 辅订货量--转换后的
     * 下单1件----那么这里就是40斤----转换后的 单位
     * 下单40斤----那么这里就是1件----转换后的 单位
     */
    @TableField(value = "trans2Qty")
    private BigDecimal trans2Qty  = BigDecimal.ZERO;

    /**
     * 辅订货单位--转换后的
     * 下单1件----那么这里就是40斤----转换后的 单位
     * 下单40斤----那么这里就是1件----转换后的 单位
     */
    @TableField(value = "trans2UomName")
    private String trans2UomName;

    /**
     * 备注
     */
    @TableField(value = "comments")
    private String comments;

    /**
     * 仓库编码
     */
    @TableField(value = "warehouseCode")
    private String warehouseCode;

    @TableField(value = "warehouseName")
    private String warehouseName;

    /**
     * 货品类别
     */
    @TableField(value = "goodsCategory")
    private String goodsCategory;




    /**
     * 税率
     */
    @TableField(value = "taxPct")
    private Double taxPct;

    /**
     * 在今天的单据中的排序----依据客户来排序---同一个客户是一个顺序
     * 这里的顺序---指的是外部单据上给客户排的顺序
     */
    @TableField(value = "index2")
    private Long index2;

    /**
     * 报价---订货价
     */
    @TableField(value = "listPrice")
    private Double listPrice;


    /**
     * 是否免费
     */
    @TableField(value = "isFreeGift")
    private Integer isFreeGift;
    @TableField(value = "orderId")
    private Long orderId;

    @TableField(value = "soldToCustName")
    private String soldToCustName;

    @TableField(value = "soldToCustCode")
    private String soldToCustCode;

    @TableField(value = "actualQuantity")
    private String actualQuantity;

    @TableField(value = "actualWeight")
    private String actualWeight;

    //是否是双单位--主单位是称重,订货单位是计数------1件2斤     1件10提(这个不是)
    @TableField(value = "hasDoubleUnit")
    private boolean hasDoubleUnit;
    /**
     * 是否称重
     */
    @TableField(value = "isWeigh")
    @JsonProperty("isWeigh")
    private boolean isWeigh;

    //分割品----使用了母件的批次
    @TableField(value = "hasParentLot")
    private boolean hasParentLot;
    /**
     * 分拣完成时间
     */
    @TableField(value = "finishTime")
    private String finishTime;


    /**
     * 分拣人Id
     */
    @TableField(value = "workerId")
    private Long workerId;
    /**
     * 分拣人名称
     */
    @TableField(value = "workerName")
    private String workerName;


    @TableField(value = "pathName")
    private String pathName;


    //是否是白条
//    @TableField(value = "pigFlag")
//    private boolean pigFlag;

    //是否是批次管理
    @TableField(value = "lotCtrl")
    private boolean lotCtrl;


    //是否是分割品
    @TableField(value = "cutProduct")
    private boolean cutProduct;


    @TableField(value = "ratio")
    private BigDecimal ratio;

    /**
     * 折扣率
     */
    @TableField(value = "discount")
    private BigDecimal discount;


    /**
     * 结算数量
     */
    @TableField(value = "settleCount")
    private BigDecimal settleCount;


    /**
     * 多计量浮动换算
     * 固定换算--------那么回传数据时候,只能回传一个数值
     * 浮动换算--------那么回传数据时候,可以回传两个数值
     */
    @TableField(value = "floatRate")
    private boolean floatRate;


    /**
     * 多级包装数量文本--浮动:包含了两个数值和单位---固定:只显示一个单位
     * 固定换算: "hierarchyPkgQtysText": "10件",
     * 浮动换算:  "hierarchyPkgQtysText": "10件/100千克",
     */
    @TableField(value = "hierarchyPkgQtysText")
    private String hierarchyPkgQtysText;


    //分拣量--称重的,不称重的--都用这个字段
//    @TableField(exist = false)
//    private String sortCount;


//    @TableField(exist = false)
//    private String numberPlate;
//    @TableField(exist = false)
//    private String driverName;

    @TableField(exist = false)
    private OrderSaleBean orderSale;

    @TableField(exist = false)
    private String lotNo;


    //包含的子item的ids
    @TableField(exist = false)
    private String list_item_ids;

    @TableField(exist = false)
    private String progress;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;


    @TableField(exist = false)
    private List<OrderItemSaleDetail> list_details;

    //用于分拣app---返回携带最新的库存信息而已
    @TableField(exist = false)
    private List<StorageBean> list_storage;
}