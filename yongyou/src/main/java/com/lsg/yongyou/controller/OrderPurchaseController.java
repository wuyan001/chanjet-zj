package com.lsg.yongyou.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsg.yongyou.bean.*;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.OrderItemPurchaseService;
import com.lsg.yongyou.service.OrderPurchaseService;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/purchase")
public class OrderPurchaseController {
    @Autowired
    OrderPurchaseService orderPurchaseService;
    @Autowired
    OrderItemPurchaseService orderItemPurchaseService;
    @Autowired
    RpcClient rpcClient;



    @GetMapping("/listRemoteOrder")
    @Transactional
    public Result listRemoteOrder() {
        String appkey = LansTools.getUser().getAppkey();
        Result result_orders_rpc = rpcClient.listOrderPurchases(appkey);
        List<OrderPurchase> list = orderPurchaseService.list(new LambdaQueryWrapper<OrderPurchase>().eq(OrderPurchase::getAppKey, appkey));
        return Result.success(list, result_orders_rpc.getMsg());

    }


    @GetMapping("/list")
    public Result list(int currentPage, int pageSize, String startDate, String endDate, String supplierName ,String orderCode,
                       int synced,boolean syncChanjet) {
        //只有首页才同步并且是当天才进行同步
        Result result_rpc = Result.success();
        if (syncChanjet) {
            result_rpc = listRemoteOrder();
        }
        String appkey = LansTools.getUser().getAppkey();

        LambdaQueryWrapper<OrderPurchase> queryWrapper = new LambdaQueryWrapper<OrderPurchase>()
                .eq(OrderPurchase::getAppKey, appkey)
                .orderByAsc(OrderPurchase::getCode)//以编号进行升序
                .isNull(OrderPurchase::getPid)//pid要求是空的
                .orderByDesc(OrderPurchase::getId);//倒序
        if (!StrUtil.isEmptyIfStr(startDate)) {
            queryWrapper.between(OrderPurchase::getBizDate,startDate,endDate);
        }
        if (!StrUtil.isEmptyIfStr(supplierName)) {
            queryWrapper.like(OrderPurchase::getSupplierName, supplierName);
        }
        if (!StrUtil.isEmptyIfStr(orderCode)) {
            queryWrapper.like(OrderPurchase::getCode, orderCode);
        }
        if (synced != -1){
            queryWrapper.eq(OrderPurchase::isSynced, synced); //-1:全部   0:未同步  1:已同步
        }

        Page<OrderPurchase> page = orderPurchaseService.page(new Page<>(currentPage, pageSize), queryWrapper);
        for (OrderPurchase order : page.getRecords()) {
            //获取他的子级,然后设置给他
            setChildren(order);
        }
        return Result.success(page, result_rpc.getMsg()); //将远程信息返回
    }

    private void setChildren(OrderPurchase order) {
        if (!StrUtil.isEmptyIfStr(order.getSplitOrderTime())){
            //查找子集合
            List<OrderPurchase> list_children = orderPurchaseService.lambdaQuery().eq(OrderPurchase::getPid, order.getId()).list();
            order.setChildren(list_children);
            for (OrderPurchase child : list_children) {
                setChildren(child);
            }
        }
    }
    @GetMapping("/getById")
    public Result getById(long orderId) {
        OrderPurchase orderPurchase = orderPurchaseService.getById(orderId);
        List<OrderItemPurchase> list = orderItemPurchaseService.list(new LambdaQueryWrapper<OrderItemPurchase>()
                .eq(OrderItemPurchase::getOrderId, orderId));
        orderPurchase.setList_items(list);

        return Result.success(orderPurchase);
    }
    @GetMapping("/syncOrder")
    public  Result syncOrder(Long orderId){
        Result result = rpcClient.pushPurchaseOrder(LansTools.getUser(), orderId);
        return result;
    }
}



























