package com.lsg.yongyou.controller.printer;

import com.lsg.yongyou.bean.OrderItemSaleBean;
import com.lsg.yongyou.bean.OrderSaleBean;
import com.lsg.yongyou.service.OrderItemSaleService;
import com.lsg.yongyou.service.OrderSaleService;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/orderSalePrinter")
public class OrderSalePrinterController {
    @Autowired
    OrderSaleService orderSaleService;
    @Autowired
    OrderItemSaleService orderItemSaleService;
    @GetMapping("/listByOrderIds")
    public Result listByOrderIds(String orderIds){
        //方式1
//        List<OrderSaleBean> list_orders = orderSaleService.lambdaQuery().inSql(OrderSaleBean::getId, orderIds).list();
//        Map<Long, List<OrderSaleBean>> map_orderId_list = list_orders.stream().collect(Collectors.groupingBy(OrderSaleBean::getId));
//        List<OrderItemSaleBean> list = orderItemSaleService.lambdaQuery().inSql(OrderItemSaleBean::getOrderId, orderIds).list();
//        for (OrderItemSaleBean item : list) {
//            OrderSaleBean order = map_orderId_list.get(item.getOrderId()).get(0);
//            item.setOrderSale(order);
//        }

        //方式2
        List<OrderSaleBean> list_orders = orderSaleService.lambdaQuery().inSql(OrderSaleBean::getId, orderIds).list();
        ArrayList<OrderItemSaleBean> list = new ArrayList<>();
        for (OrderSaleBean order : list_orders) {
            List<OrderItemSaleBean> list_items = orderItemSaleService.lambdaQuery().eq(OrderItemSaleBean::getOrderId, order.getId()).list();
            for (OrderItemSaleBean item : list_items) {
                item.setOrderSale(order);
            }
            list.addAll(list_items);
        }


        //方式3
//        List<OrderItemSaleBean> list = orderItemSaleService.lambdaQuery().inSql(OrderItemSaleBean::getOrderId, orderIds).list();


        return Result.success(list);
    }

    @GetMapping("/listByItemIds")
    public Result listByItemIds(String itemIds){
        List<OrderItemSaleBean> list = orderItemSaleService.lambdaQuery().inSql(OrderItemSaleBean::getId, itemIds).list();
        List<Long> list_order_ids = list.stream().map(OrderItemSaleBean::getOrderId).distinct().toList();
        List<OrderSaleBean> list_orders = orderSaleService.lambdaQuery().in(OrderSaleBean::getId, list_order_ids).list();
        Map<Long, List<OrderSaleBean>> map_orderId_list = list_orders.stream().collect(Collectors.groupingBy(OrderSaleBean::getId));
        for (OrderItemSaleBean item : list) {
            OrderSaleBean order = map_orderId_list.get(item.getOrderId()).get(0);
            item.setOrderSale(order);
        }
        return Result.success(list);
    }
}
