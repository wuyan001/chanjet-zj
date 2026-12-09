package com.lsg.yongyou.service;

import com.lsg.yongyou.bean.SystemSettingBean;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author lsg
* @description 针对表【sys_setting】的数据库操作Service
* @createDate 2026-07-20 18:49:56
*/
public interface SystemSettingService extends IService<SystemSettingBean> {

    SystemSettingBean getSystemSettingBean(String appKey);
}
