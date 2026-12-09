package com.lsg.yongyou.service;

import com.lsg.yongyou.bean.OrderItemSaleBean;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lsg.yongyou.dto.GoodsCollectPojo;
import com.lsg.yongyou.dto.OptionsBean;

import java.util.List;

/**
* @author HP
* @description 针对表【item_xiaoshou】的数据库操作Service
* @createDate 2025-05-26 15:10:46
*/
public interface OrderItemSaleService extends IService<OrderItemSaleBean> {
    void handlerWeightPrice(OrderItemSaleBean itemSaleBean,boolean openDoubleUnit);

    OrderItemSaleBean getByOtherKey(Long id, String appKey);

}
