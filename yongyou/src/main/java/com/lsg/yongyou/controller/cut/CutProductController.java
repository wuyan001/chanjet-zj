package com.lsg.yongyou.controller.cut;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsg.yongyou.bean.OrderItemSaleBean;
import com.lsg.yongyou.bean.OrderItemSaleDetail;
import com.lsg.yongyou.common.OrderTransType;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.OrderItemSaleDetailService;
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
@RequestMapping("cut")
public class CutProductController {

    @Autowired
    OrderSaleService orderSaleService;
    @Autowired
    OrderItemSaleService orderItemSaleService;
    @Autowired
    OrderItemSaleDetailService orderItemSaleDetailService;
    @Autowired
    RpcClient rpcClient;

    @GetMapping("/list")
    public Result list(int currentPage, int pageSize, String bizDate,String soldToCustName,String orderSaleCode,String originalProductName){
        String appkey = LansTools.getUser().getAppkey();

        LambdaQueryWrapper<OrderItemSaleDetail> wrapper = new LambdaQueryWrapper<OrderItemSaleDetail>()
                .eq(OrderItemSaleDetail::getAppKey, appkey)
                .eq(OrderItemSaleDetail::getBizDate, bizDate)
                .eq(OrderItemSaleDetail::isUseParent, true); //只要用到了母件---那么就有分割品入库--母件出库---不需要进行区分?????

        if (!StrUtil.isEmptyIfStr(soldToCustName)){
            wrapper.like(OrderItemSaleDetail::getSoldToCustName,soldToCustName);
        }

        if (!StrUtil.isEmptyIfStr(orderSaleCode)){
            wrapper.like(OrderItemSaleDetail::getOrderSaleCode,orderSaleCode);
        }

        if (!StrUtil.isEmptyIfStr(originalProductName)){
            wrapper.like(OrderItemSaleDetail::getOriginalProductName,originalProductName);
        }



        Page<OrderItemSaleDetail> page = orderItemSaleDetailService.page(new Page<>(currentPage, pageSize), wrapper);
        for (OrderItemSaleDetail detail : page.getRecords()) {
            //找到对应的item
            OrderItemSaleBean item = orderItemSaleService.getById(detail.getOrderItemSaleId());
            detail.setItemSaleBean(item);
        }

        return Result.success(page);

    }

    @GetMapping("pushOtherInOrder")
    public  Result pushOtherInOrder(String otherIds){
        List<OrderItemSaleDetail> list_details = orderItemSaleDetailService.lambdaQuery()
                .inSql(OrderItemSaleDetail::getId, otherIds)
                .isNull(OrderItemSaleDetail::getOtherInTime)
                .list();

        for (OrderItemSaleDetail detail : list_details) {
            OrderItemSaleBean itemSaleBean = orderItemSaleService.getById(detail.getOrderItemSaleId());
            detail.setItemSaleBean(itemSaleBean);
        }



        //进行同步
       if (list_details.isEmpty()){
           return Result.error("无可同步数据,请刷新重试!");
       }

        Result result = rpcClient.pushOtherOrder(LansTools.getUser(), OrderTransType.DETAIL_TO_OTHER_IN, list_details);
       return  result;
    }

    @GetMapping("pushOtherOutOrder")
    public  Result pushOtherOutOrder(String otherIds){
        List<OrderItemSaleDetail> list_details = orderItemSaleDetailService.lambdaQuery()
                .inSql(OrderItemSaleDetail::getId, otherIds)
                .isNull(OrderItemSaleDetail::getOtherOutTime)
                .list();

        for (OrderItemSaleDetail detail : list_details) {
            OrderItemSaleBean itemSaleBean = orderItemSaleService.getById(detail.getOrderItemSaleId());
            detail.setItemSaleBean(itemSaleBean);
        }



        //进行同步
        if (list_details.isEmpty()){
            return Result.error("无可同步数据,请刷新重试!");
        }

        Result result = rpcClient.pushOtherOrder(LansTools.getUser(), OrderTransType.DETAIL_TO_OTHER_OUT, list_details);
        return  result;
    }
}
