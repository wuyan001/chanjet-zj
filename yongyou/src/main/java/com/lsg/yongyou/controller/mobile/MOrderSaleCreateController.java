package com.lsg.yongyou.controller.mobile;

import cn.hutool.core.util.StrUtil;
import com.lsg.yongyou.bean.User;
import com.lsg.yongyou.controller.SaleOrderController;
import com.lsg.yongyou.dto.CreateSaleOrderRequest;
import com.lsg.yongyou.rpcclient.RpcClient;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 移动端（Android）手工创建销售订单同契约入口
 * 与 Web 端 POST /ordersale/create 共用完全一致的请求体与后端服务
 */
@RequestMapping("mordersale/order")
@RestController
public class MOrderSaleCreateController {

    @Autowired
    RpcClient rpcClient;

    @Autowired
    SaleOrderController saleOrderController;

    @PostMapping("/create")
    public Result create(@RequestBody CreateSaleOrderRequest request) {
        if (request != null && StrUtil.isEmptyIfStr(request.getSourceChannel())) {
            request.setSourceChannel("ANDROID");
        }
        User user = LansTools.getUser();
        return rpcClient.createSaleOrder(user, request);
    }

    @GetMapping("/createConfig")
    public Result createConfig() {
        return saleOrderController.createConfig();
    }

    @GetMapping("/warehouses")
    public Result warehouses() {
        return saleOrderController.warehouses();
    }
}
