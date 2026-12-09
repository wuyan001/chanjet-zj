package com.lsg.yongyou.service;

import com.lsg.yongyou.bean.OrderItemAssembly;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author lsg
* @description 针对表【order_item_assembly】的数据库操作Service
* @createDate 2026-09-21 10:04:39
*/
public interface OrderItemAssemblyService extends IService<OrderItemAssembly> {
    void updatePushedTimeByOrderId(String pushedTime, Long orderId);

}
