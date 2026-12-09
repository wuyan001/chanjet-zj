package com.lsg.yongyou.service;

import com.lsg.yongyou.bean.OrderPurchase;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author lsg
* @description 针对表【order_purchase】的数据库操作Service
* @createDate 2026-11-10 15:51:08
*/
public interface OrderPurchaseService extends IService<OrderPurchase> {

    OrderPurchase getOriOrderByOtherKey(long otherKey, String appKey);


    void addOrderPurchasePushFailRetryCount(Long orderSaleId);
}
