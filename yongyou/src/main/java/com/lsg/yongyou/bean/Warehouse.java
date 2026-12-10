package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 
 * @TableName warehouse
 */
@TableName(value ="warehouse")
@Data
public class Warehouse {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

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
    @TableField(value = "otherId")
    private Long otherId;

    @TableField(value = "appKey")
    private String appKey;

    /**
     * 
     */
    @TableField(value = "warehouseCategory")
    private String warehouseCategory;
}