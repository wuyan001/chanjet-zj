package com.lsg.yongyou.bean;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 
 * @TableName goods_category
 */
//@TableName(value ="goods_category")
@Data
public class GoodsCategoryDto {
    /**
     * 
     */
//    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 
     */
//    @TableField(value = "otherId")
    private Long otherId;

    /**
     * 
     */
//    @TableField(value = "code")
    private String code;

    /**
     * 
     */
//    @TableField(value = "name")
    private String name;

    /**
     * 
     */
//    @TableField(value = "parentCode")
    private String parentCode;

    /**
     * 
     */
//    @TableField(value = "appKey")
    private String appKey;


//    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
//    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


//    @TableField(exist = false)
    private List<GoodsCategoryDto> children;
}