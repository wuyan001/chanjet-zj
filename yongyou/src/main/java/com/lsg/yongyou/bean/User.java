package com.lsg.yongyou.bean;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.lsg.yongyou.common.UserType;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * 
 * @TableName user
 */
@TableName(value ="user")
@Data
public class User implements Serializable, UserDetails {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 
     */
    @TableField(value = "username")
    private String username;

    /**
     * 
     */
    @TableField(value = "password")
    private String password;

    /**
     * 
     */
    @TableField(value = "nickname")
    private String nickname;





    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


    @TableField(value = "updateBy", fill = FieldFill.INSERT_UPDATE)
    private String updateBy;



    /**
     * 
     */
    @TableField(value = "mobile")
    private String mobile;

    @TableField(value = "roles")
    private String roles;

    @TableField(value = "appkey")
    private String appkey;

    @TableField(value = "type")
    private int type = UserType.HYC;

    /**
     * 单据流转类型
     * 1:销售单------->销售出库单
     * 2:销售单------->销货单
     */
    @TableField(value = "orderTransType")
    private int orderTransType;


    @TableField(exist = false)
    private String appSecret;
    @TableField(exist = false)
    private String certificate;
    @TableField(exist = false)
    private String bookid;
    @TableField(exist = false)
    private String yyAccount;
    @TableField(exist = false)
    private String yyPassword;
    @TableField(exist = false)
    private String port;




    @TableField(exist = false)
    private List<GrantedAuthority> authorities;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    public void setAuthorities(List<GrantedAuthority> authorities) {
        this.authorities = authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

}