package com.lsg.yongyou.controller.xcx;


import cn.hutool.core.exceptions.CheckedUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lsg.yongyou.bean.*;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.*;
import com.lsg.yongyou.utils.DateUtils;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import com.lsg.yongyou.utils.WeightCheckUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.concurrent.ExecutorService;

@RestController
@RequestMapping("xcx/purchase")
public class PurchaseOrderXcxController {

    @Autowired
    OrderPurchaseService orderPurchaseService;
    @Autowired
    private OrderItemPurchaseService orderItemPurchaseService;
    @Autowired
    SystemSettingService systemSettingService;
    @Autowired
    RpcClient rpcClient;
    @Autowired
    @Qualifier("cachedExecutorService")
    ExecutorService executor;

    @GetMapping("/getOrderByDate")
    public Result getOrderByDate(String date) {
        User user = LansTools.getUser();
        //远程同步好业财????
        Result result_orders_rpc = rpcClient.listOrderPurchases(user.getAppkey());

        List<OrderPurchase> list = orderPurchaseService.list(new LambdaQueryWrapper<OrderPurchase>()
                .eq(OrderPurchase::getAppKey, user.getAppkey())
                .like(OrderPurchase::getBizDate, date));
        return Result.success(list);
    }

    @GetMapping("/getById")
    public Result getById(Long orderId) {
        OrderPurchase order = orderPurchaseService.getById(orderId);
        List<OrderItemPurchase> list_items = orderItemPurchaseService.lambdaQuery().eq(OrderItemPurchase::getOrderId, orderId).list();
        order.setList_items(list_items);
        return Result.success(order);
    }


    @PostMapping("saveItem")
    @Transactional(rollbackFor = Exception.class)
    public Result saveItem(@RequestBody OrderItemPurchase item) {
        OrderItemPurchase local_item = orderItemPurchaseService.getById(item.getId());
        if (local_item == null) {
            return Result.error("订单不存在,请刷新后重试!");
        }
        //订单处理
        OrderPurchase order = orderPurchaseService.getById(local_item.getOrderId());
        //1.判断此货品是否已被分拣
        if (order.isSynced()) {
            //同步畅捷通进行修改
            return Result.error("订单已同步畅捷通产品,禁止修改");
        }
        if (StrUtil.isEmptyIfStr(local_item.getFinishTime())) {
            int finishCount_curr = order.getFinishCount() + 1;
            if (finishCount_curr > order.getCount()) {
                finishCount_curr = order.getCount();
            }
            order.setFinishCount(finishCount_curr);
        }
        //2.更新数据库
        orderPurchaseService.updateById(order);

        //生成一个批号
        //查找流水号--是多少了
        String today_ymd = DateUtils.get_ymd2();
        long count_today_generate = orderItemPurchaseService.count(new LambdaQueryWrapper<OrderItemPurchase>()
                .eq(OrderItemPurchase::getAppKey, order.getAppKey())
                .like(OrderItemPurchase::getLotNo, today_ymd)
                .isNotNull(OrderItemPurchase::getLotNo));
        String temp_code = String.format("%04d", 500 + count_today_generate);//从500开始算起

        String lotNo = local_item.getSupplierCode() + today_ymd + temp_code;
        local_item.setLotNo(lotNo);
        local_item.setActualQuantity(item.getActualQuantity());//数量
        local_item.setActualWeight(item.getActualWeight());//重量
        local_item.setFinishTime(DateUtils.get_hms2());//分拣日期
        local_item.setSingleTareWeight(item.getSingleTareWeight());//单件皮重
        orderItemPurchaseService.updateById(local_item);

        //3.校验是否要自动同步到畅捷通
        if (order.getFinishCount() >= order.getCount()) {
            User user = LansTools.getUser();
            //判断是否是自动同步到畅捷通
            SystemSettingBean systemSettingBean = systemSettingService.getSystemSettingBean(user.getAppkey());
            if (systemSettingBean.isAutoSyncOrder()) {
                //自动同步
                Result result = rpcClient.pushPurchaseOrder(user, order.getId());
                System.out.println(DateUtils.get_hms2() + "到货单同步结果:" + result);
            }
        }

        return Result.success(local_item.getLotNo());

    }

    /**
     * produces: 表示返回给客户端的content-type
     * produces = "text/plain;charset=UTF-8"---表示返回的是纯文本,编码是utf-8
     * produces = "text/html;charset=UTF-8"----这是默认格式--表示返回html网页代码
     * produces = "application/json;charset=UTF-8"----表示返回的是json格式
     */
    @GetMapping(value="getItemContentFromQr", produces = "text/plain;charset=UTF-8")
    public String getItemContentFromQr(Long itemId){
        OrderItemPurchase item = orderItemPurchaseService.getById(itemId);
        OrderPurchase order = orderPurchaseService.getById(item.getOrderId());

//        BigDecimal netWeight = item.getActualWeight();
        String netWeight_str = "";
         String weightUnit = "";
         String countUnit = "";
         if (WeightCheckUtils.isWeightUnit(item.getTransUomName())){
             weightUnit = item.getTransUomName();
             countUnit = item.getTrans2UomName();
         }else{
             weightUnit = item.getTrans2UomName();
             countUnit = item.getTransUomName();
         }
        if (item.isHasDoubleUnit() ){
            if (item.getSingleTareWeight().compareTo(BigDecimal.ZERO) > 0){
                BigDecimal bg_total_pizhong = item.getSingleTareWeight().multiply(item.getActualQuantity());
//                netWeight = item.getActualWeight().subtract(bg_total_pizhong).setScale(2,RoundingMode.DOWN);
                netWeight_str = item.getActualWeight().subtract(bg_total_pizhong).setScale(2,RoundingMode.DOWN).toPlainString();
            }
        }



        StringBuilder result = new StringBuilder();

        result.append("商品名称:").append(item.getProductName()).append("\r\n")
                .append("订单编号:").append(order.getCode()).append("\r\n")
                .append("供应商名称:").append(item.getSupplierName()).append("\r\n")
                .append("单据日期:").append(item.getBizDate()).append("\r\n")
                .append("毛重:").append(item.getActualWeight()).append(" ").append(weightUnit).append("\r\n")
                .append("单件皮重:").append(item.getSingleTareWeight()).append(" ").append(weightUnit).append("\r\n")
                .append("件数:").append(item.getActualQuantity()).append(" ").append(countUnit).append("\r\n")
//                .append("净重:").append(netWeight.toPlainString()).append(" ").append(weightUnit).append("\r\n");
                .append("净重:").append(netWeight_str).append(" ").append(weightUnit).append("\r\n");


        return  result.toString();

    }

}
