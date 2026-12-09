package com.lsg.yongyou.controller.mobile;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lsg.yongyou.bean.ItemBomBean;
import com.lsg.yongyou.bean.OrderAssembly;
import com.lsg.yongyou.bean.OrderItemAssembly;
import com.lsg.yongyou.bean.User;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.ItemBomService;
import com.lsg.yongyou.service.OrderAssemblyService;
import com.lsg.yongyou.service.OrderItemAssemblyService;
import com.lsg.yongyou.utils.DateUtils;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

@RequestMapping("mbom")
@RestController
public class MBomController {
    @Autowired
    ItemBomService itemBomService;
    @Autowired
    OrderAssemblyService orderAssemblyService;
    @Autowired
    OrderItemAssemblyService orderItemAssemblyService;
    @Autowired
    RpcClient rpcClient;
    @Autowired
    @Qualifier("cachedExecutorService")
    ExecutorService executor;

    @GetMapping("listParentBomByName")
    public Result listParentBomByName(String goodsName) {
        User user = LansTools.getUser();
//        List<ItemBomBean> list = itemBomService.lambdaQuery().eq(ItemBomBean::getAppKey, user.getAppkey())
//                .isNull(ItemBomBean::getPid)
//                .like(ItemBomBean::getGoodsName, goodsName)
//                .list();

        LambdaQueryWrapper<ItemBomBean> wrapper = new LambdaQueryWrapper<ItemBomBean>()
                .eq(ItemBomBean::getAppKey, user.getAppkey())
                .isNull(ItemBomBean::getPid);
        if (!StrUtil.isEmptyIfStr(goodsName)){
            wrapper.like(ItemBomBean::getGoodsName,goodsName);
        }
        List<ItemBomBean> list = itemBomService.list(wrapper);

        for (ItemBomBean itemBomBean : list) {
            List<ItemBomBean> list_children = itemBomService.lambdaQuery().eq(ItemBomBean::getAppKey, user.getAppkey())
                    .eq(ItemBomBean::getPid, itemBomBean.getId()).list();
            //设置默认值
            list_children.forEach(item -> {
                if (item.isWeigh()) {
                    item.setActualWeight(item.getRequiredQty());
                } else {
                    item.setActualQuantity(item.getRequiredQty());
                }
            });
            itemBomBean.setChildren(list_children);
        }
        return Result.success(list);
    }

    @PostMapping("saveAssemblyOrder")
    @Transactional(rollbackFor = Exception.class)
    public Result saveAssemblyOrder(@RequestBody ItemBomBean itemBomFu) {
//        User user = LansTools.getUser();
//        String appKey = user.getAppkey();
        //1.创建组装/拆卸单
        OrderAssembly order = new OrderAssembly();
        order.setAppKey(itemBomFu.getAppKey());
        //设置code--查询今天已经生成了几个
        Long count_today = orderAssemblyService.lambdaQuery().eq(OrderAssembly::getAppKey, itemBomFu.getAppKey())
                .like(OrderAssembly::getCreateTime, DateUtils.get_ymd())
                .count();
        String code = "AD-"+DateUtils.get_ymd2()+"-"+(500+count_today);
        order.setCode(code);

        orderAssemblyService.save(order);
        //2.创建父详单
        OrderItemAssembly item_fu = new OrderItemAssembly();
        item_fu.setOrderId(order.getId());
        item_fu.setCode(code);
        //进行拷贝
        BeanUtils.copyProperties(itemBomFu, item_fu, "id", "pid", "children");
        //计算金额
//        BigDecimal amount_fu = itemBomFu.getAmount().divide(itemBomFu.getRequiredQty(), RoundingMode.HALF_UP).multiply(itemBomFu.getRequiredQty2());
//        item_fu.setAmount(amount_fu);
        //计算他的成本单价
//        item_fu.setUnitCost(amount_fu.divide(itemBomFu.getRequiredQty2(), RoundingMode.HALF_UP));
//        orderItemAssemblyService.save(item_fu);
        //3.创建子详单
        BigDecimal bg_order_amount = BigDecimal.ZERO;
        ArrayList<OrderItemAssembly> list = new ArrayList<>();
        for (ItemBomBean child : itemBomFu.getChildren()) {
            OrderItemAssembly item_child = new OrderItemAssembly();
            BeanUtils.copyProperties(child, item_child, "id", "pid", "children");
//            item_child.setPid(item_fu.getId());
//            item_child.setOrderId(order.getId());
            //计算金额
            BigDecimal amount_child = item_child.getAmount().divide(item_child.getRequiredQty(), RoundingMode.HALF_UP).multiply(item_child.getRequiredQty2());
            bg_order_amount = bg_order_amount.add(amount_child);
            item_child.setAmount(amount_child);
            item_child.setCode(code);
            list.add(item_child);
//            orderItemAssemblyService.save(item_child);
        }

        //金额
        item_fu.setAmount(bg_order_amount);
        //成本单价
        item_fu.setUnitCost(bg_order_amount.divide(itemBomFu.getRequiredQty2(), RoundingMode.HALF_UP));
        orderItemAssemblyService.save(item_fu);

        list.forEach(item -> {
            item.setPid(item_fu.getId());
            item.setOrderId(order.getId());
        });

        orderItemAssemblyService.saveBatch(list);

        //上传男同步到畅捷通----组装/拆分单--使用子线程即可
        executor.execute(()->{
            rpcClient.generateAssemblyOrder(itemBomFu.getAppKey(), order.getId());
        });
        return Result.success();
    }

}




























