package com.lsg.yongyou.controller.xcx;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lsg.yongyou.bean.OrderItemSaleBean;
import com.lsg.yongyou.bean.OrderSaleBean;
import com.lsg.yongyou.bean.User;
import com.lsg.yongyou.service.OrderItemSaleService;
import com.lsg.yongyou.service.OrderSaleService;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("xcx/sale/driver")
public class DriverSaleOrderController {
    @Autowired
    OrderSaleService orderSaleService;
    @Autowired
    OrderItemSaleService orderItemSaleService;


    @GetMapping("/getOrderByDate")
    public Result getOrderByDate(String date){
        User user = LansTools.getUser(); //是司机
        //远程同步好业财????
        List<OrderSaleBean> list = orderSaleService.list(new LambdaQueryWrapper<OrderSaleBean>()
                .eq(OrderSaleBean::getDriverId, user.getId())
                .eq(OrderSaleBean::getAppKey, user.getAppkey())
                .like(OrderSaleBean::getExpectedDeliveryDate, date));//预计到货日期
//                .like(OrderSaleBean::getBizDate, date));
        return Result.success(list);
    }

    @GetMapping("/getById")
    public Result getById(long orderId) {
        OrderSaleBean orderSaleBean = orderSaleService.getById(orderId);
        List<OrderItemSaleBean> list = orderItemSaleService.list(new LambdaQueryWrapper<OrderItemSaleBean>().eq(OrderItemSaleBean::getOrderId, orderId));
        orderSaleBean.setList_items(list);
        return Result.success(orderSaleBean);
    }
}
