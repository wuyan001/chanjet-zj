package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;


@TableName(value ="order_sale")
@Data
public class OrderSaleBean implements Serializable {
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
     *
     */
    @TableField(value = "code")
    private String code;

    /**
     * 上传成功,返回对应单据的code
     */
    @TableField(value = "code2")
    private String code2;

    /**
     * 上传成功,返回对应单据的id
     */
    @TableField(value = "id2")
    private Long id2;

    /**
     * 上传时候,给要生成的单据的编码
     */
    @TableField(value = "externalCode")
    private String externalCode;
    /**
     * 票据类型
     */
    @TableField(value = "expenseNoteTypeEnum")
    private String expenseNoteTypeEnum;

    /**
     * 客户
     */
    @TableField(value = "soldToCustName")
    private String soldToCustName;

    @TableField(value = "createTime", fill = FieldFill.INSERT)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


    /**
     * 单据日期
     */
    @TableField(value = "bizDate")
    private String bizDate;



    /**
     * 预计交货日期
     */
    @TableField(value = "expectedDeliveryDate")
    private String expectedDeliveryDate;

    /**
     * 备注
     */
    @TableField(value = "comments")
    private String comments;

    /**
     * 往来单位编码--供应商编码
     */
    @TableField(value = "soldToCustCode")
    private String soldToCustCode;

    /**
     * 单据类型
     */
    @TableField(value = "bizTypeName")
    private String bizTypeName;

    /**
     *
     */
    @TableField(value = "appKey")
    private String appKey;

    @TableField(value = "count")
    private int count;

    /**
     *结算客户编码
     */
    @TableField(value = "settleCustomerCode")
    private String settleCustomerCode;

    /**
     *仓库编码
     */
    @TableField(value = "warehouseCode")
    private String warehouseCode;

    @TableField(value = "warehouseName")
    private String warehouseName;


    /**
     * 在今天的单据中的排序----依据客户来排序---同一个客户是一个顺序
     */
    @TableField(value = "index2")
    private Long index2;

//    @TableField(value = "countWeight")
//    private String countWeight;
//
//    @TableField(value = "countNoWeight")
//    private String countNoWeight;

    @TableField(value = "finishCount")
    private int finishCount;

    @TableField(value = "uploadTime")
    private String uploadTime;

    @TableField(value = "synced")
    private boolean synced;

    /**
     * 是否已与畅捷通同步创建销售订单: 0-未同步, 1-已同步(默认, 畅捷通来源单据)
     * 手工创建的单据默认未同步
     */
    @TableField(value = "cjtCreated")
    private Boolean cjtCreated;

    /**
     * 提交时是否先在畅捷通创建销售订单(不入库, 仅接口传参)
     */
    @TableField(exist = false)
    private Boolean syncCjt;

    /**
     * 单据来源: 0-手工创建, 1-畅捷通请求(默认)
     */
    @TableField(value = "sourceType")
    private Integer sourceType;


    @TableField(value = "pathName")
    private String pathName;
    @TableField(value = "pathId")
    private long pathId;

    @TableField(value = "driverId")
    private Long driverId;
    @TableField(value = "driverName")
    private String driverName;

    @TableField(value = "vehicleId")
    private Long vehicleId;
    @TableField(value = "numberPlate")
    private String numberPlate;

    /**
     * 订货金额
     */
    @TableField(value = "netAmountWithTax")
    private String netAmountWithTax = "0.00";

    /**
     * 推送畅捷通失败重试次数
     */
    @TableField(value = "retryCount")
    private int retryCount=0;


    //拆单时候---使用
    @TableField(value = "splitOrderTime")
    private String splitOrderTime;
    @TableField(value = "pid")
    private Long pid;

    @TableField(exist = false)
    private List<OrderItemSaleBean>list_items;

    @TableField(exist = false)
    private List<OrderSaleBean>children;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}