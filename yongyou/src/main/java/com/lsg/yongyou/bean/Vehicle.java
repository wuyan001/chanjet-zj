package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 车辆信息
 * @TableName vehicle
 */
@TableName(value ="vehicle")
@Data
public class Vehicle {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 车牌号
     */
    @TableField(value = "numberPlate")
    private String numberPlate;



    @TableField(value = "appKey")
    private String appKey;

    /**
     * 司机id----用户id
     */
    @TableField(value="driverId")
    private Long driverId;

    /**
     * 路线ids
     */
    @TableField(value = "pathId")
    private Long pathId;

    @TableField(value = "ps")
    private String ps;

    /**
     * 从路线ids中自选的最终客户ids
     */
    @TableField(exist = false)
    private String customerIds;





    @TableField(exist = false)
    private  String driverName;
    @TableField(exist = false)
    private  String pathName;
    @TableField(exist = false)
    private  String customerNames;
}