package com.lsg.yongyou.service;

import com.lsg.yongyou.bean.CustomerPrice;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lsg.yongyou.bean.Goods;

import java.util.List;

/**
* @author lsg
* @description 针对表【customer_price】的数据库操作Service
* @createDate 2026-10-01 12:27:19
*/
public interface CustomerPriceService extends IService<CustomerPrice> {

    List<CustomerPrice> listByAppKey(String appKey);
}
