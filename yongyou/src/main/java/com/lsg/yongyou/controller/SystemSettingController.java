package com.lsg.yongyou.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lsg.yongyou.bean.SystemSettingBean;
import com.lsg.yongyou.bean.User;
import com.lsg.yongyou.service.SystemSettingService;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("systemSetting")
@RestController
public class SystemSettingController {

    @Autowired
    SystemSettingService systemSettingService;
    @PostMapping("saveOrUpdate")
    public Result saveOrUpdate(@RequestBody SystemSettingBean  bean){
        User user = LansTools.getUser();
        //1.先查找是否有当前用户设置
        bean.setAppKey(user.getAppkey());
        systemSettingService.saveOrUpdate(bean);
        return  Result.success(bean.getId());
    }
    @GetMapping("getSystemSetting")
    public Result getSystemSetting(){
        User user = LansTools.getUser();

        SystemSettingBean bean = systemSettingService.getOneOpt(new LambdaQueryWrapper<SystemSettingBean>().eq(SystemSettingBean::getAppKey, user.getAppkey()))
                .orElse(new SystemSettingBean());

        return  Result.success(bean);
    }
}
