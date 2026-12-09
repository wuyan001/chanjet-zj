package com.lsg.yongyou.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lsg.yongyou.bean.OrderAssembly;
import com.lsg.yongyou.service.OrderAssemblyService;
import com.lsg.yongyou.mapper.OrderAssemblyMapper;
import org.springframework.stereotype.Service;

/**
* @author lsg
* @description 针对表【order_assembly】的数据库操作Service实现
* @createDate 2026-09-21 10:04:35
*/
@Service
public class OrderAssemblyServiceImpl extends ServiceImpl<OrderAssemblyMapper, OrderAssembly>
    implements OrderAssemblyService{

    @Override
    public void updatePushedTime(String pushedTime, Long orderId) {
        boolean update = lambdaUpdate().eq(OrderAssembly::getId, orderId)
                .set(OrderAssembly::getPushedTime, pushedTime)
                .update();
    }
}




