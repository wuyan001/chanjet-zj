package com.lsg.yongyou.service;

import com.lsg.yongyou.bean.OrderItemPurchase;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lsg.yongyou.bean.OrderItemSaleBean;

/**
* @author lsg
* @description 针对表【order_item_purchase】的数据库操作Service
* @createDate 2026-11-10 15:51:16
*/
public interface OrderItemPurchaseService extends IService<OrderItemPurchase> {
    void handlerWeightPrice(OrderItemPurchase itemSaleBean, boolean openDoubleUnit);

}
