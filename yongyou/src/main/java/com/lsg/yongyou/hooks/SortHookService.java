package com.lsg.yongyou.hooks;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lsg.yongyou.bean.OrderItemSaleBean;
import com.lsg.yongyou.bean.OrderSaleBean;
import com.lsg.yongyou.bean.SystemSettingBean;
import com.lsg.yongyou.bean.User;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.OrderItemSaleService;
import com.lsg.yongyou.service.OrderSaleService;
import com.lsg.yongyou.service.SystemSettingService;
import com.lsg.yongyou.utils.DateUtils;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.concurrent.ExecutorService;

@Component
@Service
public class SortHookService {
    @Autowired
    OrderItemSaleService orderItemSaleService;
    @Autowired
    OrderSaleService orderSaleService;

    @Autowired
    @Qualifier("cachedExecutorService")
    ExecutorService executor;
    @Autowired
    SystemSettingService systemSettingService;
    @Autowired
    RpcClient rpcClient;

    @Transactional(rollbackFor = Exception.class,isolation = Isolation.DEFAULT)
    public Result quickSort(@RequestBody List<OrderItemSaleBean> list) {

        //1.先保证提交的数据都是未分拣的
        List<OrderItemSaleBean> list_finish = list.stream().filter(item -> !StrUtil.isEmptyIfStr(item.getFinishTime())).toList();
        if (!list_finish.isEmpty()){
            return  Result.error(list_finish.get(0).getProductName()+"已分拣,请刷新后重试");
        }


        //1.都是未分拣的
        for (OrderItemSaleBean item : list) {
            OrderItemSaleBean item_local = orderItemSaleService.getById(item.getId());
            if (item_local == null){
                return Result.error(item.getProductName()+":数据不存在,请刷新后重试!");
            }
            //如果是空,就是未提交可以一键分拣
            if (item_local.isWeigh()) { //如果是称重的(包含了双单位)
                //称重的----如果是多单位---需要进行转换
//                item.setActualWeight(item.getVAvailSalesBaseQty());
                item.setActualWeight(item.getVAvailSalesBaseQty());
            } else {
                item.setActualQuantity(item.getTransQty().toPlainString());
            }
            item_local = updateLocalItem(item_local, item);
            orderItemSaleService.updateById(item_local);

            //这个货品更新完了,就需要判断整单是否都完成了
            OrderSaleBean order = orderSaleService.getById(item_local.getOrderId());

            List<OrderItemSaleBean> list_order_items = orderItemSaleService.list(new LambdaQueryWrapper<OrderItemSaleBean>().eq(OrderItemSaleBean::getOrderId, item.getOrderId()));
            long count_unfinish = list_order_items.stream().filter(item2 -> StrUtil.isEmptyIfStr(item2.getFinishTime())).count();
            if (count_unfinish == 0) {//全部完成了
                order.setFinishCount(order.getCount());
            } else {
                order.setFinishCount((int) (order.getCount() - count_unfinish));
            }
            //更新order完成数量
            orderSaleService.updateById(order);
//            TransactionAspectSupport.currentTransactionStatus().flush();
            if (order.getFinishCount() >= order.getCount()) {
                User user = LansTools.getUser();

                //判断是否是自动同步到畅捷通
                SystemSettingBean systemSettingBean = systemSettingService.getSystemSettingBean(user.getAppkey());

                if (systemSettingBean.isAutoSyncOrder()) { //自动同步畅捷通
                    //整单完成了---需同步到好业财---异步就可以
                    executor.execute(() -> { //这里使用了异步--有可能是前面先更新为9--但是这里又更新为0
                        rpcClient.pushOrder(user, order.getId());
                    });
                }
            }

        }
        return Result.success();
    }
    private OrderItemSaleBean updateLocalItem(OrderItemSaleBean item_local, OrderItemSaleBean item_new) {
        User user = LansTools.getUser();

        item_local.setActualQuantity(item_new.getActualQuantity());//数量
        item_local.setActualWeight(item_new.getActualWeight());//重量
        item_local.setWorkerId(Long.valueOf(user.getId()));//分拣人id
        item_local.setWorkerName(user.getNickname());//分拣人名称
        item_local.setFinishTime(DateUtils.get_hms2());//分拣日期
        return item_local;
    }
}
