package com.lsg.yongyou.service;

import com.lsg.yongyou.bean.OrderSaleBean;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author HP
* @description 针对表【order_xiaoshou】的数据库操作Service
* @createDate 2025-05-26 15:10:32
*/
public interface OrderSaleService extends IService<OrderSaleBean> {
    OrderSaleBean getOriOrderByOtherKey(long otherKey, String appKey);

    void handlerWeightCountAndPath(OrderSaleBean order, String appKey);
    void handlerVehicleAndDriver(OrderSaleBean order, String orgId);
    void addOrderSalePushFailRetryCount(long orderId);
}
