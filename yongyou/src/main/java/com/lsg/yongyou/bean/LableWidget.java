package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 
 * @TableName lable_widget
 */
@TableName(value ="lable_widget")
@Data
public class LableWidget {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;




    @TableField(value = "tag")
    private String tag;

    @TableField(value = "fieldName")
    private String fieldName;

    /**
     * 
     */
    @TableField(value = "text")
    private String text;

    @TableField(value = "textSize")
    private float textSize = 32f;

    /**
     * 
     */
    @TableField(value = "leftPercent")
    private String leftPercent;

    /**
     * 
     */
    @TableField(value = "topPercent")
    private String topPercent;



    /**
     * 
     */
    @TableField(value = "labelId")
    private Integer labelId;
}