package com.lsg.yongyou.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lsg.yongyou.bean.SystemSettingBean;
import com.lsg.yongyou.service.SystemSettingService;
import com.lsg.yongyou.mapper.SysSettingMapper;
import org.springframework.stereotype.Service;

/**
* @author lsg
* @description 针对表【sys_setting】的数据库操作Service实现
* @createDate 2026-07-20 18:49:56
*/
@Service
public class SystemSettingServiceImpl extends ServiceImpl<SysSettingMapper, SystemSettingBean>
    implements SystemSettingService {

    @Override
    public SystemSettingBean getSystemSettingBean(String appKey) {

        SystemSettingBean bean = getOneOpt(new LambdaQueryWrapper<SystemSettingBean>().eq(SystemSettingBean::getAppKey, appKey)).orElse(new SystemSettingBean());


        return bean;
    }
}




