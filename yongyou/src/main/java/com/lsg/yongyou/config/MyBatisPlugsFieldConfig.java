package com.lsg.yongyou.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.lsg.yongyou.utils.LansTools;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class MyBatisPlugsFieldConfig implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
//        metaObject.setValue("createTime", new Date());
        this.setFieldValByName("createTime", new Date(), metaObject);
        this.setFieldValByName("updateTime", new Date(), metaObject);
        if (LansTools.getUser() != null){
            this.setFieldValByName("createBy", LansTools.getUserNickName(), metaObject);
            this.setFieldValByName("updateBy", LansTools.getUserNickName(), metaObject);
        }



    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.setFieldValByName("updateTime", new Date(), metaObject);
        if (LansTools.getUser() != null){
            this.setFieldValByName("updateBy", LansTools.getUserNickName(), metaObject);
        }
    }
}
