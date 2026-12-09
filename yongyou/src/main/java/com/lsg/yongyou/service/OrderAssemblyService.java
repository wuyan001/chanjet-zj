package com.lsg.yongyou.service;

import com.lsg.yongyou.bean.OrderAssembly;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author lsg
* @description 针对表【order_assembly】的数据库操作Service
* @createDate 2026-09-21 10:04:35
*/
public interface OrderAssemblyService extends IService<OrderAssembly> {

    void updatePushedTime(String pushedTime, Long orderId);

}
