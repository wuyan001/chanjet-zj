package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Data;

/**
 * 
 * @TableName token
 */
@TableName(value ="token")
@Data
public class Token implements Serializable {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 创建时间
     */
    @TableField(value = "createTime")
    private long createTime;

    /**
     * token
     */
    @TableField(value = "token")
    private String token;

    /**
     * refreshToken
     */
    @TableField(value = "refreshToken")
    private String refreshToken;

    /**
     * token过期时间
     */
    @TableField(value = "expiresIn")
    private long expiresIn;

    /**
     * refreshToken过期时间
     */
    @TableField(value = "refreshExpiresIn")
    private long refreshExpiresIn;

    /**
     * 用户名
     */
    @TableField(value = "userName")
    private String userName;

    /**
     * key
     */
    @TableField(value = "appKey")
    private String appKey;

    /**
     * 秘钥
     */
    @TableField(value = "appSecret")
    private String appSecret;

    /**
     * 账套id
     */
    @TableField(value = "bookid")
    private String bookid;
    /**
     * 更新时间
     */
    @TableField(value = "updateTime")
    private String updateTime;


    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}