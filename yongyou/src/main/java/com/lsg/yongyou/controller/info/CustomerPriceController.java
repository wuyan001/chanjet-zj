package com.lsg.yongyou.controller.info;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsg.yongyou.bean.CustomerPrice;
import com.lsg.yongyou.bean.Goods;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.service.CustomerPriceService;
import com.lsg.yongyou.service.GoodsService;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/custprice")
public class CustomerPriceController {
    @Autowired
    CustomerPriceService customerPriceService;
    @Autowired
    RpcClient rpcClient;

    @GetMapping("/listSync")
    @Transactional(rollbackFor = Exception.class)
    public Result listSync(int currentPage, int pageSize) {
        String appkey = LansTools.getUser().getAppkey();
        Result result_orders_rpc = rpcClient.listCustomerPrice(appkey);
        Result result_list = list(currentPage, pageSize);

        String msg1 = result_list.getMsg();
        String msg2 = result_orders_rpc.getMsg();
        StringBuilder sb = new StringBuilder();
        if (msg1 != null) sb.append(msg1);
        if (msg2 != null) sb.append(msg2);
        return Result.success(result_list.getData(),sb.toString());
    }
    @GetMapping("/list")
    public Result list(int currentPage, int pageSize) {
        String appkey = LansTools.getUser().getAppkey();
        LambdaQueryWrapper<CustomerPrice> queryWrapper = new LambdaQueryWrapper<CustomerPrice>()
                .eq(CustomerPrice::getAppKey, appkey);
        Page<CustomerPrice> page = customerPriceService.page(new Page<>(currentPage, pageSize), queryWrapper);
        return Result.success(page);
    }
}



























