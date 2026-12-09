package com.lsg.yongyou.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lsg.yongyou.bean.OrderItemAssembly;
import com.lsg.yongyou.service.OrderItemAssemblyService;
import com.lsg.yongyou.mapper.OrderItemAssemblyMapper;
import org.springframework.stereotype.Service;

/**
* @author lsg
* @description 针对表【order_item_assembly】的数据库操作Service实现
* @createDate 2026-09-21 10:04:39
*/
@Service
public class OrderItemAssemblyServiceImpl extends ServiceImpl<OrderItemAssemblyMapper, OrderItemAssembly>
    implements OrderItemAssemblyService{

    @Override
    public void updatePushedTimeByOrderId(String pushedTime, Long orderId) {
        boolean update = lambdaUpdate().eq(OrderItemAssembly::getOrderId, orderId)
                .set(OrderItemAssembly::getPushedTime, pushedTime)
                .update();
    }
}




