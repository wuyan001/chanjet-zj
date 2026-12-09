package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Data;

/**
 * 
 * @TableName ticket
 */
@TableName(value ="ticket")
@Data
public class Ticket implements Serializable {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 更新时间
     */
    @TableField(value = "updateTime")
    private String updateTime;

    /**
     * 凭证
     */
    @TableField(value = "ticket")
    private String ticket;
    @TableField(value = "yyAccount")
    private String yyAccount;
    @TableField(value = "yyPassword")
    private String yyPassword;
    @TableField(value = "port")
    private String port;

    /**
     * key
     */
    @TableField(value = "appKey")
    private String appKey;


    @TableField(value = "userName")
    private String userName;

    /**
     * 秘钥
     */
    @TableField(value = "appSecret")
    private String appSecret;

    /**
     * 软证书
     */
    @TableField(value = "certificate")
    private String certificate;



    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}