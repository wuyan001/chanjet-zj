package com.lsg.yongyou.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lsg.yongyou.bean.CustomerPrice;
import com.lsg.yongyou.bean.Goods;
import com.lsg.yongyou.service.CustomerPriceService;
import com.lsg.yongyou.mapper.CustomerPriceMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author lsg
* @description 针对表【customer_price】的数据库操作Service实现
* @createDate 2026-10-01 12:27:19
*/
@Service
public class CustomerPriceServiceImpl extends ServiceImpl<CustomerPriceMapper, CustomerPrice>
    implements CustomerPriceService{

    @Override
    public List<CustomerPrice> listByAppKey(String appKey) {
        List<CustomerPrice> list = lambdaQuery().eq(CustomerPrice::getAppKey, appKey).list();
        return list;
    }
}




