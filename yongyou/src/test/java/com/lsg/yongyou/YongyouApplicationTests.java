package com.lsg.yongyou;


import com.lsg.yongyou.bean.OrderItemSaleBean;
import com.lsg.yongyou.service.OrderItemSaleService;
import com.lsg.yongyou.utils.PinyinHelperUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;


@SpringBootTest
class YongyouApplicationTests {
     @Autowired
     OrderItemSaleService orderItemSaleService;

    @Test
    void contextLoads() {
//        List<OrderItemSaleBean> list = orderItemSaleService.list();
//        list.forEach(item ->{
//            item.setJp(PinyinHelperUtils.getPinYinHeadChar(item.getProductName()));
//        });
//        orderItemSaleService.updateBatchById(list);
    }


}
