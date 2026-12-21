package com.lsg.yongyou.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lsg.yongyou.bean.Goods;
import com.lsg.yongyou.bean.SystemSettingBean;
import com.lsg.yongyou.bean.User;
import com.lsg.yongyou.service.GoodsService;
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
    @Autowired
    GoodsService goodsService;
    @PostMapping("saveOrUpdate")
    public Result saveOrUpdate(@RequestBody SystemSettingBean  bean){
        User user = LansTools.getUser();
        //1.先查找是否有当前用户设置
        String appkey = user.getAppkey();
        bean.setAppKey(appkey);
        systemSettingService.saveOrUpdate(bean);

        //货品进行校验--过滤---删除-----
        SystemSettingBean systemSettingBean = systemSettingService.getSystemSettingBean(appkey);
        if (systemSettingBean != null){
            if (StrUtil.isEmptyIfStr(systemSettingBean.getNeedGoodsTypes())){
                boolean remove = goodsService.lambdaUpdate().eq(Goods::getAppKey, appkey).remove();
            }else{
                //本地先校验--清理一遍--本地数据
                boolean remove = goodsService.lambdaUpdate().eq(Goods::getAppKey, appkey)
                        .notIn(Goods::getParentName, systemSettingBean.getNeedGoodsTypes().split(",")).remove();
            }
        }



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
