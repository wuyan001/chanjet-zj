package com.lsg.yongyou.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lsg.yongyou.bean.OrderPurchase;
import com.lsg.yongyou.bean.OrderSaleBean;
import com.lsg.yongyou.service.OrderPurchaseService;
import com.lsg.yongyou.mapper.OrderPurchaseMapper;
import org.springframework.stereotype.Service;

/**
* @author lsg
* @description 针对表【order_purchase】的数据库操作Service实现
* @createDate 2026-11-10 15:51:08
*/
@Service
public class OrderPurchaseServiceImpl extends ServiceImpl<OrderPurchaseMapper, OrderPurchase>
    implements OrderPurchaseService{

    @Override
    public OrderPurchase getOriOrderByOtherKey(long otherKey, String appKey) {
        OrderPurchase orderSaleBean = getOneOpt(new LambdaQueryWrapper<OrderPurchase>().eq(OrderPurchase::getOtherKey, otherKey)
                        .eq(OrderPurchase::getAppKey, appKey)
                        .isNull(OrderPurchase::getPid)
//                .isNull(OrderSaleBean::getSplitOrderTime)
        )//查找原始的单据
                .orElse(null);

        return orderSaleBean;
    }

    @Override
    public void addOrderPurchasePushFailRetryCount(Long orderId) {
        boolean update = update(new LambdaUpdateWrapper<OrderPurchase>().eq(OrderPurchase::getId, orderId)
                .set(OrderPurchase::isSynced,0)
                .setSql("retryCount = retryCount+1"));
    }
}




