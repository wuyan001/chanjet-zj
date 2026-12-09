package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 *
 * @TableName org
 */
@TableName(value = "customer_org")

@Data
public class CustomerOrg implements Serializable {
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
     * 车辆id
     */
    @TableField(value = "vehicleId")
    private Long vehicleId;

    /**
     *
     */
    @TableField(value = "name")
    private String name;

    /**
     *
     */
    @TableField(value = "code")
    private String code;

    /**
     *
     */
    @TableField(value = "description")
    private String description;

    /**
     *
     */
    @TableField(value = "appkey")
    private String appkey;

    /**
     * 经纬度
     */
    @TableField(value = "lnglat")
    private String lnglat;

    /**
     * 地址
     */
    @TableField(value = "address")
    private String address;

    /**
     * 关联的路线id
     */
    @TableField(value = "pathId")
    private Long pathId;


    @TableField(value = "uid")
    private Long uid;

    /**
     * 这条路线上的序号
     */
    @TableField(value = "index2")
    private long index2 = 0;

    /**
     * 往来单位的属性
     * 1:客户  2:供应商  3:客户/供应商
     */
    @TableField(value = "partnerTypeName")
    private String partnerTypeName = "";


    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


    @TableField(exist = false)
    private String pathName;

    @TableField(exist = false)
    private String account;
    @TableField(exist = false)
    private String password;

    /**
     * 订单笔数
     */
    @TableField(exist = false)
    private int countOrders;
    /**
     * 下单数量---有多少个货品
     */
    @TableField(exist = false)
    private long countGoods;

    /**
     * 下单金额
     */
    @TableField(exist = false)
    private String orderMoney;

    /**
     * 对应user表中的用户
     */
    @TableField(exist = false)
    private String driverName;

    @TableField(exist = false)
    private Integer driverId;
    @TableField(exist = false)
    private String numberPlate;
    /**
     * 分拣金额
     */
    @TableField(exist = false)
    private String sortMoney;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}